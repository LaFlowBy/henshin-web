import {
    BindingContext,
    boundsFeature,
    configureDefaultModelElements,
    configureModelElement,
    ConsoleLogger,
    ContainerConfiguration,
    DefaultTypes,
    editLabelFeature,
    GCompartment,
    GCompartmentView,
    GEdge,
    GLabel,
    GLabelView,
    GNode,
    GRoutingHandle,
    GRoutingHandleView,
    initializeDiagramContainer,
    LogLevel,
    PolylineEdgeView,
    resizeFeature,
    RoundedCornerNodeView,
    TYPES
} from '@eclipse-glsp/client';
import { Container, ContainerModule } from 'inversify';
import '../css/diagram.css';
import { directEditingModule } from './ui-extensions/direct-editing/direct-editing.module';
import { HenshinTypes } from './henshin-types';
import {
    ArrowEdge,
    BidirectionalArrowEdge,
    CommentNode,
    CompositionEdge,
    GLabelNodeAttribute,
    GLabelNodeLiteral,
    GLabelNodeOperation,
    IconAbstract,
    IconClass,
    IconDataType,
    IconEnum,
    IconInterface,
    InheritanceEdge,
    LabeledNode
} from './model';
import {
    ArrowEdgeView,
    BidirectionalEdgeView,
    TopBorderCompartmentView,
    EnumTopBorderCompartmentView,
    DataTypeNodeView,
    EnumLiteralNodeView,
    CompositionEdgeView,
    IconView,
    InheritanceEdgeView,
    LabelNodeWithOccurrenceView,
    RuleRootEdge,
    RuleArrowEdge,
    GMultiNodeView,
    EdgeLabelView,
    ClassNodeView,
    RuleAttributeCompositionView,
    XmiRootCompositionEdgeView,
    RuleCommentNodeView
} from './views/views';
import { ActionTypeLabelView } from './views/action-type-label-view';
import { ruleNameModule } from './ui-extensions/rule-name/rule-name-module';
import { XmiShowRootCheckbox } from './ui-extensions/xmi-show-root/xmi-show-root-checkbox';
import { EditableXMIAttributeLabelView } from './views/editable-xmi-attribute-label';
import { addParameterModule } from './ui-extensions/add-parameter/add-paramteter-module';
import { XmiAttributeCompositionView } from './views/xmi-attribute-composition';
import { BackgroundLogo } from './ui-extensions/background-logo';
import { closeXmiFilesModule } from './ui-extensions/close-xmi-files-module';
import { commentEditingModule } from './ui-extensions/comment-editing/comment-editing-module';

const henshinListDiagramModule = new ContainerModule((bind, unbind, isBound, rebind) => {
    rebind(TYPES.ILogger).to(ConsoleLogger).inSingletonScope();
    rebind(TYPES.LogLevel).toConstantValue(LogLevel.warn);
    const context = { bind, unbind, isBound, rebind };
    configureDefaultModelElements(context);

    bind(BackgroundLogo).toSelf().inSingletonScope();
    bind(TYPES.IUIExtension).toService(BackgroundLogo);
    bind(TYPES.IDiagramStartup).toService(BackgroundLogo);

    bind(XmiShowRootCheckbox).toSelf().inSingletonScope();
    bind(TYPES.IUIExtension).toService(XmiShowRootCheckbox);
    bind(TYPES.IDiagramStartup).toService(XmiShowRootCheckbox);

    configureEcoreModelElements(context);
    configureRuleModelElements(context);
    configureXMIModelElements(context);
});

function configureXMIModelElements(context: Pick<BindingContext, 'bind' | 'isBound'>) {
    configureModelElement(context, HenshinTypes.ROOT_NODE, GNode, RoundedCornerNodeView);
    configureModelElement(context, DefaultTypes.NODE, GNode, RoundedCornerNodeView);
    configureModelElement(context, HenshinTypes.ATTRIBUTE_LABEL, GLabel, EditableXMIAttributeLabelView);
    configureModelElement(context, HenshinTypes.TOP_BORDER_COMPARTMENT, GCompartment, XmiAttributeCompositionView, {
        enable: [editLabelFeature]
    });
    configureModelElement(context, HenshinTypes.XMI_EDGE, GEdge, PolylineEdgeView);
    configureModelElement(context, HenshinTypes.XMI_ROOT_COMPOSITION, GEdge, XmiRootCompositionEdgeView);
}

function configureRuleModelElements(context: Pick<BindingContext, 'bind' | 'isBound'>) {
    configureModelElement(context, HenshinTypes.RULE_ATTRIBUTE_COMP, GCompartment, RuleAttributeCompositionView);
    configureModelElement(context, HenshinTypes.ROOT_EDGE, GEdge, RuleRootEdge);
    configureModelElement(context, HenshinTypes.ARROW_EDGE, GEdge, RuleArrowEdge);
    configureModelElement(context, HenshinTypes.MULTI_NODE, GNode, GMultiNodeView);
    configureModelElement(context, HenshinTypes.ACTIONTYPE_LABEL, GLabel, ActionTypeLabelView);
    configureModelElement(context, HenshinTypes.COMMENT, CommentNode, RuleCommentNodeView, { 
        enable: [boundsFeature, resizeFeature] 
    });
    configureModelElement(context, HenshinTypes.COMMENT_LABEL, GLabel, GLabelView);
    configureModelElement(context, 'comment-text-compartment', GCompartment, GCompartmentView);
}

