import { inject, injectable } from 'inversify';
import { VNode } from 'snabbdom';
import {
    IActionDispatcher,
    IView,
    IViewArgs,
    PolylineEdgeView,
    RectangularNodeView,
    RenderingContext,
    SCompartmentImpl,
    setAttr,
    SetUIExtensionVisibilityAction,
    SNodeImpl,
    svg
} from 'sprotty/lib';

import {
    CornerRadius,
    GEdge,
    GLabelView,
    GNode,
    Point,
    RoundedCornerNodeView,
    RoundedCornerWrapper,
    TYPES,
    getSubType,
    toClipPathId,
    toDegrees,
    GCompartment
} from '@eclipse-glsp/client';
import { GLabelNode, Icon, LabeledNode } from '../model';
import { EcoreAttributeEditor } from '../ui-extensions/direct-editing/ecore-attribute-editor';
import { EcoreOperationEditor } from '../ui-extensions/direct-editing/ecore-operation-editor';
import { EcoreEnumEditor } from '../ui-extensions/direct-editing/ecore-enum-editor';
import { EcoreDataTypeEditor } from '../ui-extensions/direct-editing/ecore-datatype-editor';
import { EcoreReferenceEditor } from '../ui-extensions/direct-editing/ecore-reference-editor';
import { HenshinTypes } from '../henshin-types';
import { RuleParameterMappingEditor } from '../ui-extensions/direct-editing/rule-parameter-mapping-editor';

const JSX = { createElement: svg };

@injectable()
export class ClassNodeView extends RectangularNodeView {
    override render(node: LabeledNode, context: RenderingContext): VNode {
        const rhombStr = 'M 0,38  L ' + node.bounds.width + ',38';

        const classNode: any = (
            <g class-node={true}>
                <defs>
                    <filter id='dropShadow'>
                        <feDropShadow dx='0.5' dy='0.5' stdDeviation='0.4' />
                    </filter>
                </defs>

                <rect
                    class-sprotty-node={true}
                    class-selected={node.selected}
                    class-mouseover={node.hoverFeedback}
                    x={0}
                    y={0}
                    rx={6}
                    ry={6}
                    width={Math.max(0, node.bounds.width)}
                    height={Math.max(0, node.bounds.height)}
                />
                {context.renderChildren(node)}
                {node.children[1] && node.children[1].children.length > 0 ? <path class-sprotty-edge={true} d={rhombStr}></path> : ''}
            </g>
        );
        return classNode;
    }
}

@injectable()
export class IconView implements IView {
    render(element: Icon, context: RenderingContext): VNode {
        const image = require('../../images/' + element.iconImageName);

        const iconView: any = (
            <g>
                <image class-sprotty-icon={true} href={image} x={0} y={1} width={10} height={10}></image>
                {context.renderChildren(element)}
            </g>
        );
        return iconView;
    }
}

@injectable()
export class ArrowEdgeView extends PolylineEdgeView {
    @inject(TYPES.IActionDispatcher)
    protected actionDispatcher: IActionDispatcher;

    protected override renderAdditionals(edge: GEdge, segments: Point[], context: RenderingContext): VNode[] {
        const p1 = segments[segments.length - 2];
        const p2 = segments[segments.length - 1];
        const arrowEdgeView: any = (
            <path
                class-sprotty-edge={true}
                d='M 10,-4 L 0,0 L 10,4'
                transform={`rotate(${angle(p2, p1)} ${p2.x} ${p2.y}) translate(${p2.x} ${p2.y})`}
            />
        );

        return [arrowEdgeView];
    }

    override render(edge: GEdge, context: RenderingContext): VNode {
        const vnode = super.render(edge, context);

        if (vnode && this.shouldAddDoubleClickHandler()) {
            vnode.data = vnode.data || {};
            vnode.data.attrs = vnode.data.attrs || {};
            vnode.data.attrs['data-edge'] = 'true';

            vnode.data.on = vnode.data.on || {};

            vnode.data.on.dblclick = (event: MouseEvent) => {
                event.stopPropagation();
                event.preventDefault();

                this.actionDispatcher?.dispatch(
                    SetUIExtensionVisibilityAction.create({
                        extensionId: EcoreReferenceEditor.ID,
                        visible: true,
                        contextElementsId: [edge.id]
                    })
                );
            };
        }

        return vnode!;
    }

