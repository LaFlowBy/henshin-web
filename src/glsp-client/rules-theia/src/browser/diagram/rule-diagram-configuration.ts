import { ContainerConfiguration } from '@eclipse-glsp/client';
import { GLSPDiagramConfiguration } from '@eclipse-glsp/theia-integration/lib/browser';
import { Container, injectable } from '@theia/core/shared/inversify';
import { initializeHenshinDiagramContainer } from 'henshin-glsp';
import { RuleLanguage } from '../../common/rule-languages';

@injectable()
export class RuleDiagramConfiguration extends GLSPDiagramConfiguration {
    readonly diagramType = RuleLanguage.diagramType;

    override configureContainer(container: Container, ...containerConfiguration: ContainerConfiguration): void {
        initializeHenshinDiagramContainer(container, ...containerConfiguration);
    }
}
