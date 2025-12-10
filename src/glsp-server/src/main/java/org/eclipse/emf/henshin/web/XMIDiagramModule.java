package org.eclipse.emf.henshin.web;

import com.google.inject.Singleton;
import org.eclipse.emf.henshin.web.XMI.model.XMIGModelFactory;
import org.eclipse.emf.henshin.web.XMI.model.XMIModelState;
import org.eclipse.emf.henshin.web.XMI.model.XMIModelStateImpl;
import org.eclipse.emf.henshin.web.XMI.model.XMISourceModelStorage;
import org.eclipse.emf.henshin.web.XMI.handler.*;
import org.eclipse.emf.henshin.web.base.HenshinDiagramModule;
import org.eclipse.emf.henshin.web.XMI.provider.XMIToolPaletteItemProvider;
import org.eclipse.emf.henshin.web.base.model.HenshinSourceModelStorage;
import org.eclipse.glsp.server.actions.ActionHandler;
import org.eclipse.glsp.server.di.MultiBinding;
import org.eclipse.glsp.server.diagram.DiagramConfiguration;
import org.eclipse.glsp.server.emf.*;
import org.eclipse.glsp.server.emf.idgen.XMIIDGenerator;
import org.eclipse.glsp.server.features.core.model.GModelFactory;
import org.eclipse.glsp.server.features.toolpalette.ToolPaletteItemProvider;
import org.eclipse.glsp.server.operations.OperationHandler;

public class XMIDiagramModule extends HenshinDiagramModule {

    @Override
    protected Class<? extends DiagramConfiguration> bindDiagramConfiguration() {
        return HenshinEditorDiagramConfiguration.class;
    }

    @Override
    protected Class<? extends HenshinSourceModelStorage> bindSourceModelStorage() {
        return XMISourceModelStorage.class;
    }

    @Override
    public Class<? extends GModelFactory> bindGModelFactory() {
        return XMIGModelFactory.class;
    }

    @Override
    protected Class<? extends EMFIdGenerator> bindEMFIdGenerator() {
        return XMIIDGenerator.class;
    }

    @Override
    protected Class<? extends ToolPaletteItemProvider> bindToolPaletteItemProvider() {
        return XMIToolPaletteItemProvider.class;
    }

    @Override
    protected void configureActionHandlers(final MultiBinding<ActionHandler> binding) {
        super.configureActionHandlers(binding);
        binding.add(GetParametersOfRuleHandler.class);

    }

    @Override
    protected void configureOperationHandlers(final MultiBinding<OperationHandler<?>> binding) {
        super.configureOperationHandlers(binding);
        binding.add(ApplyRuleHandler.class);
        binding.add(CreateXMINodeHandler.class);
        binding.add(DeleteXMINodeHandler.class);
        binding.add(CreateXMIEdgeHandler.class);
        binding.add(EditXMINodeHandler.class);
        binding.add(ChangeBoundsOperationHandler.class);
        binding.add(ChangeRoutingPointsOperationHandler.class); // Needed that changeBounds is handled...
        binding.add(SetShowRootNodeHandler.class);

    }

    @Override
    public String getDiagramType() {
        return "xmi-diagram";
    }

    @Override
    protected void configure() {
        super.configure();
        configureXMIModelState(bindGModelState());
    }

    protected void configureXMIModelState(final Class<? extends XMIModelState> StateClass) {
        bind(XMIModelState.class).to(StateClass).in(Singleton.class);
    }

    protected Class<? extends XMIModelState> bindGModelState() {
        return XMIModelStateImpl.class;
    }

    protected void configureHenshinEditingDomainFactory(
            final Class<? extends EMFEditingDomainFactory> editingDomainFactoryClass) {
        bind(editingDomainFactoryClass).in(Singleton.class);
        bind(EMFEditingDomainFactory.class).to(editingDomainFactoryClass);
    }
}
