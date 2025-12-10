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
import { inject, injectable, LazyServiceIdentifer } from 'inversify';
import { WidgetManager } from '@theia/core/lib/browser/widget-manager';
import { AbstractDraggableWindow } from '../draggable-window';
import { EcoreAttributeDto, ManageEcoreAttributesOperation } from '../../actions/manage-ecore-attributes-operation';
import { GetEcoreAttributesAction } from '../../actions/get-ecore-attributes-action';
import { GetEcoreAttributesResponseAction } from '../../actions/get-ecore-attributes-response-action';
import { HenshinTypes } from '../../henshin-types';
import { MessageService } from '@theia/core';

@injectable()
export class EcoreAttributeEditor extends AbstractDraggableWindow {
    static readonly ID = 'ecore-attribute-editor';

    @inject(MessageService)
    protected readonly messageService: MessageService;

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

    @inject(new LazyServiceIdentifer(() => WidgetManager))
    protected widgetManager: WidgetManager;

    protected compartment: GCompartment;
    protected wrapper: HTMLDivElement;
    protected override containerElement: HTMLElement;
    protected clickOutsideHandler?: (event: Event) => void;
    protected attributeRows: Map<
        string,
        {
            nameInput: HTMLInputElement;
            typeInput: HTMLSelectElement;
            manyCheckbox: HTMLInputElement;
            requiredCheckbox: HTMLInputElement;
            deleteButton: HTMLButtonElement;
        }
    > = new Map();
    protected attributeCounter = 0;
    protected modelRoot: GModelRoot | undefined;
    protected serverAttributes: EcoreAttributeDto[] = [];
    protected pendingRequest = false;

    id(): string {
        return EcoreAttributeEditor.ID;
    }

    containerClass(): string {
        return EcoreAttributeEditor.ID;
    }

