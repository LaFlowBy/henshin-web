import { EditorContextService, GLSPAbstractUIExtension, MaybePromise } from '@eclipse-glsp/client';
import { inject, injectable } from 'inversify';

@injectable()
export class BackgroundLogo extends GLSPAbstractUIExtension {
    static readonly ID = 'background-logo';

    @inject(EditorContextService)
    protected editorContext: EditorContextService;

    override id(): string {
        return BackgroundLogo.ID;
    }
    override containerClass(): string {
        return BackgroundLogo.ID;
    }
    protected override initializeContents(containerElement: HTMLElement): void {
        const baseDiv = document.getElementById(this.options.baseDiv);
        if (baseDiv) {
            const img = document.createElement('img');
            img.src = 'https://www.user.tu-berlin.de/lieske/tfs/projekte/henshin/henshin-logo.jpg';
            img.alt = 'Henshin Logo';
            img.style.width = '80px';
            img.style.position = 'absolute';
            img.style.bottom = '5px';
            img.style.right = '5px';
            baseDiv.insertBefore(img, baseDiv.firstChild);
        }
    }

    postModelInitialization(): MaybePromise<void> {
        this.show(this.editorContext.modelRoot);
    }
}
