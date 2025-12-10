import { Action, hasArrayProp, hasStringProp, Operation } from '@eclipse-glsp/client';

export interface EcoreEnumLiteralDto {
    name: string;
    value?: number;
    literal?: string;
}

export interface ManageEcoreEnumLiteralsOperation extends Operation {
    kind: typeof ManageEcoreEnumLiteralsOperation.KIND;

    /**
     * Id of the EEnum node that should have its literals managed
     */
    nodeId: string;

    /**
     * The list of enum literals to set on the EEnum
     */
    literals: EcoreEnumLiteralDto[];
}

export namespace ManageEcoreEnumLiteralsOperation {
    export const KIND = 'manage-ecore-enum-literals';

    export function is(object: any): object is ManageEcoreEnumLiteralsOperation {
        return Action.hasKind(object, KIND) && hasStringProp(object, 'nodeId') && hasArrayProp(object, 'literals');
    }

    export function create(options: { nodeId: string; literals: EcoreEnumLiteralDto[] }): ManageEcoreEnumLiteralsOperation {
        return {
            kind: KIND,
            isOperation: true,
            ...options
        };
    }
}
