import { injectable } from '@theia/core/shared/inversify';
import { FileUploadUtils, FILE_UPLOAD_CONSTANTS } from '../../common/file-upload-constants';

/**
 * Service to validate file uploads based on configured restrictions
 */
@injectable()
export class FileUploadRestrictionService {

    /**
     * Check if a file extension is allowed for upload
     */
    isFileExtensionAllowed(filename: string): boolean {
        return FileUploadUtils.isExtensionAllowed(filename);
    }

    /**
     * Check if file size is within allowed limits
     */
    isFileSizeAllowed(fileSize: number): boolean {
        return fileSize <= FILE_UPLOAD_CONSTANTS.MAX_FILE_SIZE;
    }

    /**
     * Validate a single file for upload
     */
    validateFile(file: File): { valid: boolean; reason?: string } {
        return FileUploadUtils.validateFile(file.name, file.size);
    }

    /**
     * Validate multiple files for upload
     */
    validateFiles(files: FileList | File[]): { validFiles: File[]; invalidFiles: Array<{ file: File; reason: string }> } {
        const validFiles: File[] = [];
        const invalidFiles: Array<{ file: File; reason: string }> = [];

        const fileArray = Array.from(files);
        
        for (const file of fileArray) {
            const validation = this.validateFile(file);
            if (validation.valid) {
                validFiles.push(file);
            } else {
                invalidFiles.push({ file, reason: validation.reason || 'Unknown error' });
            }
        }

        return { validFiles, invalidFiles };
    }

    /**
     * Get allowed file extensions as a string for HTML accept attribute
     */
    getAcceptString(): string {
        return FileUploadUtils.getAcceptString();
    }
}