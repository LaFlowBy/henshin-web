import { Action, Args, hasBooleanProp } from '@eclipse-glsp/client';

export interface SetShowRootNodeAction extends Action {
    kind: typeof SetShowRootNodeAction.KIND;

    showRootNode: boolean;
    /**
     * Additional arguments for customization.
     */
    args?: Args;
}

export namespace SetShowRootNodeAction {
    export const KIND = 'set-show-root-node';

    export function is(object: any): object is SetShowRootNodeAction {
        return Action.hasKind(object, KIND) && hasBooleanProp(object, 'showRootNode');
    }

    export function create(showRootNode: boolean, options: { args?: Args } = {}): SetShowRootNodeAction {
        return {
            kind: KIND,
            showRootNode,
            ...options
        };
    }
}
