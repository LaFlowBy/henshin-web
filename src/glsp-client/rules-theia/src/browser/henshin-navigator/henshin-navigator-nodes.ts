import { hasArrayProp, hasBooleanProp, hasStringProp } from '@eclipse-glsp/client';
import { CompositeTreeNode, SelectableTreeNode, ExpandableTreeNode } from '@theia/core/lib/browser';
import { FileStatNode } from '@theia/filesystem/lib/browser/file-tree'; // Add this import

export interface HenshinRootNode extends CompositeTreeNode, FileStatNode, ExpandableTreeNode {
    children: HenshinRuleNode[];
    readonly empty: boolean;
}

export namespace HenshinRootNode {
    export function is(node: unknown): node is HenshinRootNode {
        return (
            CompositeTreeNode.is(node) &&
            hasArrayProp(node, 'children') &&
            hasBooleanProp(node, 'empty') &&
            (node as any).id &&
            (node as any).id.endsWith('.henshin')
        );
    }
}

export interface HenshinRuleNode extends SelectableTreeNode {
    readonly ruleName: string;
    readonly parent: HenshinRootNode;
    readonly isAddButton?: boolean;
}

export namespace HenshinRuleNode {
    export function is(node: unknown): node is HenshinRuleNode {
        return SelectableTreeNode.is(node) && hasStringProp(node, 'ruleName');
    }
}

export interface AddProjectNode extends SelectableTreeNode {
    readonly parent: CompositeTreeNode;
    readonly isAddProjectButton: boolean;
}

export namespace AddProjectNode {
    export function is(node: unknown): node is AddProjectNode {
        return SelectableTreeNode.is(node) && hasBooleanProp(node, 'isAddProjectButton');
    }
}