    protected shouldAddDoubleClickHandler(): boolean {
        return true;
    }
}

@injectable()
export class BidirectionalEdgeView extends ArrowEdgeView {
    protected override renderAdditionals(edge: GEdge, segments: Point[], context: RenderingContext): VNode[] {
        const source1 = segments[0];
        const source2 = segments[1];
        const target1 = segments[segments.length - 2];
        const target2 = segments[segments.length - 1];
        const target: any = (
            <path
                class-sprotty-edge={true}
                d='M 10,-4 L 0,0 L 10,4'
                transform={`rotate(${angle(target2, target1)} ${target2.x} ${target2.y}) translate(${target2.x} ${target2.y})`}
            />
        );
        const source: any = (
            <path
                class-sprotty-edge={true}
                d='M 10,-4 L 0,0 L 10,4'
                transform={`rotate(${angle(source1, source2)} ${source1.x} ${source1.y}) translate(${source1.x} ${source1.y})`}
            />
        );

        return [target, source];
    }
}

@injectable()
export class InheritanceEdgeView extends ArrowEdgeView {
    protected override renderAdditionals(edge: GEdge, segments: Point[], context: RenderingContext): VNode[] {
        const p1 = segments[segments.length - 2];
        const p2 = segments[segments.length - 1];
        const inheritanceEdgeView: any = (
            <path
                class-sprotty-edge={true}
                class-triangle={true}
                d='M 10,-8 L 0,0 L 10,8 Z'
                class-inheritance={true}
                transform={`rotate(${angle(p2, p1)} ${p2.x} ${p2.y}) translate(${p2.x} ${p2.y})`}
            />
        );
        return [inheritanceEdgeView];
    }

    protected override shouldAddDoubleClickHandler(): boolean {
        return false;
    }
}

@injectable()
abstract class DiamondEdgeView extends PolylineEdgeView {
    protected override renderAdditionals(edge: GEdge, segments: Point[], context: RenderingContext): VNode[] {
        const p1 = segments[0];
        const p2 = segments[1];
        const r = 6;
        const rhombStr = 'M 0,0 l' + r + ',' + r / 2 + ' l' + r + ',-' + r / 2 + ' l-' + r + ',-' + r / 2 + ' l-' + r + ',' + r / 2 + ' Z';
        const firstEdgeAngle = angle(p1, p2);
        const diamondEdgeView: any = (
            <path
                class-sprotty-edge={true}
                class-diamond={true}
                class-composition={this.isComposition()}
                d={rhombStr}
                transform={`rotate(${firstEdgeAngle} ${p1.x} ${p1.y}) translate(${p1.x} ${p1.y})`}
            />
        );
        return [diamondEdgeView];
    }
    protected isComposition(): boolean {
        return false;
    }
    protected isAggregation(): boolean {
        return false;
    }
}

@injectable()
export class CompositionEdgeView extends DiamondEdgeView {
    protected override isComposition(): boolean {
        return true;
    }
}

@injectable()
export class AggregationEdgeView extends DiamondEdgeView {
    protected override isAggregation(): boolean {
        return true;
    }
}

