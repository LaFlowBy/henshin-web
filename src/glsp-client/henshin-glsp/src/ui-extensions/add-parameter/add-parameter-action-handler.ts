import { Action, IActionDispatcher, IActionHandler, ICommand, ILogger, SetUIExtensionVisibilityAction, TYPES } from '@eclipse-glsp/client';
import { inject, injectable } from 'inversify';
import { ParameterSelectorEditor } from './add-parameter-form';
import { OpenParameterFormAction } from '../../actions/open-parameter-action';

@injectable()
export class OpenParameterFormActionHandler implements IActionHandler {
    readonly notificationTimeout = 5000;

    @inject(TYPES.ILogger) protected logger: ILogger;
    @inject(TYPES.IActionDispatcher) protected dispatcher: IActionDispatcher;
    @inject(ParameterSelectorEditor) protected parameterEditor: ParameterSelectorEditor;

    handle(action: Action): ICommand | Action | void {
        if (OpenParameterFormAction.is(action)) {
            this.logger.info('OpenParameterFormActionHandler:', action.kind, action.ruleName);
            this.parameterEditor.setupContainer(action.ruleName);
            this.dispatcher.dispatch(SetUIExtensionVisibilityAction.create({ visible: true, extensionId: 'parameter-editor' }));
        }
    }
}
