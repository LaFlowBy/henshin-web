package org.eclipse.emf.henshin.web.XMI.handler;

import com.google.inject.Inject;
import org.eclipse.emf.common.command.Command;
import org.eclipse.emf.henshin.web.XMI.actions.CreateInstanceFileOperation;
import org.eclipse.emf.henshin.web.base.utils.XmiFileUtils;
import org.eclipse.glsp.server.actions.ActionDispatcher;
import org.eclipse.glsp.server.emf.EMFOperationHandler;
import org.eclipse.glsp.server.utils.MessageActionUtil;

import java.util.Optional;

public class CreateInstanceFileOperationHandler extends EMFOperationHandler<CreateInstanceFileOperation> {

    @Inject
    private ActionDispatcher actionDispatcher;

    @Override
    public Optional<Command> createCommand(CreateInstanceFileOperation operation) {
        try {
            createInstanceFile(operation);
            actionDispatcher.dispatch(
                    MessageActionUtil
                            .info("Instance file '" + operation.getFileName() + ".xmi' created successfully!"));
            return Optional.empty();
        } catch (Exception e) {
            actionDispatcher.dispatch(MessageActionUtil.error("Failed to create instance file: " + e.getMessage()));
            return Optional.empty();
        }
    }

    private void createInstanceFile(CreateInstanceFileOperation operation) throws Exception {
        if (operation.getFileName() == null || operation.getFileName().trim().isEmpty()) {
            throw new IllegalArgumentException("File name cannot be null or empty");
        }

        if (operation.getFolderPath() == null || operation.getFolderPath().trim().isEmpty()) {
            throw new IllegalArgumentException("Folder path cannot be null or empty");
        }

        if (operation.getEcoreFilePath() == null || operation.getEcoreFilePath().trim().isEmpty()) {
            throw new IllegalArgumentException("Ecore file path cannot be null or empty");
        }

        XmiFileUtils.createXmiFile(
                operation.getFolderPath(),
                operation.getFileName(),
                operation.getEcoreFilePath());
    }
}