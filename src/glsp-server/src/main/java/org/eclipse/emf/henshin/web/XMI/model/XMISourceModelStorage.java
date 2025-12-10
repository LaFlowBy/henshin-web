package org.eclipse.emf.henshin.web.XMI.model;

import java.io.File;
import java.io.IOException;
import java.util.Collections;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.eclipse.emf.henshin.interpreter.impl.EGraphImpl;
import org.eclipse.emf.henshin.web.base.layout.XMINotationFactory;
import org.eclipse.emf.henshin.web.base.model.HenshinEditingDomainFactory;
import org.eclipse.emf.henshin.web.base.model.HenshinSourceModelStorage;
import org.eclipse.glsp.server.emf.EMFSourceModelStorage;
import org.eclipse.glsp.server.emf.model.notation.Diagram;
import org.eclipse.glsp.server.emf.model.notation.NotationFactory;
import com.google.inject.Inject;

public class XMISourceModelStorage extends HenshinSourceModelStorage {
    private static final String ECORE_EXTENSION = "ecore";

    @Inject
    protected XMIModelState modelState;

    protected static Logger LOGGER = LogManager.getLogger(EMFSourceModelStorage.class.getSimpleName());

    @Inject
    protected HenshinEditingDomainFactory editingDomainFactory;

    protected void doLoadSourceModel(final ResourceSet resourceSet, final URI sourceURI, final URI rulesFileURI) {
        loadInstanceModel(resourceSet, sourceURI);
        loadNotationModel(resourceSet, sourceURI);
        loadRulesModule(resourceSet, rulesFileURI);

    }

    protected void loadInstanceModel(final ResourceSet resourceSet, final URI sourceURI) {
        loadHenshinResource(resourceSet, sourceURI).ifPresent(modelState::setInstanceModel);
    }

    protected void intiNotationModel(ResourceSet resourceSet, URI resourceURI) {
        URI notationURI = deriveNotationModelURI(resourceURI);
        File notationFile = new File(notationURI.toFileString());
        Resource notationResource = resourceSet.createResource(notationURI);
        if (!notationFile.exists()) {
            try {
                Resource resource = resourceSet.getResource(resourceURI, true);
                Diagram diagram = XMINotationFactory.createXMINotationDiagram(new EGraphImpl(resource));
                diagram.setSemanticElement(NotationFactory.eINSTANCE.createSemanticElementReference());

                notationResource.getContents().add(diagram);

                try {
                    notationResource.save(Collections.EMPTY_MAP);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            } catch (Exception e) {
                LOGGER.error("Failed to load resource for notation model creation: " + resourceURI, e);
                Diagram diagram = NotationFactory.eINSTANCE.createDiagram();
                diagram.setSemanticElement(NotationFactory.eINSTANCE.createSemanticElementReference());
                notationResource.getContents().add(diagram);

                try {
                    notationResource.save(Collections.EMPTY_MAP);
                } catch (IOException saveException) {
                    LOGGER.error("Failed to save fallback notation model: " + notationURI, saveException);
                    throw new RuntimeException("Failed to create notation model", saveException);
                }
            }
        }
    }
}
