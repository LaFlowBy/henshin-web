import { EditorContextService, GModelRoot, IActionDispatcher, TYPES } from '@eclipse-glsp/client';
import { inject, injectable, LazyServiceIdentifer } from 'inversify';
import { GetParametersOfRuleAction } from '../../actions/get-parameters-of-rule-action';
import { GetParametersOfRuleResponseAction } from '../../actions/get-parameters-of-rule-response-action';
import { UpdateRuleAction } from '../../actions/update-rule-action';
import { AbstractDraggableWindow } from '../draggable-window';
import { DeleteRuleAction } from '../../actions/delete-rule-action';
import { WidgetManager } from '@theia/core/lib/browser/widget-manager';
import { RuleNameUIExtension } from './rule-name-extension';

@injectable()
export class RuleEditor extends AbstractDraggableWindow {
    static readonly ID = 'rule-editor';

    private currentRuleName: string | null = null;
    private ruleNameInput: HTMLInputElement | null = null;
    private parametersContainer: HTMLElement | null = null;

    @inject(TYPES.IActionDispatcher)
    protected readonly actionDispatcher: IActionDispatcher;

    @inject(EditorContextService)
    protected editorContext: EditorContextService;

    @inject(WidgetManager)
    protected readonly widgetManager: WidgetManager;

    protected readonly ruleNameExtension: RuleNameUIExtension;

    public constructor(
        @inject(TYPES.IActionDispatcher) actionDispatcher: IActionDispatcher,
        @inject(EditorContextService) editorContext: EditorContextService,
        @inject(WidgetManager) widgetManager: WidgetManager,
        @inject(new LazyServiceIdentifer(() => RuleNameUIExtension)) ruleNameExtension: RuleNameUIExtension
    ) {
        super();
        this.actionDispatcher = actionDispatcher;
        this.editorContext = editorContext;
        this.widgetManager = widgetManager;
        this.ruleNameExtension = ruleNameExtension;
    }

    override id(): string {
        return RuleEditor.ID;
    }

    override containerClass(): string {
        return RuleEditor.ID;
    }

    public override title(): string {
        return 'Edit Rule';
    }

    protected override showSubmitButton(): boolean {
        return true;
    }

    protected override onSubmit(): void {
        if (this.ruleNameInput && this.parametersContainer) {
            this.handleSave(this.ruleNameInput, this.parametersContainer);
        }
    }

    protected override async initializeDraggableContents(containerElement: HTMLElement): Promise<void> {
        if (!this.currentRuleName) {
            this.logger.error('RuleEditor', 'No rule name set. Cannot initialize rule editor.');
            return;
        }

        const response = await this.actionDispatcher.request<GetParametersOfRuleResponseAction>(
            GetParametersOfRuleAction.create(this.currentRuleName)
        );

        containerElement.appendChild(this.createForm(response));
    }

    createForm(response: GetParametersOfRuleResponseAction): HTMLElement {
        const form = document.createElement('form');
        form.className = 'rule-editor-form';

        // Rule name input
        const ruleNameGroup = document.createElement('div');
        ruleNameGroup.className = 'form-group';

        const ruleHeader = document.createElement('h3');
        ruleHeader.textContent = 'Rule name:';
        form.appendChild(ruleHeader);

        const ruleNameInput = document.createElement('input');
        ruleNameInput.type = 'text';
        ruleNameInput.value = response.ruleName;
        ruleNameInput.className = 'input';
        ruleNameInput.required = true;
        ruleNameGroup.appendChild(ruleNameInput);

        // Store reference for submit handler
        this.ruleNameInput = ruleNameInput;

        // Delete button
        const deleteButton = document.createElement('button');
        deleteButton.type = 'button';
        deleteButton.className = 'icon-button sm delete-button codicon codicon-trash';
        deleteButton.setAttribute('aria-label', 'Delete Rule');
        deleteButton.onclick = async e => {
            await this.actionDispatcher.dispatch(DeleteRuleAction.create(response.ruleName));
            await this.refreshNavigator();
            this.hide();
        };
        ruleNameGroup.appendChild(deleteButton);

        form.appendChild(ruleNameGroup);

        const parametersHeader = document.createElement('h3');
        parametersHeader.textContent = 'Parameters:';
        form.appendChild(parametersHeader);

        const parametersContainer = document.createElement('div');
        parametersContainer.className = 'parameters-container';

        // Store reference for submit handler
        this.parametersContainer = parametersContainer;

        response.parameters.forEach((param, index) => {
            const paramGroup = this.createParameterGroup(param, index);
            parametersContainer.appendChild(paramGroup);
        });

        form.appendChild(parametersContainer);

        // Add parameter button
        const addParamButton = document.createElement('button');
        addParamButton.type = 'button';
        addParamButton.className = 'icon-button sm codicon codicon-plus';
        addParamButton.onclick = () => {
            const newParam = { name: '', typeName: 'String', kind: 'IN' };
            const paramGroup = this.createParameterGroup(newParam, response.parameters.length);
            parametersContainer.appendChild(paramGroup);
            response.parameters.push(newParam);
        };
        form.appendChild(addParamButton);

        return form;
    }

