import { GLabelView, GLabel, RenderingContext, SetUIExtensionVisibilityAction, TYPES, IActionDispatcher } from '@eclipse-glsp/client';
import { injectable, inject } from 'inversify';
import { VNode } from 'snabbdom';
import { XMIAttributeEditor } from '../ui-extensions/direct-editing/xmi-attributes-editor';

@injectable()
export class EditableXMIAttributeLabelView extends GLabelView {
    @inject(TYPES.IActionDispatcher)
    protected actionDispatcher: IActionDispatcher;

    override render(label: Readonly<GLabel>, context: RenderingContext): VNode | undefined {
        const vnode = super.render(label, context);

        if (vnode) {
            vnode.data = vnode.data || {};
            vnode.data.attrs = vnode.data.attrs || {};
            vnode.data.attrs['data-attribute-label'] = 'true';

            vnode.data.on = vnode.data.on || {};

            vnode.data.on.dblclick = (event: MouseEvent) => {
                event.stopPropagation();
                event.preventDefault();

                this.actionDispatcher.dispatch(
                    SetUIExtensionVisibilityAction.create({
                        extensionId: XMIAttributeEditor.ID,
                        visible: true,
                        contextElementsId: [label.id]
                    })
                );
            };
        }

        return vnode;
    }
}
