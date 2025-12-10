import { injectable, inject } from '@theia/core/shared/inversify';
import { MessageService } from '@theia/core';
import { GLSPServiceAccessor } from './glsp-service-accessor';
import { CreateInstanceFileOperation } from 'henshin-glsp/lib/actions/create-instance-file-action';

@injectable()
export class InstanceFileCreationService {

    @inject(MessageService)
    protected readonly messageService: MessageService;

    @inject(GLSPServiceAccessor)
    protected readonly glspServiceAccessor: GLSPServiceAccessor;

    async createInstanceFile(folderPath: string, fileName: string, ecoreFilePath: string): Promise<void> {
        try {
            console.log('Creating instance file with params:', { 
                folderPath, 
                fileName, 
                ecoreFilePath,
                targetFile: `${folderPath}/${fileName}.xmi`
            });
            
            // Get the action dispatcher from GLSP service
            const actionDispatcher = this.glspServiceAccessor.getActionDispatcher();
            console.log('Got action dispatcher:', actionDispatcher);

            if (!actionDispatcher) {
                console.log('No active action dispatcher, trying to find available rule widgets...');
                // Try to find any available GLSP widget
                const ruleWidgets = this.glspServiceAccessor.getAllGLSPRuleWidgets();
                console.log('Found rule widgets:', ruleWidgets.length);
                
                if (ruleWidgets.length > 0) {
                    // Activate the first available rule widget to get a dispatcher
                    console.log('Activating first rule widget:', ruleWidgets[0].id);
                    this.glspServiceAccessor.activateGLSPRuleWidget(ruleWidgets[0]);
                    const newDispatcher = this.glspServiceAccessor.getActionDispatcher();
                    console.log('Got new action dispatcher:', newDispatcher);
                    
                    if (newDispatcher) {
                        const createInstanceFileAction = CreateInstanceFileOperation.create(folderPath, fileName, ecoreFilePath);
                        console.log('Dispatching create instance file action with new dispatcher:', createInstanceFileAction);
                        await newDispatcher.dispatch(createInstanceFileAction);
                        this.messageService.info(`Instance file '${fileName}.xmi' will be created in the selected folder.`);
                        return;
                    }
                }
                
                this.messageService.error('No GLSP diagram is currently open. Please open a Henshin rule file first.');
                return;
            }

            const createInstanceFileAction = CreateInstanceFileOperation.create(folderPath, fileName, ecoreFilePath);
            console.log('Dispatching create instance file action:', createInstanceFileAction);
            await actionDispatcher.dispatch(createInstanceFileAction);
            console.log('Action dispatched successfully');
            this.messageService.info(`Instance file '${fileName}.xmi' will be created in the selected folder.`);
        } catch (error) {
            console.error('Failed to create instance file:', error);
            const errorMessage = error instanceof Error ? error.message : String(error);
            this.messageService.error(`Failed to create instance file '${fileName}': ${errorMessage}`);
            throw error;
        }
    }
}
