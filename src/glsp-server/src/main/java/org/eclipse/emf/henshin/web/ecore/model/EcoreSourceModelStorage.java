package org.eclipse.emf.henshin.web.ecore.model;

import com.google.inject.Inject;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.eclipse.emf.henshin.interpreter.impl.EGraphImpl;
import org.eclipse.emf.henshin.web.base.layout.EcoreNotationFactory;
import org.eclipse.emf.henshin.web.base.model.HenshinSourceModelStorage;
import org.eclipse.emf.henshin.web.ecore.actions.CloseXmiFilesAction;
import org.eclipse.emf.henshin.web.ecore.service.InstanceModelNotationService;
import org.eclipse.glsp.server.actions.ActionDispatcher;
import org.eclipse.glsp.server.actions.SaveModelAction;
import org.eclipse.glsp.server.emf.model.notation.Diagram;
import org.eclipse.glsp.server.emf.model.notation.NotationFactory;
import java.io.File;
import java.io.IOException;
import java.util.Collections;

public class EcoreSourceModelStorage extends HenshinSourceModelStorage {
    private static final String ECORE_EXTENSION = "ecore";

    @Inject
    protected EcoreModelState modelState;

    @Inject
    protected InstanceModelNotationService notationService;

    @Inject
    protected ActionDispatcher actionDispatcher;

    protected void doLoadSourceModel(final ResourceSet resourceSet, final URI sourceURI, final URI rulesFileURI) {
        loadMetaModel(resourceSet, sourceURI);
        loadRulesModule(resourceSet, rulesFileURI);
        loadNotationModel(resourceSet, sourceURI);
    }

    @Override
    protected void intiNotationModel(ResourceSet resourceSet, URI resourceURI) {
        URI notationURI = deriveNotationModelURI(resourceURI);
        File notationFile = new File(notationURI.toFileString());
        Resource notationResource = resourceSet.createResource(notationURI);
        if (!notationFile.exists()) {
            Resource resource = resourceSet.getResource(resourceURI, true);
            Diagram diagram = EcoreNotationFactory.createEcoreNotationDiagram(new EGraphImpl(resource));
            diagram.setSemanticElement(NotationFactory.eINSTANCE.createSemanticElementReference());

            notationResource.getContents().add(diagram);

            try {
                notationResource.save(Collections.EMPTY_MAP);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

    protected void loadMetaModel(final ResourceSet resourceSet, final URI sourceURI) {
        loadHenshinResource(resourceSet, sourceURI).ifPresent(modelState::setMetaModel);
    }

    @Override
    public void saveSourceModel(final SaveModelAction action) {
        boolean savedEcoreFile = false;

        for (Resource resource : modelState.getResourceSet().getResources()) {
            if (resource.getURI() != null) {
                try {
                    resource.save(Collections.EMPTY_MAP);

                    if (ECORE_EXTENSION.equals(resource.getURI().fileExtension())) {
                        savedEcoreFile = true;
                    }
                } catch (IOException e) {
                    LOGGER.error("Could not save resource: " + resource.getURI(), e);
                    throw new org.eclipse.glsp.server.types.GLSPServerException(
                            "Could not save model to file: " + resource.getURI(), e);
                }
            }
        }

        if (savedEcoreFile) {
            boolean clearedNotations = notationService.handleMetamodelSaved();

            if (clearedNotations) {
                actionDispatcher.dispatch(new CloseXmiFilesAction());
            }
        }
    }
}
