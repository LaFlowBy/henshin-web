import { Action, hasArrayProp, hasStringProp, Operation } from '@eclipse-glsp/client';

export interface EcoreAttributeDto {
    name: string;
    type: string;
    isMany: boolean;
    isRequired: boolean;
}

export interface ManageEcoreAttributesOperation extends Operation {
    kind: typeof ManageEcoreAttributesOperation.KIND;

    /**
     * Id of the EClass node that should have its attributes managed
     */
    nodeId: string;

    /**
     * The list of attributes to set on the EClass
     */
    attributes: EcoreAttributeDto[];
}

export namespace ManageEcoreAttributesOperation {
    export const KIND = 'manage-ecore-attributes';

    export function is(object: any): object is ManageEcoreAttributesOperation {
        return Action.hasKind(object, KIND) && hasStringProp(object, 'nodeId') && hasArrayProp(object, 'attributes');
    }

    export function create(options: { nodeId: string; attributes: EcoreAttributeDto[] }): ManageEcoreAttributesOperation {
        return {
            kind: KIND,
            isOperation: true,
            ...options
        };
    }
}
