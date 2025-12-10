package org.eclipse.emf.henshin.web.ecore.handler;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.eclipse.emf.common.command.Command;
import org.eclipse.emf.common.command.CompoundCommand;
import org.eclipse.emf.ecore.*;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.edit.command.RemoveCommand;
import org.eclipse.emf.edit.domain.EditingDomain;
import org.eclipse.emf.henshin.web.ecore.model.EcoreModelState;
import org.eclipse.glsp.server.emf.EMFOperationHandler;
import org.eclipse.glsp.server.emf.model.notation.NotationElement;
import org.eclipse.glsp.server.emf.model.notation.NotationPackage;
import org.eclipse.glsp.server.operations.DeleteOperation;

import com.google.inject.Inject;

public class DeleteEcoreNodeHandler extends EMFOperationHandler<DeleteOperation> {

    @Inject
    protected EcoreModelState modelState;

    @Override
    public Optional<Command> createCommand(final DeleteOperation operation) {
        List<String> elementIds = operation.getElementIds();
        if (elementIds == null || elementIds.size() == 0) {
            return Optional.empty();
        }

        List<Command> commands = createDeleteCommands(elementIds);
        return commands.isEmpty() ? Optional.empty() : Optional.of(new CompoundCommand(commands));
    }

    private List<Command> createDeleteCommands(final List<String> elementIds) {
        List<Command> commands = new ArrayList<>();
        EditingDomain editingDomain = modelState.getEditingDomain();
        Resource metaModel = modelState.getMetaModel();
        EPackage rootPackage = (EPackage) metaModel.getContents().get(0);

        for (String elementId : elementIds) {
            Optional<EObject> element = modelState.getIndex().getSemantic(elementId);
            if (element.isPresent()) {
                if (element.get() instanceof EClassifier eClass) {
                    deleteClassNode(eClass, commands, editingDomain, rootPackage);

                } else if (element.get() instanceof EReference reference) {
                    deleteReferenceEdge(reference, commands, editingDomain);
                }
            } else {
                deleteInheritanceEdge(elementId, commands, editingDomain);
            }
        }
        return commands;
    }

    private void deleteInheritanceEdge(String elementId, List<Command> commands, EditingDomain editingDomain) {
        var edge = modelState.getIndex().getInheritanceEdge(elementId);
        if (edge.isPresent()) {
            EClass lower = (EClass) modelState.getIndex().getSemantic(edge.get().getSourceId()).orElse(null);
            EClass superclass = (EClass) modelState.getIndex().getSemantic(edge.get().getTargetId())
                    .orElse(null);
            commands.add(RemoveCommand.create(editingDomain, lower,
                    EcorePackage.Literals.ECLASS__ESUPER_TYPES, superclass));
        }
    }

    private void deleteClassNode(EClassifier eClass, List<Command> commands, EditingDomain editingDomain,
            EPackage rootPackage) {
        commands.add(RemoveCommand.create(editingDomain, rootPackage,
                EcorePackage.Literals.EPACKAGE__ECLASSIFIERS, eClass));
        NotationElement notationElement = modelState.getIndex().getNotation(eClass.getName()).orElse(null);
        if(notationElement != null) {
            commands.add(RemoveCommand.create(editingDomain, modelState.getNotationModel(),
                    NotationPackage.Literals.DIAGRAM__ELEMENTS, notationElement));
        }
        cleanupReferences(eClass, rootPackage, commands, editingDomain);
    }

    private static void deleteReferenceEdge(EReference reference, List<Command> commands, EditingDomain editingDomain) {
        EReference opposite = reference.getEOpposite();
        if (opposite != null) {
            reference.setEOpposite(null);
            opposite.setEOpposite(null);

            commands.add(RemoveCommand.create(editingDomain, opposite.getEContainingClass(),
                    EcorePackage.Literals.ECLASS__ESTRUCTURAL_FEATURES, opposite));
        }

        commands.add(RemoveCommand.create(editingDomain, reference.getEContainingClass(),
                EcorePackage.Literals.ECLASS__ESTRUCTURAL_FEATURES, reference));
    }

    private void cleanupReferences(EClassifier deletedElement, EPackage rootPackage,
            List<Command> commands, EditingDomain editingDomain) {
        if (deletedElement instanceof EClass) {
            EClass deletedClass = (EClass) deletedElement;

            for (EClassifier classifier : rootPackage.getEClassifiers()) {
                if (classifier instanceof EClass) {
                    EClass eClass = (EClass) classifier;

                    if (eClass.getESuperTypes().contains(deletedClass)) {
                        commands.add(RemoveCommand.create(editingDomain, eClass,
                                EcorePackage.Literals.ECLASS__ESUPER_TYPES, deletedClass));
                    }

                    List<EReference> referencesToRemove = new ArrayList<>();
                    for (EReference ref : eClass.getEReferences()) {
                        if (ref.getEType() == deletedClass) {
                            referencesToRemove.add(ref);
                        }
                    }
                    for (EReference ref : referencesToRemove) {
                        commands.add(RemoveCommand.create(editingDomain, eClass,
                                EcorePackage.Literals.ECLASS__ESTRUCTURAL_FEATURES, ref));
                    }

                    List<EAttribute> attributesToRemove = new ArrayList<>();
                    for (EAttribute attr : eClass.getEAttributes()) {
                        if (attr.getEType() == deletedElement) {
                            attributesToRemove.add(attr);
                        }
                    }
                    for (EAttribute attr : attributesToRemove) {
                        commands.add(RemoveCommand.create(editingDomain, eClass,
                                EcorePackage.Literals.ECLASS__ESTRUCTURAL_FEATURES, attr));
                    }
                }
            }
        }
    }
}
