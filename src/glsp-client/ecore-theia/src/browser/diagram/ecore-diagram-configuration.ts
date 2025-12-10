import { ContainerConfiguration } from '@eclipse-glsp/client';
import { GLSPDiagramConfiguration } from '@eclipse-glsp/theia-integration/lib/browser';
import { Container, injectable } from '@theia/core/shared/inversify';
import { initializeHenshinDiagramContainer } from 'henshin-glsp';
import { EcoreLanguage } from '../../common/ecore-languages';

@injectable()
export class EcoreDiagramConfiguration extends GLSPDiagramConfiguration {
    readonly diagramType = EcoreLanguage.diagramType;

    override configureContainer(container: Container, ...containerConfiguration: ContainerConfiguration): void {
        initializeHenshinDiagramContainer(container, ...containerConfiguration);
    }
}
