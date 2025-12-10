import { Action, DeleteElementOperation, SetUIExtensionVisibilityAction } from '@eclipse-glsp/client';
import { injectable } from 'inversify';
import { HenshinTypes } from '../henshin-types';
import { EcoreReferenceEditor } from '../ui-extensions/direct-editing/ecore-reference-editor';
import { EcoreAttributeEditor } from '../ui-extensions/direct-editing/ecore-attribute-editor';
import { EcoreOperationEditor } from '../ui-extensions/direct-editing/ecore-operation-editor';
import { EcoreEnumEditor } from '../ui-extensions/direct-editing/ecore-enum-editor';
import { EcoreDataTypeEditor } from '../ui-extensions/direct-editing/ecore-datatype-editor';
import { XMIAttributeEditor } from '../ui-extensions/direct-editing/xmi-attributes-editor';
import { RuleCommentEditor } from '../ui-extensions/direct-editing/rule-comment-editor';
import { ActionTypeEditor } from '../ui-extensions/direct-editing/action-type-editor';

export interface DeleteContext {
    selectedElements: { id: string; type: string }[];
    diagramType: string;
    isReadonly: boolean;
}

@injectable()
export class HenshinContextMenuService {
    /**
     * Creates appropriate delete actions based on the context (editor type and element types)
     * @param context The delete context containing selected elements and diagram information
     * @returns Array of actions to execute for the delete operation
     */
    createDeleteActions(context: DeleteContext): Action[] {
        if (context.isReadonly || context.selectedElements.length === 0) {
            return [];
        }
        return [DeleteElementOperation.create(context.selectedElements.map(element => element.id))];
    }

    /**
     * Determines if delete is enabled for the given context
     * @param context The delete context
     * @returns true if delete should be enabled
     */
    isDeleteEnabled(context: DeleteContext): boolean {
        if (context.isReadonly || context.selectedElements.length === 0) {
            return false;
        }

        const hasSelectableElements = context.selectedElements.some(element => {
            return element.type === 'comment-node' || 
                   element.type.includes('ecore-') ||
                   element.type.includes('node') ||
                   element.type.includes('edge') ||
                   !element.type.includes('label'); 
        });

        return hasSelectableElements;
    }

    /**
     * Creates delete actions from GLSPCommandHandler context
     * @param glspContext The GLSP command handler context
     * @param diagramType The type of diagram (ecore, rule, xmi)
     * @returns Array of actions to execute
     */
    createDeleteActionsFromGLSPContext(glspContext: any, diagramType: string): Action[] {
        const context: DeleteContext = {
            selectedElements: glspContext.selectedElements.map((element: any) => ({
                id: element.id,
                type: element.type
            })),
            diagramType,
            isReadonly: glspContext.isReadonly
        };

        return this.createDeleteActions(context);
    }

    /**
     * Determines if delete is enabled based on GLSPCommandHandler context
     * @param glspContext The GLSP command handler context
     * @param diagramType The type of diagram (ecore, rule, xmi)
     * @returns true if delete should be enabled
     */
    isDeleteEnabledFromGLSPContext(glspContext: any, diagramType: string): boolean {
        const context: DeleteContext = {
            selectedElements: glspContext.selectedElements.map((element: any) => ({
                id: element.id,
                type: element.type
            })),
            diagramType,
            isReadonly: glspContext.isReadonly
        };

        return this.isDeleteEnabled(context);
    }

    /**
     * Creates property editing actions from GLSPCommandHandler context
     * @param glspContext The GLSP command handler context
     * @param diagramType The type of diagram (ecore, rule, xmi)
     * @returns Array of actions to execute for property editing
     */
    createEditPropertiesActionsFromGLSPContext(glspContext: any, diagramType: string): Action[] {
        if (glspContext.isReadonly || glspContext.selectedElements.length !== 1) {
            return [];
        }

        const selectedElement = glspContext.selectedElements[0];
        const editorResult = this.getPropertyEditorInfo(selectedElement, diagramType);

        if (!editorResult.editorId) {
            return [];
        }

        return [
            SetUIExtensionVisibilityAction.create({
                extensionId: editorResult.editorId,
                visible: true,
                contextElementsId: editorResult.targetElementIds
            })
        ];
    }

    /**
     * Determines if edit properties is enabled based on GLSPCommandHandler context
     * @param glspContext The GLSP command handler context
     * @param diagramType The type of diagram (ecore, rule, xmi)
     * @returns true if edit properties should be enabled
     */
    isEditPropertiesEnabledFromGLSPContext(glspContext: any, diagramType: string): boolean {
        if (glspContext.isReadonly || glspContext.selectedElements.length !== 1) {
            return false;
        }

        const selectedElement = glspContext.selectedElements[0];
        return this.getPropertyEditorInfo(selectedElement, diagramType).editorId !== null;
    }

