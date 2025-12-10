import { FILE_UPLOAD_CONSTANTS } from '../../common/file-upload-constants';

/**
 * Configuration for file upload restrictions in Henshin Web Model Transformation
 *
 * This file re-exports the shared constants for backward compatibility
 * and provides additional frontend-specific configuration.
 */

export const ALLOWED_FILE_EXTENSIONS = [...FILE_UPLOAD_CONSTANTS.ALLOWED_EXTENSIONS];

export const UPLOAD_RESTRICTION_CONFIG = {
    showDetailedMessages: true,
    allowPartialUploads: true,
    maxFileSize: FILE_UPLOAD_CONSTANTS.MAX_FILE_SIZE,
    messages: FILE_UPLOAD_CONSTANTS.ERROR_MESSAGES
};

/**
 * Add a new allowed file extension
 * @deprecated Use FILE_UPLOAD_CONSTANTS for configuration
 */
export function addAllowedFileType(extension: string): void {
    if (!extension.startsWith('.')) {
        extension = '.' + extension;
    }
    if (!ALLOWED_FILE_EXTENSIONS.includes(extension as any)) {
        ALLOWED_FILE_EXTENSIONS.push(extension as any);
    }
}

/**
 * Remove an allowed file extension
 * @deprecated Use FILE_UPLOAD_CONSTANTS for configuration
 */
export function removeAllowedFileType(extension: string): void {
    if (!extension.startsWith('.')) {
        extension = '.' + extension;
    }
    const index = ALLOWED_FILE_EXTENSIONS.indexOf(extension as any);
    if (index > -1) {
        ALLOWED_FILE_EXTENSIONS.splice(index, 1);
    }
}