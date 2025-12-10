import { Action, Args, hasArrayProp, hasStringProp, ResponseAction } from '@eclipse-glsp/client';

export interface RuleAttributeDto {
    name: string;
    type: string;
}

export interface GetRuleAttributesResponseAction extends ResponseAction {
    kind: typeof GetRuleAttributesResponseAction.KIND;

    nodeId: string;
    attributes: RuleAttributeDto[];
    args?: Args;
}

export namespace GetRuleAttributesResponseAction {
    export const KIND = 'get-rule-attributes';

    export function is(object: any): object is GetRuleAttributesResponseAction {
        return Action.hasKind(object, KIND) && hasStringProp(object, 'nodeId') && hasArrayProp(object, 'attributes');
    }

    export function create(
        responseId: string,
        nodeId: string,
        attributes: RuleAttributeDto[],
        options: { args?: Args } = {}
    ): GetRuleAttributesResponseAction {
        return {
            kind: KIND,
            responseId,
            nodeId,
            attributes,
            ...options
        };
    }
}
