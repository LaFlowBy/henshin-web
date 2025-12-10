import { ContainerConfiguration } from '@eclipse-glsp/client';
import { GLSPDiagramConfiguration } from '@eclipse-glsp/theia-integration/lib/browser';
import { Container, injectable } from '@theia/core/shared/inversify';
import { initializeHenshinDiagramContainer } from 'henshin-glsp';
import { XmiLanguage } from '../../common/xmi-languages';

@injectable()
export class XMIDiagramConfiguration extends GLSPDiagramConfiguration {
    readonly diagramType = XmiLanguage.diagramType;

    override configureContainer(container: Container, ...containerConfiguration: ContainerConfiguration): void {
        initializeHenshinDiagramContainer(container, ...containerConfiguration);
    }
}
