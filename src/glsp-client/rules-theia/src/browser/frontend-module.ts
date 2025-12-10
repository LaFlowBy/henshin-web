import { ContainerContext, DiagramConfiguration, GLSPTheiaFrontendModule } from '@eclipse-glsp/theia-integration';
import { RuleLanguage } from '../common/rule-languages';
import { RuleDiagramConfiguration } from './diagram/rule-diagram-configuration';
import { FileNavigatorTree } from '@theia/navigator/lib/browser/navigator-tree';
import { FileNavigatorWidget } from '@theia/navigator/lib/browser/navigator-widget';
import { HenshinNavigatorTree } from './henshin-navigator/henshin-navigator-tree';
import { FileNavigatorModel } from '@theia/navigator/lib/browser/navigator-model';
import { NavigatorDecoratorService } from '@theia/navigator/lib/browser/navigator-decorator-service';
import { FILE_NAVIGATOR_PROPS } from '@theia/navigator/lib/browser/navigator-container';
import { createFileTreeContainer } from '@theia/filesystem/lib/browser';
import { Container, interfaces } from '@theia/core/shared/inversify';
import { CommandContribution, MenuContribution } from '@theia/core';
import { GLSPServiceAccessor } from './services/glsp-service-accessor';
import { ProjectCreationService } from './services/project-creation-service';
import { InstanceFileCreationService } from './services/instance-file-creation-service';
import { HenshinNavigatorModel } from './henshin-navigator/henshin-navigator-model';
import { HenshinNavigatorWidget } from './henshin-navigator/henshin-navigator-widget';
import { HenshinNavigatorCommandContribution, HenshinNavigatorMenuContribution } from './navigator/henshin-navigator-menu-contribution';

export class RuleTheiaFrontendModule extends GLSPTheiaFrontendModule {
    readonly diagramLanguage = RuleLanguage;

    bindDiagramConfiguration(context: ContainerContext): void {
        context.bind(DiagramConfiguration).to(RuleDiagramConfiguration);
    }

    override configure(context: ContainerContext): void {
        super.configure(context);
        
        context.bind(GLSPServiceAccessor).toSelf().inSingletonScope();
        context.bind(InstanceFileCreationService).toSelf().inSingletonScope();
        context.bind(ProjectCreationService).toSelf().inSingletonScope();
        context.rebind(FileNavigatorWidget).toDynamicValue(ctx => reCreateFileNavigatorWidget(ctx.container));
        
        // Register command and menu contributions for navigator context menu
        context.bind(CommandContribution).to(HenshinNavigatorCommandContribution);
        context.bind(MenuContribution).to(HenshinNavigatorMenuContribution);
    }
}

export function createCFileNavigatorContainer(parent: interfaces.Container): Container {
    const child = createFileTreeContainer(parent, {
        tree: HenshinNavigatorTree,
        model: HenshinNavigatorModel,
        widget: HenshinNavigatorWidget,
        decoratorService: NavigatorDecoratorService,
        props: FILE_NAVIGATOR_PROPS
    });

    // Bind the GLSP service accessor in the navigator container
    if (!child.isBound(GLSPServiceAccessor)) {
        child.bind(GLSPServiceAccessor).toSelf().inSingletonScope();
    }

    // Bind the project creation service
    if (!child.isBound(ProjectCreationService)) {
        child.bind(ProjectCreationService).toSelf().inSingletonScope();
    }

    // Bind the instance file creation service
    if (!child.isBound(InstanceFileCreationService)) {
        child.bind(InstanceFileCreationService).toSelf().inSingletonScope();
    }

    return child;
}

export function reCreateFileNavigatorWidget(parent: interfaces.Container): FileNavigatorWidget {
    const child = createCFileNavigatorContainer(parent);
    child.bind(FileNavigatorTree).toService(HenshinNavigatorTree);
    child.bind(FileNavigatorModel).toService(HenshinNavigatorModel);
    child.bind(FileNavigatorWidget).toService(HenshinNavigatorWidget);
    return child.get(FileNavigatorWidget);
}

export default new RuleTheiaFrontendModule();
