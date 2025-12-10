import { EditorContextService, IActionDispatcher, TYPES } from '@eclipse-glsp/client';
import { inject, injectable } from 'inversify';
import { ApplyRuleOperation } from '../../actions/apply-rule-action';
import { GetParametersOfRuleAction } from '../../actions/get-parameters-of-rule-action';
import { GetParametersOfRuleResponseAction } from '../../actions/get-parameters-of-rule-response-action';
import { AbstractDraggableWindow } from '../draggable-window';

@injectable()
export class ParameterSelectorEditor extends AbstractDraggableWindow {
    static readonly ID = 'parameter-editor';

    private currentRuleName: string | null = null;
    private parameterValues: Map<string, string> = new Map();

    @inject(TYPES.IActionDispatcher)
    protected readonly actionDispatcher: IActionDispatcher;

    @inject(EditorContextService)
    protected editorContext: EditorContextService;

    override id(): string {
        return ParameterSelectorEditor.ID;
    }
    override containerClass(): string {
        return ParameterSelectorEditor.ID;
    }

    override showCloseButton(): boolean {
        return true;
    }

    override showSubmitButton(): boolean {
        return true;
    }

    protected override onSubmit(): void {
        const parameters: { [key: string]: any } = {};
        this.parameterValues.forEach((value, name) => {
            if (!isNaN(Number(value)) && value.trim() !== '') {
                parameters[name] = Number(value);
            } else if (value.trim() !== '') {
                parameters[name] = value;
            }
        });
        if (this.currentRuleName) {
            this.actionDispatcher.dispatch(ApplyRuleOperation.create(this.currentRuleName, parameters));
            this.parameterValues.clear();
            this.setContainerVisible(false);
        }
    }

    override title(): string {
        return 'Apply: ' + this.currentRuleName;
    }

    protected override async initializeDraggableContents(containerElement: HTMLElement): Promise<void> {
        if (!this.currentRuleName) {
            this.logger.error(this.currentRuleName, 'No rule name set. Cannot initialize parameter editor.');
            return;
        }

        var response = await this.actionDispatcher.request<GetParametersOfRuleResponseAction>(
            GetParametersOfRuleAction.create(this.currentRuleName)
        );

        this.containerElement.appendChild(this.createForm(response));
    }

    createForm(response: GetParametersOfRuleResponseAction): Node {
        const form = document.createElement('form');
        form.className = 'parameter-form';

        for (let i = 0; i < response.parameters.length; i++) {
            form.appendChild(this.createInput(response, this.parameterValues, i));
        }

        form.addEventListener('submit', event => {
            event.preventDefault();
        });
        return form;
    }

    createInput(response: GetParametersOfRuleResponseAction, parameterValues: Map<string, string>, i: number): Node {
        const parameter = response.parameters[i];

        const div = document.createElement('div');
        div.className = 'form-group';

        const input = document.createElement('input');
        input.type = 'text';
        input.id = `param-${parameter.name}`;
        input.name = parameter.name;
        input.value = parameterValues.get(parameter.name) || '';
        input.placeholder = ' ';
        input.addEventListener('input', (event: Event) => {
            const target = event.target as HTMLInputElement;
            this.parameterValues.set(parameter.name, target.value);
        });

        const label = document.createElement('label');
        label.textContent = parameter.name;
        label.htmlFor = `param-${parameter.name}`;
        label.className = 'form-label';

        div.appendChild(input);
        div.appendChild(label);

        return div;
    }

    setupContainer(ruleName: string): void {
        this.currentRuleName = ruleName;
        if (this.containerElement) {
            this.containerElement.innerHTML = '';
            this.initializeContents(this.containerElement);
        }
    }

    protected override restoreFocus(): void {
        if (this.containerElement) {
            this.containerElement.focus();
        }
    }
}
