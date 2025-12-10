/**
 * Shared constants for file upload restrictions across frontend and backend
 */
export const FILE_UPLOAD_CONSTANTS = {
    ALLOWED_EXTENSIONS: ['.ecore', '.henshin', '.xml', '.txt', '.md'] as const,
    
    MAX_FILE_SIZE: 50 * 1024 * 1024,
    
    UPLOAD_DIR: 'theia_upload',
    
    UPLOAD_ENDPOINT: '/services/file-upload',
    
    ERROR_MESSAGES: {
        INVALID_EXTENSION: 'File type not allowed. Allowed types:',
        FILE_TOO_LARGE: 'File size exceeds maximum allowed size of',
        UPLOAD_RESTRICTED: 'File upload is restricted in this environment.',
        PARTIAL_UPLOAD_WARNING: 'Some files were not uploaded due to restrictions.',
        NO_VALID_FILES: 'No valid files selected. Only .ecore, .json, .xml, .txt, and .md files are allowed.',
        BAD_REQUEST: 'Bad request: missing file or URI',
        UPLOAD_FAILED: 'Upload failed:'
    }
} as const;

/**
 * Type for allowed file extensions
 */
export type AllowedExtension = typeof FILE_UPLOAD_CONSTANTS.ALLOWED_EXTENSIONS[number];

/**
 * Utility functions for file validation
 */
export class FileUploadUtils {
    /**
     * Get file extension from filename
     */
    static getFileExtension(filename: string): string {
        const lastDotIndex = filename.lastIndexOf('.');
        return lastDotIndex >= 0 ? filename.substring(lastDotIndex).toLowerCase() : '';
    }

    /**
     * Check if file extension is allowed
     */
    static isExtensionAllowed(filename: string): boolean {
        const extension = this.getFileExtension(filename);
        return FILE_UPLOAD_CONSTANTS.ALLOWED_EXTENSIONS.includes(extension as AllowedExtension);
    }

    /**
     * Format file size in human readable format
     */
    static formatFileSize(bytes: number): string {
        if (bytes === 0) return '0 Bytes';
        const k = 1024;
        const sizes = ['Bytes', 'KB', 'MB', 'GB'];
        const i = Math.floor(Math.log(bytes) / Math.log(k));
        return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i];
    }

    /**
     * Get accept string for HTML file input
     */
    static getAcceptString(): string {
        return FILE_UPLOAD_CONSTANTS.ALLOWED_EXTENSIONS.join(',');
    }

    /**
     * Validate file for upload
     */
    static validateFile(filename: string, fileSize: number): { valid: boolean; reason?: string } {
        if (!this.isExtensionAllowed(filename)) {
            return {
                valid: false,
                reason: `${FILE_UPLOAD_CONSTANTS.ERROR_MESSAGES.INVALID_EXTENSION} ${FILE_UPLOAD_CONSTANTS.ALLOWED_EXTENSIONS.join(', ')}`
            };
        }

        if (fileSize > FILE_UPLOAD_CONSTANTS.MAX_FILE_SIZE) {
            return {
                valid: false,
                reason: `${FILE_UPLOAD_CONSTANTS.ERROR_MESSAGES.FILE_TOO_LARGE} ${this.formatFileSize(FILE_UPLOAD_CONSTANTS.MAX_FILE_SIZE)}`
            };
        }

        return { valid: true };
    }
}