@injectable()
export class XmiRootCompositionEdgeView extends PolylineEdgeView {
    protected override renderAdditionals(edge: GEdge, segments: Point[], context: RenderingContext): VNode[] {
        const r = 6;
        const rhombStr = 'M 0,0 l' + r + ',' + r / 2 + ' l' + r + ',-' + r / 2 + ' l-' + r + ',-' + r / 2 + ' l-' + r + ',' + r / 2 + ' Z';

        const sourceNode = edge.source;
        const targetNode = edge.target;
        const sourceIsRoot = sourceNode?.type === HenshinTypes.ROOT_NODE;
        const targetIsRoot = targetNode?.type === HenshinTypes.ROOT_NODE;

        const diamonds: VNode[] = [];

        if (sourceIsRoot && segments.length >= 2) {
            const p1 = segments[0];
            const p2 = segments[1];
            const firstEdgeAngle = angle(p1, p2);
            diamonds.push(
                <path
                    class-sprotty-edge={true}
                    class-diamond={true}
                    class-composition={true}
                    d={rhombStr}
                    transform={`rotate(${firstEdgeAngle} ${p1.x} ${p1.y}) translate(${p1.x} ${p1.y})`}
                />
            );
        }

        if (targetIsRoot && segments.length >= 2) {
            const p1 = segments[segments.length - 2];
            const p2 = segments[segments.length - 1];
            const lastEdgeAngle = angle(p2, p1);
            diamonds.push(
                <path
                    class-sprotty-edge={true}
                    class-diamond={true}
                    class-composition={true}
                    d={rhombStr}
                    transform={`rotate(${lastEdgeAngle} ${p2.x} ${p2.y}) translate(${p2.x} ${p2.y})`}
                />
            );
        }

        return diamonds;
    }
}

@injectable()
export class LabelNodeView extends GLabelView {
    override render(labelNode: Readonly<GLabelNode>, context: RenderingContext): VNode {
        let image;
        if (labelNode.imageName) {
            image = require('../../images/' + labelNode.imageName);
        }

        const vnode: any = (
            <g class-selected={labelNode.selected} class-mouseover={labelNode.hoverFeedback} class-sprotty-label-node={true}>
                {!!image && <image class-sprotty-icon={true} href={image} y={-5} width={13} height={8}></image>}
                <text class-sprotty-label={true} x={image ? 20 : 0}>
                    {labelNode.text}
                </text>
            </g>
        );

        const subType = getSubType(labelNode);
        if (subType) {
            setAttr(vnode, 'class', subType);
        }
        return vnode;
    }
}

@injectable()
export class EnumLiteralNodeView extends GLabelView {
    @inject(TYPES.IActionDispatcher)
    protected actionDispatcher: IActionDispatcher;

    override render(labelNode: Readonly<GLabelNode>, context: RenderingContext): VNode {
        let image;
        if (labelNode.imageName) {
            image = require('../../images/' + labelNode.imageName);
        }

        const vnode: any = (
            <g class-selected={labelNode.selected} class-mouseover={labelNode.hoverFeedback} class-sprotty-label-node={true}>
                {!!image && <image class-sprotty-icon={true} href={image} y={-5} width={13} height={8}></image>}
                <text class-sprotty-label={true} x={image ? 20 : 0}>
                    {labelNode.text}
                </text>
            </g>
        );

        const subType = getSubType(labelNode);
        if (subType) {
            setAttr(vnode, 'class', subType);
        }

        if (vnode) {
            vnode.data = vnode.data || {};
            vnode.data.on = vnode.data.on || {};

            vnode.data.on.dblclick = (event: MouseEvent) => {
                event.stopPropagation();
                event.preventDefault();

                if (labelNode.parent && labelNode.parent instanceof GCompartment) {
                    this.actionDispatcher.dispatch(
                        SetUIExtensionVisibilityAction.create({
                            extensionId: EcoreEnumEditor.ID,
                            visible: true,
                            contextElementsId: [labelNode.parent.id]
                        })
                    );
                }
            };
        }

        return vnode;
    }
}

@injectable()
export class LabelNodeWithOccurrenceView extends GLabelView {
    @inject(TYPES.IActionDispatcher)
    protected actionDispatcher: IActionDispatcher;

