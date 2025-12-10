package org.eclipse.emf.henshin.web.base.model;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.lang.reflect.Field;

import org.eclipse.emf.ecore.EAttribute;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.impl.DynamicEObjectImpl;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class UUIDAdapterTest {

    @BeforeEach
    void setUp() {
        // Clear any existing static state
        clearStaticUUIDCache();
    }

    @AfterEach
    void tearDown() {
        // Clean up static state after each test
        clearStaticUUIDCache();
    }

    private void clearStaticUUIDCache() {
        try {
            Field uuidMapField = UUIDAdapter.class.getDeclaredField("uuidMap");
            uuidMapField.setAccessible(true);
            ((java.util.Map<?, ?>) uuidMapField.get(null)).clear();
        } catch (Exception e) {
            // If field doesn't exist or can't be accessed, continue
        }
    }

    @Test
    void getOrAssignId_with_reference_instance_returns_id() {
        // Test with ReferenceInstance - may need proper mock setup
        ReferenceInstance mockRef = mock(ReferenceInstance.class);
        org.eclipse.emf.ecore.EReference mockReference = mock(org.eclipse.emf.ecore.EReference.class);
        org.eclipse.emf.common.util.EList<org.eclipse.emf.common.notify.Adapter> mockAdapters = 
            new org.eclipse.emf.common.util.BasicEList<>();
        
        when(mockRef.reference()).thenReturn(mockReference);
        when(mockReference.eAdapters()).thenReturn(mockAdapters);
        
        assertDoesNotThrow(() -> {
            String id = UUIDAdapter.getOrAssignId(mockRef);
            assertNotNull(id);
        });
    }

    @Test
    void getOrAssignId_with_null_reference_throws_exception() {
        // Should throw exception for null reference as this is invalid input
        assertThrows(Exception.class, () -> {
            UUIDAdapter.getOrAssignId((ReferenceInstance) null);
        });
    }

    @Test
    void getOrAssignId_with_null_eobject_throws_exception() {
        // Should throw exception for null EObject as this is invalid input
        assertThrows(Exception.class, () -> {
            UUIDAdapter.getOrAssignId((EObject) null);
        });
    }

    @Test
    void getOrAssignId_with_eobject_returns_id() {
        // Test with EObject
        EObject mockEObject = mock(EObject.class);
        org.eclipse.emf.common.util.EList<org.eclipse.emf.common.notify.Adapter> mockAdapters = 
            new org.eclipse.emf.common.util.BasicEList<>();
        when(mockEObject.eAdapters()).thenReturn(mockAdapters);
        
        // Test that the method doesn't throw exception
        assertDoesNotThrow(() -> {
            String id = UUIDAdapter.getOrAssignId(mockEObject);
            // The method should return a string ID
            assertNotNull(id);
        });
    }

    @Test
    void getOrAssignId_with_dynamic_eobject_returns_id() {
        // Test with DynamicEObjectImpl
        DynamicEObjectImpl dynamicObject = mock(DynamicEObjectImpl.class);
        org.eclipse.emf.common.util.EList<org.eclipse.emf.common.notify.Adapter> mockAdapters = 
            new org.eclipse.emf.common.util.BasicEList<>();
        when(dynamicObject.eAdapters()).thenReturn(mockAdapters);
        
        // Test that the method doesn't throw exception
        assertDoesNotThrow(() -> {
            String id = UUIDAdapter.getOrAssignId(dynamicObject);
            assertNotNull(id);
        });
    }

    @Test
    void getOrAssignId_generates_unique_ids() {
        // Test that multiple calls generate unique IDs
        EObject mockEObject1 = mock(EObject.class);
        EObject mockEObject2 = mock(EObject.class);
        
        org.eclipse.emf.common.util.EList<org.eclipse.emf.common.notify.Adapter> mockAdapters1 = 
            new org.eclipse.emf.common.util.BasicEList<>();
        org.eclipse.emf.common.util.EList<org.eclipse.emf.common.notify.Adapter> mockAdapters2 = 
            new org.eclipse.emf.common.util.BasicEList<>();
        
        when(mockEObject1.eAdapters()).thenReturn(mockAdapters1);
        when(mockEObject2.eAdapters()).thenReturn(mockAdapters2);
        
        String id1 = UUIDAdapter.getOrAssignId(mockEObject1);
        String id2 = UUIDAdapter.getOrAssignId(mockEObject2);
        
        assertNotNull(id1);
        assertNotNull(id2);
        assertNotEquals(id1, id2);
    }

    @Test
    void uuid_adapter_type_check_works() {
        // Test the adapter type checking functionality
        UUIDAdapter adapter1 = new UUIDAdapter();
        UUIDAdapter adapter2 = new UUIDAdapter();
        
        assertTrue(adapter1.isAdapterForType(UUIDAdapter.class));
        assertFalse(adapter1.isAdapterForType(String.class));
        
        assertNotNull(adapter1.getUUID());
        assertNotNull(adapter2.getUUID());
        assertNotEquals(adapter1.getUUID(), adapter2.getUUID());
    }

    @Test
    void uuid_adapter_generates_unique_ids() {
        // Test adapter unique ID generation
        UUIDAdapter adapter1 = new UUIDAdapter();
        UUIDAdapter adapter2 = new UUIDAdapter();
        UUIDAdapter adapter3 = new UUIDAdapter();
        
        String uuid1 = adapter1.getUUID();
        String uuid2 = adapter2.getUUID();
        String uuid3 = adapter3.getUUID();
        
        assertNotNull(uuid1);
        assertNotNull(uuid2);
        assertNotNull(uuid3);
        
        assertNotEquals(uuid1, uuid2);
        assertNotEquals(uuid2, uuid3);
        assertNotEquals(uuid1, uuid3);
    }

    @Test
    void static_map_management_works() {
        // Test that the static map functionality works correctly
        assertDoesNotThrow(() -> {
            EObject mockEObject = mock(EObject.class);
            org.eclipse.emf.common.util.EList<org.eclipse.emf.common.notify.Adapter> mockAdapters = 
                new org.eclipse.emf.common.util.BasicEList<>();
            when(mockEObject.eAdapters()).thenReturn(mockAdapters);
            
            String id = UUIDAdapter.getOrAssignId(mockEObject);
            assertNotNull(id);
            
            // Second call with same object should return same ID
            String id2 = UUIDAdapter.getOrAssignId(mockEObject);
            assertEquals(id, id2);
        });
    }
}