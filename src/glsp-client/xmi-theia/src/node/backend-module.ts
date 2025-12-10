import { GLSPServerContribution } from '@eclipse-glsp/theia-integration/lib/node';
import { ContainerModule } from '@theia/core/shared/inversify';
import { HenshinWebGLSPServerContribution } from './glsp-server-contribution';

export default new ContainerModule(bind => {
    bind(HenshinWebGLSPServerContribution).toSelf().inSingletonScope();
    bind(GLSPServerContribution).toService(HenshinWebGLSPServerContribution);
});
