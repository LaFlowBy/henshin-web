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
import { EcoreEnumLiteralDto, ManageEcoreEnumLiteralsOperation } from '../../actions/manage-ecore-enum-literals-operation';

@injectable()
export class EcoreEnumEditor extends AbstractDraggableWindow {
    static readonly ID = 'ecore-enum-editor';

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
    protected literalRows: Map<
        string,
        {
            nameInput: HTMLInputElement;
            valueInput: HTMLInputElement;
            literalInput: HTMLInputElement;
            deleteButton: HTMLButtonElement;
        }
    > = new Map();
    protected literalCounter = 0;

    id(): string {
        return EcoreEnumEditor.ID;
    }

    containerClass(): string {
        return EcoreEnumEditor.ID;
    }

    override title(): string {
        return 'Manage Enum Literals';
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
        wrapper.className = 'ecore-enum-editor-wrapper';

        this.literalRows.clear();
        this.literalCounter = 0;

        // Create existing enum literals from labels
        if (this.compartment && Array.isArray(this.compartment.children)) {
            this.compartment.children.forEach(child => {
                if ('id' in child && 'text' in child) {
                    const sLabel = child as GLabel;
                    const name = sLabel.text.trim();

                    const equalsIndex = name.indexOf('=');
                    let literalName = name;
                    let value = this.literalCounter;

                    if (equalsIndex !== -1) {
                        literalName = name.substring(0, equalsIndex).trim();
                        const valueStr = name.substring(equalsIndex + 1).trim();
                        const parsedValue = parseInt(valueStr, 10);
                        if (!isNaN(parsedValue)) {
                            value = parsedValue;
                        }
                    }

                    this.createLiteralRow(wrapper, literalName, value, literalName);
                }
            });
        }

        const addButton = document.createElement('button');
        addButton.className = 'icon-button sm add-button codicon codicon-add';
        addButton.addEventListener('click', () => {
            this.createLiteralRow(wrapper, '', this.literalCounter, '');
        });

        wrapper.appendChild(addButton);
        containerElement.appendChild(wrapper);
        this.wrapper = wrapper;
    }

    protected createLiteralRow(wrapper: HTMLDivElement, name: string, value: number, literal: string): void {
        const rowId = `literal_${this.literalCounter++}`;

        const literalWrapper = document.createElement('div');
        literalWrapper.className = 'enum-literal-editor-row';
        literalWrapper.style.cssText = `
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
        nameInput.placeholder = 'Literal name';
        nameInput.style.cssText = `
            width: 100px;
            padding: 2px 4px;
            font-size: 12px;
        `;

        // Value input
        const valueLabel = document.createElement('label');
        valueLabel.textContent = 'Value:';
        valueLabel.style.fontSize = '12px';
        valueLabel.style.minWidth = '35px';

        const valueInput = document.createElement('input');
        valueInput.type = 'number';
        valueInput.className = 'input';
        valueInput.value = value.toString();
        valueInput.placeholder = '0';
        valueInput.style.cssText = `
            width: 60px;
            padding: 2px 4px;
            font-size: 12px;
        `;

        // Literal input (optional, often same as name)
        const literalLabel = document.createElement('label');
        literalLabel.textContent = 'Literal:';
        literalLabel.style.fontSize = '12px';
        literalLabel.style.minWidth = '40px';

        const literalInput = document.createElement('input');
        literalInput.type = 'text';
        literalInput.className = 'input';
        literalInput.value = literal || name;
        literalInput.placeholder = 'Literal value';
        literalInput.style.cssText = `
            width: 80px;
            padding: 2px 4px;
            font-size: 12px;
        `;

        nameInput.addEventListener('input', () => {
            if (!literalInput.value.trim() || literalInput.value === literalInput.placeholder) {
                literalInput.value = nameInput.value;
            }
        });

        // Delete button
        const deleteButton = document.createElement('button');
        deleteButton.className = 'icon-button sm delete-button codicon codicon-trash';
        deleteButton.addEventListener('click', () => {
            this.literalRows.delete(rowId);
            literalWrapper.remove();
        });

        [nameInput, valueInput, literalInput].forEach((input, index, inputs) => {
            input.addEventListener('keydown', event => {
                const keyEvent = event as KeyboardEvent;
                if (keyEvent.key === 'Escape') {
                    this.hide();
                } else if (keyEvent.key === 'Enter') {
                    if (index < inputs.length - 1) {
                        inputs[index + 1].focus();
                    } else {
                        this.createLiteralRow(wrapper, '', this.literalCounter, '');
                    }
                }
            });
        });

        this.literalRows.set(rowId, {
            nameInput,
            valueInput,
            literalInput,
            deleteButton
        });

        literalWrapper.appendChild(nameLabel);
        literalWrapper.appendChild(nameInput);
        literalWrapper.appendChild(valueLabel);
        literalWrapper.appendChild(valueInput);
        literalWrapper.appendChild(literalLabel);
        literalWrapper.appendChild(literalInput);
        literalWrapper.appendChild(deleteButton);

        const addButton = wrapper.querySelector('.add-literal-button');
        wrapper.insertBefore(literalWrapper, addButton);
    }

    override show(root: Readonly<GModelRoot>, ...contextElementIds: string[]): void {
        super.show(root, ...contextElementIds);

        if (!contextElementIds || contextElementIds.length === 0) {
            console.error('EcoreEnumEditor: No context element IDs provided');
            return;
        }

        const nodes = this.getNode(contextElementIds, root.index);
        const enumNode = nodes[0];

        if (!enumNode) {
            console.error('EcoreEnumEditor: Could not find node for ID:', contextElementIds[0]);
            return;
        }

        if (!(enumNode instanceof GCompartment) && enumNode.parent instanceof GCompartment) {
            this.compartment = enumNode.parent as GCompartment;
        } else if (enumNode instanceof GCompartment) {
            this.compartment = enumNode;
        } else {
            console.error('EcoreEnumEditor: Node is not a compartment and parent is not a compartment:', enumNode);
            return;
        }

        if (this.compartment) {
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

        let left = bounds.x + bounds.width / 2 - 150;
        let top = bounds.y;

        const editorWidth = Math.max(bounds.width, 300);
        const editorHeight = 200; // Estimated height

        if (left + editorWidth > viewportWidth) {
            left = viewportWidth - editorWidth - 10;
        }

        if (top + editorHeight > viewportHeight) {
            top = bounds.y - editorHeight - 5;
        }

        this.containerElement.style.left = `${Math.max(10, left)}px`;
        this.containerElement.style.top = `${Math.max(10, top)}px`;
        this.containerElement.style.minWidth = `${Math.max(bounds.width, 200)}px`;
    }

    protected saveAndClose(): void {
        const eEnumNode = this.compartment?.parent as GNode;
        if (!eEnumNode) {
            return;
        }

        const literals: EcoreEnumLiteralDto[] = [];
        this.literalRows.forEach(row => {
            const name = row.nameInput.value.trim();
            if (name) {
                const value = parseInt(row.valueInput.value, 10);
                const literal = row.literalInput.value.trim() || name;
                literals.push({
                    name,
                    value: isNaN(value) ? 0 : value,
                    literal
                });
            }
        });

        const action = ManageEcoreEnumLiteralsOperation.create({
            nodeId: eEnumNode.id,
            literals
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
