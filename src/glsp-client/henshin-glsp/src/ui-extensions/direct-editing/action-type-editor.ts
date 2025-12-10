import {
    GLSPAbstractUIExtension,
    GLSPActionDispatcher,
    GModelRoot,
    GNode,
    ILogger,
    TYPES,
    ViewerOptions,
    DOMHelper,
    getAbsoluteClientBounds,
    EditorContextService
} from '@eclipse-glsp/client';
import { inject, injectable } from 'inversify';
import { UpdateActionTypeOperation } from '../../actions/update-action-type-operation';

@injectable()
export class ActionTypeEditor extends GLSPAbstractUIExtension {
    static readonly ID = 'action-type-editor';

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

    protected node: GNode;
    protected selectElement: HTMLSelectElement;
    protected fragmentInput: HTMLInputElement;
    protected override containerElement: HTMLElement;
    protected clickOutsideHandler?: (event: Event) => void;

    protected readonly actionTypes = [
        { value: 'preserve', label: 'Preserve' },
        { value: 'delete', label: 'Delete' },
        { value: 'create', label: 'Create' },
        { value: 'forbid', label: 'Forbid' },
        { value: 'require', label: 'Require' },
        { value: 'preserve*', label: 'Preserve*' },
        { value: 'delete*', label: 'Delete*' },
        { value: 'create*', label: 'Create*' },
        { value: 'forbid*', label: 'Forbid*' },
        { value: 'require*', label: 'Require*' }
    ];

    id(): string {
        return ActionTypeEditor.ID;
    }

    containerClass(): string {
        return ActionTypeEditor.ID;
    }

    protected initializeContents(containerElement: HTMLElement): void {
        this.containerElement = containerElement;
        this.containerElement.style.display = 'flex';
        this.containerElement.style.gap = '5px';

        this.selectElement = document.createElement('select');
        this.selectElement.className = 'action-type-select';

        this.actionTypes.forEach(actionType => {
            const option = document.createElement('option');
            option.value = actionType.value;
            option.textContent = actionType.label;
            this.selectElement.appendChild(option);
        });

        this.selectElement.addEventListener('change', () => {
            this.updateFragmentInputVisibility();
            if (this.fragmentInput && this.fragmentInput.style.display !== 'none') {
                this.fragmentInput.focus();
            }
        });

        this.selectElement.addEventListener('keydown', event => {
            if (event.key === 'Escape') {
                this.hide();
            } else if (event.key === 'Enter') {
                this.handleSelectionChange();
            }
        });

        containerElement.appendChild(this.selectElement);

        this.fragmentInput = document.createElement('input');
        this.fragmentInput.type = 'text';
        this.fragmentInput.className = 'action-fragment-input';
        this.fragmentInput.placeholder = '#';
        this.fragmentInput.style.display = 'none';
        this.fragmentInput.maxLength = 10;

        this.fragmentInput.addEventListener('keydown', event => {
            if (event.key === 'Escape') {
                this.hide();
            } else if (event.key === 'Enter') {
                this.handleSelectionChange();
            }
        });

        containerElement.appendChild(this.fragmentInput);
    }

    override show(root: Readonly<GModelRoot>, ...contextElementIds: string[]): void {
        super.show(root, ...contextElementIds);
        this.node = this.getNode(contextElementIds, root.index)[0];

        if (this.node) {
            if (this.containerElement) {
                this.containerElement.style.display = 'flex';
                this.containerElement.style.gap = '5px';
            }

            this.setPosition();
            this.setCurrentValue();
            this.updateFragmentInputVisibility();
            this.selectElement.focus();

            this.addClickOutsideHandler();
        }
    }

    protected setPosition(): void {
        if (!this.node || !this.containerElement) {
            return;
        }

        const bounds = getAbsoluteClientBounds(this.node, this.domHelper, this.viewerOptions);
        this.containerElement.style.left = `${bounds.x}px`;
        this.containerElement.style.top = `${bounds.y}px`;
        this.containerElement.style.minWidth = `${Math.max(bounds.width, 120)}px`;
    }

