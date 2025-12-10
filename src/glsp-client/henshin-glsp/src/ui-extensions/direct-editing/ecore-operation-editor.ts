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
import { EcoreOperationDto, EcoreParameterDto, ManageEcoreOperationsOperation } from '../../actions/manage-ecore-operations-operation';
import { GetEcoreOperationsAction } from '../../actions/get-ecore-operations-action';
import { GetEcoreOperationsResponseAction } from '../../actions/get-ecore-operations-response-action';
import { HenshinTypes } from '../../henshin-types';

@injectable()
export class EcoreOperationEditor extends AbstractDraggableWindow {
    static readonly ID = 'ecore-operation-editor';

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
    protected operationRows: Map<
        string,
        {
            nameInput: HTMLInputElement;
            returnTypeInput: HTMLSelectElement;
            returnManyCheckbox: HTMLInputElement;
            visibilitySelect: HTMLSelectElement;
            abstractCheckbox: HTMLInputElement;
            parametersContainer: HTMLDivElement;
            parameters: Map<
                string,
                {
                    nameInput: HTMLInputElement;
                    typeInput: HTMLSelectElement;
                    manyCheckbox: HTMLInputElement;
                    deleteButton: HTMLButtonElement;
                }
            >;
            addParameterButton: HTMLButtonElement;
            deleteButton: HTMLButtonElement;
        }
    > = new Map();
    protected operationCounter = 0;
    protected parameterCounter = 0;
    protected modelRoot: GModelRoot | undefined;
    protected serverOperations: EcoreOperationDto[] = [];
    protected pendingRequest = false;

    id(): string {
        return EcoreOperationEditor.ID;
    }

    containerClass(): string {
        return EcoreOperationEditor.ID;
    }

    protected getAvailableTypes(): string[] {
        const builtInTypes = ['EString', 'EInt', 'EBoolean', 'EDouble', 'EFloat', 'EChar', 'EDate', 'void'];

        if (!this.modelRoot) {
            return builtInTypes;
        }

        const customTypes: string[] = [];

        const findTypesRecursively = (element: any): void => {
            if (
                element.type === HenshinTypes.ECORE_DATATYPE ||
                element.type === HenshinTypes.ECORE_ENUM ||
                element.type === HenshinTypes.ECORE_ECLASS
            ) {
                const nameLabel = this.findNodeNameLabel(element);
                if (nameLabel) {
                    customTypes.push(nameLabel);
                }
            }

            if (element.children && Array.isArray(element.children)) {
                element.children.forEach((child: any) => findTypesRecursively(child));
            }
        };

        findTypesRecursively(this.modelRoot);

        return [...builtInTypes, ...customTypes.sort()];
    }

    protected findNodeNameLabel(node: any): string | null {
        if (node.children && Array.isArray(node.children)) {
            for (const child of node.children) {
                if (child.type === HenshinTypes.ECORE_COMP_HEADER && child.children) {
                    for (const grandChild of child.children) {
                        if (
                            grandChild.type === HenshinTypes.ECORE_LABEL_NAME ||
                            grandChild.type === HenshinTypes.ECORE_LABEL_NAME_DATATYPE
                        ) {
                            return grandChild.text || null;
                        }
                    }
                }
            }
        }
        return null;
    }

    override title(): string {
        return 'Manage Operations';
    }

    override showCloseButton(): boolean {
        return true;
    }

    override showSubmitButton(): boolean {
        return true;
    }

    override onSubmit(): void {
        this.saveAndClose();
    }

    protected override async initializeDraggableContents(containerElement: HTMLElement): Promise<void> {
        if (!this.compartment) {
            return;
        }

        if (this.pendingRequest) {
            containerElement.innerHTML = '<div style="padding: 10px;">Loading operations...</div>';
            return;
        }

        const wrapper = document.createElement('div');
        wrapper.className = 'ecore-operation-editor-wrapper';
        wrapper.style.cssText = `
            max-height: 500px;
            overflow-y: auto;
            min-width: 400px;
        `;

        this.operationRows.clear();
        this.operationCounter = 0;
        this.parameterCounter = 0;

        if (this.serverOperations.length > 0) {
            this.serverOperations.forEach(operation => {
                this.createOperationRow(
                    wrapper,
                    operation.name,
                    operation.returnType,
                    operation.isReturnMany,
                    operation.visibility,
                    operation.isAbstract,
                    operation.parameters
                );
            });
        } else {
            if (this.compartment && Array.isArray(this.compartment.children)) {
                this.compartment.children.forEach(child => {
                    if ('id' in child && 'text' in child) {
                        const sLabel = child as GLabel;
                        const operationInfo = this.parseOperationSignature(sLabel.text);

                        this.createOperationRow(
                            wrapper,
                            operationInfo.name,
                            operationInfo.returnType,
                            operationInfo.isReturnMany,
                            operationInfo.visibility,
                            operationInfo.isAbstract,
                            operationInfo.parameters
                        );
                    }
                });
            }
        }

        const addButton = document.createElement('button');
        addButton.className = 'icon-button sm add-button codicon codicon-add';
        addButton.title = 'Add Operation';
        addButton.addEventListener('click', () => {
            this.createOperationRow(wrapper, '', 'void', false, 'public', false, []);
        });

        wrapper.appendChild(addButton);
        containerElement.appendChild(wrapper);
        this.wrapper = wrapper;
    }

