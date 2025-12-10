import { ContainerContext, DiagramConfiguration, GLSPTheiaFrontendModule } from '@eclipse-glsp/theia-integration';
import { XmiLanguage } from '../common/xmi-languages';
import { XMIDiagramConfiguration } from './diagram/xmi-diagram-configuration';

export class XMITheiaFrontendModule extends GLSPTheiaFrontendModule {
    readonly diagramLanguage = XmiLanguage;

    bindDiagramConfiguration(context: ContainerContext): void {
        context.bind(DiagramConfiguration).to(XMIDiagramConfiguration);
    }
}

export default new XMITheiaFrontendModule();
