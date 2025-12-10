import { GChildElement, GEdge, GLabel, GShapeElement } from '@eclipse-glsp/client';
import {
    boundsFeature,
    deletableFeature,
    EditableLabel,
    editLabelFeature,
    fadeFeature,
    hoverFeedbackFeature,
    isEditableLabel,
    layoutableChildFeature,
    layoutContainerFeature,
    Nameable,
    nameFeature,
    popupFeature,
    RectangularNode,
    selectFeature,
    WithEditableLabel,
    withEditLabelFeature
} from 'sprotty/lib';

export class LabeledNode extends RectangularNode implements WithEditableLabel, Nameable {
    get editableLabel(): (GChildElement & EditableLabel) | undefined {
        const headerComp = this.children.find(element => element.type === 'comp:header');
        if (headerComp) {
            const label = headerComp.children.find(element => element.type === 'label:heading');
            if (label && isEditableLabel(label)) {
                return label;
            }
        }
        return undefined;
    }

    get name(): string {
        if (this.editableLabel) {
            return this.editableLabel.text;
        }
        return this.id;
    }
    override hasFeature(feature: symbol): boolean {
        return super.hasFeature(feature) || feature === nameFeature || feature === withEditLabelFeature;
    }
}

export class GEditableLabel extends GLabel implements EditableLabel {
    override hasFeature(feature: symbol): boolean {
        return feature === editLabelFeature || super.hasFeature(feature);
    }
}

export class Icon extends GShapeElement {
    iconImageName: string;

    override hasFeature(feature: symbol): boolean {
        return (
            feature === boundsFeature || feature === layoutContainerFeature || feature === layoutableChildFeature || feature === fadeFeature
        );
    }
}

export class IconClass extends Icon {
    override iconImageName = 'EClass.svg';
}

export class IconAbstract extends Icon {
    override iconImageName = 'EClass_abstract.svg';
}

export class IconInterface extends Icon {
    override iconImageName = 'EClass_interface.svg';
}

export class IconEnum extends Icon {
    override iconImageName = 'EEnum.svg';
}

export class IconDataType extends Icon {
    override iconImageName = 'EDataType.svg';
}

export class GLabelNode extends GLabel implements EditableLabel {
    hoverFeedback = false;
    imageName: string;

    override hasFeature(feature: symbol): boolean {
        return (
            feature === selectFeature ||
            feature === editLabelFeature ||
            feature === popupFeature ||
            feature === deletableFeature ||
            feature === hoverFeedbackFeature ||
            super.hasFeature(feature)
        );
    }
}

export class GLabelNodeAttribute extends GLabelNode {
    override imageName = 'EAttribute.svg';
}

export class GLabelNodeLiteral extends GLabelNode {
    override imageName = 'EEnumLiteral.svg';
}

export class GLabelNodeOperation extends GLabelNode {
    override imageName = 'EOperation.svg';
}

export class ArrowEdge extends GEdge {
    public override readonly targetAnchorCorrection = 3.3;
}

export class BidirectionalArrowEdge extends ArrowEdge {
    // eslint-disable-next-line no-invalid-this
    public override readonly sourceAnchorCorrection = this.targetAnchorCorrection;
}

export class CompositionEdge extends GEdge {
    public override readonly sourceAnchorCorrection = 3.0;
}

export class InheritanceEdge extends GEdge {
    public override readonly targetAnchorCorrection = 2.3;
}

export class CommentNode extends RectangularNode implements WithEditableLabel {
    get editableLabel(): (GChildElement & EditableLabel) | undefined {
        const label = this.children.find(element => element.type === 'comment-label');
        if (label && isEditableLabel(label)) {
            return label;
        }
        return undefined;
    }

    override hasFeature(feature: symbol): boolean {
        return super.hasFeature(feature) || feature === withEditLabelFeature;
    }
}