    override render(labelNode: Readonly<GLabelNode>, context: RenderingContext): VNode {
        let image;
        if (labelNode.imageName) {
            image = require('../../images/' + labelNode.imageName);
        }

        const isOperation = labelNode.imageName === 'EOperation.svg';

        let exceptionsString = undefined;

        const imageWidth = 8;
        const imageMargin = 3;
        const imageHeight = isOperation ? 6 : 5;
        const imageY = isOperation ? -4 : -3;
        const labelTextX = image ? imageWidth + imageMargin : 0;

        const vnode: any = (
            <g class-selected={labelNode.selected} class-mouseover={labelNode.hoverFeedback} class-sprotty-label-node={true} width={100}>
                {!!image && <image class-sprotty-icon={true} href={image} y={imageY} x={0} width={imageWidth} height={imageHeight}></image>}
                {/* {!!occurrenceString && (
                    <text class-sprotty-label={true} class-occurrence={true} x={occurrenceX} y={8}>
                        {occurrenceString}
                    </text>
                )} }*/}
                <text class-sprotty-label={true} x={labelTextX}>{`${labelNode.text}${isOperation && exceptionsString ? ' *' : ''}`}</text>
                {isOperation && exceptionsString && <title>{exceptionsString}</title>}
            </g>
        );

        const subType = getSubType(labelNode);
        if (subType) {
            setAttr(vnode, 'class', subType);
        }

        if (vnode) {
            vnode.data = vnode.data || {};
            vnode.data.attrs = vnode.data.attrs || {};
            vnode.data.attrs['data-attribute-label'] = 'true';

            vnode.data.on = vnode.data.on || {};

            vnode.data.on.dblclick = (event: MouseEvent) => {
                event.stopPropagation();
                event.preventDefault();
                if (isOperation) {
                    this.actionDispatcher.dispatch(
                        SetUIExtensionVisibilityAction.create({
                            extensionId: EcoreOperationEditor.ID,
                            visible: true,
                            contextElementsId: [labelNode.id]
                        })
                    );
                } else {
                    this.actionDispatcher.dispatch(
                        SetUIExtensionVisibilityAction.create({
                            extensionId: EcoreAttributeEditor.ID,
                            visible: true,
                            contextElementsId: [labelNode.id]
                        })
                    );
                }
            };
        }

        return vnode;
    }
}

export function angle(x0: Point, x1: Point): number {
    return toDegrees(Math.atan2(x1.y - x0.y, x1.x - x0.x));
}

@injectable()
export class EdgeLabelView extends GLabelView {
    @inject(TYPES.IActionDispatcher)
    protected actionDispatcher: IActionDispatcher;

    override render(labelNode: Readonly<GLabelNode>, context: RenderingContext): VNode | undefined {
        const vnode = super.render(labelNode, context);

        if (vnode) {
            vnode.data = vnode.data || {};
            vnode.data.attrs = vnode.data.attrs || {};
            vnode.data.attrs['data-edge-label'] = 'true';

            vnode.data.on = vnode.data.on || {};

            vnode.data.on.dblclick = (event: MouseEvent) => {
                event.stopPropagation();
                event.preventDefault();

                this.actionDispatcher?.dispatch(
                    SetUIExtensionVisibilityAction.create({
                        extensionId: EcoreReferenceEditor.ID,
                        visible: true,
                        contextElementsId: [labelNode.id]
                    })
                );
            };
        }

        return vnode;
    }
}

@injectable()
export class TopBorderCompartmentView implements IView {
    @inject(TYPES.IActionDispatcher)
    protected actionDispatcher: IActionDispatcher;

    render(compartment: Readonly<SCompartmentImpl>, context: RenderingContext, args?: IViewArgs): VNode | undefined {
        const parent = compartment.parent as SNodeImpl;
        const height = compartment.bounds.height > 18 ? compartment.bounds.height : 18;
        let lineX1 = 0;
        let lineX2 = parent.bounds.width;

        if (
            (compartment.cssClasses && compartment.cssClasses.includes('rule-composition')) ||
            (compartment.children.length > 0 && compartment.parent.children[1].children.length > 0)
        ) {
            lineX1 = -5;
            lineX2 = parent.bounds.width - 5;
        }
        const vnode = (
            <g class-sprotty-comp='{true}'>
                <line x1={lineX1} y1={0} x2={lineX2} y2={0} />
                <rect
                    x={0}
                    y={0}
                    width={Math.max(0, parent.bounds.width)}
                    height={height}
                    fill='transparent'
                    style={{ strokeWidth: '0', cursor: 'pointer' }}
                />
                {context.renderChildren(compartment)}
            </g>
        );

        const subType = getSubType(compartment);
        if (subType) setAttr(vnode, 'class', subType);

        this.attachDoubleClickHandler(vnode, compartment);

        return vnode;
    }

