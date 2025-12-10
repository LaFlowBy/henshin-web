package org.eclipse.emf.henshin.web.base.model;

import org.eclipse.emf.common.command.BasicCommandStack;
import org.eclipse.emf.common.notify.AdapterFactory;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.eclipse.emf.edit.domain.AdapterFactoryEditingDomain;
import org.eclipse.emf.edit.domain.EditingDomain;
import org.eclipse.emf.edit.provider.ComposedAdapterFactory;
import org.eclipse.emf.henshin.model.resource.HenshinResourceSet;
import org.eclipse.glsp.server.emf.EMFEditingDomainFactory;

public class HenshinEditingDomainFactory implements EMFEditingDomainFactory {

    private String metaModelPath;

    @Override
    public EditingDomain createEditingDomain() {
        return new AdapterFactoryEditingDomain(createAdapterFactory(), createCommandStack(), createResourceSet());
    }

    protected BasicCommandStack createCommandStack() {
        return new BasicCommandStack();
    }

    protected AdapterFactory createAdapterFactory() {
        return new ComposedAdapterFactory(ComposedAdapterFactory.Descriptor.Registry.INSTANCE);
    }

    protected ResourceSet createResourceSet() {
        return new HenshinResourceSet(this.metaModelPath);
    }

    public void setMetaModelPath(String metaModelPath) {
        this.metaModelPath = metaModelPath;
    }
}
