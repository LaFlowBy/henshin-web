import { bindAsService, FeatureModule, TYPES } from '@eclipse-glsp/client';
import { ActionTypeEditor } from './action-type-editor';
import { XMIAttributeEditor } from './xmi-attributes-editor';
import { EcoreAttributeEditor } from './ecore-attribute-editor';
import { EcoreOperationEditor } from './ecore-operation-editor';
import { EcoreReferenceEditor } from './ecore-reference-editor';
import { EcoreEnumEditor } from './ecore-enum-editor';
import { EcoreDataTypeEditor } from './ecore-datatype-editor';
import { RuleParameterMappingEditor } from './rule-parameter-mapping-editor';

export const directEditingModule = new FeatureModule(
    (bind, _unbind, _isBound) => {
        bindAsService(bind, TYPES.IUIExtension, ActionTypeEditor);
        bindAsService(bind, TYPES.IUIExtension, XMIAttributeEditor);
        bindAsService(bind, TYPES.IUIExtension, EcoreAttributeEditor);
        bindAsService(bind, TYPES.IUIExtension, EcoreOperationEditor);
        bindAsService(bind, TYPES.IUIExtension, EcoreReferenceEditor);
        bindAsService(bind, TYPES.IUIExtension, EcoreEnumEditor);
        bindAsService(bind, TYPES.IUIExtension, EcoreDataTypeEditor);
        bindAsService(bind, TYPES.IUIExtension, RuleParameterMappingEditor);
    },
    { featureId: Symbol('directEditingModule') }
);
