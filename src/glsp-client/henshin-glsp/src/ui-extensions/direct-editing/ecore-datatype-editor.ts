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
import { EcoreDataTypeDto, ManageEcoreDataTypeOperation } from '../../actions/manage-ecore-datatype-operation';

@injectable()
export class EcoreDataTypeEditor extends AbstractDraggableWindow {
    static readonly ID = 'ecore-datatype-editor';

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
    protected nameInput: HTMLInputElement;
    protected instanceClassNameInput: HTMLInputElement;
    protected serializableCheckbox: HTMLInputElement;

    id(): string {
        return EcoreDataTypeEditor.ID;
    }

    containerClass(): string {
        return EcoreDataTypeEditor.ID;
    }

    override title(): string {
        return 'Manage DataType Properties';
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

        const wrapper = document.createElement('div');
        wrapper.className = 'ecore-datatype-editor-wrapper';

        const dataTypeNode = this.compartment?.parent as GNode;
        let currentName = 'undefined';
        let className = 'undefined';
        if (dataTypeNode && dataTypeNode.children) {
            const nameLabel = dataTypeNode.children[0].children.find(child => 'text' in child && typeof child.text === 'string') as GLabel;
            if (nameLabel) {
                currentName = nameLabel.text;
            }
            var classLabel = dataTypeNode.children[1]?.children.find(child => 'text' in child && typeof child.text === 'string') as GLabel;
            if (classLabel) {
                className = classLabel.text;
            }
        }

        // Create form fields
        this.createFormField(wrapper, 'Name:', 'text', currentName, input => {
            this.nameInput = input;
        });

        this.createFormField(wrapper, 'Instance Class Name:', 'text', className, input => {
            this.instanceClassNameInput = input;
            input.placeholder = 'e.g., java.lang.String';
        });

        // Serializable checkbox
        const serializableWrapper = document.createElement('div');
        serializableWrapper.className = 'form-field';
        serializableWrapper.style.cssText = `
            display: flex;
            align-items: center;
            margin-bottom: 10px;
            gap: 8px;
        `;

        const serializableCheckbox = document.createElement('input');
        serializableCheckbox.type = 'checkbox';
        serializableCheckbox.checked = true;
        serializableCheckbox.style.margin = '0';
        this.serializableCheckbox = serializableCheckbox;

        const serializableLabel = document.createElement('label');
        serializableLabel.textContent = 'Serializable';
        serializableLabel.style.fontSize = '12px';

        serializableWrapper.appendChild(serializableCheckbox);
        serializableWrapper.appendChild(serializableLabel);
        wrapper.appendChild(serializableWrapper);

        [this.nameInput, this.instanceClassNameInput].forEach((input, index, inputs) => {
            input.addEventListener('keydown', event => {
                const keyEvent = event as KeyboardEvent;
                if (keyEvent.key === 'Escape') {
                    this.hide();
                } else if (keyEvent.key === 'Enter') {
                    if (index < inputs.length - 1) {
                        inputs[index + 1].focus();
                    } else {
                        this.serializableCheckbox.focus();
                    }
                }
            });
        });

        containerElement.appendChild(wrapper);
        this.wrapper = wrapper;
    }

    private createFormField(
        parent: HTMLElement,
        labelText: string,
        inputType: string,
        defaultValue: string,
        setupCallback?: (input: HTMLInputElement) => void
    ): void {
        const fieldWrapper = document.createElement('div');
        fieldWrapper.className = 'form-field';
        fieldWrapper.style.cssText = `
            display: flex;
            align-items: center;
            margin-bottom: 8px;
            gap: 8px;
        `;

        const label = document.createElement('label');
        label.textContent = labelText;
        label.style.fontSize = '12px';
        label.style.fontWeight = '500';
        label.style.minWidth = '120px';
        label.style.color = '#555';

        const input = document.createElement('input');
        input.type = inputType;
        input.className = 'input';
        input.value = defaultValue;
        input.style.cssText = `
            flex: 1;
            padding: 4px 8px;
            font-size: 12px;
            border: 1px solid #ccc;
            border-radius: 2px;
            background: white;
        `;

        input.addEventListener('focus', () => {
            input.style.borderColor = '#007acc';
            input.style.boxShadow = '0 0 3px rgba(0, 122, 204, 0.3)';
        });

        input.addEventListener('blur', () => {
            input.style.borderColor = '#ccc';
            input.style.boxShadow = 'none';
        });

        fieldWrapper.appendChild(label);
        fieldWrapper.appendChild(input);
        parent.appendChild(fieldWrapper);

        if (setupCallback) {
            setupCallback(input);
        }
    }

    override show(root: Readonly<GModelRoot>, ...contextElementIds: string[]): void {
        super.show(root, ...contextElementIds);

        if (!contextElementIds || contextElementIds.length === 0) {
            return;
        }

        const nodes = this.getNode(contextElementIds, root.index);
        const contextNode = nodes[0];

        if (!contextNode) {
            return;
        }

        if (contextNode instanceof GCompartment) {
            this.compartment = contextNode;
        } else if (contextNode instanceof GNode) {
            const compartmentChild = contextNode.children.find(child => child instanceof GCompartment) as GCompartment;
            if (compartmentChild) {
                this.compartment = compartmentChild;
            } else {
                return;
            }
        } else {
            return;
        }

        if (this.compartment) {
            this.initializeContents(this.containerElement);
            this.setPosition();

            setTimeout(() => {
                if (this.nameInput) {
                    this.nameInput.focus();
                    this.nameInput.select();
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
        let top = bounds.y;

        const editorWidth = Math.max(bounds.width, 400);
        const editorHeight = 200;

        if (left + editorWidth > viewportWidth) {
            left = viewportWidth - editorWidth - 10;
        }

        if (top + editorHeight > viewportHeight) {
            top = bounds.y - editorHeight - 5;
        }

        this.containerElement.style.left = `${Math.max(10, left)}px`;
        this.containerElement.style.top = `${Math.max(10, top)}px`;
        this.containerElement.style.minWidth = `${Math.max(bounds.width, 300)}px`;
    }

    protected saveAndClose(): void {
        if (!this.compartment) {
            return;
        }

        const dataTypeNode = this.compartment.parent as GNode;
        if (!dataTypeNode) {
            return;
        }
        const properties: EcoreDataTypeDto = {
            name: this.nameInput?.value?.trim() || 'DataType',
            instanceClassName: this.instanceClassNameInput?.value?.trim() || undefined,
            instanceTypeName: this.instanceClassNameInput?.value?.trim() || undefined,
            serializable: this.serializableCheckbox?.checked ?? true
        };
        const action = ManageEcoreDataTypeOperation.create({
            elementId: dataTypeNode.id,
            properties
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

    override hide(): void {
        this.removeClickOutsideHandler();
        this.saveAndClose();
        super.hide();
    }
}
