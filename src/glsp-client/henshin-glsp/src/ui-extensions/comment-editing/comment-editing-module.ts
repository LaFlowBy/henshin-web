import { ContainerModule } from 'inversify';
import { TYPES } from '@eclipse-glsp/client';
import { RuleCommentEditor } from './rule-comment-editor';

export const commentEditingModule = new ContainerModule(bind => {
    bind(RuleCommentEditor).toSelf().inSingletonScope();
    bind(TYPES.IUIExtension).toService(RuleCommentEditor);
    bind(TYPES.IDiagramStartup).toService(RuleCommentEditor);
});