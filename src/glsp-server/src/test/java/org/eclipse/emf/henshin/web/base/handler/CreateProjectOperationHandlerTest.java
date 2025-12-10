package org.eclipse.emf.henshin.web.base.handler;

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
import org.eclipse.emf.henshin.web.base.actions.CreateProjectOperation;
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
public class CreateProjectOperationHandlerTest {

    private CreateProjectOperationHandler handler;

    @Mock
    private ActionDispatcher actionDispatcher;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);

        handler = new CreateProjectOperationHandler();

        // Use reflection to set the private field since we are testing
        try {
            Field actionDispatcherField = CreateProjectOperationHandler.class.getDeclaredField("actionDispatcher");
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
    public void testCreateCommand_WithPathPrefix() throws Exception {
        // Arrange
        String projectName = "TestProjectWithPrefix";
        String folderPath = "file:" + tempDir.toString(); // With file: prefix
        CreateProjectOperation operation = new CreateProjectOperation(folderPath, projectName);

        // Act
        Optional<Command> result = handler.createCommand(operation);

        // Assert
        assertFalse(result.isPresent());

        // Verify files were created inside the project folder (path prefix should be
        // stripped)
        Path ecoreFile = tempDir.resolve(projectName).resolve(projectName + ".ecore");
        assertTrue(Files.exists(ecoreFile), "Ecore file should be created even with path prefix");

        verify(actionDispatcher, times(1)).dispatch(any(Action.class));
    }

    @Test
    public void testCreateCommand_WithInvalidPath() {
        // Arrange
        String projectName = "TestProject";
        String invalidPath = "/invalid/nonexistent/path/that/cannot/be/created";
        CreateProjectOperation operation = new CreateProjectOperation(invalidPath, projectName);

        // Act
        Optional<Command> result = handler.createCommand(operation);

        // Assert
        assertFalse(result.isPresent());

        // Verify error message was dispatched
        verify(actionDispatcher, times(1)).dispatch(any(Action.class));
    }

    @Test
    public void testCreateCommand_WithNullProjectName() {
        // Arrange
        String folderPath = tempDir.toString();
        CreateProjectOperation operation = new CreateProjectOperation(folderPath, null);

        // Act
        Optional<Command> result = handler.createCommand(operation);

        // Assert
        assertFalse(result.isPresent());

        // Should dispatch error message due to null project name
        verify(actionDispatcher, times(1)).dispatch(any(Action.class));
    }

    @Test
    public void testCreateCommand_WithEmptyProjectName() {
        // Arrange
        String folderPath = tempDir.toString();
        CreateProjectOperation operation = new CreateProjectOperation(folderPath, "");

        // Act
        Optional<Command> result = handler.createCommand(operation);

        // Assert
        assertFalse(result.isPresent());

        // Should dispatch error message due to empty project name
        verify(actionDispatcher, times(1)).dispatch(any(Action.class));
    }

    @Test
    public void testCreateProjectOperation_Constructors() {
        // Test default constructor
        CreateProjectOperation op1 = new CreateProjectOperation();
        assertEquals(CreateProjectOperation.KIND, op1.getKind());
        assertEquals("create-project", op1.getKind());

        // Test two-parameter constructor
        CreateProjectOperation op2 = new CreateProjectOperation("path", "name");
        assertEquals("path", op2.getFolderPath());
        assertEquals("name", op2.getProjectName());

        // Test three-parameter constructor
        Map<String, Object> args = new HashMap<>();
        args.put("test", "value");
        CreateProjectOperation op3 = new CreateProjectOperation("path", "name", args);
        assertEquals("path", op3.getFolderPath());
        assertEquals("name", op3.getProjectName());
        assertEquals(args, op3.getArgs());
    }

    @Test
    public void testCreateProjectOperation_SettersGetters() {
        // Arrange
        CreateProjectOperation operation = new CreateProjectOperation();
        Map<String, Object> args = new HashMap<>();
        args.put("key", "value");

        // Act
        operation.setFolderPath("testPath");
        operation.setProjectName("testName");
        operation.setArgs(args);

        // Assert
        assertEquals("testPath", operation.getFolderPath());
        assertEquals("testName", operation.getProjectName());
        assertEquals(args, operation.getArgs());
    }
}
