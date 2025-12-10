import { injectable, inject } from '@theia/core/shared/inversify';
import { MessageService } from '@theia/core';
import { FileUploadRestrictionService } from './file-upload-restriction-service';
import { FILE_UPLOAD_CONSTANTS } from '../../common/file-upload-constants';
import { UPLOAD_RESTRICTION_CONFIG } from './file-upload-config';

/**
 * Service that provides file upload restrictions and drag-and-drop validation
 */
@injectable()
export class RestrictedFileUploadService {

    @inject(FileUploadRestrictionService)
    protected readonly restrictionService!: FileUploadRestrictionService;

    @inject(MessageService)
    protected readonly messageService!: MessageService;

    /**
     * Validates files for drag and drop upload
     */
    validateDraggedFiles(files: FileList): File[] {
        const validation = this.restrictionService.validateFiles(files);
        
        if (validation.invalidFiles.length > 0 && UPLOAD_RESTRICTION_CONFIG.showDetailedMessages) {
            this.showValidationMessages(validation.invalidFiles);
        }

        if (validation.validFiles.length === 0 && validation.invalidFiles.length > 0) {
            this.messageService.error(FILE_UPLOAD_CONSTANTS.ERROR_MESSAGES.UPLOAD_RESTRICTED);
        } else if (validation.invalidFiles.length > 0 && UPLOAD_RESTRICTION_CONFIG.allowPartialUploads) {
            this.messageService.warn(FILE_UPLOAD_CONSTANTS.ERROR_MESSAGES.PARTIAL_UPLOAD_WARNING);
        }

        return validation.validFiles;
    }

    /**
     * Shows appropriate user messages for file upload validation
     */
    handleUploadValidation(files: FileList): File[] {
        return this.validateDraggedFiles(files);
    }

    /**
     * Creates a file input with proper accept attribute
     */
    createRestrictedFileInput(multiple: boolean = true): HTMLInputElement {
        const input = document.createElement('input');
        input.type = 'file';
        input.multiple = multiple;
        input.accept = this.restrictionService.getAcceptString();
        input.style.display = 'none';
        return input;
    }

    /**
     * Shows help message about allowed file types
     */
    showAllowedFileTypesHelp(): void {
        const acceptString = this.restrictionService.getAcceptString();
        this.messageService.info(`Allowed file types: ${acceptString}`);
    }

    /**
     * Show validation messages for invalid files
     */
    private showValidationMessages(invalidFiles: Array<{ file: File; reason: string }>): void {
        if (invalidFiles.length === 0) return;
        
        if (invalidFiles.length === 1) {
            const { file, reason } = invalidFiles[0];
            this.messageService.error(`File '${file.name}': ${reason}`);
        } else {
            // For multiple files, show a summary message
            const reasonGroups = new Map<string, string[]>();
            invalidFiles.forEach(({ file, reason }) => {
                if (!reasonGroups.has(reason)) {
                    reasonGroups.set(reason, []);
                }
                reasonGroups.get(reason)!.push(file.name);
            });
            
            let summaryMessage = `${invalidFiles.length} files were rejected:\n`;
            reasonGroups.forEach((files, reason) => {
                summaryMessage += `• ${reason}: ${files.join(', ')}\n`;
            });
            
            this.messageService.error(summaryMessage.trim());
        }
    }
}
