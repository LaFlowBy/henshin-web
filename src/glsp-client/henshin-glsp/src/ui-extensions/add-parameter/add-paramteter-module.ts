import { bindAsService, configureActionHandler, FeatureModule, TYPES } from '@eclipse-glsp/client';
import { OpenParameterFormActionHandler } from './add-parameter-action-handler';
import { OpenParameterFormAction } from '../../actions/open-parameter-action';
import { ParameterSelectorEditor } from './add-parameter-form';

export const addParameterModule = new FeatureModule(
    (bind, _unbind, isBound) => {
        bindAsService(bind, TYPES.IUIExtension, ParameterSelectorEditor);
        configureActionHandler({ bind, isBound }, OpenParameterFormAction.KIND, OpenParameterFormActionHandler);
    },
    { featureId: Symbol('addParameterModule') }
);
