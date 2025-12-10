package org.eclipse.emf.henshin.web;

import com.google.inject.Singleton;

import org.eclipse.emf.henshin.web.base.HenshinDiagramModule;
import org.eclipse.emf.henshin.web.rules.handler.*;
import org.eclipse.emf.henshin.web.rules.model.RuleGModelFactory;
import org.eclipse.emf.henshin.web.rules.model.RuleModelState;
import org.eclipse.emf.henshin.web.rules.model.RuleModelStateImpl;
import org.eclipse.emf.henshin.web.rules.model.RuleSourceModelStorage;
import org.eclipse.emf.henshin.web.rules.provider.RuleToolPaletteItemProvider;
import org.eclipse.glsp.server.actions.ActionHandler;
import org.eclipse.glsp.server.di.MultiBinding;
import org.eclipse.glsp.server.diagram.DiagramConfiguration;
import org.eclipse.glsp.server.emf.EMFEditingDomainFactory;
import org.eclipse.glsp.server.emf.EMFIdGenerator;
import org.eclipse.glsp.server.emf.EMFSourceModelStorage;
import org.eclipse.glsp.server.emf.idgen.AttributeIdGenerator;
import org.eclipse.glsp.server.features.core.model.GModelFactory;
import org.eclipse.glsp.server.features.toolpalette.ToolPaletteItemProvider;
import org.eclipse.glsp.server.operations.OperationHandler;

public class RuleDiagramModule extends HenshinDiagramModule {

    @Override
    protected Class<? extends DiagramConfiguration> bindDiagramConfiguration() {
        return HenshinEditorDiagramConfiguration.class;
    }

    @Override
    protected Class<? extends EMFSourceModelStorage> bindSourceModelStorage() {
        return RuleSourceModelStorage.class;
    }

    @Override
    public Class<? extends GModelFactory> bindGModelFactory() {
        return RuleGModelFactory.class;
    }

    @Override
    protected Class<? extends EMFIdGenerator> bindEMFIdGenerator() {
        return AttributeIdGenerator.class;
    }

    @Override
    protected Class<? extends ToolPaletteItemProvider> bindToolPaletteItemProvider() {
        return RuleToolPaletteItemProvider.class;
    }

    @Override
    protected void configureActionHandlers(final MultiBinding<ActionHandler> binding) {
        super.configureActionHandlers(binding);

        binding.add(SelectRuleActionHandler.class);
        binding.add(GetParametersOfRuleHandler.class);
        binding.add(GetRuleAttributesHandler.class);

    }

    @Override
    protected void configureOperationHandlers(final MultiBinding<OperationHandler<?>> binding) {
        super.configureOperationHandlers(binding);

        binding.add(CreateRuleNodeHandler.class);
        binding.add(CreateRuleCommentHandler.class);
        binding.add(CreateRuleEdgeHandler.class);
        binding.add(DeleteRuleNodeHandler.class);
        binding.add(UpdateActionTypeHandler.class);
        binding.add(EditRuleCommentHandler.class);
        binding.add(EditRuleCommentOperationHandler.class);
        binding.add(ChangeBoundsOperationHandler.class);
        binding.add(ChangeRoutingPointsOperationHandler.class); // Needed that changeBounds is handled...

        binding.add(DeleteRuleOperationHandler.class);
        binding.add(UpdateRuleOperationHandler.class);
        binding.add(AddRuleOperationHandler.class);
        binding.add(ManageRuleParameterMappingsHandler.class);
    }

    @Override
    public String getDiagramType() {
        return "rule-diagram";
    }

    @Override
    protected void configure() {
        super.configure();
        configureRuleModelState(bindGModelState());
    }

    protected void configureRuleModelState(final Class<? extends RuleModelState> emfStateClass) {
        bind(RuleModelState.class).to(emfStateClass).in(Singleton.class);
    }

    protected Class<? extends RuleModelState> bindGModelState() {
        return RuleModelStateImpl.class;
    }

    protected void configureHenshinEditingDomainFactory(
            final Class<? extends EMFEditingDomainFactory> editingDomainFactoryClass) {
        bind(editingDomainFactoryClass).in(Singleton.class);
        bind(EMFEditingDomainFactory.class).to(editingDomainFactoryClass);
    }

}
