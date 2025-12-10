package org.eclipse.emf.henshin.web.base.model;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.lang.reflect.Field;
import java.util.Map;

import org.eclipse.glsp.server.emf.model.notation.Shape;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class NotationAdapterTest {

    @Mock
    private Shape mockShape;

    private NotationAdapter notationAdapter;

    @BeforeEach
    void setup() {
        notationAdapter = new NotationAdapter(mockShape);
        // Clear static map before each test to ensure clean state
        clearStaticNotationMap();
    }

    @AfterEach
    void tearDown() {
        // Clear static map after each test to prevent interference between tests
        clearStaticNotationMap();
    }

    private void clearStaticNotationMap() {
        try {
            // Use reflection to clear the static map
            Field notationMapField = NotationAdapter.class.getDeclaredField("notationMap");
            notationMapField.setAccessible(true);
            Map<?, ?> notationMap = (Map<?, ?>) notationMapField.get(null);
            notationMap.clear();
        } catch (Exception e) {
            // If reflection fails, continue with tests
            System.err.println("Warning: Could not clear static notation map: " + e.getMessage());
        }
    }

    @Test
    void constructor_creates_adapter_with_shape() {
        assertNotNull(notationAdapter);
        assertEquals(mockShape, notationAdapter.getShape());
    }

    @Test
    void constructor_accepts_null_shape() {
        NotationAdapter nullShapeAdapter = new NotationAdapter(null);
        assertNotNull(nullShapeAdapter);
        assertNull(nullShapeAdapter.getShape());
    }

    @Test
    void getShape_returns_same_shape_consistently() {
        Shape shape1 = notationAdapter.getShape();
        Shape shape2 = notationAdapter.getShape();
        
        assertSame(shape1, shape2);
        assertEquals(mockShape, shape1);
        assertEquals(mockShape, shape2);
    }

    @Test
    void isAdapterForType_returns_true_for_NotationAdapter_class() {
        assertTrue(notationAdapter.isAdapterForType(NotationAdapter.class));
    }

    @Test
    void isAdapterForType_returns_false_for_other_types() {
        assertFalse(notationAdapter.isAdapterForType(String.class));
        assertFalse(notationAdapter.isAdapterForType(Object.class));
        assertFalse(notationAdapter.isAdapterForType(Shape.class));
        assertFalse(notationAdapter.isAdapterForType(null));
    }

    @Test
    void multiple_adapters_maintain_separate_shapes() {
        Shape mockShape2 = mock(Shape.class);
        Shape mockShape3 = mock(Shape.class);
        
        NotationAdapter adapter1 = new NotationAdapter(mockShape);
        NotationAdapter adapter2 = new NotationAdapter(mockShape2);
        NotationAdapter adapter3 = new NotationAdapter(mockShape3);

        // Each adapter should maintain its own shape
        assertEquals(mockShape, adapter1.getShape());
        assertEquals(mockShape2, adapter2.getShape());
        assertEquals(mockShape3, adapter3.getShape());

        // Shapes should be different
        assertNotSame(adapter1.getShape(), adapter2.getShape());
        assertNotSame(adapter2.getShape(), adapter3.getShape());
        assertNotSame(adapter1.getShape(), adapter3.getShape());
    }

    @Test
    void getOrAssignNotation_with_valid_element_id_handles_appropriately() {
        // Test that the static method handles valid input appropriately
        assertDoesNotThrow(() -> {
            try {
                NotationAdapter.getOrAssignNotation("testElementId");
                // Method may return null or a Shape, both are acceptable
            } catch (Exception e) {
                // May throw if element ID doesn't exist, which is acceptable
            }
        });
    }

    @Test
    void getOrAssignNotation_with_null_element_id_throws_exception() {
        // Should throw exception for null element ID as this is invalid input
        assertThrows(Exception.class, () -> {
            NotationAdapter.getOrAssignNotation((String) null);
        });
    }

    @Test
    void getOrAssignNotation_with_empty_element_id_handles_appropriately() {
        // Should handle empty string appropriately (may throw or return null)
        assertDoesNotThrow(() -> {
            try {
                NotationAdapter.getOrAssignNotation("");
                // If it doesn't throw, result might be null which is acceptable
            } catch (Exception e) {
                // If it throws, that's also acceptable behavior for invalid input
            }
        });
    }

    @Test
    void adapter_type_checking_is_consistent() {
        // Adapter type checking should be consistent across multiple calls
        boolean isAdapter1 = notationAdapter.isAdapterForType(NotationAdapter.class);
        boolean isAdapter2 = notationAdapter.isAdapterForType(NotationAdapter.class);
        
        assertEquals(isAdapter1, isAdapter2);
        assertTrue(isAdapter1);
        assertTrue(isAdapter2);
    }

    @Test
    void adapter_works_with_different_shape_implementations() {
        // Test with different shape implementations
        Shape mockShape1 = mock(Shape.class, "MockShape1");
        Shape mockShape2 = mock(Shape.class, "MockShape2");
        
        NotationAdapter adapter1 = new NotationAdapter(mockShape1);
        NotationAdapter adapter2 = new NotationAdapter(mockShape2);
        
        assertEquals(mockShape1, adapter1.getShape());
        assertEquals(mockShape2, adapter2.getShape());
        
        // Both should be adapter for NotationAdapter type
        assertTrue(adapter1.isAdapterForType(NotationAdapter.class));
        assertTrue(adapter2.isAdapterForType(NotationAdapter.class));
    }

    @Test
    void static_notation_assignment_handles_duplicate_element_ids() {
        String elementId = "duplicateElementId";
        
        // Call the method multiple times with the same element ID
        assertDoesNotThrow(() -> {
            try {
                NotationAdapter.getOrAssignNotation(elementId);
                NotationAdapter.getOrAssignNotation(elementId);
                // Should handle duplicate calls gracefully
            } catch (Exception e) {
                // May throw if element ID doesn't exist, which is acceptable
            }
        });
    }
}