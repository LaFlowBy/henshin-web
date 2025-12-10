import { Operation } from '@eclipse-glsp/protocol';

export interface EditRuleCommentOperation extends Operation {
    kind: typeof EditRuleCommentOperation.KIND;
    elementId: string;
    newComment: string;
}

export namespace EditRuleCommentOperation {
    export const KIND = 'editRuleComment';

    export function create(options: { elementId: string; newComment: string }): EditRuleCommentOperation {
        return {
            kind: KIND,
            elementId: options.elementId,
            newComment: options.newComment,
            isOperation: true
        };
    }
}