import { inject, injectable } from 'inversify';
import {
    EditorContextService,
    GLSPAbstractUIExtension,
    IActionDispatcher,
    MaybePromise,
    SetUIExtensionVisibilityAction,
    TYPES
} from '@eclipse-glsp/client';
import { GetParametersOfRuleAction } from '../../actions/get-parameters-of-rule-action';
import { GetParametersOfRuleResponseAction } from '../../actions/get-parameters-of-rule-response-action';
import { RuleEditor } from './rule-editor';

@injectable()
export class RuleNameUIExtension extends GLSPAbstractUIExtension {
    static readonly ID = 'rule-name-ui-extension';

    @inject(EditorContextService)
    protected editorContext: EditorContextService;

    @inject(TYPES.IActionDispatcher)
    protected readonly actionDispatcher: IActionDispatcher;

    private fullRuleString: string = '';
    private currentRuleName: string = '';

    id(): string {
        return RuleNameUIExtension.ID;
    }
    override containerClass(): string {
        return RuleNameUIExtension.ID;
    }
    protected initializeContents(containerElement: HTMLElement): void {
        containerElement.innerHTML = '';

        const ruleNameWrapper = document.createElement('div');
        ruleNameWrapper.className = 'rule-name-wrapper';

        const ruleNameElement = document.createElement('div');
        ruleNameElement.textContent = this.fullRuleString;
        ruleNameElement.className = 'rule-name-text';

        const editButton = document.createElement('button');
        editButton.className = 'icon-button sm codicon codicon-edit';
        editButton.addEventListener('click', e => {
            e.stopPropagation();
            this.openRuleEditor();
        });

        ruleNameWrapper.appendChild(ruleNameElement);
        ruleNameWrapper.appendChild(editButton);
        containerElement.appendChild(ruleNameWrapper);
    }
    async postModelInitialization(): Promise<MaybePromise<void>> {
        await this.setRuleName('');
    }

    public async setRuleName(ruleName: string): Promise<void> {
        if (this.editorContext.diagramType === 'rule-diagram') {
            var response = await this.actionDispatcher.request<GetParametersOfRuleResponseAction>(
                GetParametersOfRuleAction.create(ruleName)
            );
            this.currentRuleName = response.ruleName;
            this.fullRuleString =
                'Rule ' + response.ruleName + '(' + response.parameters.map(p => p.kind + ' ' + p.name + ':' + p.typeName).join(', ') + ')';

            if (this.containerElement) {
                this.initializeContents(this.containerElement);
            }
            this.show(this.editorContext.modelRoot);
        }
    }

    public async updateRuleName(ruleName: string): Promise<void> {
        this.hide();
        this.setRuleName(ruleName);
        this.actionDispatcher.dispatch(
            SetUIExtensionVisibilityAction.create({
                visible: false,
                extensionId: RuleEditor.ID,
                contextElementsId: [this.currentRuleName]
            })
        );
    }

    private openRuleEditor(): void {
        console.info('Opening rule editor for:', this.currentRuleName);
        if (this.currentRuleName) {
            this.actionDispatcher.dispatch(
                SetUIExtensionVisibilityAction.create({
                    visible: true,
                    extensionId: RuleEditor.ID,
                    contextElementsId: [this.currentRuleName]
                })
            );
        }
    }
}