    private createParameterGroup(param: any, index: number): HTMLElement {
        const paramGroup = document.createElement('div');
        paramGroup.className = 'parameter-group';

        // Labels container
        const labelsContainer = document.createElement('div');
        labelsContainer.className = 'parameter-labels';
        labelsContainer.style.display = 'flex';

        const nameLabel = document.createElement('label');
        nameLabel.textContent = 'Name:';
        nameLabel.className = 'form-label';
        nameLabel.htmlFor = `${param.name}-name`;
        nameLabel.style.flex = '1';
        labelsContainer.appendChild(nameLabel);

        const typeLabel = document.createElement('label');
        typeLabel.textContent = 'Type:';
        typeLabel.className = 'form-label';
        typeLabel.style.flex = '1';
        labelsContainer.appendChild(typeLabel);

        const kindLabel = document.createElement('label');
        kindLabel.textContent = 'Kind:';
        kindLabel.className = 'form-label';
        kindLabel.style.flex = '1';
        labelsContainer.appendChild(kindLabel);

        paramGroup.appendChild(labelsContainer);

        // Button group container for input and selects
        const buttonGroup = document.createElement('div');
        buttonGroup.className = 'button-group';

        // Parameter name input
        const nameInput = document.createElement('input');
        nameInput.id = `${param.name}-name`;
        nameInput.type = 'text';
        nameInput.value = param.name;
        nameInput.className = 'input button-group-item';
        nameInput.dataset.index = index.toString();
        buttonGroup.appendChild(nameInput);

        // Parameter type select
        const typeSelect = document.createElement('select');
        typeSelect.className = 'select button-group-item';
        typeSelect.dataset.index = index.toString();

        const typeOptions = ['String', 'Integer', 'Boolean', 'Double', 'Object'];
        typeOptions.forEach(type => {
            const option = document.createElement('option');
            option.value = type;
            option.textContent = type;
            option.selected = type === param.typeName;
            typeSelect.appendChild(option);
        });

        buttonGroup.appendChild(typeSelect);

        // Parameter kind select
        const kindSelect = document.createElement('select');
        kindSelect.className = 'select button-group-item';
        kindSelect.dataset.index = index.toString();

        const kindOptions = ['IN', 'OUT', 'INOUT', 'VAR'];
        kindOptions.forEach(kind => {
            const option = document.createElement('option');
            option.value = kind;
            option.textContent = kind;
            option.selected = kind === param.kind;
            kindSelect.appendChild(option);
        });

        buttonGroup.appendChild(kindSelect);

        paramGroup.appendChild(buttonGroup);

        // Remove parameter button
        const removeButton = document.createElement('button');
        removeButton.type = 'button';
        removeButton.className = 'remove-parameter icon-button sm codicon codicon-close';
        removeButton.onclick = () => {
            paramGroup.remove();
        };
        paramGroup.appendChild(removeButton);

        return paramGroup;
    }

    private async handleSave(ruleNameInput: HTMLInputElement, parametersContainer: HTMLElement): Promise<void> {
        const newRuleName = ruleNameInput.value.trim();
        if (!newRuleName) {
            alert('Rule name cannot be empty');
            return;
        }

        const parameters: Array<{
            name: string;
            typeName: string;
            kind: string;
        }> = [];

        const paramGroups = parametersContainer.querySelectorAll('.parameter-group');
        paramGroups.forEach(group => {
            const buttonGroup = group.querySelector('.button-group');
            if (buttonGroup) {
                const nameInput = buttonGroup.querySelector('input') as HTMLInputElement;
                const selects = buttonGroup.querySelectorAll('select');
                const typeSelect = selects[0] as HTMLSelectElement;
                const kindSelect = selects[1] as HTMLSelectElement;

                if (nameInput && typeSelect && kindSelect && nameInput.value.trim()) {
                    parameters.push({
                        name: nameInput.value.trim(),
                        typeName: typeSelect.value,
                        kind: kindSelect.value
                    });
                }
            }
        });

        const updateAction = UpdateRuleAction.create({
            oldRuleName: this.currentRuleName!,
            newRuleName: newRuleName,
            parameters: parameters
        });

        this.actionDispatcher.dispatch(updateAction);
        this.ruleNameExtension.setRuleName(newRuleName);
        await this.refreshNavigator();
        this.hide();
    }

    private async refreshNavigator(): Promise<void> {
        try {
            const widget = await this.widgetManager.getWidget('files');
            if (widget && (widget as any).model && typeof (widget as any).model.refresh === 'function') {
                (widget as any).model.refresh();
            }
        } catch (error) {
            console.warn('Failed to refresh navigator:', error);
        }
    }

    public update(ruleName: string): void {
        this.currentRuleName = ruleName;
        this.initializeContents(this.containerElement);
        this.setContainerVisible(true);
    }

    protected override restoreFocus(): void {
        if (this.containerElement) {
            const firstInput = this.containerElement.querySelector('.rule-name-input') as HTMLInputElement;
            if (firstInput) {
                firstInput.focus();
                firstInput.select();
            }
        }
    }

    override show(root: Readonly<GModelRoot>, ...contextElementIds: string[]): void {
        super.show(root, ...contextElementIds);
        if (this.currentRuleName != contextElementIds[0]) {
            this.update(contextElementIds[0]);
        }
    }
}
