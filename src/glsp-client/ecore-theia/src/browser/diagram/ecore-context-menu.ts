import { GLSPCommandHandler, GLSPContextMenu } from '@eclipse-glsp/theia-integration';
import { CommandContribution, CommandRegistry, MenuContribution, MenuModelRegistry } from '@theia/core';
import { ApplicationShell } from '@theia/core/lib/browser';
import { inject, injectable } from '@theia/core/shared/inversify';
import { HenshinContextMenuService } from 'henshin-glsp/lib/services/henshin-delete-service';

export namespace EcoreEditingCommands {
    export const EDIT_PROPERTIES = 'glsp-henshin-edit-properties'; // Shared command for all editors
    export const DELETE_ELEMENT = 'glsp-henshin-delete-element'; // Shared command for all editors
}

@injectable()
export class EcoreEditCommandContribution implements CommandContribution {
    @inject(ApplicationShell) protected readonly shell: ApplicationShell;
    @inject(HenshinContextMenuService) protected readonly deleteService: HenshinContextMenuService;

    registerCommands(commands: CommandRegistry): void {
        commands.registerCommand(
            { id: EcoreEditingCommands.EDIT_PROPERTIES, label: 'Edit' },
            new GLSPCommandHandler(this.shell, {
                actions: context => this.deleteService.createEditPropertiesActionsFromGLSPContext(context, 'ecore'),
                isEnabled: context => this.deleteService.isEditPropertiesEnabledFromGLSPContext(context, 'ecore')
            })
        );

        commands.registerCommand(
            { id: EcoreEditingCommands.DELETE_ELEMENT, label: 'Delete' },
            new GLSPCommandHandler(this.shell, {
                actions: context => this.deleteService.createDeleteActionsFromGLSPContext(context, 'ecore'),
                isEnabled: context => this.deleteService.isDeleteEnabledFromGLSPContext(context, 'ecore')
            })
        );
    }
}

@injectable()
export class EcoreEditMenuContribution implements MenuContribution {
    static readonly EDIT = GLSPContextMenu.MENU_PATH.concat('edit');

    registerMenus(menus: MenuModelRegistry): void {
        menus.registerMenuAction(EcoreEditMenuContribution.EDIT, {
            commandId: EcoreEditingCommands.EDIT_PROPERTIES,
            label: 'Edit Properties',
            order: '0'
        });
        menus.registerMenuAction(EcoreEditMenuContribution.EDIT, {
            commandId: EcoreEditingCommands.DELETE_ELEMENT,
            label: 'Delete',
            order: '1'
        });
    }
}
