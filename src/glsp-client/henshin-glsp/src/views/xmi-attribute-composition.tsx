import { getSubType } from '@eclipse-glsp/client';
import { injectable } from 'inversify';
import { VNode } from 'snabbdom';
import { IView, IViewArgs, RenderingContext, SCompartmentImpl, setAttr, svg } from 'sprotty/lib';

const JSX = { createElement: svg };

@injectable()
export class XmiAttributeCompositionView implements IView {
    render(compartment: Readonly<SCompartmentImpl>, context: RenderingContext, args?: IViewArgs): VNode | undefined {
        const translate = `translate(${compartment.bounds.x}, ${compartment.bounds.y})`;
        const minHeight = 5;
        const vnode = (
            <g transform={translate} class-sprotty-comp='{true}'>
                {context.renderChildren(compartment)}
            </g>
        );
        const width = compartment.bounds.width;
        const nodeMargin = 5;
        const line = <line x1={-nodeMargin} y1={0} x2={width + nodeMargin} y2={0} stroke='var(--basic-stroke)' strokeWidth={1} />;
        vnode.children?.push(line);

        // Ensure minimum height by adding an invisible rectangle
        if (compartment.bounds.height < minHeight) {
            const minHeightRect = <rect x={0} y={0} width={Math.max(0, width)} height={minHeight} fill='transparent' />;
            vnode.children?.push(minHeightRect);
        }

        const subType = getSubType(compartment);
        if (subType) setAttr(vnode, 'class', subType);
        return vnode;
    }
}