    attachDoubleClickHandler(vnode: any, compartment: Readonly<SCompartmentImpl>) {
        if (vnode) {
            vnode.data = vnode.data || {};
            vnode.data.on = vnode.data.on || {};

            vnode.data.on.dblclick = (event: MouseEvent) => {
                event.stopPropagation();
                event.preventDefault();

                const editorId = this.determineEditorType(compartment);

                this.actionDispatcher.dispatch(
                    SetUIExtensionVisibilityAction.create({
                        extensionId: editorId,
                        visible: true,
                        contextElementsId: [compartment.id]
                    })
                );
            };
        }
    }

    protected determineEditorType(compartment: Readonly<SCompartmentImpl>): string {
        if (compartment.parent && 'type' in compartment.parent && (compartment.parent as any).type === HenshinTypes.ECORE_DATATYPE) {
            return EcoreDataTypeEditor.ID;
        }

        const hasOperations = compartment.children.some(child => 'type' in child && (child as any).type === HenshinTypes.ECORE_OPERATION);

        if (hasOperations) {
            return EcoreOperationEditor.ID;
        }

        const hasAttributes = compartment.children.some(child => 'type' in child && (child as any).type === HenshinTypes.ECORE_ATTRIBUTE);

        if (hasAttributes) {
            return EcoreAttributeEditor.ID;
        }

        const hasMethodLikeText = compartment.children.some(child => {
            if ('text' in child) {
                const text = (child as any).text;
                return text && typeof text === 'string' && text.includes('(') && text.includes(')');
            }
            return false;
        });

        if (hasMethodLikeText) {
            return EcoreOperationEditor.ID;
        }

        if (compartment.parent && 'children' in compartment.parent) {
            const siblings = (compartment.parent as any).children.filter((child: any) => child.type === HenshinTypes.ECORE_COMP_CONTENT);
            const compartmentIndex = siblings.indexOf(compartment);

            if (compartmentIndex === 1) {
                return EcoreOperationEditor.ID;
            }
        }

        return EcoreAttributeEditor.ID;
    }
}

@injectable()
export class RuleAttributeCompositionView extends TopBorderCompartmentView {
    override attachDoubleClickHandler(vnode: any, compartment: Readonly<SCompartmentImpl>) {
        if (vnode) {
            vnode.data = vnode.data || {};
            vnode.data.on = vnode.data.on || {};

            vnode.data.on.dblclick = (event: MouseEvent) => {
                event.stopPropagation();
                event.preventDefault();

                this.actionDispatcher.dispatch(
                    SetUIExtensionVisibilityAction.create({
                        extensionId: RuleParameterMappingEditor.ID,
                        visible: true,
                        contextElementsId: [compartment.id]
                    })
                );
            };
        }
    }
}

@injectable()
export class EnumTopBorderCompartmentView implements IView {
    @inject(TYPES.IActionDispatcher)
    protected actionDispatcher: IActionDispatcher;

    render(compartment: Readonly<SCompartmentImpl>, context: RenderingContext, args?: IViewArgs): VNode | undefined {
        const parent = compartment.parent as SNodeImpl;
        const height = compartment.bounds.height > 20 ? compartment.bounds.height : 20;
        let lineX1 = 0;
        let lineX2 = parent.bounds.width;
        if (compartment.children.length > 0) {
            lineX1 = -5;
            lineX2 = parent.bounds.width - 5;
        }

        const vnode = (
            <g class-sprotty-comp='{true}'>
                <line x1={lineX1} y1={0} x2={lineX2} y2={0} />
                <rect
                    x={0}
                    y={0}
                    width={Math.max(0, parent.bounds.width)}
                    height={height}
                    fill='transparent'
                    style={{ strokeWidth: '0', cursor: 'pointer' }}
                />
                {context.renderChildren(compartment)}
            </g>
        );

        const subType = getSubType(compartment);
        if (subType) setAttr(vnode, 'class', subType);

        if (vnode) {
            vnode.data = vnode.data || {};
            vnode.data.on = vnode.data.on || {};

            vnode.data.on.dblclick = (event: MouseEvent) => {
                event.stopPropagation();
                event.preventDefault();

                this.actionDispatcher.dispatch(
                    SetUIExtensionVisibilityAction.create({
                        extensionId: EcoreEnumEditor.ID,
                        visible: true,
                        contextElementsId: [compartment.id]
                    })
                );
            };
        }

        return vnode;
    }
}

