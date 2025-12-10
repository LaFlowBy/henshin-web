import { GLSPActionDispatcher } from '@eclipse-glsp/client';
import { GLSPDiagramWidget } from '@eclipse-glsp/theia-integration';
import { ApplicationShell } from '@theia/core/lib/browser';
import { inject, injectable } from '@theia/core/shared/inversify';

@injectable()
export class GLSPServiceAccessor {
    @inject(ApplicationShell)
    protected readonly shell: ApplicationShell;

    /**
     * Get the GLSP action dispatcher from the currently active GLSP widget
     */
    getActionDispatcher(): GLSPActionDispatcher | undefined {
        const activeWidget = this.shell.activeWidget;
        if (activeWidget instanceof GLSPDiagramWidget) {
            return activeWidget.actionDispatcher;
        }

        const glspWidget = this.shell.widgets.find(widget => widget instanceof GLSPDiagramWidget);
        return glspWidget?.actionDispatcher;
    }

    getGLSPRuleWidget(): GLSPDiagramWidget | undefined {
        const activeWidget = this.shell.activeWidget;
        if (activeWidget instanceof GLSPDiagramWidget && activeWidget.id.endsWith('.henshin')) {
            return activeWidget;
        }

        return this.shell.widgets.find(widget => widget instanceof GLSPDiagramWidget && widget.id.endsWith('.henshin')) as
            | GLSPDiagramWidget
            | undefined;
    }

    /**
     * Activate a specific GLSP rule widget by making it the active tab
     */
    activateGLSPRuleWidget(widget: GLSPDiagramWidget): void {
        if (widget && widget.id.endsWith('.henshin')) {
            this.shell.activateWidget(widget.id);
        }
    }

    /**
     * Find and activate a GLSP rule widget by file name or pattern
     */
    activateRuleWidgetByName(namePattern: string): GLSPDiagramWidget | undefined {
        const ruleWidget = this.shell.widgets.find(
            widget => widget instanceof GLSPDiagramWidget && widget.id.endsWith('.henshin') && widget.id.includes(namePattern)
        ) as GLSPDiagramWidget | undefined;

        if (ruleWidget) {
            this.shell.activateWidget(ruleWidget.id);
        }

        return ruleWidget;
    }

    /**
     * Get all available GLSP rule widgets
     */
    getAllGLSPRuleWidgets(): GLSPDiagramWidget[] {
        return this.shell.widgets.filter(
            widget => widget instanceof GLSPDiagramWidget && widget.id.endsWith('.henshin')
        ) as GLSPDiagramWidget[];
    }
}
