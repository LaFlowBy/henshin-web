import { GLabelView, GLabel, RenderingContext, SetUIExtensionVisibilityAction, TYPES, IActionDispatcher } from '@eclipse-glsp/client';
import { injectable, inject } from 'inversify';
import { VNode } from 'snabbdom';
import { HenshinTypes } from '../henshin-types';
import { EcoreDataTypeEditor } from '../ui-extensions/direct-editing/ecore-datatype-editor';

/**
 * Universal classifier label view that handles clicks on classifier name labels
 * and opens the appropriate editor based on the classifier type.
 */
@injectable()
export class ClassifierLabelView extends GLabelView {
    @inject(TYPES.IActionDispatcher)
    protected actionDispatcher: IActionDispatcher;

    override render(label: Readonly<GLabel>, context: RenderingContext): VNode | undefined {
        const vnode = super.render(label, context);

        if (vnode && this.isClassifierNameLabel(label)) {
            vnode.data = vnode.data || {};
            vnode.data.attrs = vnode.data.attrs || {};

            const classifierType = this.getClassifierType(label);
            if (classifierType) {
                vnode.data.attrs[`data-${classifierType}-label`] = 'true';

                vnode.data.on = vnode.data.on || {};
                vnode.data.on.dblclick = (event: MouseEvent) => {
                    event.stopPropagation();
                    event.preventDefault();
                    this.handleLabelClick(label, classifierType);
                };
            }
        }

        return vnode;
    }

    private isClassifierNameLabel(label: GLabel): boolean {
        return label.type === HenshinTypes.ECORE_LABEL_NAME && label.id.endsWith('_header_label');
    }

    private getClassifierType(label: GLabel): 'datatype' | 'enum' | 'class' | undefined {
        const classifierId = this.getClassifierIdFromLabelId(label.id);
        if (!classifierId) {
            return undefined;
        }

        const modelRoot = label.root;
        const classifierNode = this.findNodeById(modelRoot, classifierId);

        if (classifierNode?.type === HenshinTypes.ECORE_DATATYPE) {
            return 'datatype';
        } else if (classifierNode?.type === HenshinTypes.ECORE_ENUM) {
            return 'enum';
        } else if (
            classifierNode?.type === HenshinTypes.ECORE_ECLASS ||
            classifierNode?.type === HenshinTypes.ECORE_ABSTRACT ||
            classifierNode?.type === HenshinTypes.ECORE_INTERFACE
        ) {
            return 'class';
        }

        return undefined;
    }

    private handleLabelClick(label: GLabel, classifierType: string): void {
        const classifierId = this.getClassifierIdFromLabelId(label.id);
        if (!classifierId) {
            return;
        }

        switch (classifierType) {
            case 'datatype':
                this.actionDispatcher.dispatch(
                    SetUIExtensionVisibilityAction.create({
                        extensionId: EcoreDataTypeEditor.ID,
                        visible: true,
                        contextElementsId: [classifierId]
                    })
                );
                break;
            case 'enum':
                break;
            case 'class':
                break;
            default:
        }
    }

    private getClassifierIdFromLabelId(labelId: string): string | undefined {
        const headerLabelSuffix = '_header_label';
        if (labelId.endsWith(headerLabelSuffix)) {
            return labelId.substring(0, labelId.length - headerLabelSuffix.length);
        }
        return undefined;
    }

    private findNodeById(element: any, id: string): any {
        if (element.id === id) {
            return element;
        }

        if (element.children) {
            for (const child of element.children) {
                const result = this.findNodeById(child, id);
                if (result) {
                    return result;
                }
            }
        }

        return undefined;
    }
}
