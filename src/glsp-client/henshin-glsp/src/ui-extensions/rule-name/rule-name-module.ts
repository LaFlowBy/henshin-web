import { FeatureModule, TYPES } from '@eclipse-glsp/client';
import { RuleNameUIExtension } from './rule-name-extension';
import { RuleEditor } from './rule-editor';

export const ruleNameModule = new FeatureModule(
    (bind, _unbind, isBound) => {
        bind(RuleNameUIExtension).toSelf().inSingletonScope();
        bind(TYPES.IUIExtension).toService(RuleNameUIExtension);
        bind(TYPES.IDiagramStartup).toService(RuleNameUIExtension);

        bind(RuleEditor).toSelf().inSingletonScope();
        bind(TYPES.IUIExtension).toService(RuleEditor);
        bind(TYPES.IDiagramStartup).toService(RuleEditor);
    },
    { featureId: Symbol('ruleNameModule') }
);
