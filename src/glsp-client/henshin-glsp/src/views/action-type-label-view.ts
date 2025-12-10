import { GLabelView, GLabel, RenderingContext, SetUIExtensionVisibilityAction, TYPES, IActionDispatcher } from '@eclipse-glsp/client';
import { injectable, inject } from 'inversify';
import { VNode } from 'snabbdom';
import { ActionTypeEditor } from '../ui-extensions/direct-editing/action-type-editor';

@injectable()
export class ActionTypeLabelView extends GLabelView {
    @inject(TYPES.IActionDispatcher)
    protected actionDispatcher: IActionDispatcher;

    override render(label: Readonly<GLabel>, context: RenderingContext): VNode | undefined {
        const vnode = super.render(label, context);

        if (vnode) {
            vnode.data = vnode.data || {};
            vnode.data.attrs = vnode.data.attrs || {};
            vnode.data.attrs['data-action-type-label'] = 'true';

            vnode.data.on = vnode.data.on || {};

            vnode.data.on.click = (event: MouseEvent) => {
                event.stopPropagation();
                event.preventDefault();
            };

            vnode.data.on.dblclick = (event: MouseEvent) => {
                event.stopPropagation();
                event.preventDefault();

                this.actionDispatcher.dispatch(
                    SetUIExtensionVisibilityAction.create({
                        extensionId: ActionTypeEditor.ID,
                        visible: true,
                        contextElementsId: [label.id]
                    })
                );
            };
        }

        return vnode;
    }
}
