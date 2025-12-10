import { GLSPDiagramLanguage } from '@eclipse-glsp/theia-integration/lib/common';

export const XmiLanguage: GLSPDiagramLanguage = {
    contributionId: 'henshin-web',
    label: 'Instance Diagram Editor',
    diagramType: 'xmi-diagram',
    iconClass: 'codicon codicon-type-hierarchy-sub',
    fileExtensions: ['.xmi']
};
