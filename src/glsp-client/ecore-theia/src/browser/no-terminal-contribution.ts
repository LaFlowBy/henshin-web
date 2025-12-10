import { injectable } from '@theia/core/shared/inversify';
import { TerminalFrontendContribution } from '@theia/terminal/lib/browser/terminal-frontend-contribution';
import { TaskFrontendContribution } from '@theia/task/lib/browser/task-frontend-contribution';

/**
 * No-op implementation of TerminalFrontendContribution to disable terminal functionality
 */
@injectable()
export class NoTerminalFrontendContribution extends TerminalFrontendContribution {
    override registerMenus(): void {
        // No-op: Don't register any terminal menus
    }

    override registerCommands(): void {
        // No-op: Don't register any terminal commands
    }
}

/**
 * No-op implementation of TaskFrontendContribution to disable task functionality
 */
@injectable()
export class NoTaskFrontendContribution extends TaskFrontendContribution {
    override registerMenus(): void {
        // No-op: Don't register any task menus
    }

    override registerCommands(): void {
        // No-op: Don't register any task commands
    }
}