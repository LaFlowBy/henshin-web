package org.eclipse.emf.henshin.web.base.handler;

import com.google.inject.Inject;
import org.eclipse.emf.common.command.Command;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.*;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.eclipse.emf.ecore.resource.impl.ResourceSetImpl;
import org.eclipse.emf.ecore.xmi.impl.XMIResourceFactoryImpl;
import org.eclipse.emf.henshin.model.*;
import org.eclipse.emf.henshin.web.base.actions.CreateProjectOperation;
import org.eclipse.emf.henshin.web.base.utils.XmiFileUtils;
import org.eclipse.glsp.server.actions.ActionDispatcher;
import org.eclipse.glsp.server.emf.EMFOperationHandler;
import org.eclipse.glsp.server.utils.MessageActionUtil;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.Optional;

public class CreateProjectOperationHandler extends EMFOperationHandler<CreateProjectOperation> {

    @Inject
    private ActionDispatcher actionDispatcher;

    @Override
    public Optional<Command> createCommand(CreateProjectOperation operation) {
        try {
            createProjectFiles(operation.getFolderPath(), operation.getProjectName(), operation);
            actionDispatcher.dispatch(
                    MessageActionUtil.info("Project folder '" + operation.getProjectName()
                            + "' created successfully with Henshin files!"));
            return Optional.empty();
        } catch (Exception e) {
            actionDispatcher.dispatch(MessageActionUtil.error("Failed to create project: " + e.getMessage()));
            return Optional.empty();
        }
    }

    private void createProjectFiles(String folderPath, String projectName, CreateProjectOperation operation)
            throws IOException {

        String actualPath = folderPath;
        int colonIndex = folderPath.indexOf(':');
        if (colonIndex != -1 && colonIndex + 1 < folderPath.length()) {
            actualPath = folderPath.substring(colonIndex + 1);
        }
        Path parentFolder = Paths.get(actualPath);

        // Create project folder inside the specified parent folder
        Path projectFolder = parentFolder.resolve(projectName);
        projectFolder.toFile().mkdirs();

        boolean skipEcoreCreation = operation.getArgs() != null &&
                Boolean.TRUE.equals(operation.getArgs().get("skipEcoreCreation"));

        if (!skipEcoreCreation) {
            createEcoreFile(projectFolder, projectName);
        }

        createHenshinFile(projectFolder, projectName);

//        XmiFileUtils.createXmiFile(projectFolder, projectName);
    }

    private void createEcoreFile(Path folder, String projectName) throws IOException {
        ResourceSet resourceSet = new ResourceSetImpl();
        resourceSet.getResourceFactoryRegistry().getExtensionToFactoryMap().put("ecore", new XMIResourceFactoryImpl());

        EPackage ePackage = EcoreFactory.eINSTANCE.createEPackage();
        ePackage.setName(projectName);
        ePackage.setNsURI("http://" + projectName.toLowerCase());
        ePackage.setNsPrefix(projectName.toLowerCase());

        EClass exampleClass = EcoreFactory.eINSTANCE.createEClass();
        exampleClass.setName("ExampleClass");

        EAttribute nameAttribute = EcoreFactory.eINSTANCE.createEAttribute();
        nameAttribute.setName("name");
        nameAttribute.setEType(EcorePackage.Literals.ESTRING);

        exampleClass.getEStructuralFeatures().add(nameAttribute);
        ePackage.getEClassifiers().add(exampleClass);

        URI fileURI = URI.createFileURI(folder.resolve(projectName + ".ecore").toString());
        Resource resource = resourceSet.createResource(fileURI);
        resource.getContents().add(ePackage);
        resource.save(Collections.EMPTY_MAP);
    }

    private void createHenshinFile(Path folder, String projectName) throws IOException {
        ResourceSet resourceSet = new ResourceSetImpl();
        resourceSet.getResourceFactoryRegistry().getExtensionToFactoryMap().put("henshin",
                new XMIResourceFactoryImpl());

        org.eclipse.emf.henshin.model.Module henshinModule = HenshinFactory.eINSTANCE.createModule();
        henshinModule.setName(projectName);

        Rule exampleRule = HenshinFactory.eINSTANCE.createRule();
        exampleRule.setName("ExampleRule");

        Graph lhs = HenshinFactory.eINSTANCE.createGraph();
        lhs.setName("LHS");
        Graph rhs = HenshinFactory.eINSTANCE.createGraph();
        rhs.setName("RHS");

        exampleRule.setLhs(lhs);
        exampleRule.setRhs(rhs);
        henshinModule.getUnits().add(exampleRule);

        URI fileURI = URI.createFileURI(folder.resolve(projectName + ".henshin").toString());
        Resource resource = resourceSet.createResource(fileURI);
        resource.getContents().add(henshinModule);
        resource.save(Collections.EMPTY_MAP);
    }
}