    protected parseOperationSignature(operationText: string): {
        name: string;
        returnType: string;
        isReturnMany: boolean;
        visibility: string;
        isAbstract: boolean;
        parameters: EcoreParameterDto[];
    } {
        let name = 'operation';
        let returnType = 'void';
        let isReturnMany = false;
        let visibility = 'public';
        let isAbstract = false;
        let parameters: EcoreParameterDto[] = [];

        if (!operationText) {
            return { name, returnType, isReturnMany, visibility, isAbstract, parameters };
        }

        try {
            let text = operationText.trim();

            if (text.startsWith('+')) {
                visibility = 'public';
                text = text.substring(1);
            } else if (text.startsWith('-')) {
                visibility = 'private';
                text = text.substring(1);
            } else if (text.startsWith('#')) {
                visibility = 'protected';
                text = text.substring(1);
            } else if (text.startsWith('~')) {
                visibility = 'package';
                text = text.substring(1);
            }

            const methodMatch = text.match(/^([^(]+)\s*\(([^)]*)\)/);
            if (methodMatch) {
                name = methodMatch[1].trim();
                const paramString = methodMatch[2].trim();

                if (paramString) {
                    parameters = this.parseParameters(paramString);
                }

                const afterParens = text.substring(methodMatch.index! + methodMatch[0].length);

                const returnMatch = afterParens.match(/^\s*:\s*([a-zA-Z_][a-zA-Z0-9._]*(?:<[^>]*>)?)(\[\])?/);
                if (returnMatch) {
                    returnType = returnMatch[1];
                    isReturnMany = !!returnMatch[2]; // Check for []
                }
            } else {
                const nameMatch = text.match(/^([^(:]+)/);
                if (nameMatch) {
                    name = nameMatch[1].trim();
                }
            }
        } catch (error) {
            console.warn('Failed to parse operation signature:', operationText, error);
        }

        const result = { name, returnType, isReturnMany, visibility, isAbstract, parameters };
        return result;
    }

    protected parseParameters(paramString: string): EcoreParameterDto[] {
        const parameters: EcoreParameterDto[] = [];

        if (!paramString.trim()) {
            return parameters;
        }

        // Split by comma, but be careful about nested generics
        const paramParts = this.splitParameters(paramString);

        for (const part of paramParts) {
            const paramMatch = part.trim().match(/^([^:]+):\s*([^[\s]+)(\[\])?/);
            if (paramMatch) {
                const paramName = paramMatch[1].trim();
                const paramType = paramMatch[2].trim();
                const isMany = !!paramMatch[3]; // Check for []

                parameters.push({
                    name: paramName,
                    type: paramType,
                    isMany: isMany
                });
            }
        }

        return parameters;
    }

    protected splitParameters(paramString: string): string[] {
        const parts: string[] = [];
        let current = '';
        let depth = 0;

        for (let i = 0; i < paramString.length; i++) {
            const char = paramString[i];

            if (char === '<' || char === '[') {
                depth++;
            } else if (char === '>' || char === ']') {
                depth--;
            } else if (char === ',' && depth === 0) {
                parts.push(current.trim());
                current = '';
                continue;
            }

            current += char;
        }

        if (current.trim()) {
            parts.push(current.trim());
        }

        return parts;
    }

    protected createOperationRow(
        wrapper: HTMLDivElement,
        name: string,
        returnType: string,
        isReturnMany: boolean,
        visibility: string,
        isAbstract: boolean,
        parameters: EcoreParameterDto[]
    ): void {
        const rowId = `op_${this.operationCounter++}`;

        const operationWrapper = document.createElement('div');
        operationWrapper.className = 'operation-editor-row';
        operationWrapper.style.cssText = `
            border: 1px solid #ccc;
            padding: 10px;
            margin-bottom: 10px;
            border-radius: 4px;
            background-color: #f9f9f9;
        `;

        // Main operation info row
        const mainRow = document.createElement('div');
        mainRow.style.cssText = `
            display: flex;
            align-items: center;
            margin-bottom: 8px;
            gap: 5px;
            flex-wrap: wrap;
        `;

        // Operation name
        const nameLabel = document.createElement('label');
        nameLabel.textContent = 'Name:';
        nameLabel.style.fontSize = '12px';
        nameLabel.style.minWidth = '35px';

        const nameInput = document.createElement('input');
        nameInput.type = 'text';
        nameInput.className = 'input';
        nameInput.value = name;
        nameInput.placeholder = 'Operation name';
        nameInput.style.cssText = `
            width: 100px;
            padding: 2px 4px;
            font-size: 12px;
        `;

        // Return type
        const returnTypeLabel = document.createElement('label');
        returnTypeLabel.textContent = 'Returns:';
        returnTypeLabel.style.fontSize = '12px';
        returnTypeLabel.style.minWidth = '50px';

        const returnTypeSelect = document.createElement('select');
        returnTypeSelect.className = 'input';
        returnTypeSelect.style.cssText = `
            width: 80px;
            padding: 2px;
            font-size: 12px;
        `;

        const typeOptions = this.getAvailableTypes();

        typeOptions.forEach(option => {
            const optionElement = document.createElement('option');
            optionElement.value = option;
            optionElement.textContent = option;
            if (option === returnType) {
                optionElement.selected = true;
            }
            returnTypeSelect.appendChild(optionElement);
        });

        // Fallback: if no exact match was found, try to set the value directly
        if (returnTypeSelect.selectedIndex === -1 && returnType !== 'void') {
            returnTypeSelect.value = returnType;

            // If still no match, add the type as a new option
            if (returnTypeSelect.selectedIndex === -1) {
                const customOption = document.createElement('option');
                customOption.value = returnType;
                customOption.textContent = returnType;
                customOption.selected = true;
                returnTypeSelect.appendChild(customOption);
            }
        }

        // Return many checkbox
        const returnManyCheckbox = document.createElement('input');
        returnManyCheckbox.type = 'checkbox';
        returnManyCheckbox.checked = isReturnMany;
        returnManyCheckbox.style.margin = '0 2px';

        const returnManyLabel = document.createElement('label');
        returnManyLabel.textContent = 'Many';
        returnManyLabel.style.fontSize = '12px';

        // Visibility
        const visibilityLabel = document.createElement('label');
        visibilityLabel.textContent = 'Visibility:';
        visibilityLabel.style.fontSize = '12px';

        const visibilitySelect = document.createElement('select');
        visibilitySelect.className = 'input';
        visibilitySelect.style.cssText = `
            width: 70px;
            padding: 2px;
            font-size: 12px;
        `;

        ['public', 'private', 'protected', 'package'].forEach(vis => {
            const option = document.createElement('option');
            option.value = vis;
            option.textContent = vis;
            if (vis === visibility) {
                option.selected = true;
            }
            visibilitySelect.appendChild(option);
        });

        // Abstract checkbox
        const abstractCheckbox = document.createElement('input');
        abstractCheckbox.type = 'checkbox';
        abstractCheckbox.checked = isAbstract;
        abstractCheckbox.style.margin = '0 2px';

        const abstractLabel = document.createElement('label');
        abstractLabel.textContent = 'Abstract';
        abstractLabel.style.fontSize = '12px';

        // Delete operation button
        const deleteButton = document.createElement('button');
        deleteButton.className = 'icon-button sm delete-button codicon codicon-trash';
        deleteButton.title = 'Delete Operation';
        deleteButton.addEventListener('click', () => {
            this.operationRows.delete(rowId);
            operationWrapper.remove();
        });

        // Parameters section
        const parametersContainer = document.createElement('div');
        parametersContainer.style.cssText = `
            margin-top: 8px;
            padding-top: 8px;
            border-top: 1px solid #ddd;
        `;

        const parametersHeader = document.createElement('div');
        parametersHeader.style.cssText = `
            display: flex;
            align-items: center;
            margin-bottom: 5px;
        `;

        const parametersLabel = document.createElement('label');
        parametersLabel.textContent = 'Parameters:';
        parametersLabel.style.fontSize = '12px';
        parametersLabel.style.fontWeight = 'bold';

        const addParameterButton = document.createElement('button');
        addParameterButton.className = 'icon-button sm codicon codicon-add';
        addParameterButton.title = 'Add Parameter';
        addParameterButton.style.marginLeft = '8px';

        parametersHeader.appendChild(parametersLabel);
        parametersHeader.appendChild(addParameterButton);
        parametersContainer.appendChild(parametersHeader);

        const parametersMap = new Map<
            string,
            {
                nameInput: HTMLInputElement;
                typeInput: HTMLSelectElement;
                manyCheckbox: HTMLInputElement;
                deleteButton: HTMLButtonElement;
            }
        >();

        // Add existing parameters
        parameters.forEach(param => {
            this.createParameterRow(parametersContainer, parametersMap, param.name, param.type, param.isMany);
        });

        addParameterButton.addEventListener('click', () => {
            this.createParameterRow(parametersContainer, parametersMap, '', 'String', false);
        });

        // Keyboard navigation for main inputs
        [nameInput, returnTypeSelect].forEach((input, index, inputs) => {
            input.addEventListener('keydown', event => {
                const keyEvent = event as KeyboardEvent;
                if (keyEvent.key === 'Escape') {
                    this.hide();
                } else if (keyEvent.key === 'Enter') {
                    if (index < inputs.length - 1) {
                        inputs[index + 1].focus();
                    } else {
                        this.createOperationRow(wrapper, '', 'void', false, 'public', false, []);
                    }
                }
            });
        });

        this.operationRows.set(rowId, {
            nameInput,
            returnTypeInput: returnTypeSelect,
            returnManyCheckbox,
            visibilitySelect,
            abstractCheckbox,
            parametersContainer,
            parameters: parametersMap,
            addParameterButton,
            deleteButton
        });

        mainRow.appendChild(nameLabel);
        mainRow.appendChild(nameInput);
        mainRow.appendChild(returnTypeLabel);
        mainRow.appendChild(returnTypeSelect);
        mainRow.appendChild(returnManyCheckbox);
        mainRow.appendChild(returnManyLabel);
        mainRow.appendChild(visibilityLabel);
        mainRow.appendChild(visibilitySelect);
        mainRow.appendChild(abstractCheckbox);
        mainRow.appendChild(abstractLabel);
        mainRow.appendChild(deleteButton);

        operationWrapper.appendChild(mainRow);
        operationWrapper.appendChild(parametersContainer);

        const addButton = wrapper.querySelector('.add-button');
        wrapper.insertBefore(operationWrapper, addButton);
    }

    protected createParameterRow(
        container: HTMLDivElement,
        parametersMap: Map<string, any>,
        name: string,
        type: string,
        isMany: boolean
    ): void {
        const paramId = `param_${this.parameterCounter++}`;

        const paramRow = document.createElement('div');
        paramRow.style.cssText = `
            display: flex;
            align-items: center;
            margin-bottom: 3px;
            gap: 5px;
        `;

        const nameInput = document.createElement('input');
        nameInput.type = 'text';
        nameInput.className = 'input';
        nameInput.value = name;
        nameInput.placeholder = 'Parameter name';
        nameInput.style.cssText = `
            width: 80px;
            padding: 2px 4px;
            font-size: 11px;
        `;

        const typeSelect = document.createElement('select');
        typeSelect.className = 'input';
        typeSelect.style.cssText = `
            width: 70px;
            padding: 2px;
            font-size: 11px;
        `;

        const typeOptions = this.getAvailableTypes().filter(t => t !== 'void');
        typeOptions.forEach(option => {
            const optionElement = document.createElement('option');
            optionElement.value = option;
            optionElement.textContent = option;
            if (option === type) {
                optionElement.selected = true;
            }
            typeSelect.appendChild(optionElement);
        });

        const manyCheckbox = document.createElement('input');
        manyCheckbox.type = 'checkbox';
        manyCheckbox.checked = isMany;
        manyCheckbox.style.margin = '0 2px';

        const manyLabel = document.createElement('label');
        manyLabel.textContent = 'Many';
        manyLabel.style.fontSize = '11px';

        const deleteParamButton = document.createElement('button');
        deleteParamButton.className = 'icon-button sm codicon codicon-trash';
        deleteParamButton.title = 'Delete Parameter';
        deleteParamButton.addEventListener('click', () => {
            parametersMap.delete(paramId);
            paramRow.remove();
        });

        parametersMap.set(paramId, {
            nameInput,
            typeInput: typeSelect,
            manyCheckbox,
            deleteButton: deleteParamButton
        });

        paramRow.appendChild(nameInput);
        paramRow.appendChild(typeSelect);
        paramRow.appendChild(manyCheckbox);
        paramRow.appendChild(manyLabel);
        paramRow.appendChild(deleteParamButton);

        container.appendChild(paramRow);
    }

    override show(root: Readonly<GModelRoot>, ...contextElementIds: string[]): void {
        super.show(root, ...contextElementIds);
        this.modelRoot = root;
        const operationNode = this.getNode(contextElementIds, root.index)[0];

        if (!(operationNode instanceof GCompartment) && operationNode.parent instanceof GCompartment) {
            this.compartment = operationNode.parent as GCompartment;
        } else if (operationNode instanceof GCompartment) {
            this.compartment = operationNode;
        }

        if (this.compartment) {
            const eClassNode = this.compartment.parent as GNode;
            if (eClassNode && eClassNode.id) {
                this.pendingRequest = true;
                this.serverOperations = [];
                this.requestOperationsFromServer(eClassNode.id);
            }

            this.initializeContents(this.containerElement);
            this.setPosition();

            setTimeout(() => {
                const firstInput = this.wrapper?.querySelector('input') as HTMLInputElement;
                if (firstInput) {
                    firstInput.focus();
                    firstInput.select();
                }
            }, 100);

            this.addClickOutsideHandler();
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
        let top = bounds.y + bounds.height;

        const editorWidth = Math.max(bounds.width, 400);
        const editorHeight = 400;

        if (left + editorWidth > viewportWidth) {
            left = viewportWidth - editorWidth - 10;
        }

        if (top + editorHeight > viewportHeight) {
            top = bounds.y - editorHeight - 5;
        }

        this.containerElement.style.left = `${Math.max(10, left)}px`;
        this.containerElement.style.top = `${Math.max(10, top)}px`;
        this.containerElement.style.minWidth = `${Math.max(bounds.width, 400)}px`;
    }

    protected saveAndClose(): void {
        const eClassNode = this.compartment?.parent as GNode;
        if (!eClassNode) {
            return;
        }

        const operations: EcoreOperationDto[] = [];
        this.operationRows.forEach(row => {
            const name = row.nameInput.value.trim();
            if (name) {
                const parameters: EcoreParameterDto[] = [];
                row.parameters.forEach(param => {
                    const paramName = param.nameInput.value.trim();
                    if (paramName) {
                        parameters.push({
                            name: paramName,
                            type: param.typeInput.value,
                            isMany: param.manyCheckbox.checked
                        });
                    }
                });

                operations.push({
                    name,
                    returnType: row.returnTypeInput.value,
                    isReturnMany: row.returnManyCheckbox.checked,
                    parameters,
                    isAbstract: row.abstractCheckbox.checked,
                    visibility: row.visibilitySelect.value as 'public' | 'private' | 'protected' | 'package'
                });
            }
        });

        const action = ManageEcoreOperationsOperation.create({
            nodeId: eClassNode.id,
            operations
        });
        this.actionDispatcher.dispatch(action);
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

    protected async requestOperationsFromServer(nodeId: string): Promise<void> {
        try {
            const response = await this.actionDispatcher.request<GetEcoreOperationsResponseAction>(GetEcoreOperationsAction.create(nodeId));

            if (response && response.nodeId === nodeId) {
                this.handleOperationsResponse(response);
            } else {
                console.warn('Invalid response or nodeId mismatch, falling back to label parsing');
                this.pendingRequest = false;
                this.serverOperations = [];
                this.initializeContents(this.containerElement);
            }
        } catch (error) {
            console.error('Failed to get operations from server:', error);
            this.pendingRequest = false;
            this.serverOperations = [];
            this.initializeContents(this.containerElement);
        }
    }

    protected handleOperationsResponse(response: GetEcoreOperationsResponseAction): void {
        this.serverOperations = response.operations;
        this.pendingRequest = false;

        this.initializeContents(this.containerElement);

        setTimeout(() => {
            const firstInput = this.wrapper?.querySelector('input') as HTMLInputElement;
            if (firstInput) {
                firstInput.focus();
                firstInput.select();
            }
        }, 100);
    }

    override hide(): void {
        this.removeClickOutsideHandler();
        this.saveAndClose();
        super.hide();
    }
}
