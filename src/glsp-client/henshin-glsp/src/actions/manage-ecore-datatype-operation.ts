import { Action, hasObjectProp, hasStringProp, Operation } from '@eclipse-glsp/client';

export interface EcoreDataTypeDto {
    name: string;
    instanceClassName?: string;
    instanceTypeName?: string;
    serializable?: boolean;
}

export interface ManageEcoreDataTypeOperation extends Operation {
    kind: typeof ManageEcoreDataTypeOperation.KIND;

    /**
     * Id of the EDataType element that should have its properties managed
     */
    elementId: string;

    /**
     * The data type properties to set on the EDataType
     */
    properties: EcoreDataTypeDto;
}

export namespace ManageEcoreDataTypeOperation {
    export const KIND = 'manage-ecore-datatype';

    export function is(object: any): object is ManageEcoreDataTypeOperation {
        return Action.hasKind(object, KIND) && hasStringProp(object, 'elementId') && hasObjectProp(object, 'properties');
    }

    export function create(options: { elementId: string; properties: EcoreDataTypeDto }): ManageEcoreDataTypeOperation {
        return {
            kind: KIND,
            isOperation: true,
            ...options
        };
    }
}
