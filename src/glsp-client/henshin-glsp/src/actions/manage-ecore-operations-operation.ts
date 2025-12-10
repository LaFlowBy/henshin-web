import { Action, hasArrayProp, hasStringProp, Operation } from '@eclipse-glsp/client';

export interface EcoreParameterDto {
    name: string;
    type: string;
    isMany: boolean;
}

export interface EcoreOperationDto {
    name: string;
    returnType: string;
    isReturnMany: boolean;
    parameters: EcoreParameterDto[];
    isAbstract: boolean;
    visibility: 'public' | 'private' | 'protected' | 'package';
}

export interface ManageEcoreOperationsOperation extends Operation {
    kind: typeof ManageEcoreOperationsOperation.KIND;

    /**
     * Id of the EClass node that should have its operations managed
     */
    nodeId: string;

    /**
     * The list of operations to set on the EClass
     */
    operations: EcoreOperationDto[];
}

export namespace ManageEcoreOperationsOperation {
    export const KIND = 'manage-ecore-operations';

    export function is(object: any): object is ManageEcoreOperationsOperation {
        return Action.hasKind(object, KIND) && hasStringProp(object, 'nodeId') && hasArrayProp(object, 'operations');
    }

    export function create(options: { nodeId: string; operations: EcoreOperationDto[] }): ManageEcoreOperationsOperation {
        return {
            kind: KIND,
            isOperation: true,
            ...options
        };
    }
}
