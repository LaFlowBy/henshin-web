import { configureActionHandler, FeatureModule } from '@eclipse-glsp/client';
import { CloseXmiFilesActionHandler } from './close-xmi-files-action-handler';
import { CloseXmiFilesAction } from '../actions/close-xmi-files-action';

export const closeXmiFilesModule = new FeatureModule(
    (bind, _unbind, isBound) => {
        configureActionHandler({ bind, isBound }, CloseXmiFilesAction.KIND, CloseXmiFilesActionHandler);
    },
    { featureId: Symbol('closeXmiFilesModule') }
);