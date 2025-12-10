import { GLSPDiagramLanguage } from '@eclipse-glsp/theia-integration/lib/common';

export const RuleLanguage: GLSPDiagramLanguage = {
    contributionId: 'henshin-web',
    label: 'Henshin Diagram Editor',
    diagramType: 'rule-diagram',
    iconClass: 'codicon codicon-tools',
    fileExtensions: ['.henshin']
};
