package org.eclipse.emf.henshin.web.base.model;

import com.google.inject.Inject;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.emf.ecore.EcorePackage;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.eclipse.emf.ecore.xmi.impl.XMIResourceFactoryImpl;
import org.eclipse.emf.edit.domain.EditingDomain;
import org.eclipse.emf.henshin.model.Module;
import org.eclipse.emf.henshin.model.resource.HenshinResourceSet;
import org.eclipse.glsp.server.actions.SaveModelAction;
import org.eclipse.glsp.server.emf.EMFSourceModelStorage;
import org.eclipse.glsp.server.emf.model.notation.Diagram;
import org.eclipse.glsp.server.emf.model.notation.NotationPackage;
import org.eclipse.glsp.server.emf.notation.util.NotationUtil;
import org.eclipse.glsp.server.features.core.model.RequestModelAction;
import org.eclipse.glsp.server.types.GLSPServerException;
import org.eclipse.glsp.server.utils.ClientOptionsUtil;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.Collections;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public abstract class HenshinSourceModelStorage extends EMFSourceModelStorage {

    @Inject
    protected HenshinModelState modelState;

    protected static Logger LOGGER = LogManager.getLogger(EMFSourceModelStorage.class.getSimpleName());

    @Inject
    protected HenshinEditingDomainFactory editingDomainFactory;

    @Override
    public void loadSourceModel(final RequestModelAction action) {
        String sourceURI = ClientOptionsUtil.getSourceUri(action.getOptions())
                .orElseThrow(() -> new GLSPServerException("No source URI given to load model!"));
        URI resourceURI = URI.createFileURI(sourceURI);
        File folder = new File(sourceURI).getParentFile();
        editingDomainFactory.setMetaModelPath(folder.getAbsolutePath());

          String metaFilePath = Arrays.stream(Objects.requireNonNull(folder.listFiles()))
                .filter(f -> f.getAbsolutePath().contains(".ecore"))
                .findFirst().get().getAbsolutePath();

        Optional<File> rulesFile = Arrays.stream(Objects.requireNonNull(folder.listFiles()))
                .filter(f -> f.getAbsolutePath().contains(".henshin"))
                .findFirst();

        URI rulesFileURI = null;
        if (rulesFile.isPresent()) {
            rulesFileURI = URI.createFileURI(rulesFile.get().getAbsolutePath());
        }

        modelState.setMetaModelURI(URI.createFileURI(metaFilePath));

        EditingDomain editingDomain = getOrCreateEditingDomain(resourceURI);
        doLoadSourceModel(editingDomain.getResourceSet(), resourceURI, rulesFileURI);
    }

    protected abstract void doLoadSourceModel(final ResourceSet resourceSet, final URI sourceURI,
            final URI rulesFileURI);

    protected EditingDomain getOrCreateEditingDomain(URI resourceURI) {
        if (modelState.getEditingDomain() != null) {
            return modelState.getEditingDomain();
        }
        EditingDomain editingDomain = editingDomainFactory.createEditingDomain();
        setupResourceSet(editingDomain.getResourceSet(), resourceURI);
        modelState.setEditingDomain(editingDomain);
        return editingDomain;
    }

    protected HenshinResourceSet setupResourceSet(final ResourceSet resourceSet, URI resourceURI) {

        if (resourceSet instanceof HenshinResourceSet henshinResourceSet) {
            EcorePackage.eINSTANCE.eClass();
            NotationPackage.eINSTANCE.eClass();
            henshinResourceSet.getResourceFactoryRegistry().getExtensionToFactoryMap().put("*",
                    new XMIResourceFactoryImpl());

            URI metaModel = modelState.getMetaModelURI();
            Resource ecoreResource = henshinResourceSet.getResource(metaModel, true);
            EPackage myPackage = (EPackage) ecoreResource.getContents().get(0);

            henshinResourceSet.getPackageRegistry().put(myPackage.getNsURI(), myPackage);

            intiNotationModel(resourceSet, resourceURI);

            return henshinResourceSet;
        } else {
            throw new IllegalArgumentException("ResourceSet is not a HenshinResourceSet!");
        }
    }

    protected abstract void intiNotationModel(ResourceSet resourceSet, URI resourceURI);

    public Optional<Resource> loadHenshinResource(final ResourceSet resourceSet, final URI resourceURI) {
        if (!resourceSet.getURIConverter().exists(resourceURI, null)) {
            return Optional.empty();
        }
        try {
            Resource resource = resourceSet.getResource(resourceURI, true);
            if (resource == null) {
                throw new GLSPServerException("Failed to load resource: " + resourceURI);
            }
            return Optional.of(resource);
        } catch (Exception e) {
            LOGGER.error("Failed to load resource: " + resourceURI, e);
            try {
                Resource resource = resourceSet.getResource(resourceURI, false);
                if (resource != null && !resource.isLoaded()) {
                    resource.load(null);
                }
                if (resource != null && !resource.getContents().isEmpty()) {
                    LOGGER.warn("Loaded resource with potential unresolved references: " + resourceURI);
                    return Optional.of(resource);
                }
            } catch (Exception secondaryException) {
                LOGGER.error("Secondary attempt to load resource also failed: " + resourceURI, secondaryException);
            }
            throw new GLSPServerException("Failed to load resource: " + resourceURI, e);
        }
    }

    public Module loadHenshinModule(final HenshinResourceSet resourceSet,
            final URI resourceURI) {
        Module module = resourceSet.getModule(resourceURI, true);
        if (module == null) {
            throw new GLSPServerException("Failed to load module: " + resourceURI);
        }

        return module;
    }

    public void loadRulesModule(final ResourceSet resourceSet, final URI sourceURI) {
        if (sourceURI == null) {
            modelState.setRuleModule(null);
            return;
        }
        if (resourceSet instanceof HenshinResourceSet henshinResourceSet) {
            Module ruleModule = loadHenshinModule(henshinResourceSet, sourceURI);
            modelState.setRuleModule(ruleModule);
        } else {
            throw new IllegalArgumentException("ResourceSet is not a HenshinResourceSet!");
        }
    }

    public void loadNotationModel(final ResourceSet resourceSet, final URI sourceURI) {
        URI notationModelURI = deriveNotationModelURI(sourceURI);

        super.loadResource(resourceSet, notationModelURI, Diagram.class)
                .ifPresent(modelState::setNotationModel);
    }

    public URI deriveNotationModelURI(final URI sourceURI) {
        String filename = sourceURI.trimFileExtension().lastSegment();
        URI parentURI = sourceURI.trimSegments(1);
        if (sourceURI.fileExtension().equals("henshin")) {
            filename = filename + "-henshin";
        }
        if (sourceURI.fileExtension().equals("ecore")) {
            filename = filename + "-ecore";
        }

        return parentURI.appendSegment(".notations")
                .appendSegment(filename)
                .appendFileExtension(NotationUtil.DEFAULT_EXTENSION);
    }

    @Override
    public void saveSourceModel(final SaveModelAction action) {
        for (Resource resource : modelState.getResourceSet().getResources()) {
            if (resource.getURI() != null) {
                try {
                    resource.save(Collections.EMPTY_MAP);
                } catch (IOException e) {
                    LOGGER.error("Could not save resource: " + resource.getURI(), e);
                    throw new GLSPServerException("Could not save model to file: " + resource.getURI(), e);
                }
            }
        }
    }

}
