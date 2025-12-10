import { injectable, inject } from '@theia/core/shared/inversify';
import { FrontendApplicationContribution, FrontendApplication } from '@theia/core/lib/browser';
import { RestrictedFileUploadService } from './restricted-file-upload-service';
import { MessageService } from '@theia/core';
import { FileUploadUtils, FILE_UPLOAD_CONSTANTS } from '../../common/file-upload-constants';

/**
 * Frontend contribution that adds file upload restrictions
 */
@injectable()
export class RestrictedFileUploadContribution implements FrontendApplicationContribution {

    @inject(RestrictedFileUploadService)
    protected readonly restrictedUploadService!: RestrictedFileUploadService;

    @inject(MessageService)
    protected readonly messageService!: MessageService;

    onStart(app: FrontendApplication): void {
        this.setupDragAndDropHandling();
        this.interceptFileInputs();
    }

    private interceptFileInputs(): void {
        const observer = new MutationObserver((mutations) => {
            mutations.forEach((mutation) => {
                if (mutation.type === 'childList') {
                    mutation.addedNodes.forEach((node) => {
                        if (node.nodeType === Node.ELEMENT_NODE) {
                            const element = node as Element;
                            
                            this.addRestrictionsToFileInputs(element);
                            
                            // Check descendants for file inputs
                            const fileInputs = element.querySelectorAll('input[type="file"]');
                            fileInputs.forEach((input) => {
                                this.addRestrictionsToFileInput(input as HTMLInputElement);
                            });
                        }
                    });
                }
            });
        });

        observer.observe(document.body, {
            childList: true,
            subtree: true
        });

        const existingFileInputs = document.querySelectorAll('input[type="file"]');
        existingFileInputs.forEach((input) => {
            this.addRestrictionsToFileInput(input as HTMLInputElement);
        });
    }

    private addRestrictionsToFileInputs(element: Element): void {
        if (element.tagName.toLowerCase() === 'input' && (element as HTMLInputElement).type === 'file') {
            this.addRestrictionsToFileInput(element as HTMLInputElement);
        }
    }

    private addRestrictionsToFileInput(input: HTMLInputElement): void {
        input.accept = '.ecore,.henshin,.xml,.txt,.md';
        input.addEventListener('click', (e) => {

            e.preventDefault();
            e.stopPropagation();

            const temp = document.createElement('input');
            temp.type = 'file';
            temp.accept = FileUploadUtils.getAcceptString();
            temp.multiple = input.multiple;
            temp.style.display = 'none';
            document.body.appendChild(temp);

            temp.addEventListener('change', () => {
                if (temp.files && temp.files.length > 0) {
                    const validFiles = this.restrictedUploadService.handleUploadValidation(temp.files);
                    if (validFiles.length === 0) {
                        this.messageService.error(FILE_UPLOAD_CONSTANTS.ERROR_MESSAGES.NO_VALID_FILES);
                        temp.value = '';
                        try { input.value = ''; } catch {}
                        document.body.removeChild(temp);
                        return;
                    }
                    if (validFiles.length < temp.files.length) {
                        this.messageService.warn(`${temp.files.length - validFiles.length} file(s) were filtered out due to file type restrictions.`);
                    }

                    const dt = new DataTransfer();
                    validFiles.forEach((f: File) => dt.items.add(f));
                    try {
                        input.files = dt.files;
                    } catch {
                        input.value = '';
                    }

                    input.dispatchEvent(new Event('change', { bubbles: true }));
                }
                document.body.removeChild(temp);
            }, { once: true });

            temp.click();
        }, true);
        
        const originalOnChange = input.onchange;
        input.onchange = (event) => {
            if (input.files && input.files.length > 0) {
                const validFiles = this.restrictedUploadService.handleUploadValidation(input.files);
                if (validFiles.length === 0) {
                    input.value = '';
                    this.messageService.error(FILE_UPLOAD_CONSTANTS.ERROR_MESSAGES.NO_VALID_FILES);
                    return false;
                } else if (validFiles.length < input.files.length) {
                    this.messageService.warn(`${input.files.length - validFiles.length} file(s) were filtered out due to file type restrictions.`);
                }
            }
            
            if (originalOnChange) {
                return originalOnChange.call(input, event);
            }
            return true;
        };
        
        this.interceptUploadRequests();
    }

    private interceptUploadRequests(): void {
        const originalFetch = window.fetch;
        window.fetch = async (input: RequestInfo | URL, init?: RequestInit) => {
            const response = await originalFetch(input, init);
            
            if (typeof input === 'string' && input.includes('file-upload') && !response.ok) {
                try {
                    const errorData = await response.clone().json();
                    if (errorData.error) {
                        this.messageService.error(`Upload failed: ${errorData.error}`);
                    }
                } catch (e) {
                    this.messageService.error('Upload failed: Server validation error');
                }
            }
            
            return response;
        };
    }

    private setupDragAndDropHandling(): void {
        document.addEventListener('dragover', (event) => this.handleDragOver(event), true);
        document.addEventListener('drop', (event) => this.handleDrop(event), true);
    }

    private handleDragOver(event: DragEvent): void {
        if (event.dataTransfer && event.dataTransfer.types.includes('Files')) {
            event.preventDefault();
        }
    }

    private handleDrop(event: DragEvent): void {
        if (event.dataTransfer && event.dataTransfer.files.length > 0) {
            const allowedFiles = this.restrictedUploadService.validateDraggedFiles(event.dataTransfer.files);
            
            if (allowedFiles.length === 0) {
                event.preventDefault();
                event.stopPropagation();
                event.stopImmediatePropagation();
                this.messageService.error('File upload blocked: Only .ecore, .json, .xml, .txt, and .md files are allowed.');
                return;
            }
            
            if (allowedFiles.length !== event.dataTransfer.files.length) {
                this.messageService.warn(`${event.dataTransfer.files.length - allowedFiles.length} file(s) were rejected due to file type restrictions.`);
            }
        }
    }
}