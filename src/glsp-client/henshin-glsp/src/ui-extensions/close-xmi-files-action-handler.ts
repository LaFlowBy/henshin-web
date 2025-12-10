import { inject, injectable, LazyServiceIdentifer } from 'inversify';
import { IActionHandler, ILogger, TYPES } from '@eclipse-glsp/client';
import { WidgetManager } from '@theia/core/lib/browser/widget-manager';
import { MessageService } from '@theia/core';
import { CloseXmiFilesAction } from '../actions/close-xmi-files-action';

@injectable()
export class CloseXmiFilesActionHandler implements IActionHandler {
    @inject(TYPES.ILogger)
    protected logger: ILogger;

    @inject(new LazyServiceIdentifer(() => WidgetManager))
    protected widgetManager: WidgetManager;

    @inject(MessageService)
    protected messageService: MessageService;

    handle(action: CloseXmiFilesAction): void {
        this.closeXMIDiagrams();
    }

    /**
     * Close all open XMI diagrams when metamodel changes occur
     */
    private async closeXMIDiagrams(): Promise<void> {
        try {
            const xmiWidgets = this.widgetManager.getWidgets('xmi-diagram-diagram-manager');

            for (const widget of xmiWidgets) {
                (widget as any).closeWithSaving(); // GLSPDiagramWidget cannot be imported without causing compilation issues
            }

            this.messageService.warn(
                `Metamodel changes detected. All .xmi instance files have been closed. Please reopen them to see the updated structure.`
            );
        } catch (error) {
            console.error('Failed to close XMI diagrams:', error);
            this.messageService.error(`Failed to close XMI diagrams: ${error}`);
        }
    }
}
