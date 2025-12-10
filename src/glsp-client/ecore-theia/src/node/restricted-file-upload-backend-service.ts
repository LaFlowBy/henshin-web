import { injectable } from '@theia/core/shared/inversify';
import { BackendApplicationContribution } from '@theia/core/lib/node';
import { Application } from 'express';
import * as multer from 'multer';
import * as path from 'path';
import { promises as fs } from 'fs';
import { FileUri } from '@theia/core/lib/node';
import { FileUploadUtils, FILE_UPLOAD_CONSTANTS } from '../common/file-upload-constants';

/**
 * Backend service that enforces file upload restrictions on the server side
 */
@injectable()
export class RestrictedFileUploadBackendService implements BackendApplicationContribution {

    public static readonly ALLOWED_EXTENSIONS = FILE_UPLOAD_CONSTANTS.ALLOWED_EXTENSIONS;
    private static readonly MAX_FILE_SIZE = FILE_UPLOAD_CONSTANTS.MAX_FILE_SIZE;
    private static readonly UPLOAD_DIR = FILE_UPLOAD_CONSTANTS.UPLOAD_DIR;

    configure(app: Application): void {
        this.configureFileUpload(app);
    }

    private async configureFileUpload(app: Application): Promise<void> {
        const dest = path.join(require('os').tmpdir(), RestrictedFileUploadBackendService.UPLOAD_DIR);
        const http_path = FILE_UPLOAD_CONSTANTS.UPLOAD_ENDPOINT;
        
        console.debug(`HTTP file upload URL path: ${http_path}`);
        console.debug(`Backend file upload cache path: ${dest}`);
        
        try {
            await fs.mkdir(dest, { recursive: true });
        } catch (error) {
            console.error('Failed to create upload directory:', error);
        }
        
        const upload = multer({
            dest,
            fileFilter: (req, file, cb) => {
                const isValidFile = FileUploadUtils.validateFile(file.originalname, file.size || 0);
                if (isValidFile.valid) {
                    cb(null, true);
                } else {
                    const error = new Error(isValidFile.reason || FILE_UPLOAD_CONSTANTS.ERROR_MESSAGES.INVALID_EXTENSION);
                    cb(error as any, false);
                }
            },
            limits: {
                fileSize: RestrictedFileUploadBackendService.MAX_FILE_SIZE
            }
        });

        app.post(http_path, 
            upload.single('file'),
            (request, response, next) => this.handleFileUpload(request, response)
        );
    }

    private validateFile(filename: string, fileSize: number): { valid: boolean; reason?: string } {
        const ext = path.extname(filename).toLowerCase();
        if (!RestrictedFileUploadBackendService.ALLOWED_EXTENSIONS.includes(ext as any)) {
            return {
                valid: false,
                reason: `File type '${ext}' is not allowed. Allowed types: ${RestrictedFileUploadBackendService.ALLOWED_EXTENSIONS.join(', ')}`
            };
        }

        if (fileSize > RestrictedFileUploadBackendService.MAX_FILE_SIZE) {
            return {
                valid: false,
                reason: `File size exceeds maximum allowed size of ${this.formatFileSize(RestrictedFileUploadBackendService.MAX_FILE_SIZE)}`
            };
        }

        return { valid: true };
    }

    private formatFileSize(bytes: number): string {
        if (bytes === 0) return '0 Bytes';
        const k = 1024;
        const sizes = ['Bytes', 'KB', 'MB', 'GB'];
        const i = Math.floor(Math.log(bytes) / Math.log(k));
        return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i];
    }

    private async handleFileUpload(request: any, response: any): Promise<void> {
        const fields = request.body;
        
        if (!request.file || typeof fields !== 'object' || typeof fields.uri !== 'string') {
            response.status(400).json({ error: 'Bad request: missing file or URI' });
            return;
        }

        const validationResult = this.validateFile(request.file.originalname, request.file.size);
        if (!validationResult.valid) {
            try {
                await fs.unlink(request.file.path);
            } catch (cleanupError) {
                console.error('Failed to cleanup invalid uploaded file:', cleanupError);
            }
            
            response.status(400).json({ error: validationResult.reason });
            return;
        }

        try {
            const target = FileUri.fsPath(fields.uri);
            
            const targetPath = path.join(path.dirname(target), request.file.originalname);
            
            if (!fields.leaveInTemp) {
                await fs.rename(request.file.path, targetPath);
            } else {
                const tempTarget = request.file.path.replace(request.file.filename, request.file.originalname);
                await fs.rename(request.file.path, tempTarget);
            }
            
            response.status(200).json({ 
                success: true, 
                path: targetPath,
                message: 'File uploaded successfully'
            });
        } catch (error) {
            console.error('File upload error:', error);
            
            try {
                await fs.unlink(request.file.path);
            } catch (cleanupError) {
                console.error('Failed to cleanup uploaded file after error:', cleanupError);
            }
            
            const errorMessage = error instanceof Error ? error.message : 'Unknown error';
            response.status(500).json({ error: `Upload failed: ${errorMessage}` });
        }
    }
}