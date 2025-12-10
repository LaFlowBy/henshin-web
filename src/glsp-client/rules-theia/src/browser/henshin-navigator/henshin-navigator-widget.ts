import { SelectableTreeNode, TreeNode } from '@theia/core/lib/browser';
import { inject, injectable, postConstruct } from '@theia/core/shared/inversify';
import { FileNavigatorWidget } from '@theia/navigator/lib/browser/navigator-widget';
import { GLSPServiceAccessor } from '../services/glsp-service-accessor';
import { ProjectCreationService } from '../services/project-creation-service';
import { HenshinRuleNode, HenshinRootNode, AddProjectNode } from './henshin-navigator-nodes';
import { SelectRuleAction } from 'henshin-glsp/lib/actions/select-rule-action';
import { GLSPDiagramManager } from '@eclipse-glsp/theia-integration/lib/browser';
import { RuleNameUIExtension } from 'henshin-glsp/lib/ui-extensions/rule-name/rule-name-extension';
import { SetUIExtensionVisibilityAction } from 'sprotty';
import { RuleEditor } from 'henshin-glsp/lib/ui-extensions/rule-name/rule-editor';
import { MenuPath } from '@theia/core/lib/common/menu/menu-types';
import { AddRuleOperation } from 'henshin-glsp/lib/actions/add-rule-action';
import { URI } from '@theia/core';

export const HENSHIN_NAVIGATOR_CONTEXT_MENU: MenuPath = ['henshin-navigator-context-menu'];

@injectable()
export class HenshinNavigatorWidget extends FileNavigatorWidget {
    @inject(GLSPServiceAccessor)
    protected readonly glspServiceAccessor: GLSPServiceAccessor;

    @inject(ProjectCreationService)
    protected readonly projectCreationService: ProjectCreationService;

    protected ruleCount = 0;
    protected currentRule: string;

    @postConstruct()
    protected override init(): void {
        super.init();
        this.model.onSelectionChanged(node => this.handleSelectionChanged(node));
    }

    protected override toNodeName(node: TreeNode): string {
        if (HenshinRuleNode.is(node)) {
            if (node.isAddButton) {
                return `Add`;
            }
            return '  ' + node.ruleName;
        }
        if (AddProjectNode.is(node)) {
            return '+ Add new project';
        }
        return super.toNodeName(node);
    }

    protected override toNodeIcon(node: TreeNode): string {
        let iconClass = '';
        if (HenshinRootNode.is(node)) {
            iconClass = 'codicon codicon-tools';
        } else if (HenshinRuleNode.is(node)) {
            if (node.isAddButton) {
                iconClass = 'codicon codicon-add';
            } else {
                iconClass = 'codicon codicon-github-action';
            }
        } else if (AddProjectNode.is(node)) {
            iconClass = 'codicon codicon-folder-library';
        } else if (node.id.endsWith('.ecore')) {
            iconClass = 'codicon codicon-symbol-class';
        } else if (node.id.endsWith('.xmi')) {
            iconClass = 'codicon codicon-type-hierarchy-sub';
        } else {
            return super.toNodeIcon(node);
        }
        return `${iconClass} default-file-icon`;
    }

    protected async handleSelectionChanged(node: readonly Readonly<SelectableTreeNode>[]): Promise<void> {
        if (AddProjectNode.is(node[0])) {
            await this.handleAddProjectNode(node[0]);
            return;
        }

        if (HenshinRuleNode.is(node[0]) && node[0].ruleName !== this.currentRule) {
            this.currentRule = node[0].ruleName;

            this.model.openNode(node[0]);
            await new Promise(resolve => setTimeout(resolve, 50));

            const ruleOpener = await this.openerService.getOpener(node[0].parent!.uri);
            const glspDiagramManager = ruleOpener as GLSPDiagramManager;
            const widget = await glspDiagramManager.getByUri(node[0].parent!.uri);
            if (!widget) {
                console.warn('No widget/manager found for the rule URI:', node[0].parent!.uri);
                return;
            }
            if (node[0].isAddButton) {
                const newRuleName = 'newRule' + ++this.ruleCount;
                await widget.actionDispatcher.dispatch(AddRuleOperation.create(newRuleName));
                await widget.actionDispatcher.dispatch(
                    SetUIExtensionVisibilityAction.create({
                        visible: true,
                        extensionId: RuleEditor.ID,
                        contextElementsId: [newRuleName]
                    })
                );
                await this.model.refresh();
                await this.model.expandNode(node[0].parent!);
            } else {
                await widget.actionDispatcher.dispatch(SelectRuleAction.create(this.currentRule));
            }

            if (widget.isVisible) {
                widget.reloadModel();
            } else {
                glspDiagramManager.doOpen(widget, { mode: 'activate' });
            }

            const showRuleExtension: RuleNameUIExtension = widget.diContainer.get(RuleNameUIExtension);
            if (showRuleExtension) {
                await showRuleExtension.updateRuleName(node[0].ruleName);
            } else {
                console.warn('RuleNameUIExtension is not available in the widget container.');
            }
        }
    }

    protected async handleAddProjectNode(node: AddProjectNode): Promise<void> {
        const projectName = node.parent.name ? node.parent.name : 'newproject';
        const parentWithUri = node.parent as unknown as { uri: URI };
        const folderPath = parentWithUri.uri.path.toString();

        try {
            await this.projectCreationService.createProject(folderPath, projectName);

            setTimeout(async () => {
                await this.model.refresh(node.parent);
            }, 1000);
        } catch (error) {
            console.error('Failed to create new project:', error);
        }
    }
}
