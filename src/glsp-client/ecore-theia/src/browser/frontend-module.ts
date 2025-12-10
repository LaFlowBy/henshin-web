import { ContainerContext, DiagramConfiguration, GLSPTheiaFrontendModule } from '@eclipse-glsp/theia-integration';
import { CommandContribution, MenuContribution } from '@theia/core';
import { FrontendApplicationContribution } from '@theia/core/lib/browser';
import { TerminalFrontendContribution } from '@theia/terminal/lib/browser/terminal-frontend-contribution';
import { TaskFrontendContribution } from '@theia/task/lib/browser/task-frontend-contribution';
import { EcoreLanguage } from '../common/ecore-languages';
import { EcoreDiagramConfiguration } from './diagram/ecore-diagram-configuration';
import { EcoreEditCommandContribution, EcoreEditMenuContribution } from './diagram/ecore-context-menu';
import { NoTerminalFrontendContribution, NoTaskFrontendContribution } from './no-terminal-contribution';
import { FileUploadRestrictionService } from './services/file-upload-restriction-service';
import { RestrictedFileUploadService } from './services/restricted-file-upload-service';
import { RestrictedFileUploadContribution } from './services/restricted-file-upload-contribution';
import { HenshinContextMenuService } from 'henshin-glsp/lib/services/henshin-delete-service';

export class EcoreTheiaFrontendModule extends GLSPTheiaFrontendModule {
    readonly diagramLanguage = EcoreLanguage;

    bindDiagramConfiguration(context: ContainerContext): void {
        context.bind(DiagramConfiguration).to(EcoreDiagramConfiguration);
    }

    override configure(context: ContainerContext): void {
        super.configure(context);

        // Bind the delete service for diagram context menu
        context.bind(HenshinContextMenuService).toSelf().inSingletonScope();

        context.bind(CommandContribution).to(EcoreEditCommandContribution);
        context.bind(MenuContribution).to(EcoreEditMenuContribution);
        
        // Rebind terminal and task contributions to no-op implementations
        context.rebind(TerminalFrontendContribution).to(NoTerminalFrontendContribution).inSingletonScope();
        context.rebind(TaskFrontendContribution).to(NoTaskFrontendContribution).inSingletonScope();

        // Bind file upload restriction services
        context.bind(FileUploadRestrictionService).toSelf().inSingletonScope();
        context.bind(RestrictedFileUploadService).toSelf().inSingletonScope();
        
        // Bind the restricted file upload contribution as a frontend application contribution only
        context.bind(FrontendApplicationContribution).to(RestrictedFileUploadContribution).inSingletonScope();
    }
}

export default new EcoreTheiaFrontendModule();
