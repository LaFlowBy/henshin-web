import { Action, Args, hasArrayProp, hasStringProp, ResponseAction } from '@eclipse-glsp/client';
import { EcoreAttributeDto } from './manage-ecore-attributes-operation';

export interface GetEcoreAttributesResponseAction extends ResponseAction {
    kind: typeof GetEcoreAttributesResponseAction.KIND;

    /**
     * ID of the EClass node
     */
    nodeId: string;

    /**
     * The attributes of the EClass
     */
    attributes: EcoreAttributeDto[];

    args?: Args;
}

export namespace GetEcoreAttributesResponseAction {
    export const KIND = 'get-ecore-attributes';

    export function is(object: any): object is GetEcoreAttributesResponseAction {
        return Action.hasKind(object, KIND) && hasStringProp(object, 'nodeId') && hasArrayProp(object, 'attributes');
    }

    export function create(
        responseId: string,
        nodeId: string,
        attributes: EcoreAttributeDto[],
        options: { args?: Args } = {}
    ): GetEcoreAttributesResponseAction {
        return {
            kind: KIND,
            responseId,
            nodeId,
            attributes,
            ...options
        };
    }
}