    protected setCurrentValue(): void {
        if (!this.node || !this.selectElement) {
            return;
        }

        let currentValue = '';
        if ('text' in this.node) {
            currentValue = (this.node as any).text || '';
        } else {
            const textChild = this.node.children.find(child => 'text' in child);
            if (textChild) {
                currentValue = (textChild as any).text || '';
            }
        }

        let actionTypeValue = '';
        let isCurrentMulti = false;
        let fragmentValue = '';

        if (currentValue.startsWith('<<') && currentValue.endsWith('>>')) {
            const innerContent = currentValue.slice(2, -2);

            const fragmentMatch = innerContent.match(/^([a-z]+)(#\w+)?(\*)?$/i);
            if (fragmentMatch) {
                actionTypeValue = fragmentMatch[1];
                fragmentValue = fragmentMatch[2] ? fragmentMatch[2].substring(1) : ''; // Remove # prefix
                isCurrentMulti = !!fragmentMatch[3];
            } else if (innerContent.endsWith('*')) {
                actionTypeValue = innerContent.slice(0, -1);
                isCurrentMulti = true;
            } else {
                actionTypeValue = innerContent;
                isCurrentMulti = false;
            }
        } else if (currentValue.startsWith(':<<') && currentValue.endsWith('>>')) {
            const innerContent = currentValue.slice(3, -2);

            const fragmentMatch = innerContent.match(/^([a-z]+)(#\w+)?(\*)?$/i);
            if (fragmentMatch) {
                actionTypeValue = fragmentMatch[1];
                fragmentValue = fragmentMatch[2] ? fragmentMatch[2].substring(1) : '';
                isCurrentMulti = !!fragmentMatch[3];
            } else if (innerContent.endsWith('*')) {
                actionTypeValue = innerContent.slice(0, -1);
                isCurrentMulti = true;
            } else {
                actionTypeValue = innerContent;
                isCurrentMulti = false;
            }
        } else {
            isCurrentMulti = currentValue.includes('*');
            actionTypeValue = currentValue.replace(/[:<>*#0-9]/g, '').toLowerCase();
        }

        const matchingOption = this.actionTypes.find(actionType => {
            const baseActionType = actionType.value.replace('*', '');
            return baseActionType.toLowerCase() === actionTypeValue.toLowerCase();
        });

        if (matchingOption) {
            if (isCurrentMulti) {
                const multiVersion = this.actionTypes.find(at => at.value === matchingOption.value.replace('*', '') + '*');
                this.selectElement.value = multiVersion ? multiVersion.value : matchingOption.value;
            } else {
                this.selectElement.value = matchingOption.value;
            }
        } else {
            this.selectElement.value = 'preserve';
        }

        if (this.fragmentInput) {
            this.fragmentInput.value = fragmentValue;
        }
    }

    protected handleSelectionChange(): void {
        const selectedValue = this.selectElement.value;
        const isMulti = selectedValue.endsWith('*');
        const actionType = isMulti ? selectedValue.slice(0, -1) : selectedValue;
        let fragment = this.fragmentInput.value.trim();

        if (fragment.startsWith('#')) {
            fragment = fragment.substring(1);
        }

        if (this.node) {
            const action = UpdateActionTypeOperation.create(actionType, this.node.id, {
                isMulti,
                fragment: fragment || undefined
            });
            this.actionDispatcher.dispatch(action);
        }

        this.hide();
    }

    protected updateFragmentInputVisibility(): void {
        if (!this.fragmentInput || !this.selectElement) {
            return;
        }

        const selectedValue = this.selectElement.value;
        const baseActionType = selectedValue.replace('*', '');

        if (baseActionType === 'forbid' || baseActionType === 'require') {
            this.fragmentInput.style.display = 'block';
        } else {
            this.fragmentInput.style.display = 'none';
            this.fragmentInput.value = '';
        }
    }

    protected addClickOutsideHandler(): void {
        this.removeClickOutsideHandler();

        this.clickOutsideHandler = (event: Event) => {
            const target = event.target as Element;
            if (this.containerElement && !this.containerElement.contains(target)) {
                this.handleSelectionChange();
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

    protected getNode(ids: string[], index: any): GNode[] {
        return ids.map(id => index.getById(id) as GNode);
    }

    override hide(): void {
        if (this.selectElement) {
            this.selectElement.blur();
        }
        if (this.fragmentInput) {
            this.fragmentInput.blur();
        }
        this.removeClickOutsideHandler();
        super.hide();
    }
}
