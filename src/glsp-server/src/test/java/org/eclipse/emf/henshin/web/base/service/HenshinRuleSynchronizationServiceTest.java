package org.eclipse.emf.henshin.web.base.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;

import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.henshin.model.resource.HenshinResourceSet;
import org.eclipse.emf.henshin.web.XMI.TestHelper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class HenshinRuleSynchronizationServiceTest {

    @InjectMocks
    private HenshinRuleSynchronizationService service;

    @Mock
    private XMIReferenceSynchronizationService xmiSyncService;

    @Mock
    private Resource mockHenshinResource;

    @TempDir
    Path tempDir;

    private HenshinResourceSet resourceSet;
    private Resource testResource;
    private URI testHenshinURI;

    @BeforeEach
    void setup() throws IOException {
        resourceSet = TestHelper.setupTestRessourceSet();
        testResource = TestHelper.loadRuleTestRessource(resourceSet);

        // Create test henshin file
        Path henshinFile = tempDir.resolve("test.henshin");
        Files.createFile(henshinFile);
        testHenshinURI = URI.createFileURI(henshinFile.toString());

        // Setup mock resource
        when(mockHenshinResource.getURI()).thenReturn(testHenshinURI);
    }

    @AfterEach
    void cleanup() {
        if (resourceSet != null) {
            resourceSet.getResources().clear();
        }
    }

    @Test
    void testMarkRuleFileChanged_WithValidResource() {
        assertDoesNotThrow(() -> {
            service.markRuleFileChanged(mockHenshinResource);
        });

        verify(mockHenshinResource, atLeastOnce()).getURI();
    }

    @Test
    void testMarkRuleFileChanged_WithNullResource() {
        assertDoesNotThrow(() -> {
            service.markRuleFileChanged((Resource) null);
        });

        // Should handle null gracefully
    }

    @Test
    void testMarkRuleFileChanged_WithNullURI() {
        when(mockHenshinResource.getURI()).thenReturn(null);

        assertDoesNotThrow(() -> {
            service.markRuleFileChanged(mockHenshinResource);
        });

        verify(mockHenshinResource).getURI();
    }

    @Test
    void testMarkRuleFileChanged_WithURI() {
        assertDoesNotThrow(() -> {
            service.markRuleFileChanged(testHenshinURI);
        });
    }

    @Test
    void testMarkRuleFileChanged_WithNullURIParameter() {
        assertDoesNotThrow(() -> {
            service.markRuleFileChanged((URI) null);
        });
    }

    @Test
    void testHandleRuleFileSaved_WithValidResource() {
        // First mark the file as changed
        service.markRuleFileChanged(mockHenshinResource);

        boolean result = service.handleRuleFileSaved(mockHenshinResource);

        assertTrue(result);
        verify(mockHenshinResource, atLeastOnce()).getURI();
    }

    @Test
    void testHandleRuleFileSaved_WithNoPendingChanges() {
        // Don't mark as changed first

        boolean result = service.handleRuleFileSaved(mockHenshinResource);

        assertFalse(result);
        verify(mockHenshinResource, atLeastOnce()).getURI();
    }

    @Test
    void testHandleRuleFileSaved_WithNullResource() {
        boolean result = service.handleRuleFileSaved((org.eclipse.emf.ecore.resource.Resource) null);

        assertFalse(result);
    }

    @Test
    void testHandleRuleFileSaved_WithNullURI() {
        when(mockHenshinResource.getURI()).thenReturn(null);

        boolean result = service.handleRuleFileSaved(mockHenshinResource);

        assertFalse(result);
        verify(mockHenshinResource).getURI();
    }

    @Test
    void testHandleRuleFileSaved_WithNonFileURI() {
        URI httpURI = URI.createURI("http://example.com/test.henshin");
        when(mockHenshinResource.getURI()).thenReturn(httpURI);

        boolean result = service.handleRuleFileSaved(mockHenshinResource);

        assertFalse(result);
        verify(mockHenshinResource, atLeast(1)).getURI();
    }

    @Test
    void testMarkRuleFileChanged_MultipleTimes() {
        // Mark the same file multiple times
        service.markRuleFileChanged(mockHenshinResource);
        service.markRuleFileChanged(mockHenshinResource);
        service.markRuleFileChanged(mockHenshinResource);

        // Should still only be tracked once
        boolean result = service.handleRuleFileSaved(mockHenshinResource);
        assertTrue(result);

        // Second save should return false since no pending changes
        boolean secondResult = service.handleRuleFileSaved(mockHenshinResource);
        assertFalse(secondResult);
    }

    @Test
    void testMultipleResourcesTracking() {
        URI secondURI = URI.createFileURI(tempDir.resolve("test2.henshin").toString());
        Resource secondResource = mock(Resource.class);
        when(secondResource.getURI()).thenReturn(secondURI);

        // Mark both files as changed
        service.markRuleFileChanged(mockHenshinResource);
        service.markRuleFileChanged(secondResource);

        // Handle save for first resource
        boolean firstResult = service.handleRuleFileSaved(mockHenshinResource);
        assertTrue(firstResult);

        // Second resource should still be pending
        boolean secondResult = service.handleRuleFileSaved(secondResource);
        assertTrue(secondResult);
    }

    @Test
    void testThreadSafety() throws InterruptedException {
        final int numThreads = 10;
        final int numOperations = 100;
        Thread[] threads = new Thread[numThreads];

        for (int i = 0; i < numThreads; i++) {
            final int threadIndex = i;
            threads[i] = new Thread(() -> {
                for (int j = 0; j < numOperations; j++) {
                    URI threadURI = URI
                            .createFileURI(tempDir.resolve("thread" + threadIndex + "_" + j + ".henshin").toString());
                    service.markRuleFileChanged(threadURI);
                }
            });
        }

        for (Thread thread : threads) {
            thread.start();
        }

        for (Thread thread : threads) {
            thread.join();
        }

        // Verify no exceptions were thrown during concurrent access
        assertDoesNotThrow(() -> {
            service.markRuleFileChanged(testHenshinURI);
        });
    }

    @Test
    void testPendingChangesInternalState() throws Exception {
        // Use reflection to access private field for testing
        Field pendingChangesField = HenshinRuleSynchronizationService.class.getDeclaredField("pendingChanges");
        pendingChangesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<URI> pendingChanges = (Set<URI>) pendingChangesField.get(service);

        assertTrue(pendingChanges.isEmpty());

        service.markRuleFileChanged(testHenshinURI);
        assertEquals(1, pendingChanges.size());
        assertTrue(pendingChanges.contains(testHenshinURI));

        service.handleRuleFileSaved(mockHenshinResource);
        assertTrue(pendingChanges.isEmpty());
    }

    @Test
    void testHandleRuleFileSaved_WithNonExistentWorkspace() throws IOException {
        // Create URI pointing to file in non-existent directory
        Path nonExistentFile = tempDir.resolve("nonexistent").resolve("test.henshin");
        URI nonExistentURI = URI.createFileURI(nonExistentFile.toString());
        when(mockHenshinResource.getURI()).thenReturn(nonExistentURI);

        service.markRuleFileChanged(mockHenshinResource);

        boolean result = service.handleRuleFileSaved(mockHenshinResource);

        assertFalse(result);
        verify(mockHenshinResource, atLeastOnce()).getURI();
    }

    @Test
    void testExceptionHandling() {
        when(mockHenshinResource.getURI()).thenThrow(new RuntimeException("Test exception"));

        assertThrows(RuntimeException.class, () -> {
            service.markRuleFileChanged(mockHenshinResource);
        });

        verify(mockHenshinResource).getURI();
    }
}