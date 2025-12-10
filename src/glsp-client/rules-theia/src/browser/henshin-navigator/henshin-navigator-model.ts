import { injectable } from '@theia/core/shared/inversify';
import { FileNavigatorModel } from '@theia/navigator/lib/browser/navigator-model';
import { open, TreeNode, ExpandableTreeNode } from '@theia/core/lib/browser';
import { HenshinRootNode, HenshinRuleNode } from './henshin-navigator-nodes';

@injectable()
export class HenshinNavigatorModel extends FileNavigatorModel {
    protected override async doOpenNode(node: TreeNode): Promise<void> {
        if (HenshinRuleNode.is(node)) {
            open(this.openerService, node.parent.uri);
        } else if (HenshinRootNode.is(node)) {
            // For .henshin files, open the file when clicked
            open(this.openerService, node.uri);
        } else {
            super.doOpenNode(node);
        }
    }

    override async toggleNodeExpansion(raw?: Readonly<ExpandableTreeNode>): Promise<void> {
        if (raw && HenshinRootNode.is(raw)) {
            // If the node is being expanded and has no children, load the rules
            if (!raw.expanded && raw.children.length === 0) {
                const tree = this.tree as any;
                if (tree.loadHenshinRules) {
                    await tree.loadHenshinRules(raw);
                }
            }
            // Handle expansion for HenshinRootNode
            await super.toggleNodeExpansion(raw);
        } else {
            await super.toggleNodeExpansion(raw);
        }
    }
}
