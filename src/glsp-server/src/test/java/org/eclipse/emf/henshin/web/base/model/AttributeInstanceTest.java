package org.eclipse.emf.henshin.web.base.model;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.eclipse.emf.ecore.EAttribute;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class AttributeInstanceTest {

    @Mock
    private EAttribute mockAttribute;

    private AttributeInstance attributeInstance;

    @BeforeEach
    void setup() {
        attributeInstance = new AttributeInstance("nodeId123", mockAttribute, "testValue");
    }

    @Test
    void constructor_creates_attribute_instance_with_correct_values() {
        assertNotNull(attributeInstance);
        assertEquals("nodeId123", attributeInstance.nodeId());
        assertEquals(mockAttribute, attributeInstance.attribute());
        assertEquals("testValue", attributeInstance.value());
    }

    @Test
    void constructor_accepts_null_values() {
        // Test with null node ID
        AttributeInstance nullNodeInstance = new AttributeInstance(null, mockAttribute, "testValue");
        assertNull(nullNodeInstance.nodeId());
        assertEquals(mockAttribute, nullNodeInstance.attribute());
        assertEquals("testValue", nullNodeInstance.value());

        // Test with null attribute
        AttributeInstance nullAttrInstance = new AttributeInstance("nodeId", null, "testValue");
        assertEquals("nodeId", nullAttrInstance.nodeId());
        assertNull(nullAttrInstance.attribute());
        assertEquals("testValue", nullAttrInstance.value());

        // Test with null value
        AttributeInstance nullValueInstance = new AttributeInstance("nodeId", mockAttribute, null);
        assertEquals("nodeId", nullValueInstance.nodeId());
        assertEquals(mockAttribute, nullValueInstance.attribute());
        assertNull(nullValueInstance.value());
    }

    @Test
    void constructor_accepts_empty_strings() {
        AttributeInstance emptyStringsInstance = new AttributeInstance("", mockAttribute, "");
        assertEquals("", emptyStringsInstance.nodeId());
        assertEquals(mockAttribute, emptyStringsInstance.attribute());
        assertEquals("", emptyStringsInstance.value());
    }

    @Test
    void setValue_creates_new_instance_but_does_not_modify_original() {
        String originalValue = attributeInstance.value();
        
        // Call setValue - note this creates a new instance but doesn't modify the current one
        attributeInstance.setValue("newValue");

        // The original instance should remain unchanged
        assertEquals("testValue", attributeInstance.value());
        assertEquals(originalValue, attributeInstance.value());
    }

    @Test
    void setValue_with_null_does_not_throw_exception() {
        // Should handle null value gracefully
        assertDoesNotThrow(() -> {
            attributeInstance.setValue(null);
        });

        // Original instance should remain unchanged
        assertEquals("testValue", attributeInstance.value());
    }

    @Test
    void setValue_with_empty_string_does_not_throw_exception() {
        // Should handle empty string gracefully
        assertDoesNotThrow(() -> {
            attributeInstance.setValue("");
        });

        // Original instance should remain unchanged
        assertEquals("testValue", attributeInstance.value());
    }

    @Test
    void equals_works_correctly() {
        // Create identical instance
        AttributeInstance identical = new AttributeInstance("nodeId123", mockAttribute, "testValue");
        assertEquals(attributeInstance, identical);

        // Create different instances
        AttributeInstance differentNodeId = new AttributeInstance("differentNodeId", mockAttribute, "testValue");
        assertNotEquals(attributeInstance, differentNodeId);

        AttributeInstance differentValue = new AttributeInstance("nodeId123", mockAttribute, "differentValue");
        assertNotEquals(attributeInstance, differentValue);

        EAttribute differentAttribute = mock(EAttribute.class);
        AttributeInstance differentAttr = new AttributeInstance("nodeId123", differentAttribute, "testValue");
        assertNotEquals(attributeInstance, differentAttr);
    }

    @Test
    void hashCode_works_correctly() {
        AttributeInstance identical = new AttributeInstance("nodeId123", mockAttribute, "testValue");
        assertEquals(attributeInstance.hashCode(), identical.hashCode());

        // Different instances should likely have different hash codes
        AttributeInstance different = new AttributeInstance("differentNodeId", mockAttribute, "testValue");
        assertNotEquals(attributeInstance.hashCode(), different.hashCode());
    }

    @Test
    void toString_returns_readable_representation() {
        String stringRepresentation = attributeInstance.toString();
        assertNotNull(stringRepresentation);
        assertTrue(stringRepresentation.contains("AttributeInstance"));
        assertTrue(stringRepresentation.contains("nodeId123"));
        assertTrue(stringRepresentation.contains("testValue"));
    }

    @Test
    void constructor_with_complex_values() {
        // Test with complex string values
        String complexNodeId = "complex:node:id:with:colons";
        String complexValue = "Complex value with spaces, punctuation! And symbols @#$%";
        
        AttributeInstance complexInstance = new AttributeInstance(complexNodeId, mockAttribute, complexValue);
        
        assertEquals(complexNodeId, complexInstance.nodeId());
        assertEquals(mockAttribute, complexInstance.attribute());
        assertEquals(complexValue, complexInstance.value());
    }

    @Test
    void immutability_of_record_components() {
        // Record components should be immutable - accessing them multiple times should return same values
        String nodeId1 = attributeInstance.nodeId();
        String nodeId2 = attributeInstance.nodeId();
        assertSame(nodeId1, nodeId2);

        EAttribute attr1 = attributeInstance.attribute();
        EAttribute attr2 = attributeInstance.attribute();
        assertSame(attr1, attr2);

        String value1 = attributeInstance.value();
        String value2 = attributeInstance.value();
        assertSame(value1, value2);
    }
}