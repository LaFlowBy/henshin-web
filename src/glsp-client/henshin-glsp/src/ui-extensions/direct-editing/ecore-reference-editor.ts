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
    GEdge,
    GLabel
} from '@eclipse-glsp/client';
import { inject, injectable } from 'inversify';
import { AbstractDraggableWindow } from '../draggable-window';
import { EcoreReferenceDto, ManageEcoreReferencesOperation } from '../../actions/manage-ecore-references-operation';
import { HenshinTypes } from '../../henshin-types';

@injectable()
export class EcoreReferenceEditor extends AbstractDraggableWindow {
    static readonly ID = 'ecore-reference-editor';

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

    protected edge: GEdge;
    protected sourceNode: GNode;
    protected targetNode: GNode;
    protected wrapper: HTMLDivElement;
    protected override containerElement: HTMLElement;
    protected clickOutsideHandler?: (event: Event) => void;

    // UI elements
    protected nameInput: HTMLInputElement;
    protected lowerBoundInput: HTMLInputElement;
    protected upperBoundInput: HTMLInputElement;
    protected isContainmentCheckbox: HTMLInputElement;
    protected oppositeNameInput: HTMLInputElement;
    protected oppositeLowerBoundInput: HTMLInputElement;
    protected oppositeUpperBoundInput: HTMLInputElement;
    protected oppositeIsContainmentCheckbox: HTMLInputElement;

    id(): string {
        return EcoreReferenceEditor.ID;
    }

