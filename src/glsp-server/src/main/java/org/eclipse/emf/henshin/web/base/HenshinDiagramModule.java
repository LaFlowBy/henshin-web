package org.eclipse.emf.henshin.web.base;

import com.google.inject.Singleton;
import org.eclipse.emf.henshin.web.XMI.model.XMIModelStateImpl;
import org.eclipse.emf.henshin.web.base.handler.ListRulesActionHandler;
import org.eclipse.emf.henshin.web.base.handler.CreateProjectOperationHandler;
import org.eclipse.emf.henshin.web.XMI.handler.CreateInstanceFileOperationHandler;
import org.eclipse.emf.henshin.web.base.model.HenshinEditingDomainFactory;
import org.eclipse.emf.henshin.web.base.model.HenshinModelState;
import org.eclipse.emf.henshin.web.base.service.HenshinRuleSynchronizationService;
import org.eclipse.emf.henshin.web.base.service.XMIReferenceSynchronizationService;
import org.eclipse.glsp.server.actions.ActionHandler;
import org.eclipse.glsp.server.di.MultiBinding;
import org.eclipse.glsp.server.emf.EMFDiagramModule;
import org.eclipse.glsp.server.emf.EMFEditingDomainFactory;
import org.eclipse.glsp.server.emf.notation.EMFSemanticIdConverter;
import org.eclipse.glsp.server.operations.OperationHandler;

public abstract class HenshinDiagramModule extends EMFDiagramModule {

    @Override
    protected void configure() {
        super.configure();
        configureHenshinModelState(bindGModelState());
        bind(XMIReferenceSynchronizationService.class).in(Singleton.class);
        bind(HenshinRuleSynchronizationService.class).in(Singleton.class);
    }

    protected void configureHenshinModelState(final Class<? extends HenshinModelState> stateClass) {
        bind(HenshinModelState.class).to(stateClass).in(Singleton.class);
    }

    protected Class<? extends HenshinModelState> bindGModelState() {
        return XMIModelStateImpl.class;
    }

    @Override
    protected void configureActionHandlers(final MultiBinding<ActionHandler> binding) {
        super.configureActionHandlers(binding);

        binding.add(ListRulesActionHandler.class);
    }

    @Override
    protected void configureOperationHandlers(final MultiBinding<OperationHandler<?>> binding) {
        super.configureOperationHandlers(binding);

        binding.add(CreateProjectOperationHandler.class);
        binding.add(CreateInstanceFileOperationHandler.class);
    }

    @Override
    protected void configureBase() {
        super.configureBase();
        configureEMFSemanticIdConverter(bindEMFSemanticIdConverter());
    }

    protected Class<? extends EMFSemanticIdConverter> bindEMFSemanticIdConverter() {
        return EMFSemanticIdConverter.Default.class;
    }

    protected void configureEMFSemanticIdConverter(
            final Class<? extends EMFSemanticIdConverter> converterClass) {
        bind(converterClass).in(Singleton.class);
        bind(EMFSemanticIdConverter.class).to(converterClass);
    }

    @Override
    protected Class<? extends EMFEditingDomainFactory> bindEMFEditingDomainFactory() {
        return HenshinEditingDomainFactory.class;
    }
}
