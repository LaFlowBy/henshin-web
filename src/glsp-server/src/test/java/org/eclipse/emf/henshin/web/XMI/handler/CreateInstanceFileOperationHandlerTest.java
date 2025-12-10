package org.eclipse.emf.henshin.web.XMI.handler;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;

import java.io.File;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.eclipse.emf.common.command.Command;
import org.eclipse.emf.henshin.web.XMI.actions.CreateInstanceFileOperation;
import org.eclipse.glsp.server.actions.Action;
import org.eclipse.glsp.server.actions.ActionDispatcher;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@MockitoSettings(strictness = Strictness.LENIENT)
public class CreateInstanceFileOperationHandlerTest {

    private CreateInstanceFileOperationHandler handler;

    @Mock
    private ActionDispatcher actionDispatcher;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);

        handler = new CreateInstanceFileOperationHandler();

        // Use reflection to set the private field since we are testing
        try {
            Field actionDispatcherField = CreateInstanceFileOperationHandler.class.getDeclaredField("actionDispatcher");
            actionDispatcherField.setAccessible(true);
            actionDispatcherField.set(handler, actionDispatcher);
        } catch (Exception e) {
            fail("Failed to inject mock field");
        }
    }

    @AfterEach
    void cleanup() {
        // Clean up any created files
        if (tempDir != null && Files.exists(tempDir)) {
            try {
                Files.walk(tempDir)
                        .map(Path::toFile)
                        .forEach(File::delete);
            } catch (Exception e) {
                // Ignore cleanup errors
            }
        }
    }

    @Test
    public void testCreateCommand_WithNullFileName() {
        // Arrange
        String folderPath = tempDir.toString();
        String ecoreFilePath = tempDir.resolve("test.ecore").toString();
        CreateInstanceFileOperation operation = new CreateInstanceFileOperation(folderPath, null, ecoreFilePath);

        // Act
        Optional<Command> result = handler.createCommand(operation);

        // Assert
        assertFalse(result.isPresent());

        // Should dispatch error message due to null file name
        verify(actionDispatcher, times(1)).dispatch(any(Action.class));
    }

    @Test
    public void testCreateCommand_WithEmptyFileName() {
        // Arrange
        String folderPath = tempDir.toString();
        String ecoreFilePath = tempDir.resolve("test.ecore").toString();
        CreateInstanceFileOperation operation = new CreateInstanceFileOperation(folderPath, "", ecoreFilePath);

        // Act
        Optional<Command> result = handler.createCommand(operation);

        // Assert
        assertFalse(result.isPresent());

        // Should dispatch error message due to empty file name
        verify(actionDispatcher, times(1)).dispatch(any(Action.class));
    }

    @Test
    public void testCreateCommand_WithNullFolderPath() {
        // Arrange
        String ecoreFilePath = tempDir.resolve("test.ecore").toString();
        CreateInstanceFileOperation operation = new CreateInstanceFileOperation(null, "testFile", ecoreFilePath);

        // Act
        Optional<Command> result = handler.createCommand(operation);

        // Assert
        assertFalse(result.isPresent());

        // Should dispatch error message due to null folder path
        verify(actionDispatcher, times(1)).dispatch(any(Action.class));
    }

    @Test
    public void testCreateCommand_WithNullEcorePath() {
        // Arrange
        String folderPath = tempDir.toString();
        CreateInstanceFileOperation operation = new CreateInstanceFileOperation(folderPath, "testFile", null);

        // Act
        Optional<Command> result = handler.createCommand(operation);

        // Assert
        assertFalse(result.isPresent());

        // Should dispatch error message due to null ecore path
        verify(actionDispatcher, times(1)).dispatch(any(Action.class));
    }

    @Test
    public void testCreateInstanceFileOperation_Constructors() {
        // Test default constructor
        CreateInstanceFileOperation op1 = new CreateInstanceFileOperation();
        assertEquals(CreateInstanceFileOperation.KIND, op1.getKind());
        assertEquals("create-instance-file", op1.getKind());

        // Test three-parameter constructor
        CreateInstanceFileOperation op2 = new CreateInstanceFileOperation("folder", "file", "ecore.path");
        assertEquals("folder", op2.getFolderPath());
        assertEquals("file", op2.getFileName());
        assertEquals("ecore.path", op2.getEcoreFilePath());

        // Test four-parameter constructor
        Map<String, Object> args = new HashMap<>();
        args.put("test", "value");
        CreateInstanceFileOperation op3 = new CreateInstanceFileOperation("folder", "file", "ecore.path", args);
        assertEquals("folder", op3.getFolderPath());
        assertEquals("file", op3.getFileName());
        assertEquals("ecore.path", op3.getEcoreFilePath());
        assertEquals(args, op3.getArgs());
    }

    @Test
    public void testCreateInstanceFileOperation_SettersGetters() {
        // Arrange
        CreateInstanceFileOperation operation = new CreateInstanceFileOperation();
        Map<String, Object> args = new HashMap<>();
        args.put("key", "value");

        // Act
        operation.setFolderPath("testFolder");
        operation.setFileName("testFile");
        operation.setEcoreFilePath("testEcore.ecore");
        operation.setArgs(args);

        // Assert
        assertEquals("testFolder", operation.getFolderPath());
        assertEquals("testFile", operation.getFileName());
        assertEquals("testEcore.ecore", operation.getEcoreFilePath());
        assertEquals(args, operation.getArgs());
    }
}