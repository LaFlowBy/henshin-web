import { Action, Args, hasStringProp, RequestAction } from '@eclipse-glsp/client';
import { GetEcoreAttributesResponseAction } from './get-ecore-attributes-response-action';

export interface GetEcoreAttributesAction extends RequestAction<GetEcoreAttributesResponseAction> {
    kind: typeof GetEcoreAttributesAction.KIND;

    /**
     * ID of the EClass node to get attributes for
     */
    nodeId: string;

    args?: Args;
}

export namespace GetEcoreAttributesAction {
    export const KIND = 'get-ecore-attributes';

    export function is(object: any): object is GetEcoreAttributesAction {
        return Action.hasKind(object, KIND) && hasStringProp(object, 'nodeId');
    }

    export function create(nodeId: string, options: { args?: Args } = {}): GetEcoreAttributesAction {
        return {
            kind: KIND,
            requestId: RequestAction.generateRequestId(),
            nodeId,
            ...options
        };
    }
}
