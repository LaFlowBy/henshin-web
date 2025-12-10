import { Action, hasArrayProp, hasStringProp, Operation } from '@eclipse-glsp/client';

export interface RuleParameterMappingDto {
    attributeName: string;
    parameterName: string;
}

export interface ManageRuleParameterMappingsOperation extends Operation {
    kind: typeof ManageRuleParameterMappingsOperation.KIND;

    /**
     * Id of the rule node that should have its parameter mappings managed
     */
    nodeId: string;

    /**
     * The list of parameter mappings to set on the rule node
     */
    mappings: RuleParameterMappingDto[];
}

export namespace ManageRuleParameterMappingsOperation {
    export const KIND = 'manage-rule-parameter-mappings';

    export function is(object: any): object is ManageRuleParameterMappingsOperation {
        return Action.hasKind(object, KIND) && hasStringProp(object, 'nodeId') && hasArrayProp(object, 'mappings');
    }

    export function create(options: { nodeId: string; mappings: RuleParameterMappingDto[] }): ManageRuleParameterMappingsOperation {
        return {
            kind: KIND,
            isOperation: true,
            ...options
        };
    }
}
