import { Action, Args, hasStringProp, Operation } from '@eclipse-glsp/client';

export interface CreateInstanceFileOperation extends Operation {
    kind: typeof CreateInstanceFileOperation.KIND;
    folderPath: string;
    fileName: string;
    ecoreFilePath: string;
    args?: Args;
}

export namespace CreateInstanceFileOperation {
    export const KIND = 'create-instance-file';

    export function is(object: any): object is CreateInstanceFileOperation {
        return Action.hasKind(object, KIND) && 
               hasStringProp(object, 'folderPath') && 
               hasStringProp(object, 'fileName') &&
               hasStringProp(object, 'ecoreFilePath');
    }

    export function create(
        folderPath: string, 
        fileName: string, 
        ecoreFilePath: string, 
        options: { args?: Args } = {}
    ): CreateInstanceFileOperation {
        return {
            kind: KIND,
            isOperation: true,
            folderPath,
            fileName,
            ecoreFilePath,
            ...options
        };
    }
}