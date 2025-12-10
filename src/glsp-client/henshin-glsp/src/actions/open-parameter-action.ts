import { Action, Args, hasStringProp } from '@eclipse-glsp/client';

export interface OpenParameterFormAction extends Action {
    kind: typeof OpenParameterFormAction.KIND;

    ruleName: string;
    /**
     * Additional arguments for customization.
     */
    args?: Args;
}

export namespace OpenParameterFormAction {
    export const KIND = 'open-parameter-form';

    export function is(object: any): object is OpenParameterFormAction {
        return Action.hasKind(object, KIND) && hasStringProp(object, 'ruleName');
    }

    export function create(ruleName: string, options: { args?: Args } = {}): OpenParameterFormAction {
        return {
            kind: KIND,
            ruleName,
            ...options
        };
    }
}
