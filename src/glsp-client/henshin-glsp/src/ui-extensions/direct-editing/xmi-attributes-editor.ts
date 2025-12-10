import {
    GLSPActionDispatcher,
    GModelRoot,
    ILogger,
    TYPES,
    ViewerOptions,
    DOMHelper,
    getAbsoluteClientBounds,
    EditorContextService,
    GCompartment,
    ApplyLabelEditOperation,
    GLabel
} from '@eclipse-glsp/client';
import { inject, injectable } from 'inversify';
import { AbstractWindow } from '../window';

@injectable()
export class XMIAttributeEditor extends AbstractWindow {
    static readonly ID = 'xmi-attribute-editor';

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
    protected attributeInputs: Map<string, HTMLInputElement> = new Map();

    id(): string {
        return XMIAttributeEditor.ID;
    }

    containerClass(): string {
        return XMIAttributeEditor.ID;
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

    protected override async initializeContents(containerElement: HTMLElement): Promise<void> {
        super.initializeContents(containerElement);
        if (!this.compartment) {
            return;
        }
        containerElement.innerHTML = '';

        const wrapper = document.createElement('div');

        this.attributeInputs.clear();

        if (this.compartment && Array.isArray(this.compartment.children)) {
            this.compartment.children.forEach(child => {
                if ('id' in child && 'text' in child) {
                    const sLabel = child as GLabel;
                    const split = sLabel.text.split(':');
                    const name = split[0].trim();
                    const value = split[1].trim();

                    const label = document.createElement('label');
                    label.style.marginRight = '0.25rem';

                    label.textContent = name;

                    const input = document.createElement('input');
                    input.type = 'text';
                    input.className = 'input';
                    input.value = value;

                    this.attributeInputs.set(sLabel.id, input);

                    input.addEventListener('keydown', event => {
                        if (event.key === 'Escape') {
                            this.hide();
                        } else if (event.key === 'Enter') {
                            const inputs = Array.from(this.attributeInputs.values());
                            const currentIndex = inputs.indexOf(input);
                            if (currentIndex < inputs.length - 1) {
                                const nextInput = inputs[currentIndex + 1];
                                nextInput.focus();
                                nextInput.select();
                            } else {
                                this.hide();
                            }
                        }
                    });

                    const attributeWrapper = document.createElement('div');
                    attributeWrapper.className = 'attribute-editor-row';
                    attributeWrapper.appendChild(label);
                    attributeWrapper.appendChild(input);

                    wrapper.appendChild(attributeWrapper);
                }
            });
        }

        containerElement.appendChild(wrapper);
        this.wrapper = wrapper;
    }

    override show(root: Readonly<GModelRoot>, ...contextElementIds: string[]): void {
        super.show(root, ...contextElementIds);
        const attributeNode = this.getNode(contextElementIds, root.index)[0];
        this.compartment = attributeNode.parent as GCompartment;

        if (this.compartment) {
            this.initializeContents(this.containerElement);
            this.setPosition();

            setTimeout(() => {
                const firstInput = this.wrapper?.querySelector('.attribute-input') as HTMLInputElement;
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
        let top = bounds.y;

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
        this.attributeInputs.forEach((input, childId) => {
            const action = ApplyLabelEditOperation.create({ labelId: childId, text: input.value });
            this.actionDispatcher.dispatch(action);
        });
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