function configureEcoreModelElements(context: Pick<BindingContext, 'bind' | 'isBound'>) {
    configureModelElement(context, HenshinTypes.ECORE_ECLASS, GNode, RoundedCornerNodeView);
    configureModelElement(context, HenshinTypes.ECORE_ENUM, GNode, RoundedCornerNodeView);
    configureModelElement(context, HenshinTypes.ECORE_DATATYPE, GNode, DataTypeNodeView);
    configureModelElement(context, HenshinTypes.ECORE_ABSTRACT, LabeledNode, ClassNodeView);
    configureModelElement(context, HenshinTypes.ECORE_INTERFACE, LabeledNode, ClassNodeView);
    configureModelElement(context, HenshinTypes.ECORE_LABEL_NAME, GLabel, GLabelView, { enable: [editLabelFeature] });
    configureModelElement(context, HenshinTypes.ECORE_LABEL_NAME_DATATYPE, GLabel, GLabelView);
    configureModelElement(context, HenshinTypes.ECORE_LABEL_EDGE_NAME, GLabel, EdgeLabelView);
    configureModelElement(context, HenshinTypes.ECORE_LABEL_EDGE_MULTIPLICITY, GLabel, EdgeLabelView);
    configureModelElement(context, HenshinTypes.ECORE_LABEL_INSTANCE, GLabel, GLabelView);
    configureModelElement(context, HenshinTypes.ECORE_ATTRIBUTE, GLabelNodeAttribute, LabelNodeWithOccurrenceView);
    configureModelElement(context, HenshinTypes.ECORE_ENUMLITERAL, GLabelNodeLiteral, EnumLiteralNodeView);
    configureModelElement(context, HenshinTypes.ECORE_OPERATION, GLabelNodeOperation, LabelNodeWithOccurrenceView);
    configureModelElement(context, HenshinTypes.ECORE_LABEL_TEXT, GLabel, GLabelView);
    configureModelElement(context, HenshinTypes.ECORE_COMP, GCompartment, GCompartmentView);
    configureModelElement(context, HenshinTypes.ECORE_COMP_CONTENT, GCompartment, TopBorderCompartmentView);
    configureModelElement(context, HenshinTypes.ECORE_COMP_ENUM_CONTENT, GCompartment, EnumTopBorderCompartmentView);
    configureModelElement(context, HenshinTypes.ECORE_COMP_HEADER, GCompartment, GCompartmentView);
    configureModelElement(context, HenshinTypes.ECORE_ICON_CLASS, IconClass, IconView);
    configureModelElement(context, HenshinTypes.ECORE_ICON_ABSTRACT, IconAbstract, IconView);
    configureModelElement(context, HenshinTypes.ECORE_ICON_INTERFACE, IconInterface, IconView);
    configureModelElement(context, HenshinTypes.ECORE_ICON_ENUM, IconEnum, IconView);
    configureModelElement(context, HenshinTypes.ECORE_ICON_DATATYPE, IconDataType, IconView);
    configureModelElement(context, HenshinTypes.ECORE_LABEL_ICON, GLabel, GLabelView);
    configureModelElement(context, 'ecore-routing-point', GRoutingHandle, GRoutingHandleView);
    configureModelElement(context, 'ecore-volatile-routing-point', GRoutingHandle, GRoutingHandleView);
    configureModelElement(context, HenshinTypes.ECORE_REFERENCE, ArrowEdge, ArrowEdgeView);
    configureModelElement(context, HenshinTypes.ECORE_BIDIRECTIONAL_REFERENCE, BidirectionalArrowEdge, BidirectionalEdgeView);
    configureModelElement(context, HenshinTypes.ECORE_BIDIRECTIONAL_COMPOSITION, CompositionEdge, CompositionEdgeView);
    configureModelElement(context, HenshinTypes.ECORE_INHERITANCE, InheritanceEdge, InheritanceEdgeView);
    configureModelElement(context, HenshinTypes.ECORE_COMPOSITION, CompositionEdge, CompositionEdgeView);
    configureModelElement(context, 'ecore-edge', GEdge, PolylineEdgeView);
}

export function initializeHenshinDiagramContainer(container: Container, ...containerConfiguration: ContainerConfiguration): Container {
    return initializeDiagramContainer(
        container,
        directEditingModule,
        addParameterModule,
        ruleNameModule,
        closeXmiFilesModule,
        commentEditingModule,
        henshinListDiagramModule,
        ...containerConfiguration
    );
}
