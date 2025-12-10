import { Action, Args, hasStringProp, Operation } from '@eclipse-glsp/client';

export interface CreateProjectOperation extends Operation {
    kind: typeof CreateProjectOperation.KIND;
    folderPath: string;
    projectName: string;
    args?: Args;
}

export namespace CreateProjectOperation {
    export const KIND = 'create-project';

    export function is(object: any): object is CreateProjectOperation {
        return Action.hasKind(object, KIND) && hasStringProp(object, 'folderPath') && hasStringProp(object, 'projectName');
    }

    export function create(folderPath: string, projectName: string, options: { args?: Args } = {}): CreateProjectOperation {
        return {
            kind: KIND,
            isOperation: true,
            folderPath,
            projectName,
            ...options
        };
    }
}
