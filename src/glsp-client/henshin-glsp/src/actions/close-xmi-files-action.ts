import { Action } from '@eclipse-glsp/client';

export interface CloseXmiFilesAction extends Action {
    kind: typeof CloseXmiFilesAction.KIND;
}

export namespace CloseXmiFilesAction {
    export const KIND = 'closeXmiFiles';

    export function is(object: any): object is CloseXmiFilesAction {
        return Action.hasKind(object, KIND);
    }

    export function create(): CloseXmiFilesAction {
        return {
            kind: KIND
        };
    }
}