    protected getAvailableTypes(): string[] {
        const builtInTypes = ['EString', 'EInt', 'EBoolean', 'EDouble', 'EFloat', 'EChar', 'EDate'];

        if (!this.modelRoot) {
            return builtInTypes;
        }

        const customTypes: string[] = [];

        const findTypesRecursively = (element: any): void => {
            if (element.type === HenshinTypes.ECORE_DATATYPE || element.type === HenshinTypes.ECORE_ENUM) {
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
        return 'Manage Attributes';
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
            containerElement.innerHTML = '<div style="padding: 10px;">Loading attributes...</div>';
            return;
        }

        const wrapper = document.createElement('div');
        wrapper.className = 'ecore-attribute-editor-wrapper';

        this.attributeRows.clear();
        this.attributeCounter = 0;

        if (this.serverAttributes.length > 0) {
            this.serverAttributes.forEach(attr => {
                this.createAttributeRow(wrapper, attr.name, attr.type, attr.isMany, attr.isRequired);
            });
        } else {
            if (this.compartment && Array.isArray(this.compartment.children)) {
                this.compartment.children.forEach(child => {
                    if ('id' in child && 'text' in child) {
                        const sLabel = child as GLabel;
                        const split = sLabel.text.split(':');
                        const name = split[0].trim();

                        this.createAttributeRow(wrapper, name, 'String', false, false);
                    }
                });
            }
        }

        const addButton = document.createElement('button');
        addButton.className = 'icon-button sm add-button codicon codicon-add';
        addButton.addEventListener('click', () => {
            this.createAttributeRow(wrapper, '', 'String', false, false);
        });

        wrapper.appendChild(addButton);
        containerElement.appendChild(wrapper);
        this.wrapper = wrapper;
    }

    protected createAttributeRow(wrapper: HTMLDivElement, name: string, type: string, isMany: boolean, isRequired: boolean): void {
        const rowId = `attr_${this.attributeCounter++}`;

        const attributeWrapper = document.createElement('div');
        attributeWrapper.className = 'attribute-editor-row';
        attributeWrapper.style.cssText = `
            display: flex;
            align-items: center;
            margin-bottom: 5px;
            gap: 5px;
        `;

        // Name input
        const nameLabel = document.createElement('label');
        nameLabel.textContent = 'Name:';
        nameLabel.style.fontSize = '12px';
        nameLabel.style.minWidth = '35px';

        const nameInput = document.createElement('input');
        nameInput.type = 'text';
        nameInput.className = 'input';
        nameInput.value = name;
        nameInput.placeholder = 'Attribute name';
        nameInput.style.cssText = `
            width: 80px;
            padding: 2px 4px;
            font-size: 12px;
        `;

        // Type select
        const typeLabel = document.createElement('label');
        typeLabel.textContent = 'Type:';
        typeLabel.style.fontSize = '12px';
        typeLabel.style.minWidth = '30px';

        const typeSelect = document.createElement('select');
        typeSelect.className = 'input';
        typeSelect.style.cssText = `
            width: 70px;
            padding: 2px;
            font-size: 12px;
        `;
        const typeOptions = this.getAvailableTypes();
        typeOptions.forEach(option => {
            const optionElement = document.createElement('option');
            optionElement.value = option;
            optionElement.textContent = option;
            if (option === type) {
                optionElement.selected = true;
            }
            typeSelect.appendChild(optionElement);
        });

        // Many checkbox
        const manyCheckbox = document.createElement('input');
        manyCheckbox.type = 'checkbox';
        manyCheckbox.checked = isMany;
        manyCheckbox.style.margin = '0 2px';

        const manyLabel = document.createElement('label');
        manyLabel.textContent = 'Many';
        manyLabel.style.fontSize = '12px';

        // Required checkbox
        const requiredCheckbox = document.createElement('input');
        requiredCheckbox.type = 'checkbox';
        requiredCheckbox.checked = isRequired;
        requiredCheckbox.style.margin = '0 2px';

        const requiredLabel = document.createElement('label');
        requiredLabel.textContent = 'Required';
        requiredLabel.style.fontSize = '12px';

        // Delete button
        const deleteButton = document.createElement('button');
        deleteButton.className = 'icon-button sm delete-button codicon codicon-trash';
        deleteButton.addEventListener('click', () => {
            this.attributeRows.delete(rowId);
            attributeWrapper.remove();
        });

        [nameInput, typeSelect].forEach((input, index, inputs) => {
            input.addEventListener('keydown', event => {
                const keyEvent = event as KeyboardEvent;
                if (keyEvent.key === 'Escape') {
                    this.hide();
                } else if (keyEvent.key === 'Enter') {
                    if (index < inputs.length - 1) {
                        inputs[index + 1].focus();
                    } else {
                        this.createAttributeRow(wrapper, '', 'String', false, false);
                    }
                }
            });
        });

        this.attributeRows.set(rowId, {
            nameInput,
            typeInput: typeSelect,
            manyCheckbox,
            requiredCheckbox,
            deleteButton
        });

        attributeWrapper.appendChild(nameLabel);
        attributeWrapper.appendChild(nameInput);
        attributeWrapper.appendChild(typeLabel);
        attributeWrapper.appendChild(typeSelect);
        attributeWrapper.appendChild(manyCheckbox);
        attributeWrapper.appendChild(manyLabel);
        attributeWrapper.appendChild(requiredCheckbox);
        attributeWrapper.appendChild(requiredLabel);
        attributeWrapper.appendChild(deleteButton);

        const addButton = wrapper.querySelector('.add-attribute-button');
        wrapper.insertBefore(attributeWrapper, addButton);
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
            const eClassNode = this.compartment.parent as GNode;
            if (eClassNode && eClassNode.id) {
                this.pendingRequest = true;
                this.serverAttributes = [];
                this.requestAttributesFromServer(eClassNode.id);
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

        let left = bounds.x + bounds.width / 2 - 100;
        let top = bounds.y + bounds.height;

        const editorWidth = Math.max(bounds.width, 200);
        const editorHeight = 150; // Estimated height

        if (left + editorWidth > viewportWidth) {
            left = viewportWidth - editorWidth - 10;
        }

        if (top + editorHeight > viewportHeight) {
            top = bounds.y - editorHeight - 5;
        }

        this.containerElement.style.left = `${Math.max(10, left)}px`;
        this.containerElement.style.top = `${Math.max(10, top)}px`;
        this.containerElement.style.minWidth = `${Math.max(bounds.width, 100)}px`;
    }

    protected saveAndClose(): void {
        const eClassNode = this.compartment?.parent as GNode;
        if (!eClassNode) {
            return;
        }

        const attributes: EcoreAttributeDto[] = [];
        this.attributeRows.forEach(row => {
            const name = row.nameInput.value.trim();
            if (name) {
                attributes.push({
                    name,
                    type: row.typeInput.value,
                    isMany: row.manyCheckbox.checked,
                    isRequired: row.requiredCheckbox.checked
                });
            }
        });

        const action = ManageEcoreAttributesOperation.create({
            nodeId: eClassNode.id,
            attributes
        });

        this.actionDispatcher
            .dispatch(action)
            .then(() => {
                this.reloadXMIDiagrams();
            })
            .catch(error => {
                console.warn('Failed to dispatch manage attributes operation:', error);
                this.reloadXMIDiagrams();
            });
    }

    /**
     * Reload all open XMI diagrams when attribute structure changes
     */
    private async reloadXMIDiagrams(): Promise<void> {
        try {
            const xmiWidget = this.widgetManager.getWidgets('xmi-diagram-diagram-manager');
            for (const widget of xmiWidget) {
                (widget as any).closeWithSaving();
            }
            this.messageService.warn(
                `You changed the attributes successfully. All .xmi instance files have been closed. Please reopen them to see the updated structure.`
            );
        } catch (error) {
            this.messageService.error(`Failed to reload XMI diagrams: ${error}`);
        }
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

    protected async requestAttributesFromServer(nodeId: string): Promise<void> {
        try {
            const response = await this.actionDispatcher.request<GetEcoreAttributesResponseAction>(GetEcoreAttributesAction.create(nodeId));

            if (response && response.nodeId === nodeId) {
                this.handleAttributesResponse(response);
            } else {
                console.warn('Invalid response or nodeId mismatch, falling back to label parsing');
                this.pendingRequest = false;
                this.serverAttributes = [];
                this.initializeContents(this.containerElement);
            }
        } catch (error) {
            console.error('Failed to get attributes from server:', error);
            this.pendingRequest = false;
            this.serverAttributes = [];
            this.initializeContents(this.containerElement);
        }
    }

    protected handleAttributesResponse(response: GetEcoreAttributesResponseAction): void {
        this.serverAttributes = response.attributes;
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
