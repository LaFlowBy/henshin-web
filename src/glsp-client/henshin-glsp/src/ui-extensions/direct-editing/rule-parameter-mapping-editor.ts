import {
    GLSPActionDispatcher,
    GModelRoot,
    GNode,
    ILogger,
    TYPES,
    ViewerOptions,
    DOMHelper,
    getAbsoluteClientBounds,
    EditorContextService,
    GCompartment,
    GLabel
} from '@eclipse-glsp/client';
import { inject, injectable } from 'inversify';
import { AbstractDraggableWindow } from '../draggable-window';
import { GetParametersOfRuleAction } from '../../actions/get-parameters-of-rule-action';
import { GetParametersOfRuleResponseAction, ParameterDto } from '../../actions/get-parameters-of-rule-response-action';
import { GetRuleAttributesAction } from '../../actions/get-rule-attributes-action';
import { GetRuleAttributesResponseAction, RuleAttributeDto } from '../../actions/get-rule-attributes-response-action';
import { ManageRuleParameterMappingsOperation, RuleParameterMappingDto } from '../../actions/manage-rule-parameter-mappings-operation';

@injectable()
export class RuleParameterMappingEditor extends AbstractDraggableWindow {
    static readonly ID = 'rule-parameter-mapping-editor';

    @inject(TYPES.IActionDispatcher)
    protected actionDispatcher: GLSPActionDispatcher;

    @inject(EditorContextService)
    protected editorContextService: EditorContextService;

    @inject(TYPES.ViewerOptions)
    protected viewerOptions: ViewerOptions;

    @inject(TYPES.DOMHelper)
    protected domHelper: DOMHelper;

    @inject(TYPES.ILogger)
    protected override logger: ILogger;

    protected compartment: GCompartment;
    protected wrapper: HTMLDivElement;
    protected override containerElement: HTMLElement;
    protected clickOutsideHandler?: (event: Event) => void;
    protected mappingRows: Map<
        string,
        {
            attributeSelect: HTMLSelectElement;
            parameterSelect: HTMLSelectElement;
            deleteButton: HTMLButtonElement;
        }
    > = new Map();
    protected mappingCounter = 0;
    protected modelRoot: GModelRoot | undefined;
    protected ruleParameters: ParameterDto[] = [];
    protected ruleAttributes: RuleAttributeDto[] = [];
    protected pendingRequest = false;
    protected currentNodeId: string | undefined;

    id(): string {
        return RuleParameterMappingEditor.ID;
    }

    containerClass(): string {
        return RuleParameterMappingEditor.ID;
    }

    override title(): string {
        return 'Map Rule Parameters';
    }

    override showCloseButton(): boolean {
        return true;
    }

    override showSubmitButton(): boolean {
        return true;
    }

    override onSubmit(): void {
        this.saveAndApplyMappings();
    }

    protected override async initializeDraggableContents(containerElement: HTMLElement): Promise<void> {
        if (!this.compartment || !this.currentNodeId) {
            return;
        }

        if (this.pendingRequest) {
            containerElement.innerHTML = '<div style="padding: 10px;">Loading...</div>';
            return;
        }

        const wrapper = document.createElement('div');
        wrapper.className = 'rule-parameter-mapping-editor-wrapper';

        this.mappingRows.clear();
        this.mappingCounter = 0;

        for (const child of this.compartment.children) {
            if (child instanceof GLabel) {
                const mappingText = child.text ?? '';
                try {
                    const attributeName = mappingText.split('=')[0].trim();
                    const parameterName = mappingText.split('=')[1]?.trim() ?? '';
                    this.createMappingRow(wrapper, attributeName, parameterName);
                } catch {
                    // Ignore invalid mapping data
                }
            }
        }

        // Add button to create new mapping
        const addButton = document.createElement('button');
        addButton.className = 'icon-button sm add-button codicon codicon-add';
        addButton.title = 'Add mapping';
        addButton.addEventListener('click', () => {
            this.createMappingRow(wrapper, '', '');
        });

        wrapper.appendChild(addButton);
        containerElement.appendChild(wrapper);
        this.wrapper = wrapper;
    }

