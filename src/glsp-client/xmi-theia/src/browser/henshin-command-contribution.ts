import { CommandContribution, CommandRegistry } from '@theia/core';
import { injectable } from '@theia/core/shared/inversify';

// export const OpenParameterFormCommand: Command = {
//     id: 'open-rule-form.command',
//     label: 'Open Rule Form'
// };

@injectable()
export class HenshinCommandContribution implements CommandContribution {
    registerCommands(commands: CommandRegistry): void {
        // commands.registerCommand(OpenParameterFormCommand, {
        //     execute: async () => {
        //         this.actionDispatcher.dispatch(SetUIExtensionVisibilityAction.create({ visible: true, extensionId: ParameterEditor.ID }));
        //     }
        // });
    }
}
