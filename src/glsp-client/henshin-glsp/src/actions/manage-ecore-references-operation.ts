import { Action, hasObjectProp, Operation } from '@eclipse-glsp/client';

export interface EcoreReferenceDto {
    name: string;
    referenceId: string;
    sourceId: string;
    targetId: string;
    isContainment: boolean;
    lowerBound: number;
    upperBound: number;
    oppositeName?: string;
    oppositeLowerBound?: number;
    oppositeUpperBound?: number;
    oppositeIsContainment?: boolean;
}

export interface ManageEcoreReferencesOperation extends Operation {
    kind: typeof ManageEcoreReferencesOperation.KIND;

    reference: EcoreReferenceDto;
}

export namespace ManageEcoreReferencesOperation {
    export const KIND = 'manage-ecore-reference';

    export function is(object: any): object is ManageEcoreReferencesOperation {
        return Action.hasKind(object, KIND) && hasObjectProp(object, 'reference');
    }

    export function create(reference: EcoreReferenceDto): ManageEcoreReferencesOperation {
        return {
            kind: KIND,
            isOperation: true,
            reference
        };
    }
}
