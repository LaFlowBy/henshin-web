package org.eclipse.emf.henshin.web.rules.model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.ArrayList;

import org.eclipse.emf.henshin.web.rules.actions.ManageRuleParameterMappingsOperation.RuleParameterMappingDto;
import org.eclipse.glsp.graph.GGraph;
import org.eclipse.glsp.graph.impl.GGraphImpl;
import org.eclipse.glsp.server.emf.notation.EMFSemanticIdConverter;
import org.eclipse.glsp.server.emf.notation.SemanticFragmentIdConverter;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class RuleModelIndexTest {

    private RuleModelIndex modelIndex;
    private GGraph graphRoot;
    private EMFSemanticIdConverter idConverter;

    @BeforeEach
    void setup() {
        // Create a proper GGraph root for the model index
        graphRoot = new GGraphImpl();
        graphRoot.setId("testGraphRoot");

        idConverter = new SemanticFragmentIdConverter();
        try {
            modelIndex = new RuleModelIndex(graphRoot, idConverter);
        } catch (Exception e) {
            // Print the exception for debugging
            e.printStackTrace();
            fail("Cannot create RuleModelIndex: " + e.getMessage());
        }
    }

    @AfterEach
    void tearDown() {
        // Clean up any static state if needed
    }

    @Test
    void constructor_creates_index_with_valid_parameters() {
        assertNotNull(modelIndex);
        // Test that the index was created successfully
        assertDoesNotThrow(() -> {
            modelIndex.toString(); // Should not throw exception
        });
    }

    @Test
    void setParameterMappings_stores_mappings_correctly() {
        String nodeId = "testNodeId";
        List<RuleParameterMappingDto> mappings = new ArrayList<>();

        RuleParameterMappingDto mapping1 = new RuleParameterMappingDto("attr1", "param1");
        RuleParameterMappingDto mapping2 = new RuleParameterMappingDto("attr2", "param2");
        mappings.add(mapping1);
        mappings.add(mapping2);

        // Store the mappings
        assertDoesNotThrow(() -> {
            modelIndex.setParameterMappings(nodeId, mappings);
        });

        // Retrieve and verify the mappings
        List<RuleParameterMappingDto> retrievedMappings = modelIndex.getParameterMappings(nodeId);
        assertNotNull(retrievedMappings);
        assertEquals(2, retrievedMappings.size());

        // Check the first mapping
        assertEquals("attr1", retrievedMappings.get(0).getAttributeName());
        assertEquals("param1", retrievedMappings.get(0).getParameterName());

        // Check the second mapping
        assertEquals("attr2", retrievedMappings.get(1).getAttributeName());
        assertEquals("param2", retrievedMappings.get(1).getParameterName());
    }

    @Test
    void getParameterMappings_returns_empty_list_for_unknown_node() {
        List<RuleParameterMappingDto> retrievedMappings = modelIndex.getParameterMappings("unknownNodeId");
        assertNotNull(retrievedMappings);
        assertTrue(retrievedMappings.isEmpty());
    }

    @Test
    void setParameterMappings_overwrites_existing_mappings() {
        String nodeId = "testNodeId";

        // Store initial mappings
        List<RuleParameterMappingDto> initialMappings = new ArrayList<>();
        initialMappings.add(new RuleParameterMappingDto("attr1", "param1"));
        modelIndex.setParameterMappings(nodeId, initialMappings);

        // Verify initial mappings
        List<RuleParameterMappingDto> retrievedMappings = modelIndex.getParameterMappings(nodeId);
        assertEquals(1, retrievedMappings.size());

        // Store new mappings (should overwrite)
        List<RuleParameterMappingDto> newMappings = new ArrayList<>();
        newMappings.add(new RuleParameterMappingDto("attr2", "param2"));
        newMappings.add(new RuleParameterMappingDto("attr3", "param3"));
        modelIndex.setParameterMappings(nodeId, newMappings);

        // Verify new mappings replaced the old ones
        List<RuleParameterMappingDto> finalMappings = modelIndex.getParameterMappings(nodeId);
        assertEquals(2, finalMappings.size());
        assertEquals("attr2", finalMappings.get(0).getAttributeName());
        assertEquals("attr3", finalMappings.get(1).getAttributeName());
    }

    @Test
    void setParameterMappings_handles_null_mappings_gracefully() {
        String nodeId = "testNodeId";

        // Should handle null mappings without throwing exception
        assertDoesNotThrow(() -> {
            modelIndex.setParameterMappings(nodeId, null);
        });

        // Should return empty list for null mappings
        List<RuleParameterMappingDto> retrievedMappings = modelIndex.getParameterMappings(nodeId);
        assertNotNull(retrievedMappings);
        assertTrue(retrievedMappings.isEmpty());
    }

    @Test
    void setParameterMappings_handles_empty_mappings_list() {
        String nodeId = "testNodeId";

        // Store empty mappings list
        List<RuleParameterMappingDto> emptyMappings = new ArrayList<>();
        assertDoesNotThrow(() -> {
            modelIndex.setParameterMappings(nodeId, emptyMappings);
        });

        // Should return empty list
        List<RuleParameterMappingDto> retrievedMappings = modelIndex.getParameterMappings(nodeId);
        assertNotNull(retrievedMappings);
        assertTrue(retrievedMappings.isEmpty());
    }

    @Test
    void multiple_nodes_can_have_separate_mappings() {
        String nodeId1 = "testNodeId1";
        String nodeId2 = "testNodeId2";

        // Store mappings for first node
        List<RuleParameterMappingDto> mappings1 = new ArrayList<>();
        mappings1.add(new RuleParameterMappingDto("attr1", "param1"));
        modelIndex.setParameterMappings(nodeId1, mappings1);

        // Store mappings for second node
        List<RuleParameterMappingDto> mappings2 = new ArrayList<>();
        mappings2.add(new RuleParameterMappingDto("attr2", "param2"));
        mappings2.add(new RuleParameterMappingDto("attr3", "param3"));
        modelIndex.setParameterMappings(nodeId2, mappings2);

        // Verify both nodes have their respective mappings
        List<RuleParameterMappingDto> retrievedMappings1 = modelIndex.getParameterMappings(nodeId1);
        assertEquals(1, retrievedMappings1.size());
        assertEquals("attr1", retrievedMappings1.get(0).getAttributeName());

        List<RuleParameterMappingDto> retrievedMappings2 = modelIndex.getParameterMappings(nodeId2);
        assertEquals(2, retrievedMappings2.size());
        assertEquals("attr2", retrievedMappings2.get(0).getAttributeName());
        assertEquals("attr3", retrievedMappings2.get(1).getAttributeName());
    }

    @Test
    void clearParameterMappings_removes_mappings_for_node() {
        String nodeId = "testNodeId";

        // Store some mappings first
        List<RuleParameterMappingDto> mappings = new ArrayList<>();
        mappings.add(new RuleParameterMappingDto("attr1", "param1"));
        modelIndex.setParameterMappings(nodeId, mappings);

        // Verify mappings exist
        List<RuleParameterMappingDto> retrievedMappings = modelIndex.getParameterMappings(nodeId);
        assertEquals(1, retrievedMappings.size());

        // Clear the mappings
        assertDoesNotThrow(() -> {
            modelIndex.clearParameterMappings(nodeId);
        });

        // Verify mappings are gone
        List<RuleParameterMappingDto> clearedMappings = modelIndex.getParameterMappings(nodeId);
        assertNotNull(clearedMappings);
        assertTrue(clearedMappings.isEmpty());
    }

    @Test
    void clearParameterMappings_handles_non_existent_node_gracefully() {
        // Should handle clearing mappings for non-existent node without throwing
        // exception
        assertDoesNotThrow(() -> {
            modelIndex.clearParameterMappings("nonExistentNodeId");
        });
    }
}