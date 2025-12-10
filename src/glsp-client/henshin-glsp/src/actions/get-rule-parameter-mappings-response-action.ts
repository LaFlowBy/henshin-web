import { Action, Args, hasArrayProp, hasStringProp, ResponseAction } from '@eclipse-glsp/client';
import { RuleParameterMappingDto } from './manage-rule-parameter-mappings-operation';

export interface GetRuleParameterMappingsResponseAction extends ResponseAction {
    kind: typeof GetRuleParameterMappingsResponseAction.KIND;

    nodeId: string;
    mappings: RuleParameterMappingDto[];
    args?: Args;
}

export namespace GetRuleParameterMappingsResponseAction {
    export const KIND = 'get-rule-parameter-mappings';

    export function is(object: any): object is GetRuleParameterMappingsResponseAction {
        return Action.hasKind(object, KIND) && hasStringProp(object, 'nodeId') && hasArrayProp(object, 'mappings');
    }

    export function create(
        responseId: string,
        nodeId: string,
        mappings: RuleParameterMappingDto[],
        options: { args?: Args } = {}
    ): GetRuleParameterMappingsResponseAction {
        return {
            kind: KIND,
            responseId,
            nodeId,
            mappings,
            ...options
        };
    }
}