    protected createMappingRow(wrapper: HTMLDivElement, attributeName: string, parameterName: string): void {
        const rowId = `mapping_${this.mappingCounter++}`;

        const mappingWrapper = document.createElement('div');
        mappingWrapper.className = 'mapping-editor-row';
        mappingWrapper.style.cssText = `
            display: flex;
            align-items: center;
            margin-bottom: 5px;
            gap: 5px;
        `;

        // Attribute select
        const attributeLabel = document.createElement('label');
        attributeLabel.textContent = 'Attribute:';
        attributeLabel.style.fontSize = '12px';
        attributeLabel.style.minWidth = '55px';

        const attributeSelect = document.createElement('select');
        attributeSelect.className = 'input';
        attributeSelect.style.cssText = `
            width: 100px;
            padding: 2px;
            font-size: 12px;
        `;

        // Add attribute options
        this.ruleAttributes.forEach(attr => {
            const option = document.createElement('option');
            option.value = attr.name;
            option.textContent = `${attr.name} (${attr.type})`;
            if (attr.name === attributeName) {
                option.selected = true;
            }
            attributeSelect.appendChild(option);
        });

        // Parameter select
        const parameterLabel = document.createElement('label');
        parameterLabel.textContent = 'Parameter:';
        parameterLabel.style.fontSize = '12px';
        parameterLabel.style.minWidth = '60px';

        const parameterSelect = document.createElement('select');
        parameterSelect.className = 'input';
        parameterSelect.style.cssText = `
            width: 100px;
            padding: 2px;
            font-size: 12px;
        `;

        // Add parameter options
        this.ruleParameters.forEach(param => {
            const option = document.createElement('option');
            option.value = param.name;
            option.textContent = `${param.name} (${param.typeName})`;
            if (param.name === parameterName) {
                option.selected = true;
            }
            parameterSelect.appendChild(option);
        });

        // Delete button
        const deleteButton = document.createElement('button');
        deleteButton.className = 'icon-button sm delete-button codicon codicon-trash';
        deleteButton.title = 'Delete mapping';
        deleteButton.addEventListener('click', () => {
            this.mappingRows.delete(rowId);
            mappingWrapper.remove();
        });

        // Add keyboard navigation
        [attributeSelect, parameterSelect].forEach((select, index, selects) => {
            select.addEventListener('keydown', event => {
                const keyEvent = event as KeyboardEvent;
                if (keyEvent.key === 'Escape') {
                    this.hide();
                } else if (keyEvent.key === 'Enter') {
                    if (index < selects.length - 1) {
                        selects[index + 1].focus();
                    } else {
                        this.createMappingRow(wrapper, '', '');
                    }
                }
            });
        });

        this.mappingRows.set(rowId, {
            attributeSelect,
            parameterSelect,
            deleteButton
        });

        mappingWrapper.appendChild(attributeLabel);
        mappingWrapper.appendChild(attributeSelect);
        mappingWrapper.appendChild(parameterLabel);
        mappingWrapper.appendChild(parameterSelect);
        mappingWrapper.appendChild(deleteButton);

        const addButton = wrapper.querySelector('.add-button');
        wrapper.insertBefore(mappingWrapper, addButton);
    }

    protected saveAndApplyMappings(): void {
        if (!this.currentNodeId) {
            return;
        }

        const mappings: RuleParameterMappingDto[] = [];
        this.mappingRows.forEach(row => {
            const attributeName = row.attributeSelect.value;
            const parameterName = row.parameterSelect.value;

            if (attributeName && parameterName) {
                mappings.push({ attributeName, parameterName });
            }
        });

        // Dispatch the manage operation
        const operation = ManageRuleParameterMappingsOperation.create({
            nodeId: this.currentNodeId,
            mappings
        });

        this.actionDispatcher.dispatch(operation);
    }

