package org.eclipse.emf.henshin.web.ecore.handler;

import java.util.Optional;

import org.eclipse.emf.common.command.Command;
import org.eclipse.emf.ecore.*;
import org.eclipse.emf.edit.command.AddCommand;
import org.eclipse.emf.edit.domain.EditingDomain;
import org.eclipse.emf.henshin.web.ecore.EcoreTypes;
import org.eclipse.emf.henshin.web.ecore.model.EcoreModelState;
import org.eclipse.emf.henshin.web.ecore.service.InstanceModelNotationService;
import org.eclipse.glsp.graph.DefaultTypes;
import org.eclipse.glsp.server.emf.EMFCreateOperationHandler;
import org.eclipse.glsp.server.operations.CreateEdgeOperation;

import com.google.inject.Inject;

public class CreateEcoreEdgeHandler extends EMFCreateOperationHandler<CreateEdgeOperation> {

    @Inject
    protected EcoreModelState modelState;

    @Inject
    protected InstanceModelNotationService notationService;

    public CreateEcoreEdgeHandler() {
        super(DefaultTypes.EDGE);
    }

    @Override
    public Optional<Command> createCommand(CreateEdgeOperation operation) {
        String sourceElementId = operation.getSourceElementId();
        String targetElementId = operation.getTargetElementId();
        String edgeType = operation.getArgs().getOrDefault("edgeType", EcoreTypes.REFERENCE);
        Boolean createOpposite = Boolean.parseBoolean(
                operation.getArgs().getOrDefault("createOpposite", "false"));

        Optional<EObject> sourceElement = modelState.getIndex().getSemantic(sourceElementId);
        Optional<EObject> targetElement = modelState.getIndex().getSemantic(targetElementId);

        if (sourceElement.isPresent() && sourceElement.get() instanceof EClass
                && targetElement.isPresent() && targetElement.get() instanceof EClass) {

            Optional<Command> command = Optional.empty();

            if (EcoreTypes.INHERITANCE.equals(edgeType)) {
                command = createInheritance((EClass) sourceElement.get(), (EClass) targetElement.get());
            } else if (EcoreTypes.COMPOSITION.equals(edgeType)) {
                command = createComposition((EClass) sourceElement.get(), (EClass) targetElement.get());
            } else {
                command = createReference((EClass) sourceElement.get(), (EClass) targetElement.get(), createOpposite);
            }

            if (command.isPresent()) {
                notationService.markMetamodelChanged();
            }

            return command;
        }

        return Optional.empty();
    }

    private Optional<Command> createReference(EClass sourceClass, EClass targetClass, Boolean createOpposite) {
        EditingDomain editingDomain = modelState.getEditingDomain();

        if (createOpposite) {
            return createReferenceWithOpposite(sourceClass, targetClass, editingDomain);
        } else {
            EReference existingOppositeReference = findExistingReferenceFromTo(targetClass, sourceClass);
            if (existingOppositeReference != null) {

                return addOppositeReference(sourceClass, targetClass, existingOppositeReference, editingDomain);
            } else {
                return createSingleReference(sourceClass, targetClass, editingDomain);
            }
        }
    }

    private static Optional<Command> createSingleReference(EClass sourceClass, EClass targetClass,
            EditingDomain editingDomain) {
        EReference reference = EcoreFactory.eINSTANCE.createEReference();
        reference.setName(targetClass.getName().toLowerCase());
        reference.setEType(targetClass);

        return Optional.of(AddCommand.create(editingDomain, sourceClass,
                EcorePackage.Literals.ECLASS__ESTRUCTURAL_FEATURES, reference));
    }

    private static Optional<Command> addOppositeReference(EClass sourceClass, EClass targetClass,
            EReference existingOppositeReference, EditingDomain editingDomain) {
        EReference newReference = EcoreFactory.eINSTANCE.createEReference();
        newReference.setName(targetClass.getName().toLowerCase());
        newReference.setEType(targetClass);
        newReference.setEOpposite(existingOppositeReference);
        existingOppositeReference.setEOpposite(newReference);

        return Optional.of(AddCommand.create(editingDomain, sourceClass,
                EcorePackage.Literals.ECLASS__ESTRUCTURAL_FEATURES, newReference));
    }

    private static Optional<Command> createReferenceWithOpposite(EClass sourceClass, EClass targetClass,
            EditingDomain editingDomain) {
        EReference sourceToTarget = EcoreFactory.eINSTANCE.createEReference();
        sourceToTarget.setName(targetClass.getName().toLowerCase());
        sourceToTarget.setEType(targetClass);

        EReference targetToSource = EcoreFactory.eINSTANCE.createEReference();
        targetToSource.setName(sourceClass.getName().toLowerCase());
        targetToSource.setEType(sourceClass);

        sourceToTarget.setEOpposite(targetToSource);
        targetToSource.setEOpposite(sourceToTarget);

        org.eclipse.emf.common.command.CompoundCommand compoundCommand = new org.eclipse.emf.common.command.CompoundCommand();
        compoundCommand.append(AddCommand.create(editingDomain, sourceClass,
                EcorePackage.Literals.ECLASS__ESTRUCTURAL_FEATURES, sourceToTarget));
        compoundCommand.append(AddCommand.create(editingDomain, targetClass,
                EcorePackage.Literals.ECLASS__ESTRUCTURAL_FEATURES, targetToSource));

        return Optional.of(compoundCommand);
    }

    private EReference findExistingReferenceFromTo(EClass fromClass, EClass toClass) {
        for (EReference reference : fromClass.getEReferences()) {
            if (reference.getEType() == toClass && reference.getEOpposite() == null) {
                return reference;
            }
        }
        return null;
    }

    private Optional<Command> createInheritance(EClass sourceClass, EClass targetClass) {
        EditingDomain editingDomain = modelState.getEditingDomain();

        return Optional.of(AddCommand.create(editingDomain, sourceClass,
                EcorePackage.Literals.ECLASS__ESUPER_TYPES, targetClass));
    }

    private Optional<Command> createComposition(EClass sourceClass, EClass targetClass) {
        EditingDomain editingDomain = modelState.getEditingDomain();
        return createSingleComposition(sourceClass, targetClass, editingDomain);
    }

    private static Optional<Command> createSingleComposition(EClass sourceClass, EClass targetClass,
            EditingDomain editingDomain) {
        EReference composition = EcoreFactory.eINSTANCE.createEReference();
        composition.setName(targetClass.getName().toLowerCase());
        composition.setEType(targetClass);
        composition.setUpperBound(-1);
        composition.setContainment(true);

        return Optional.of(AddCommand.create(editingDomain, sourceClass,
                EcorePackage.Literals.ECLASS__ESTRUCTURAL_FEATURES, composition));
    }

    @Override
    public String getLabel() {
        return "Create Ecore Edge";
    }
}
