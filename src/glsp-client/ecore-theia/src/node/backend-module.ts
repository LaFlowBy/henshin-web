import { ContainerModule } from '@theia/core/shared/inversify';
import { BackendApplicationContribution } from '@theia/core/lib/node';
import { RestrictedFileUploadBackendService } from './restricted-file-upload-backend-service';

export default new ContainerModule(bind => {
    bind(RestrictedFileUploadBackendService).toSelf().inSingletonScope();
    bind(BackendApplicationContribution).toService(RestrictedFileUploadBackendService);
});