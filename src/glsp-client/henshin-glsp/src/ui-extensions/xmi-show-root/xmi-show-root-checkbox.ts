import { AbstractUIExtension, IDiagramStartup, TYPES, IActionDispatcher, EditorContextService, MaybePromise } from '@eclipse-glsp/client';
import { inject, injectable } from 'inversify';
import { SetShowRootNodeAction } from '../../actions/set-show-root-node-action';

@injectable()
export class XmiShowRootCheckbox extends AbstractUIExtension implements IDiagramStartup {
    @inject(TYPES.IActionDispatcher)
    protected readonly actionDispatcher: IActionDispatcher;

    @inject(EditorContextService)
    protected editorContext: EditorContextService;

    static readonly ID = 'xmi-show-root-checkbox';

    id() {
        return XmiShowRootCheckbox.ID;
    }

    containerClass() {
        return XmiShowRootCheckbox.ID;
    }

    private hideRoot: boolean = false;

    protected initializeContents(containerElement: HTMLElement): void {
        if (this.editorContext.diagramType !== 'xmi-diagram') {
            return;
        }

        const wrapper = document.createElement('div');
        wrapper.className = 'xmi-show-root-checkbox';

        const checkbox = document.createElement('input');
        checkbox.type = 'checkbox';
        checkbox.className = 'checkbox';
        checkbox.checked = this.hideRoot;
        checkbox.id = 'checkbox';

        const label = document.createElement('label');
        label.htmlFor = checkbox.id;
        label.textContent = 'Hide Root Node';

        checkbox.addEventListener('change', () => {
            this.hideRoot = checkbox.checked;
            this.actionDispatcher.dispatch(SetShowRootNodeAction.create(!checkbox.checked));
        });

        wrapper.appendChild(checkbox);
        wrapper.appendChild(label);
        containerElement.appendChild(wrapper);
    }

    postModelInitialization(): MaybePromise<void> {
        this.show(this.editorContext.modelRoot);
    }
}