    override show(root: Readonly<GModelRoot>, ...contextElementIds: string[]): void {
        super.show(root, ...contextElementIds);
        this.modelRoot = root;
        const attributeNode = this.getNode(contextElementIds, root.index)[0];

        if (!(attributeNode instanceof GCompartment) && attributeNode.parent instanceof GCompartment) {
            this.compartment = attributeNode.parent as GCompartment;
        } else if (attributeNode instanceof GCompartment) {
            this.compartment = attributeNode;
        }

        if (this.compartment) {
            const ruleNode = this.compartment.parent as GNode;
            if (ruleNode && ruleNode.id) {
                this.currentNodeId = ruleNode.id;
                this.pendingRequest = true;
                this.ruleParameters = [];
                this.ruleAttributes = [];
                this.requestDataFromServer(ruleNode.id);
            }
            this.initializeContents(this.containerElement);
            this.setPosition();

            setTimeout(() => {
                const firstSelect = this.wrapper?.querySelector('.input') as HTMLSelectElement;
                if (firstSelect) {
                    firstSelect.focus();
                }
            }, 100);

            this.addClickOutsideHandler();
        }
    }

    protected async requestDataFromServer(nodeId: string): Promise<void> {
        try {
            const [paramResponse, attrResponse] = await Promise.all([
                this.actionDispatcher.request<GetParametersOfRuleResponseAction>(GetParametersOfRuleAction.create('')),
                this.actionDispatcher.request<GetRuleAttributesResponseAction>(GetRuleAttributesAction.create(nodeId))
            ]);

            this.ruleParameters = paramResponse.parameters || [];
            this.ruleAttributes = attrResponse.attributes || [];
            this.pendingRequest = false;

            this.initializeContents(this.containerElement);
        } catch (error) {
            console.error('Error in requestDataFromServer:', error);
            this.logger.error('RuleParameterMappingEditor', 'Failed to load data: ' + String(error));
            this.pendingRequest = false;
            this.initializeContents(this.containerElement);
        }
    }

    protected setPosition(): void {
        if (!this.compartment || !this.containerElement) {
            return;
        }

        const bounds = getAbsoluteClientBounds(this.compartment, this.domHelper, this.viewerOptions);
        const viewportWidth = window.innerWidth;
        const viewportHeight = window.innerHeight;

        let left = bounds.x + bounds.width / 2 - 200;
        let top = bounds.y;

        const editorWidth = Math.max(400, bounds.width);
        const editorHeight = 250; // Estimated height

        if (left + editorWidth > viewportWidth) {
            left = viewportWidth - editorWidth - 10;
        }

        if (top + editorHeight > viewportHeight) {
            top = bounds.y - editorHeight - 5;
        }

        this.containerElement.style.left = `${Math.max(10, left)}px`;
        this.containerElement.style.top = `${Math.max(10, top)}px`;
        this.containerElement.style.minWidth = `${Math.max(400, bounds.width)}px`;
    }

    protected addClickOutsideHandler(): void {
        this.removeClickOutsideHandler();

        this.clickOutsideHandler = (event: Event) => {
            const target = event.target as Element;
            if (this.containerElement && !this.containerElement.contains(target)) {
                this.hide();
            }
        };

        setTimeout(() => {
            if (this.clickOutsideHandler) {
                document.addEventListener('click', this.clickOutsideHandler, true);
            }
        }, 100);
    }

    protected removeClickOutsideHandler(): void {
        if (this.clickOutsideHandler) {
            document.removeEventListener('click', this.clickOutsideHandler, true);
            this.clickOutsideHandler = undefined;
        }
    }

    override hide(): void {
        this.removeClickOutsideHandler();
        this.saveAndApplyMappings();
        super.hide();
    }
}