    containerClass(): string {
        return EcoreReferenceEditor.ID;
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

    public override title(): string {
        return 'Edit Reference Properties';
    }

    protected override async initializeDraggableContents(containerElement: HTMLElement): Promise<void> {
        if (!this.edge) {
            return;
        }

        const wrapper = document.createElement('div');
        wrapper.className = 'ecore-reference-editor-wrapper';

        // Get current reference data
        let currentName = this.extractReferenceNameFromEdge(this.edge, '_label_name');
        let currentMultiplicity = this.extractMultiplicityFromEdge(this.edge, '_label_multiplicity');
        const currentIsContainment = this.isContainmentEdge(this.edge);
        let currentOppositeName = '';
        let currentOppositeMultiplicity = { lower: 0, upper: 1 };
        if (this.isOppositeEdge) {
            currentOppositeName = this.extractReferenceNameFromEdge(this.edge, 'sourcelabel');
            currentOppositeMultiplicity = this.extractMultiplicityFromEdge(this.edge, 'sourcelabel');
            currentName = this.extractReferenceNameFromEdge(this.edge, 'targetlabel');
            currentMultiplicity = this.extractMultiplicityFromEdge(this.edge, 'targetlabel');
        }

        this.createCompactLayout(
            wrapper,
            currentName,
            currentOppositeName,
            currentMultiplicity,
            currentOppositeMultiplicity,
            currentIsContainment
        );

        containerElement.appendChild(wrapper);
        this.wrapper = wrapper;
        this.addClickOutsideHandler();

        // Focus on name input
        setTimeout(() => {
            this.nameInput.focus();
            this.nameInput.select();
        }, 100);
    }

    protected createCompactLayout(
        wrapper: HTMLElement,
        currentName: string,
        currentOppositeName: string,
        currentMultiplicity: { lower: number; upper: number },
        currentOppositeMultiplicity: { lower: number; upper: number },
        currentIsContainment: boolean
    ): void {
        const mainContainer = document.createElement('div');
        mainContainer.className = 'ecore-reference-main-container';

        const leftSide = document.createElement('div');
        leftSide.className = 'ecore-reference-left-side';

        const leftHeader = document.createElement('div');
        leftHeader.className = 'ecore-reference-section-header';
        leftHeader.textContent = 'Reference';
        leftSide.appendChild(leftHeader);

        const nameRow = document.createElement('div');
        nameRow.className = 'ecore-reference-name-row';

        const nameInput = document.createElement('input');
        nameInput.type = 'text';
        nameInput.className = 'input ecore-reference-input';
        nameInput.placeholder = 'name';
        nameInput.value = currentName;

        nameInput.addEventListener('keydown', event => {
            if (event.key === 'Escape') {
                this.hide();
            } else if (event.key === 'Enter') {
                this.saveAndClose();
            }
        });

        nameRow.appendChild(nameInput);
        this.nameInput = nameInput;

        const multiplicityRow = document.createElement('div');
        multiplicityRow.className = 'ecore-reference-multiplicity-row';

        const lowerInput = document.createElement('input');
        lowerInput.type = 'number';
        lowerInput.className = 'input ecore-reference-multiplicity-input';
        lowerInput.value = currentMultiplicity.lower.toString();
        lowerInput.min = '0';

        const upperInput = document.createElement('input');
        upperInput.type = 'text';
        upperInput.className = 'input ecore-reference-multiplicity-input';
        upperInput.value = currentMultiplicity.upper === -1 ? '*' : currentMultiplicity.upper.toString();

        upperInput.addEventListener('input', () => {
            if (upperInput.value === '*') {
                upperInput.setAttribute('data-value', '-1');
            }
        });

        multiplicityRow.appendChild(lowerInput);
        multiplicityRow.appendChild(upperInput);

        this.lowerBoundInput = lowerInput;
        this.upperBoundInput = upperInput;

        const containmentRow = document.createElement('div');
        containmentRow.className = 'ecore-reference-containment-row';

        const checkbox = document.createElement('input');
        checkbox.type = 'checkbox';
        checkbox.id = 'containment-checkbox';
        checkbox.checked = currentIsContainment;

        const checkboxLabel = document.createElement('label');
        checkboxLabel.textContent = 'Containment';
        checkboxLabel.htmlFor = 'containment-checkbox';

        containmentRow.appendChild(checkbox);
        containmentRow.appendChild(checkboxLabel);
        this.isContainmentCheckbox = checkbox;

        leftSide.appendChild(nameRow);
        leftSide.appendChild(multiplicityRow);
        leftSide.appendChild(containmentRow);

        const rightSide = document.createElement('div');
        rightSide.className = 'ecore-reference-right-side';

        const rightHeader = document.createElement('div');
        rightHeader.className = 'ecore-reference-section-header';
        rightHeader.textContent = 'Opposite';
        rightSide.appendChild(rightHeader);

        const oppositeInput = document.createElement('input');
        oppositeInput.type = 'text';
        oppositeInput.className = 'input ecore-reference-input';
        oppositeInput.placeholder = 'opposite name';
        oppositeInput.value = currentOppositeName;
        this.oppositeNameInput = oppositeInput;

        const oppositeMultiplicityRow = document.createElement('div');
        oppositeMultiplicityRow.className = 'ecore-reference-multiplicity-row';

        const oppositeLowerInput = document.createElement('input');
        oppositeLowerInput.type = 'number';
        oppositeLowerInput.className = 'input ecore-reference-multiplicity-input';
        if (this.isOppositeEdge) {
            oppositeLowerInput.value = currentOppositeMultiplicity.lower.toString();
        }
        oppositeLowerInput.min = '0';

        const oppositeUpperInput = document.createElement('input');
        oppositeUpperInput.type = 'text';
        oppositeUpperInput.className = 'input ecore-reference-multiplicity-input';
        if (this.isOppositeEdge) {
            oppositeUpperInput.value = currentOppositeMultiplicity.upper === -1 ? '*' : currentOppositeMultiplicity.upper.toString();
        }

        oppositeUpperInput.addEventListener('input', () => {
            if (oppositeUpperInput.value === '*') {
                oppositeUpperInput.setAttribute('data-value', '-1');
            }
        });

        oppositeMultiplicityRow.appendChild(oppositeLowerInput);
        oppositeMultiplicityRow.appendChild(oppositeUpperInput);

        this.oppositeLowerBoundInput = oppositeLowerInput;
        this.oppositeUpperBoundInput = oppositeUpperInput;

        // Opposite containment checkbox
        const oppositeContainmentRow = document.createElement('div');
        oppositeContainmentRow.className = 'ecore-reference-containment-row';

        const oppositeCheckbox = document.createElement('input');
        oppositeCheckbox.type = 'checkbox';
        oppositeCheckbox.id = 'opposite-containment-checkbox';
        oppositeCheckbox.checked = false; // Default to false for opposite

        const oppositeCheckboxLabel = document.createElement('label');
        oppositeCheckboxLabel.textContent = 'Containment';
        oppositeCheckboxLabel.htmlFor = 'opposite-containment-checkbox';

        oppositeContainmentRow.appendChild(oppositeCheckbox);
        oppositeContainmentRow.appendChild(oppositeCheckboxLabel);
        this.oppositeIsContainmentCheckbox = oppositeCheckbox;

        rightSide.appendChild(oppositeInput);
        rightSide.appendChild(oppositeMultiplicityRow);
        rightSide.appendChild(oppositeContainmentRow);

        checkbox.addEventListener('change', () => {
            if (checkbox.checked) {
                oppositeCheckbox.checked = false;
            }
        });

        oppositeCheckbox.addEventListener('change', () => {
            if (oppositeCheckbox.checked) {
                checkbox.checked = false;
            }
        });

        mainContainer.appendChild(leftSide);
        mainContainer.appendChild(rightSide);

        const layoutContainer = document.createElement('div');
        layoutContainer.className = 'ecore-reference-layout-container';
        layoutContainer.appendChild(mainContainer);

        wrapper.appendChild(layoutContainer);
    }

    public override show(root: Readonly<GModelRoot>, ...contextElementIds: string[]): void {
        this.clearSuffix(contextElementIds);
        super.show(root, ...contextElementIds);
        const selectedElement = root.index.getById(contextElementIds[0]);
        if (!selectedElement || !this.isReferenceEdge(selectedElement)) {
            return;
        }

        this.edge = selectedElement as GEdge;
        this.sourceNode = root.index.getById(this.edge.sourceId) as GNode;
        this.targetNode = root.index.getById(this.edge.targetId) as GNode;

        if (!this.sourceNode || !this.targetNode) {
            return;
        }

        this.initializeContents(this.containerElement);
        this.positionEditor();
    }

    private clearSuffix(contextElementIds: string[]) {
        const suffixes = ['_targetlabel_', '_sourcelabel_', '_label_name', '_label_multiplicity'];
        for (const suffix of suffixes) {
            const idx = contextElementIds[0].indexOf(suffix);
            if (idx !== -1) {
                contextElementIds[0] = contextElementIds[0].substring(0, idx);
                break;
            }
        }
    }

    protected positionEditor(): void {
        if (!this.containerElement || !this.edge) {
            return;
        }

        const edgeBounds = getAbsoluteClientBounds(this.edge, this.domHelper, this.viewerOptions);
        const centerX = edgeBounds.x + edgeBounds.width / 2;
        const centerY = edgeBounds.y + edgeBounds.height / 2;

        this.containerElement.style.position = 'absolute';
        this.containerElement.style.left = `${centerX}px`;
        this.containerElement.style.top = `${centerY}px`;
        this.containerElement.style.transform = 'translate(-50%, -50%)';
        this.containerElement.style.zIndex = '1000';
    }

    protected isReferenceEdge(element: any): boolean {
        return (
            element &&
            (element.type === HenshinTypes.ECORE_REFERENCE ||
                element.type === HenshinTypes.ECORE_BIDIRECTIONAL_REFERENCE ||
                element.type === HenshinTypes.ECORE_COMPOSITION ||
                element.type === HenshinTypes.ECORE_BIDIRECTIONAL_COMPOSITION)
        );
    }

    protected isContainmentEdge(edge: GEdge): boolean {
        return edge.type === HenshinTypes.ECORE_COMPOSITION || edge.type === HenshinTypes.ECORE_BIDIRECTIONAL_COMPOSITION;
    }

    protected extractReferenceNameFromEdge(edge: GEdge, idToSearch: string): string {
        const nameLabel = edge.children?.find(
            child => child.type === HenshinTypes.ECORE_LABEL_EDGE_NAME && child.id.includes(idToSearch) && 'text' in child
        ) as GLabel;
        return nameLabel?.text || '';
    }

    protected extractMultiplicityFromEdge(edge: GEdge, idToSearch: string): { lower: number; upper: number } {
        const multiplicityLabel = edge.children?.find(
            child => child.type === HenshinTypes.ECORE_LABEL_EDGE_MULTIPLICITY && child.id.includes(idToSearch) && 'text' in child
        ) as GLabel;

        if (multiplicityLabel?.text) {
            const match = multiplicityLabel.text.match(/(\d+)\.\.(\*|\d+)/);
            if (match) {
                const lower = parseInt(match[1], 10);
                const upper = match[2] === '*' ? -1 : parseInt(match[2], 10);
                return { lower, upper };
            }
        }

        return { lower: 0, upper: 1 };
    }

    protected saveAndClose(): void {
        if (!this.sourceNode || !this.nameInput) {
            return;
        }

        const name = this.nameInput.value.trim();
        if (!name) {
            return;
        }

        const lowerBound = parseInt(this.lowerBoundInput.value, 10) || 0;
        let upperBound = -1;

        if (this.upperBoundInput.value === '*' || this.upperBoundInput.getAttribute('data-value') === '-1') {
            upperBound = -1;
        } else {
            upperBound = parseInt(this.upperBoundInput.value, 10) || 1;
        }

        let oppositeUpperBound = -1;
        let oppositeLowerBound = -1;
        if (this.isOppositeEdge) {
            oppositeLowerBound = parseInt(this.oppositeLowerBoundInput.value, 10) || 0;

            if (this.oppositeUpperBoundInput.value === '*' || this.oppositeUpperBoundInput.getAttribute('data-value') === '-1') {
                oppositeUpperBound = -1;
            } else {
                oppositeUpperBound = parseInt(this.oppositeUpperBoundInput.value, 10) || 1;
            }
        }
        const reference: EcoreReferenceDto = {
            name,
            referenceId: this.edge.id,
            sourceId: this.sourceNode.id,
            targetId: this.targetNode.id,
            isContainment: this.isContainmentCheckbox.checked,
            lowerBound,
            upperBound,
            oppositeName: this.oppositeNameInput.value.trim() || undefined,
            oppositeLowerBound,
            oppositeUpperBound,
            oppositeIsContainment: this.oppositeIsContainmentCheckbox.checked
        };

        const action = ManageEcoreReferencesOperation.create(reference);

        this.actionDispatcher.dispatch(action);
        this.hide();
    }

    protected addClickOutsideHandler(): void {
        this.removeClickOutsideHandler();

        this.clickOutsideHandler = (event: Event) => {
            const target = event.target as Element;
            if (this.containerElement && !this.containerElement.contains(target)) {
                this.saveAndClose();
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

    protected get isOppositeEdge(): boolean {
        return (
            this.edge.type === HenshinTypes.ECORE_BIDIRECTIONAL_REFERENCE || this.edge.type === HenshinTypes.ECORE_BIDIRECTIONAL_COMPOSITION
        );
    }

    override hide(): void {
        this.removeClickOutsideHandler();
        super.hide();
    }
}