    /**
     * Gets the appropriate editor ID and target elements based on element type and diagram type
     * @param selectedElement The selected element from GLSP context
     * @param diagramType The type of diagram (ecore, rule, xmi)
     * @returns Object with editorId and targetElementIds
     */
    private getPropertyEditorInfo(selectedElement: any, diagramType: string): { editorId: string | null; targetElementIds: string[] } {
        const elementType = selectedElement.type;
        console.log(`Getting property editor for elementType: '${elementType}', diagramType: '${diagramType}'`);
        
        // Ecore diagram elements
        if (diagramType === 'ecore') {
            switch (elementType) {
                case HenshinTypes.ECORE_REFERENCE:
                case HenshinTypes.ECORE_BIDIRECTIONAL_REFERENCE:
                case HenshinTypes.ECORE_COMPOSITION:
                case HenshinTypes.ECORE_BIDIRECTIONAL_COMPOSITION:
                case HenshinTypes.ECORE_INHERITANCE:
                    console.log(`Returning EcoreReferenceEditor.ID: ${EcoreReferenceEditor.ID}`);
                    return { 
                        editorId: EcoreReferenceEditor.ID, 
                        targetElementIds: [selectedElement.id] 
                    };
                case HenshinTypes.ECORE_ECLASS:
                case HenshinTypes.ECORE_ABSTRACT:
                case HenshinTypes.ECORE_INTERFACE:
                case HenshinTypes.ECORE_ATTRIBUTE:
                    console.log(`Returning EcoreAttributeEditor.ID: ${EcoreAttributeEditor.ID}`);
                    return { 
                        editorId: EcoreAttributeEditor.ID, 
                        targetElementIds: [selectedElement.id] 
                    };
                case HenshinTypes.ECORE_OPERATION:
                    console.log(`Returning EcoreOperationEditor.ID: ${EcoreOperationEditor.ID}`);
                    return { 
                        editorId: EcoreOperationEditor.ID, 
                        targetElementIds: [selectedElement.id] 
                    };
                case HenshinTypes.ECORE_ENUM:
                    // For enum nodes, find the enum literals compartment
                    console.log(`Processing enum node, looking for compartment...`);
                    const enumLiteralsCompartmentId = this.findEnumLiteralsCompartment(selectedElement);
                    if (enumLiteralsCompartmentId) {
                        console.log(`Found enum compartment: ${enumLiteralsCompartmentId}, returning EcoreEnumEditor.ID: ${EcoreEnumEditor.ID}`);
                        return { 
                            editorId: EcoreEnumEditor.ID, 
                            targetElementIds: [enumLiteralsCompartmentId] 
                        };
                    }
                    console.log(`No enum compartment found for enum node`);
                    return { editorId: null, targetElementIds: [] };
                case HenshinTypes.ECORE_ENUMLITERAL:
                    console.log(`Returning EcoreEnumEditor.ID: ${EcoreEnumEditor.ID}`);
                    return { 
                        editorId: EcoreEnumEditor.ID, 
                        targetElementIds: [selectedElement.id] 
                    };
                case HenshinTypes.ECORE_DATATYPE:
                    console.log(`Returning EcoreDataTypeEditor.ID: ${EcoreDataTypeEditor.ID}`);
                    return { 
                        editorId: EcoreDataTypeEditor.ID, 
                        targetElementIds: [selectedElement.id] 
                    };
                default:
                    console.log(`No editor found for elementType: '${elementType}'`);
                    return { editorId: null, targetElementIds: [] };
            }
        }
        
        // Rule diagram elements
        if (diagramType === 'rule') {
            switch (elementType) {
                case 'comment-node':
                    return { 
                        editorId: RuleCommentEditor.ID, 
                        targetElementIds: [selectedElement.id] 
                    };
                case 'action-type':
                    return { 
                        editorId: ActionTypeEditor.ID, 
                        targetElementIds: [selectedElement.id] 
                    };
                default:
                    // For rule nodes, check if they have XMI-style attributes
                    if (elementType.includes('node') || elementType.includes('attribute')) {
                        return { 
                            editorId: XMIAttributeEditor.ID, 
                            targetElementIds: [selectedElement.id] 
                        };
                    }
                    return { editorId: null, targetElementIds: [] };
            }
        }
        
        // XMI diagram elements  
        if (diagramType === 'xmi') {
            // Most XMI elements can use the attribute editor
            if (elementType.includes('node') || elementType.includes('attribute') || elementType.includes('reference')) {
                return { 
                    editorId: XMIAttributeEditor.ID, 
                    targetElementIds: [selectedElement.id] 
                };
            }
            return { editorId: null, targetElementIds: [] };
        }

        return { editorId: null, targetElementIds: [] };
    }

    /**
     * Finds the enum literals compartment within an enum node
     * @param enumElement The enum node element
     * @returns The ID of the enum literals compartment or null if not found
     */
    private findEnumLiteralsCompartment(enumElement: any): string | null {
        console.log(`Looking for enum literals compartment in element:`, enumElement);
        
        // Look for a compartment that typically contains enum literals
        // The enum node should have children that are compartments
        if (enumElement.children && Array.isArray(enumElement.children)) {
            console.log(`Enum has ${enumElement.children.length} children:`, enumElement.children);
            
            // Look for a compartment that might contain enum literals
            // Usually this would be a compartment with a specific CSS class or type
            for (const child of enumElement.children) {
                console.log(`Checking child: type='${child.type}', cssClasses=`, child.cssClasses);
                
                if (child.type === 'comp:comp' || 
                    child.type === 'comp:compartment' ||
                    (child.cssClasses && child.cssClasses.includes('enum-literals'))) {
                    console.log(`Found matching compartment: ${child.id}`);
                    return child.id;
                }
            }
            
            // If no specific enum literals compartment is found, 
            // try the first compartment as fallback
            const firstCompartment = enumElement.children.find((child: any) => 
                child.type && (child.type.includes('comp') || child.type.includes('compartment')));
            if (firstCompartment) {
                console.log(`Using first compartment as fallback: ${firstCompartment.id}`);
                return firstCompartment.id;
            }
        }
        
        console.log(`No compartment found in enum element`);
        return null;
    }
}