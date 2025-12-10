package org.eclipse.emf.henshin.web;

import com.google.inject.Singleton;
import org.eclipse.emf.henshin.web.base.HenshinDiagramModule;
import org.eclipse.emf.henshin.web.ecore.handler.ChangeBoundsOperationHandler;
import org.eclipse.emf.henshin.web.ecore.handler.ChangeRoutingPointsOperationHandler;
import org.eclipse.emf.henshin.web.ecore.handler.CreateEcoreNodeHandler;
import org.eclipse.emf.henshin.web.ecore.handler.CreateEcoreEdgeHandler;
import org.eclipse.emf.henshin.web.ecore.handler.DeleteEcoreNodeHandler;
import org.eclipse.emf.henshin.web.ecore.handler.EditEcoreNodeHandler;
import org.eclipse.emf.henshin.web.ecore.handler.GetEcoreAttributesHandler;
import org.eclipse.emf.henshin.web.ecore.handler.GetEcoreOperationsHandler;
import org.eclipse.emf.henshin.web.ecore.handler.ManageEcoreAttributesHandler;
import org.eclipse.emf.henshin.web.ecore.handler.ManageEcoreOperationsHandler;
import org.eclipse.emf.henshin.web.ecore.handler.ManageEcoreDataTypeHandler;
import org.eclipse.emf.henshin.web.ecore.handler.ManageEcoreEnumLiteralsHandler;
import org.eclipse.emf.henshin.web.ecore.handler.ManageEcoreReferencesHandler;
import org.eclipse.emf.henshin.web.ecore.model.EcoreGModelFactory;
import org.eclipse.emf.henshin.web.ecore.model.EcoreModelState;
import org.eclipse.emf.henshin.web.ecore.model.EcoreModelStateImpl;
import org.eclipse.emf.henshin.web.ecore.model.EcoreSourceModelStorage;
import org.eclipse.emf.henshin.web.ecore.provider.EcoreToolPaletteItemProvider;
import org.eclipse.glsp.server.actions.ActionHandler;
import org.eclipse.glsp.server.di.MultiBinding;
import org.eclipse.glsp.server.diagram.DiagramConfiguration;
import org.eclipse.glsp.server.emf.EMFIdGenerator;
import org.eclipse.glsp.server.emf.EMFSourceModelStorage;
import org.eclipse.glsp.server.emf.idgen.AttributeIdGenerator;
import org.eclipse.glsp.server.features.core.model.GModelFactory;
import org.eclipse.glsp.server.features.toolpalette.ToolPaletteItemProvider;
import org.eclipse.glsp.server.operations.OperationHandler;

public class EcoreDiagramModule extends HenshinDiagramModule {

    @Override
    protected Class<? extends DiagramConfiguration> bindDiagramConfiguration() {
        return HenshinEditorDiagramConfiguration.class;
    }

    @Override
    protected Class<? extends EMFSourceModelStorage> bindSourceModelStorage() {
        return EcoreSourceModelStorage.class;
    }

    @Override
    public Class<? extends GModelFactory> bindGModelFactory() {
        return EcoreGModelFactory.class;
    }

    @Override
    protected Class<? extends EMFIdGenerator> bindEMFIdGenerator() {
        return AttributeIdGenerator.class;
    }

    @Override
    protected Class<? extends ToolPaletteItemProvider> bindToolPaletteItemProvider() {
        return EcoreToolPaletteItemProvider.class;
    }

    @Override
    protected void configureActionHandlers(final MultiBinding<ActionHandler> binding) {
        super.configureActionHandlers(binding);

        binding.add(GetEcoreAttributesHandler.class);
        binding.add(GetEcoreOperationsHandler.class);
    }

    @Override
    protected void configureOperationHandlers(final MultiBinding<OperationHandler<?>> binding) {
        super.configureOperationHandlers(binding);

        binding.add(ChangeBoundsOperationHandler.class);
        binding.add(ChangeRoutingPointsOperationHandler.class);

        binding.add(CreateEcoreNodeHandler.class);
        binding.add(CreateEcoreEdgeHandler.class);
        binding.add(DeleteEcoreNodeHandler.class);
        binding.add(EditEcoreNodeHandler.class);
        binding.add(ManageEcoreAttributesHandler.class);
        binding.add(ManageEcoreOperationsHandler.class);
        binding.add(ManageEcoreDataTypeHandler.class);
        binding.add(ManageEcoreEnumLiteralsHandler.class);
        binding.add(ManageEcoreReferencesHandler.class);
    }

    @Override
    public String getDiagramType() {
        return "ecore-diagram";
    }

    @Override
    protected void configure() {
        super.configure();
        configureEcoreModelState(bindGModelState());
    }

    protected void configureEcoreModelState(final Class<? extends EcoreModelState> emfStateClass) {
        bind(EcoreModelState.class).to(emfStateClass).in(Singleton.class);
    }

    protected Class<? extends EcoreModelState> bindGModelState() {
        return EcoreModelStateImpl.class;
    }
}