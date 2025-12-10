import { Action, Args, hasArrayProp, hasStringProp, ResponseAction } from '@eclipse-glsp/client';

export interface GetParametersOfRuleResponseAction extends ResponseAction {
    kind: typeof GetParametersOfRuleResponseAction.KIND;

    ruleName: string;

    parameters: ParameterDto[];

    args?: Args;
}

export interface ParameterDto {
    name: string;
    typeName: string;
    kind: string;
}

export namespace GetParametersOfRuleResponseAction {
    export const KIND = 'get-rule-parameter';

    export function is(object: any): object is GetParametersOfRuleResponseAction {
        return Action.hasKind(object, KIND) && hasStringProp(object, 'ruleName') && hasArrayProp(object, 'parameterNames');
    }

    export function create(
        responseId: string,
        ruleName: string,
        parameterNames: ParameterDto[],
        options: { args?: Args } = {}
    ): GetParametersOfRuleResponseAction {
        return {
            kind: KIND,
            responseId,
            ruleName,
            parameters: parameterNames,
            ...options
        };
    }
}
