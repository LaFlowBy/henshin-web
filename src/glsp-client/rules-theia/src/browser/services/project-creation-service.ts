import { injectable, inject } from '@theia/core/shared/inversify';
import { MessageService } from '@theia/core';
import { GLSPServiceAccessor } from './glsp-service-accessor';
import { CreateProjectOperation } from 'henshin-glsp/lib/actions/create-project-action';
import { FileService } from '@theia/filesystem/lib/browser/file-service';
import { open } from '@theia/core/lib/browser';
import { OpenerService } from '@theia/core/lib/browser/opener-service';
import { URI } from '@theia/core';

@injectable()
export class ProjectCreationService {
    @inject(GLSPServiceAccessor)
    protected readonly glspServiceAccessor: GLSPServiceAccessor;

    @inject(MessageService)
    protected readonly messageService: MessageService;

    @inject(FileService)
    protected readonly fileService: FileService;

    @inject(OpenerService)
    protected readonly openerService: OpenerService;

    async createProject(folderPath: string, projectName: string): Promise<void> {
        // Validate input parameters
        if (!folderPath || folderPath.trim().length === 0) {
            this.messageService.error('Cannot create project: folder path is required');
            throw new Error('Folder path is required');
        }
        
        if (!projectName || projectName.trim().length === 0) {
            this.messageService.error('Cannot create project: project name is required');
            throw new Error('Project name is required');
        }
        
        // Check for invalid characters in project name
        if (!/^[a-zA-Z][a-zA-Z0-9_-]*$/.test(projectName)) {
            this.messageService.error('Project name must start with a letter and contain only letters, numbers, underscores, and hyphens');
            throw new Error('Invalid project name format');
        }
        
        try {
            // Check if project folder already exists
            const projectFolderUri = new URI(`${folderPath}/${projectName}/`);
            const exists = await this.fileService.exists(projectFolderUri);
            if (exists) {
                this.messageService.warn(`A project with name '${projectName}' already exists in this location`);
                return;
            }
            
            console.log('Creating project with params:', { 
                folderPath, 
                projectName,
                targetProjectFolder: `${folderPath}/${projectName}/`
            });

            // Get the action dispatcher from GLSP service
            const actionDispatcher = this.glspServiceAccessor.getActionDispatcher();

            if (!actionDispatcher) {
                // No action dispatcher available - create and open ecore file in client
                this.messageService.info(`Creating project folder '${projectName}' with Henshin files...`);
                return await this.createLocalEcoreAndDispatch(folderPath, projectName);
            }

            const createProjectAction = CreateProjectOperation.create(folderPath, projectName);
            await actionDispatcher.dispatch(createProjectAction);
            this.messageService.info(`Project folder '${projectName}' will be created with Henshin files.`);
        } catch (error) {
            console.error('Failed to create project:', error);
            const errorMessage = error instanceof Error ? error.message : String(error);
            this.messageService.error(`Failed to create project '${projectName}': ${errorMessage}`);
            throw error;
        }
    }

    private async createLocalEcoreAndDispatch(folderPath: string, projectName: string) {
        // Create project folder
        const projectFolderUri = new URI(`${folderPath}/${projectName}/`);
        await this.fileService.createFolder(projectFolderUri);
        
        // Create ecore file in project folder
        const ecoreUri = new URI(`${folderPath}/${projectName}/${projectName}.ecore`);
        const ecoreContent = this.generateEcoreContent(projectName);

        await this.fileService.write(ecoreUri, ecoreContent);

        await open(this.openerService, ecoreUri);

        const newActionDispatcher = this.glspServiceAccessor.getActionDispatcher();

        if (newActionDispatcher) {
            const createProjectAction = CreateProjectOperation.create(folderPath, projectName, {
                args: { skipEcoreCreation: true }
            });

            await newActionDispatcher.dispatch(createProjectAction);
        }

        return;
    }

    private generateEcoreContent(projectName: string): string {
        return `<?xml version="1.0" encoding="UTF-8"?>
<ecore:EPackage xmi:version="2.0" xmlns:xmi="http://www.omg.org/XMI" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
    xmlns:ecore="http://www.eclipse.org/emf/2002/Ecore" name="${projectName}" nsURI="http://${projectName.toLowerCase()}" nsPrefix="${projectName.toLowerCase()}">
  <eClassifiers xsi:type="ecore:EClass" name="ExampleClass">
    <eStructuralFeatures xsi:type="ecore:EAttribute" name="name" eType="ecore:EDataType http://www.eclipse.org/emf/2002/Ecore#//EString"/>
  </eClassifiers>
</ecore:EPackage>`;
    }
}
