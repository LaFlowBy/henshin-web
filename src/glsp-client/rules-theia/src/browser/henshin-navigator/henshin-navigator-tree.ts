import { inject, injectable } from '@theia/core/shared/inversify';
import { TreeNode, CompositeTreeNode, OpenerService } from '@theia/core/lib/browser';
import { FileNavigatorTree } from '@theia/navigator/lib/browser/navigator-tree';
import { GLSPServiceAccessor } from '../services/glsp-service-accessor';
import { HenshinRootNode, HenshinRuleNode, AddProjectNode } from './henshin-navigator-nodes';
import { ListRulesAction } from 'henshin-glsp/lib/actions/list-rules-action';
import { GLSPDiagramManager } from '@eclipse-glsp/theia-integration';
import { DirNode } from '@theia/filesystem/lib/browser/file-tree';

@injectable()
export class HenshinNavigatorTree extends FileNavigatorTree {
    @inject(GLSPServiceAccessor)
    protected readonly glspServiceAccessor: GLSPServiceAccessor;

    @inject(OpenerService)
    protected readonly openerService: OpenerService;

    override async resolveChildren(parent: CompositeTreeNode): Promise<TreeNode[]> {
        // If the parent is a HenshinRootNode, return its children (rules and add button)
        if (HenshinRootNode.is(parent)) {
            // If children are empty, try to load them dynamically
            if (parent.children.length === 0) {
                await this.loadHenshinRules(parent);
            }
            return parent.children;
        }

        let children = await super.resolveChildren(parent);
        for (let index = 0; index < children.length; index++) {
            const child = children[index];
            if (isHenshinFileNode(child)) {
                const fileNode = mapToHenshinFileNode(child);
                // Don't load rules here anymore - load them on expansion
                children[index] = fileNode;
            }
            // // Remove all folders that start with a '.'
            // if (children[index].parent && children[index].id.split('/').pop()?.startsWith('.')) {
            //     children.splice(index, 1);
            //     index--;
            // }
        }

        // Check if current parent is a directory and if it's completely empty (no files at all)
        if (this.isDirectoryNode(parent) && (await this.isFolderCompletelyEmpty(parent))) {
            const addProjectNode = this.createAddProjectNode(parent);
            children.push(addProjectNode);
        }

        return children;
    }

    async loadHenshinRules(henshinRootNode: HenshinRootNode): Promise<void> {
        try {
            const ruleOpener = await this.openerService.getOpener(henshinRootNode.uri);
            const glspDiagramManager = ruleOpener as GLSPDiagramManager;
            const widget = await glspDiagramManager.getByUri(henshinRootNode.uri);

            const actionDispatcher = widget?.actionDispatcher;
            if (actionDispatcher) {
                try {
                    const response = await actionDispatcher.request(ListRulesAction.create());
                    // Clear existing children first
                    henshinRootNode.children = [];

                    // Add rule nodes
                    for (const ruleName of response.ruleNames) {
                        const ruleNode = createRuleNode(henshinRootNode, ruleName);
                        henshinRootNode.children.push(ruleNode);
                    }
                    henshinRootNode.children.push(createAddRuleNode(henshinRootNode));
                } catch (error) {
                    console.warn('Failed to get rules from GLSP server:', error);
                }
            } else {
                console.warn('No GLSP action dispatcher available for', henshinRootNode.uri);
            }
        } catch (error) {
            console.warn('Failed to load Henshin rules:', error);
        }
    }

    async refreshHenshinNode(henshinRootNode: HenshinRootNode): Promise<void> {
        await this.loadHenshinRules(henshinRootNode);
        this.fireChanged();
    }

    private isDirectoryNode(node: TreeNode): boolean {
        return DirNode.is(node);
    }

    private async isFolderCompletelyEmpty(parent: CompositeTreeNode): Promise<boolean> {
        if (!DirNode.is(parent)) {
            return false;
        }

        // Get the raw children without any filtering to check if folder is truly empty
        const rawChildren = await super.resolveChildren(parent);

        // Only show add project if there are absolutely no files (excluding hidden folders that start with '.')
        const visibleFiles = rawChildren.filter(child => !child.id.split('/').pop()?.startsWith('.'));

        return visibleFiles.length === 0;
    }

    private createAddProjectNode(parent: CompositeTreeNode): AddProjectNode {
        return {
            id: `${parent.id}::add-project`,
            parent,
            isAddProjectButton: true,
            selected: false
        } as AddProjectNode;
    }
}
export function isHenshinFileNode(node: TreeNode): boolean {
    return node.id.endsWith('.henshin');
}

export function mapToHenshinFileNode(node: TreeNode): HenshinRootNode {
    const originalNode = node as any;
    const henshinNode: HenshinRootNode = {
        ...originalNode,
        children: [],
        empty: false,
        expanded: false // Start collapsed by default
    };
    return henshinNode;
}

export function createAddRuleNode(parent: HenshinRootNode): HenshinRuleNode {
    return {
        id: `${parent.id}::add-rule`,
        parent,
        ruleName: '',
        isAddButton: true,
        selected: false
    } as HenshinRuleNode;
}

export function createRuleNode(parent: HenshinRootNode, ruleName: string): HenshinRuleNode {
    return {
        id: `${parent.id}::${ruleName}`,
        parent,
        ruleName: ruleName,
        isAddButton: false,
        selected: false
    } as HenshinRuleNode;
}
