/*******************************************************************************
 * Copyright (c) 2021-2023 EclipseSource and others.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v. 2.0 which is available at
 * https://www.eclipse.org/legal/epl-2.0, or the MIT License which is
 * available at https://opensource.org/licenses/MIT.
 *
 * SPDX-License-Identifier: EPL-2.0 OR MIT
 ******************************************************************************/
package org.eclipse.emf.henshin.web.ecore.handler;

import java.util.Optional;

import org.eclipse.emf.common.command.Command;
import org.eclipse.emf.common.command.CompoundCommand;
import org.eclipse.emf.ecore.EDataType;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.edit.command.SetCommand;
import org.eclipse.emf.edit.domain.EditingDomain;
import org.eclipse.emf.henshin.web.ecore.actions.ManageEcoreDataTypeOperation;
import org.eclipse.emf.henshin.web.ecore.actions.ManageEcoreDataTypeOperation.EcoreDataTypeDto;
import org.eclipse.emf.henshin.web.ecore.actions.CloseXmiFilesAction;
import org.eclipse.emf.henshin.web.ecore.model.EcoreModelState;
import org.eclipse.emf.henshin.web.ecore.service.InstanceModelNotationService;
import org.eclipse.glsp.server.actions.ActionDispatcher;
import org.eclipse.glsp.server.emf.EMFOperationHandler;

import com.google.inject.Inject;

/**
 * Handler for managing DataType properties in Ecore DataTypes.
 * This handler processes operations to update DataType properties
 * for EDataType elements.
 */
public class ManageEcoreDataTypeHandler extends EMFOperationHandler<ManageEcoreDataTypeOperation> {

    @Inject
    protected EcoreModelState modelState;

    @Inject
    protected InstanceModelNotationService notationService;

    @Inject
    protected ActionDispatcher actionDispatcher;

    @Override
    public Optional<Command> createCommand(ManageEcoreDataTypeOperation operation) {
        String elementId = operation.getElementId();
        EcoreDataTypeDto properties = operation.getProperties();

        Optional<EObject> element = modelState.getIndex().getSemantic(elementId);
        if (element.isEmpty() || !(element.get() instanceof EDataType)) {
            return Optional.empty();
        }

        EDataType dataType = (EDataType) element.get();
        EditingDomain editingDomain = modelState.getEditingDomain();
        CompoundCommand compoundCommand = new CompoundCommand("Update DataType Properties");

        try {
            if (properties.getName() != null && !properties.getName().equals(dataType.getName())) {
                compoundCommand.append(SetCommand.create(editingDomain, dataType,
                        dataType.eClass().getEStructuralFeature("name"), properties.getName()));

                notationService.markMetamodelChanged();
            }

            String newInstanceClassName = properties.getInstanceClassName();
            String currentInstanceClassName = dataType.getInstanceClassName();
            if ((newInstanceClassName != null && !newInstanceClassName.equals(currentInstanceClassName)) ||
                    (newInstanceClassName == null && currentInstanceClassName != null)) {
                compoundCommand.append(SetCommand.create(editingDomain, dataType,
                        dataType.eClass().getEStructuralFeature("instanceClassName"),
                        newInstanceClassName == null || newInstanceClassName.trim().isEmpty() ? null
                                : newInstanceClassName));
            }

            String newInstanceTypeName = properties.getInstanceTypeName();
            String currentInstanceTypeName = dataType.getInstanceTypeName();
            if ((newInstanceTypeName != null && !newInstanceTypeName.equals(currentInstanceTypeName)) ||
                    (newInstanceTypeName == null && currentInstanceTypeName != null)) {
                compoundCommand.append(SetCommand.create(editingDomain, dataType,
                        dataType.eClass().getEStructuralFeature("instanceTypeName"),
                        newInstanceTypeName == null || newInstanceTypeName.trim().isEmpty() ? null
                                : newInstanceTypeName));
            }

            boolean newSerializable = properties.isSerializable();
            boolean currentSerializable = dataType.isSerializable();
            if (newSerializable != currentSerializable) {
                compoundCommand.append(SetCommand.create(editingDomain, dataType,
                        dataType.eClass().getEStructuralFeature("serializable"), newSerializable));
            }

            return compoundCommand.getCommandList().isEmpty() ? Optional.empty() : Optional.of(compoundCommand);

        } catch (Exception e) {
            return Optional.empty();
        }
    }
}