@injectable()
export class DataTypeTopBorderCompartmentView implements IView {
    @inject(TYPES.IActionDispatcher)
    protected actionDispatcher: IActionDispatcher;

    render(compartment: Readonly<SCompartmentImpl>, context: RenderingContext, args?: IViewArgs): VNode | undefined {
        const parent = compartment.parent as SNodeImpl;
        const height = compartment.bounds.height > 20 ? compartment.bounds.height : 20;
        let lineX1 = 0;
        let lineX2 = parent.bounds.width;
        if (compartment.children.length > 0) {
            lineX1 = -5;
            lineX2 = parent.bounds.width - 5;
        }

        const vnode = (
            <g class-sprotty-comp='{true}'>
                <line x1={lineX1} y1={0} x2={lineX2} y2={0} />
                <rect
                    x={0}
                    y={0}
                    width={Math.max(0, parent.bounds.width)}
                    height={height}
                    fill='transparent'
                    style={{ strokeWidth: '0', cursor: 'pointer' }}
                />
                {context.renderChildren(compartment)}
            </g>
        );

        const subType = getSubType(compartment);
        if (subType) setAttr(vnode, 'class', subType);

        if (vnode) {
            vnode.data = vnode.data || {};
            vnode.data.on = vnode.data.on || {};

            vnode.data.on.dblclick = (event: MouseEvent) => {
                event.stopPropagation();
                event.preventDefault();

                this.actionDispatcher.dispatch(
                    SetUIExtensionVisibilityAction.create({
                        extensionId: EcoreDataTypeEditor.ID,
                        visible: true,
                        contextElementsId: [compartment.id]
                    })
                );
            };
        }

        return vnode;
    }
}

@injectable()
export class DataTypeNodeView extends RoundedCornerNodeView {
    @inject(TYPES.IActionDispatcher)
    protected actionDispatcher: IActionDispatcher;

    override render(node: LabeledNode, context: RenderingContext): VNode | undefined {
        const vnode = super.render(node, context);

        if (vnode) {
            vnode.data = vnode.data || {};
            vnode.data.on = vnode.data.on || {};

            vnode.data.on.dblclick = (event: MouseEvent) => {
                event.stopPropagation();
                event.preventDefault();

                this.actionDispatcher.dispatch(
                    SetUIExtensionVisibilityAction.create({
                        extensionId: EcoreDataTypeEditor.ID,
                        visible: true,
                        contextElementsId: [node.id]
                    })
                );
            };
        }

        return vnode;
    }
}

@injectable()
export class RuleArrowEdge extends PolylineEdgeView {
    protected override renderAdditionals(edge: GEdge, segments: Point[], context: RenderingContext): VNode[] {
        const endPrev = segments[segments.length - 2];
        const end = segments[segments.length - 1];
        const arrow = (
            <path
                d='M 7,-3 L 0,0 L 7,3'
                class-filled-arrow={true}
                fill='none'
                transform={`rotate(${angle(end, endPrev)} ${end.x} ${end.y}) translate(${end.x} ${end.y})`}
            />
        );
        return [arrow];
    }
}

@injectable()
export class RuleRootEdge extends RuleArrowEdge {
    protected override renderAdditionals(edge: GEdge, segments: Point[], context: RenderingContext): VNode[] {
        const start = segments[0];
        const next = segments[1];

        const r = 6;
        const diamondPath = `M 0,0 l${r},${r / 2} l${r},-${r / 2} l-${r},-${r / 2} l-${r},${r / 2} Z`;
        const diamond = (
            <path
                class-diamond={true}
                d={diamondPath}
                transform={`rotate(${angle(start, next)} ${start.x} ${start.y}) translate(${start.x} ${start.y})`}
            />
        );

        return [diamond, super.renderAdditionals(edge, segments, context)];
    }
}

