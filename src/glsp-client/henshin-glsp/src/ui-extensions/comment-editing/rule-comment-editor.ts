import {
    GLSPActionDispatcher,
    GModelRoot,
    GNode,
    TYPES,
    ViewerOptions,
    DOMHelper,
    getAbsoluteClientBounds,
    EditorContextService
} from '@eclipse-glsp/client';
import { inject, injectable } from 'inversify';
import { EditRuleCommentOperation } from '../../actions/edit-rule-comment-operation';
import { AbstractDraggableWindow } from '../draggable-window';

@injectable()
export class RuleCommentEditor extends AbstractDraggableWindow {
    static readonly ID = 'rule-comment-editor';

    @inject(TYPES.IActionDispatcher)
    protected actionDispatcher: GLSPActionDispatcher;

    @inject(TYPES.ViewerOptions)
    protected viewerOptions: ViewerOptions;

    @inject(TYPES.DOMHelper)
    protected domHelper: DOMHelper;

    @inject(EditorContextService)
    protected editorContext: EditorContextService;

    protected textArea: HTMLTextAreaElement;
    protected commentNode: GNode | undefined;
    protected rootElement: GModelRoot | undefined;

    override id(): string {
        return RuleCommentEditor.ID;
    }

    override title(): string {
        return 'Edit Comment';
    }

    override containerClass(): string {
        return 'rule-comment-editor';
    }

    protected async initializeDraggableContents(containerElement: HTMLElement): Promise<void> {
        this.textArea = document.createElement('textarea');
        this.textArea.style.width = '100%';
        this.textArea.style.height = '120px';
        this.textArea.style.border = '1px solid #ddd';
        this.textArea.style.borderRadius = '3px';
        this.textArea.style.padding = '8px';
        this.textArea.style.fontSize = '12px';
        this.textArea.style.fontFamily = 'monospace';
        this.textArea.style.resize = 'vertical';
        this.textArea.style.outline = 'none';
        this.textArea.style.boxSizing = 'border-box';
        this.textArea.placeholder = 'Enter comment text here...';

        this.textArea.addEventListener('keydown', (event: KeyboardEvent) => {
            if (event.key === 'Escape') {
                this.hide();
                event.preventDefault();
                event.stopPropagation();
            } else if (event.key === 'Enter' && (event.ctrlKey || event.metaKey)) {
                this.onSubmit();
                event.preventDefault();
                event.stopPropagation();
            }
        });

        containerElement.appendChild(this.textArea);
        
        // Set fixed window size to prevent overflow
        if (this.containerElement) {
            this.containerElement.style.width = '350px';
            this.containerElement.style.minHeight = '200px';
            this.containerElement.style.maxWidth = '350px';
        }
    }

    protected override showSubmitButton(): boolean {
        return true;
    }

    protected override onSubmit(): void {
        this.saveComment();
    }

    async showForCommentNode(commentNode: GNode, root: GModelRoot): Promise<void> {
        this.commentNode = commentNode;
        this.rootElement = root;

        // Get current comment text from the labels
        const currentText = this.getCommentText(commentNode);
        
        this.setPosition();
        super.show(root);
        
        // Wait for initialization and then set text and focus
        setTimeout(() => {
            if (this.textArea) {
                this.textArea.value = currentText;
                this.textArea.focus();
                this.textArea.select();
            }
        }, 100);
    }

    protected getCommentText(commentNode: GNode): string {
        // Look for the comment-text-compartment first
        const compartment = commentNode.children.find(child => child.type === 'comment-text-compartment');
        if (compartment) {
            // Get labels from within the compartment
            const labels = compartment.children.filter(child => child.type === 'comment-label');
            return labels.map(label => {
                const text = (label as any).text || '';
                // Convert non-breaking spaces back to empty strings for empty lines
                return text === '\u00A0' ? '' : text;
            }).join('\n');
        }
        
        // Fallback to old structure if compartment is not found
        const labels = commentNode.children.filter(child => child.type === 'comment-label');
        return labels.map(label => (label as any).text || '').join('\n');
    }

    protected setPosition(): void {
        if (!this.commentNode || !this.containerElement) {
            return;
        }

        const bounds = getAbsoluteClientBounds(this.commentNode, this.domHelper, this.viewerOptions);
        const viewportWidth = window.innerWidth;
        const viewportHeight = window.innerHeight;

        let left = bounds.x + bounds.width / 2 - 175;
        let top = bounds.y + bounds.height + 10;

        const editorWidth = 350;
        const editorHeight = 250;

        if (left + editorWidth > viewportWidth) {
            left = viewportWidth - editorWidth - 10;
        }

        if (top + editorHeight > viewportHeight) {
            top = bounds.y - editorHeight - 10;
        }

        this.containerElement.style.left = `${Math.max(10, left)}px`;
        this.containerElement.style.top = `${Math.max(10, top)}px`;
    }

    protected saveComment(): void {
        if (!this.commentNode || !this.rootElement) {
            return;
        }

        const newText = this.textArea.value;
        
        this.actionDispatcher.dispatch(
            EditRuleCommentOperation.create({
                elementId: this.commentNode.id,
                newComment: newText
            })
        );

        this.hide();
    }

    override hide(): void {
        super.hide();
        this.commentNode = undefined;
        this.rootElement = undefined;
    }

    override show(root: Readonly<GModelRoot>, ...contextElementIds: string[]): void {
        if (contextElementIds && contextElementIds.length > 0) {
            const elementId = contextElementIds[0];
            const commentNode = root.index.getById(elementId);
            if (commentNode && commentNode.type === 'comment-node') {
                this.showForCommentNode(commentNode as GNode, root as GModelRoot);
                return;
            }
        }
        super.show(root, ...contextElementIds);
    }
}