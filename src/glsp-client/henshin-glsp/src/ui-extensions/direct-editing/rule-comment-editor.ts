import { injectable, inject } from 'inversify';
import {
    AbstractUIExtension,
    DOMHelper,
    EditorContextService,
    GLSPActionDispatcher,
    GModelRoot,
    ILogger,
    TYPES,
    ViewerOptions
} from '@eclipse-glsp/client';
import { ApplyLabelEditOperation } from '@eclipse-glsp/protocol';

@injectable()
export class RuleCommentEditor extends AbstractUIExtension {
    static readonly ID = 'rule-comment-editor';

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

    protected commentNode: any;
    protected textareaElement: HTMLTextAreaElement;
    protected override containerElement: HTMLElement;
    protected clickOutsideHandler?: (event: Event) => void;

    override id(): string {
        return RuleCommentEditor.ID;
    }

    override containerClass(): string {
        return 'rule-comment-editor';
    }

    protected initializeContents(containerElement: HTMLElement): void {
        this.containerElement = containerElement;
        containerElement.classList.add('ui-float');
        containerElement.style.position = 'absolute';

        const header = document.createElement('div');
        header.classList.add('editor-header');
        header.innerText = 'Edit Comment';
        containerElement.appendChild(header);

        this.textareaElement = document.createElement('textarea');
        this.textareaElement.rows = 5;
        this.textareaElement.cols = 30;
        this.textareaElement.style.width = '100%';
        this.textareaElement.style.resize = 'vertical';
        containerElement.appendChild(this.textareaElement);

        const buttonContainer = document.createElement('div');
        buttonContainer.classList.add('editor-buttons');
        buttonContainer.style.marginTop = '5px';

        const okButton = document.createElement('button');
        okButton.innerText = 'OK';
        okButton.onclick = () => this.applyEdit();
        buttonContainer.appendChild(okButton);

        const cancelButton = document.createElement('button');
        cancelButton.innerText = 'Cancel';
        cancelButton.onclick = () => this.hide();
        cancelButton.style.marginLeft = '5px';
        buttonContainer.appendChild(cancelButton);

        containerElement.appendChild(buttonContainer);
    }

    protected override onBeforeShow(containerElement: HTMLElement, root: Readonly<GModelRoot>, ...contextElementIds: string[]): void {
        this.commentNode = root.index.getById(contextElementIds[0]);

        if (this.commentNode) {
            const label = this.commentNode.children.find((child: any) => child.type === 'comment-label');
            if (label) {
                this.textareaElement.value = label.text || '';
            }
        }

        const bounds = this.commentNode?.bounds;
        if (bounds) {
            containerElement.style.left = `${bounds.x + bounds.width + 10}px`;
            containerElement.style.top = `${bounds.y}px`;
        }

        this.textareaElement.focus();
        this.textareaElement.select();

        this.clickOutsideHandler = (event: Event) => {
            const target = event.target as HTMLElement;
            if (!containerElement.contains(target)) {
                this.hide();
            }
        };
        setTimeout(() => {
            document.addEventListener('click', this.clickOutsideHandler!);
        }, 0);
    }

    protected applyEdit(): void {
        if (this.commentNode) {
            const label = this.commentNode.children.find((child: any) => child.type === 'comment-label');
            if (label) {
                const operation = ApplyLabelEditOperation.create({
                    labelId: label.id,
                    text: this.textareaElement.value
                });
                this.actionDispatcher.dispatch(operation);
            }
        }
        this.hide();
    }

    override hide(): void {
        if (this.clickOutsideHandler) {
            document.removeEventListener('click', this.clickOutsideHandler);
            this.clickOutsideHandler = undefined;
        }
        super.hide();
    }
}
