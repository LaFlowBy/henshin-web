import { injectable, inject } from '@theia/core/shared/inversify';
import { CommandContribution, CommandRegistry, MenuContribution, MenuModelRegistry } from '@theia/core';
import { NAVIGATOR_CONTEXT_MENU } from '@theia/navigator/lib/browser/navigator-contribution';
import { UriAwareCommandHandler } from '@theia/core/lib/common/uri-command-handler';
import { URI } from '@theia/core';
import { QuickInputService } from '@theia/core/lib/browser';
import { InstanceFileCreationService } from '../services/instance-file-creation-service';
import { ProjectCreationService } from '../services/project-creation-service';
import { FileService } from '@theia/filesystem/lib/browser/file-service';
import { SelectionService } from '@theia/core/lib/common';

export namespace HenshinNavigatorCommands {
    export const CREATE_INSTANCE_FILE = 'henshin-navigator-create-instance-file';
    export const CREATE_PROJECT = 'henshin-navigator-create-project';
}

@injectable()
export class HenshinNavigatorCommandContribution implements CommandContribution {
    
    @inject(InstanceFileCreationService)
    protected readonly instanceFileCreationService: InstanceFileCreationService;

    @inject(ProjectCreationService)
    protected readonly projectCreationService: ProjectCreationService;

    @inject(QuickInputService)
    protected readonly quickInputService: QuickInputService;

    @inject(FileService)
    protected readonly fileService: FileService;

    @inject(SelectionService)
    protected readonly selectionService: SelectionService;

    registerCommands(commands: CommandRegistry): void {
        commands.registerCommand(
            { 
                id: HenshinNavigatorCommands.CREATE_INSTANCE_FILE, 
                label: 'Create Instance File',
            },
            new UriAwareCommandHandler<URI>(this.selectionService, {
                execute: (uri: URI) => this.executeCreateInstanceFile(uri)
            })
        );

        commands.registerCommand(
            { 
                id: HenshinNavigatorCommands.CREATE_PROJECT, 
                label: 'Create Henshin Project' 
            },
            new UriAwareCommandHandler<URI>(this.selectionService, {
                execute: (uri: URI) => this.executeCreateProject(uri),
                isEnabled: (uri: URI) => this.isFolder(uri)
            })
        );
    }

    private isFolder(uri: URI): boolean {
        const ext = uri.path.ext;
        console.log('ext',ext)
  
        if (ext.startsWith('.')) {
            return false;
        }

        return true;
    }

    private async executeCreateInstanceFile(uri: URI): Promise<void> {
        try {
            // Get the target directory path
            let targetFolderPath: string;
            let targetFolderName: string;
            const stat = await this.fileService.resolve(uri);
            
            if (stat.isDirectory) {
                targetFolderPath = uri.path.toString();
                targetFolderName = uri.path.name;
            } else {
                // If a file is selected, use its parent directory
                targetFolderPath = uri.parent.path.toString();
                targetFolderName = uri.parent.path.name;
            }

            // Look for .ecore files in the target directory
            const targetFolderUri = stat.isDirectory ? uri : uri.parent;
            const folderContents = await this.fileService.resolve(targetFolderUri);

            const ecoreFiles = folderContents.children?.filter(child => 
                child.name.endsWith('.ecore')
            ) || [];

            // Ask user for file name with context
            const fileName = await this.quickInputService.input({
                prompt: `Enter instance file name (will be created in: ${targetFolderName})`,
                placeHolder: 'myInstance'
            });

            if (!fileName) {
                return; // User cancelled
            }

            // Smart ecore file selection
            let ecoreFilePath: string;
            
            if (ecoreFiles.length === 0) {
                // No ecore files found, ask for path
                const ecoreInput = await this.quickInputService.input({
                    prompt: 'Enter the path to the Ecore file',
                    placeHolder: 'model.ecore or /absolute/path/to/model.ecore',
                    value: ''
                });
                
                if (!ecoreInput) {
                    return; // User cancelled
                }
                
                // If it's a relative path, make it relative to target folder
                if (!ecoreInput.startsWith('/') && !ecoreInput.includes(':')) {
                    ecoreFilePath = targetFolderPath + '/' + ecoreInput;
                } else {
                    ecoreFilePath = ecoreInput;
                }
            } else if (ecoreFiles.length === 1) {
                // Only one ecore file found, use it as default but allow override
                const defaultEcore = ecoreFiles[0].name;
                const ecoreInput = await this.quickInputService.input({
                    prompt: `Ecore file (found ${defaultEcore} in current folder)`,
                    placeHolder: defaultEcore,
                    value: defaultEcore
                });
                
                if (!ecoreInput) {
                    return; // User cancelled
                }
                
                // If it's just the filename, use the full path
                if (ecoreInput === defaultEcore || !ecoreInput.includes('/')) {
                    ecoreFilePath = targetFolderPath + '/' + ecoreInput;
                } else {
                    ecoreFilePath = ecoreInput;
                }
            } else {
                // Multiple ecore files found, let user choose
                const ecoreOptions = ecoreFiles.map(file => file.name);
                const selectedEcore = await this.quickInputService.input({
                    prompt: `Choose Ecore file (found: ${ecoreOptions.join(', ')})`,
                    placeHolder: ecoreOptions[0]
                });
                
                if (!selectedEcore) {
                    return; // User cancelled
                }
                
                ecoreFilePath = targetFolderPath + '/' + selectedEcore;
            }

            // Create the instance file
            await this.instanceFileCreationService.createInstanceFile(
                targetFolderPath,
                fileName,
                ecoreFilePath
            );

        } catch (error) {
            console.error('Error creating instance file:', error);
        }
    }

    private async executeCreateProject(uri: URI): Promise<void> {
        try {
            // Get the target directory path
            let targetFolderPath: string;
            let targetFolderName: string;
            const stat = await this.fileService.resolve(uri);
            
            if (stat.isDirectory) {
                targetFolderPath = uri.path.toString();
                targetFolderName = uri.path.name;
            } else {
                // If a file is selected, use its parent directory
                targetFolderPath = uri.parent.path.toString();
                targetFolderName = uri.parent.path.name;
            }

            // Ask user for project name with context
            const projectName = await this.quickInputService.input({
                prompt: `Enter project name (folder '${targetFolderName}/[ProjectName]' will be created)`,
                placeHolder: 'MyHenshinProject'
            });

            if (!projectName) {
                return; // User cancelled
            }

            // Create the project
            await this.projectCreationService.createProject(
                targetFolderPath,
                projectName
            );

        } catch (error) {
            console.error('Error creating project:', error);
        }
    }
}

@injectable()
export class HenshinNavigatorMenuContribution implements MenuContribution {
    
    registerMenus(menus: MenuModelRegistry): void {
        menus.registerMenuAction(NAVIGATOR_CONTEXT_MENU, {
            commandId: HenshinNavigatorCommands.CREATE_INSTANCE_FILE,
            label: 'Create Instance File',
            order: '1'
        });

        menus.registerMenuAction(NAVIGATOR_CONTEXT_MENU, {
            commandId: HenshinNavigatorCommands.CREATE_PROJECT,
            label: 'Create Henshin Project',
            order: '0'
        });
    }
}
