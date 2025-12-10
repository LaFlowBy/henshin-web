import { GLSPDiagramLanguage } from '@eclipse-glsp/theia-integration/lib/common';

export const EcoreLanguage: GLSPDiagramLanguage = {
    contributionId: 'henshin-web',
    label: 'Ecore Diagram Editor',
    diagramType: 'ecore-diagram',
    iconClass: 'codicon codicon-symbol-class',
    fileExtensions: ['.ecore']
};
