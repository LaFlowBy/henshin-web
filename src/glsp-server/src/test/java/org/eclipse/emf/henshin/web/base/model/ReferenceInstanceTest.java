package org.eclipse.emf.henshin.web.base.model;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.eclipse.emf.ecore.EReference;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class ReferenceInstanceTest {

    @Mock
    private EReference mockReference;

    private ReferenceInstance referenceInstance;

    @BeforeEach
    void setup() {
        referenceInstance = new ReferenceInstance(mockReference, "sourceId123", "targetId456");
    }

    @Test
    void constructor_creates_reference_instance_with_correct_values() {
        assertNotNull(referenceInstance);
        assertEquals(mockReference, referenceInstance.reference());
        assertEquals("sourceId123", referenceInstance.sourceId());
        assertEquals("targetId456", referenceInstance.targetId());
    }

    @Test
    void constructor_accepts_null_values() {
        // Test with null reference
        ReferenceInstance nullRefInstance = new ReferenceInstance(null, "sourceId", "targetId");
        assertNull(nullRefInstance.reference());
        assertEquals("sourceId", nullRefInstance.sourceId());
        assertEquals("targetId", nullRefInstance.targetId());

        // Test with null source ID
        ReferenceInstance nullSourceInstance = new ReferenceInstance(mockReference, null, "targetId");
        assertEquals(mockReference, nullSourceInstance.reference());
        assertNull(nullSourceInstance.sourceId());
        assertEquals("targetId", nullSourceInstance.targetId());

        // Test with null target ID
        ReferenceInstance nullTargetInstance = new ReferenceInstance(mockReference, "sourceId", null);
        assertEquals(mockReference, nullTargetInstance.reference());
        assertEquals("sourceId", nullTargetInstance.sourceId());
        assertNull(nullTargetInstance.targetId());
    }

    @Test
    void turnAround_swaps_source_and_target_ids() {
        ReferenceInstance turnedInstance = ReferenceInstance.turnAround(referenceInstance);

        assertNotNull(turnedInstance);
        assertEquals(mockReference, turnedInstance.reference()); // Reference should remain the same
        assertEquals("targetId456", turnedInstance.sourceId());  // Former target becomes source
        assertEquals("sourceId123", turnedInstance.targetId());  // Former source becomes target
    }

    @Test
    void turnAround_preserves_original_instance() {
        ReferenceInstance turnedInstance = ReferenceInstance.turnAround(referenceInstance);

        // Original instance should remain unchanged
        assertEquals(mockReference, referenceInstance.reference());
        assertEquals("sourceId123", referenceInstance.sourceId());
        assertEquals("targetId456", referenceInstance.targetId());

        // Turned instance should be different
        assertNotEquals(referenceInstance, turnedInstance);
    }

    @Test
    void turnAround_handles_null_ids_gracefully() {
        ReferenceInstance instanceWithNulls = new ReferenceInstance(mockReference, null, null);
        ReferenceInstance turnedInstance = ReferenceInstance.turnAround(instanceWithNulls);

        assertNotNull(turnedInstance);
        assertEquals(mockReference, turnedInstance.reference());
        assertNull(turnedInstance.sourceId());
        assertNull(turnedInstance.targetId());
    }

    @Test
    void turnAround_twice_returns_to_original() {
        ReferenceInstance once = ReferenceInstance.turnAround(referenceInstance);
        ReferenceInstance twice = ReferenceInstance.turnAround(once);

        assertEquals(referenceInstance.reference(), twice.reference());
        assertEquals(referenceInstance.sourceId(), twice.sourceId());
        assertEquals(referenceInstance.targetId(), twice.targetId());
        
        // Should be equal in values but different objects
        assertEquals(referenceInstance, twice);
    }

    @Test
    void equals_works_correctly() {
        // Create identical instance
        ReferenceInstance identical = new ReferenceInstance(mockReference, "sourceId123", "targetId456");
        assertEquals(referenceInstance, identical);

        // Create different instances
        ReferenceInstance differentSource = new ReferenceInstance(mockReference, "differentSource", "targetId456");
        assertNotEquals(referenceInstance, differentSource);

        ReferenceInstance differentTarget = new ReferenceInstance(mockReference, "sourceId123", "differentTarget");
        assertNotEquals(referenceInstance, differentTarget);

        EReference differentRef = mock(EReference.class);
        ReferenceInstance differentReference = new ReferenceInstance(differentRef, "sourceId123", "targetId456");
        assertNotEquals(referenceInstance, differentReference);
    }

    @Test
    void hashCode_works_correctly() {
        ReferenceInstance identical = new ReferenceInstance(mockReference, "sourceId123", "targetId456");
        assertEquals(referenceInstance.hashCode(), identical.hashCode());

        // Different instances should likely have different hash codes
        ReferenceInstance different = new ReferenceInstance(mockReference, "differentSource", "targetId456");
        assertNotEquals(referenceInstance.hashCode(), different.hashCode());
    }

    @Test
    void toString_returns_readable_representation() {
        String stringRepresentation = referenceInstance.toString();
        assertNotNull(stringRepresentation);
        assertTrue(stringRepresentation.contains("ReferenceInstance"));
        assertTrue(stringRepresentation.contains("sourceId123"));
        assertTrue(stringRepresentation.contains("targetId456"));
    }
}