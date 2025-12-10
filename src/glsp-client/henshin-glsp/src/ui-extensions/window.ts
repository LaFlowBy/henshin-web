import { GLSPAbstractUIExtension, GNode } from '@eclipse-glsp/client';
import { injectable } from 'inversify';

@injectable()
export abstract class AbstractWindow extends GLSPAbstractUIExtension {
    protected contentWrapper: HTMLElement;

    protected override async initializeContents(containerElement: HTMLElement): Promise<void> {
        this.containerElement.innerHTML = '';
        this.containerElement.classList.add('base-window');
        this.createTitle();

        // Create content wrapper for editor content
        this.contentWrapper = document.createElement('div');
        this.contentWrapper.className = 'window-content';
        this.containerElement.appendChild(this.contentWrapper);

        if (this.showCloseButton()) {
            this.containerElement.appendChild(this.createCloseButton());
        }
        if (this.showSubmitButton()) {
            this.containerElement.appendChild(this.createSubmitButton());
        }
    }

    private createTitle(): void {
        const title = this.title();
        if (title && title.length > 0) {
            const titleWrapper = document.createElement('div');
            titleWrapper.className = 'window-title';

            const iconElement = document.createElement('span');
            iconElement.className = 'icon codicon codicon-window';

            const titleElement = document.createElement('div');
            titleElement.textContent = title;

            titleWrapper.appendChild(iconElement);
            titleWrapper.appendChild(titleElement);
            this.containerElement.appendChild(titleWrapper);
        }
    }
    private createCloseButton(): Node {
        const closeButton = document.createElement('button');
        closeButton.type = 'button';
        closeButton.className = 'icon-button sm cancel-button codicon codicon-close';
        closeButton.setAttribute('aria-label', 'Close');

        closeButton.addEventListener('click', () => {
            this.setContainerVisible(false);
        });
        return closeButton;
    }

    private createSubmitButton(): Node {
        const submitButton = document.createElement('button');
        submitButton.type = 'button';
        submitButton.className = 'icon-button lg submit-button codicon codicon-check';
        submitButton.setAttribute('aria-label', 'Submit');

        submitButton.addEventListener('click', () => {
            this.onSubmit();
            this.setContainerVisible(false);
        });
        return submitButton;
    }

    protected abstract showCloseButton(): boolean;

    protected abstract showSubmitButton(): boolean;

    protected abstract onSubmit(): void;

    public title(): string {
        return '';
    }

    protected getNode(ids: string[], index: any): GNode[] {
        const nodes = ids
            .map(id => {
                const node = index.getById(id);
                if (!node) {
                    console.warn('EcoreEnumEditor: Could not find node with ID:', id);
                }
                return node as GNode;
            })
            .filter(node => node !== undefined);

        return nodes;
    }
}