@injectable()
export class GMultiNodeView extends RoundedCornerNodeView {
    override render(node: LabeledNode, context: RenderingContext): VNode | undefined {
        const cornerRadius = CornerRadius.from(node);
        if (!cornerRadius) {
            return this.renderWithoutRadius(node, context);
        }

        const wrapper = new RoundedCornerWrapper(node, cornerRadius);

        const belowWrapper = new RoundedCornerWrapper(node, cornerRadius);

        return (
            <g class-node={true}>
                <defs>
                    <clipPath id={toClipPathId(node)}>
                        <path d={this.renderPath(wrapper, context, this.getClipPathInsets() || 0)} />
                    </clipPath>
                    <clipPath id={toClipPathId(node) + '_below'}>
                        <path d={this.renderPath(belowWrapper, context, this.getClipPathInsets() || 0)} />
                    </clipPath>
                </defs>
                <g transform='translate(3, 3)'>{this.renderPathNode(belowWrapper, context)}</g>
                {this.renderPathNode(wrapper, context)}
                {context.renderChildren(node)}
            </g>
        );
    }
}

/**
 * A compartment view specifically for Ecore operations that shows the operation editor on double-click
 */
@injectable()
export class OperationCompartmentView implements IView {
    @inject(TYPES.IActionDispatcher)
    protected actionDispatcher: IActionDispatcher;

    render(compartment: Readonly<SCompartmentImpl>, context: RenderingContext, args?: IViewArgs): VNode | undefined {
        const parent = compartment.parent as SNodeImpl;
        const height = compartment.bounds.height > 5 ? compartment.bounds.height : 5;
        let lineX1 = 0;
        let lineX2 = parent.bounds.width;

        if (compartment.children.length > 0) {
            lineX1 = -5;
            lineX2 = parent.bounds.width - 5;
        }

        const vnode = (
            <g class-sprotty-comp={true}>
                <line x1={lineX1} y1={0} x2={lineX2} y2={0} />
                <rect
                    x={0}
                    y={0}
                    width={Math.max(0, parent.bounds.width)}
                    height={height}
                    fill='transparent'
                    style={{ strokeWidth: '0', cursor: 'pointer' }}
                />
                {context.renderChildren(compartment)}
            </g>
        );

        const subType = getSubType(compartment);
        if (subType) setAttr(vnode, 'class', subType);

        if (vnode) {
            vnode.data = vnode.data || {};
            vnode.data.on = vnode.data.on || {};

            vnode.data.on.dblclick = (event: MouseEvent) => {
                event.stopPropagation();
                event.preventDefault();

                this.actionDispatcher.dispatch(
                    SetUIExtensionVisibilityAction.create({
                        extensionId: EcoreOperationEditor.ID,
                        visible: true,
                        contextElementsId: [compartment.id]
                    })
                );
            };
        }

        return vnode;
    }
}

@injectable()
export class RuleCommentNodeView extends RectangularNodeView {
    @inject(TYPES.IActionDispatcher)
    protected actionDispatcher: IActionDispatcher;

    override render(node: GNode, context: RenderingContext): VNode | undefined {
        const vnode = (
            <g class-node={true} class-rule-comment={true}>
                <rect
                    class-sprotty-node={true}
                    class-rule-comment={true}
                    x='0'
                    y='0'
                    rx='5'
                    ry='5'
                    width={Math.max(0, node.bounds.width)}
                    height={Math.max(0, node.bounds.height)}
                />
                {context.renderChildren(node)}
            </g>
        );

        if (vnode) {
            vnode.data = vnode.data || {};
            vnode.data.on = vnode.data.on || {};

            vnode.data.on.dblclick = (event: MouseEvent) => {
                event.stopPropagation();
                event.preventDefault();

                this.actionDispatcher?.dispatch(
                    SetUIExtensionVisibilityAction.create({
                        extensionId: 'rule-comment-editor',
                        visible: true,
                        contextElementsId: [node.id]
                    })
                );
            };
        }

        return vnode;
    }
}
