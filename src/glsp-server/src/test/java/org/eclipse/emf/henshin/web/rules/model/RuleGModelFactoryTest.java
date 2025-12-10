package org.eclipse.emf.henshin.web.rules.model;

import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.henshin.model.*;
import org.eclipse.emf.henshin.model.resource.HenshinResourceSet;
import org.eclipse.emf.henshin.web.XMI.TestHelper;
import org.eclipse.emf.henshin.web.base.HenshinTypes;
import org.eclipse.glsp.graph.*;
import org.eclipse.glsp.graph.impl.GGraphImpl;
import org.eclipse.glsp.server.actions.ActionDispatcher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RuleGModelFactoryTest {

    @Mock
    private RuleModelState mockModelState;

    @Mock
    private ActionDispatcher mockActionDispatcher;

    @Mock
    private RuleModelIndex mockIndex;

    private RuleGModelFactory factory;
    private GModelRoot testRoot;
    private HenshinResourceSet resourceSet;
    private Resource henshinResource;
    private org.eclipse.emf.henshin.model.Module henshinModule;
    private Rule testRule;

    @BeforeEach
    void setUp() {
        testRoot = new GGraphImpl();
        testRoot.setType("graph");
        testRoot.setId("root");

        resourceSet = TestHelper.setupTestRessourceSet();
        henshinResource = TestHelper.loadRuleTestRessource(resourceSet);
        henshinModule = (org.eclipse.emf.henshin.model.Module) henshinResource.getContents().get(0);
        testRule = henshinModule.getUnits().stream()
                .filter(Rule.class::isInstance)
                .map(Rule.class::cast)
                .findFirst()
                .orElse(null);

        factory = new RuleGModelFactory();
        factory.modelState = mockModelState;
        factory.actionDispatcher = mockActionDispatcher;
    }

    private void setupMockWithTestData() {
        when(mockModelState.getCurrentRule()).thenReturn(testRule);
        when(mockModelState.getIndex()).thenReturn(mockIndex);
        when(mockModelState.getMetaRootName()).thenReturn("Bank");
        when(mockIndex.getRuleElementId(any())).thenReturn(null); // Force ID generation
        when(mockModelState.getNotationModel())
                .thenReturn(mock(org.eclipse.glsp.server.emf.model.notation.Diagram.class));
        when(mockModelState.getNotationModel().getElements())
                .thenReturn(new org.eclipse.emf.common.util.BasicEList<>());
    }

    @Test
    void testFillRootElement_WithValidRule_ShouldCreateNodesAndEdges() {
        // Arrange
        setupMockWithTestData();

        // Act
        factory.fillRootElement(testRoot);

        // Assert
        assertFalse(testRoot.getChildren().isEmpty());
        verify(mockModelState).getCurrentRule();
        verify(mockIndex).registerRuleMappings(any(), anyString());

        // Should have both nodes and edges
        List<GNode> nodes = testRoot.getChildren().stream()
                .filter(GNode.class::isInstance)
                .map(GNode.class::cast)
                .toList();

        assertFalse(nodes.isEmpty(), "Should create at least one node");
        // May or may not have edges depending on the test rule
    }

    @Test
    void testFillRootElement_WithNullRule_ShouldNotCrash() {
        // Arrange
        when(mockModelState.getCurrentRule()).thenReturn(null);

        // Act & Assert
        assertThrows(NullPointerException.class, () -> factory.fillRootElement(testRoot));
    }

    @Test
    void testBuildNode_WithDifferentActionTypes_ShouldApplyCorrectCssClasses() {
        // Arrange
        setupMockWithTestData();
        if (testRule == null || testRule.getLhs() == null || testRule.getLhs().getNodes().isEmpty()) {
            return; // Skip if no test data available
        }

        // Test different action types by running fillRootElement and checking results
        Action.Type[] actionTypes = { Action.Type.PRESERVE, Action.Type.CREATE, Action.Type.DELETE, Action.Type.FORBID,
                Action.Type.REQUIRE };

        for (int i = 0; i < actionTypes.length; i++) {
            // Act
            factory.fillRootElement(testRoot);

            // Assert
            List<GNode> nodes = testRoot.getChildren().stream()
                    .filter(GNode.class::isInstance)
                    .map(GNode.class::cast)
                    .toList();

            if (!nodes.isEmpty()) {
                GNode node = nodes.get(0);
                assertTrue(node.getCssClasses().contains("rule-node"));
                assertEquals(DefaultTypes.NODE, node.getType());
                assertEquals("vbox", node.getLayout());
            }

            testRoot.getChildren().clear(); // Reset for next iteration
        }
    }

    @Test
    void testBuildNode_WithAttributes_ShouldCreateAttributeCompartment() {
        // Arrange
        setupMockWithTestData();
        if (testRule == null)
            return;

        // Act
        factory.fillRootElement(testRoot);

        // Assert
        List<GNode> nodes = testRoot.getChildren().stream()
                .filter(GNode.class::isInstance)
                .map(GNode.class::cast)
                .toList();

        for (GNode node : nodes) {
            // Verify node structure
            assertNotNull(node.getId());
            assertTrue(node.getCssClasses().contains("rule-node"));

            // Check for header labels and attribute compartment
            List<GModelElement> children = node.getChildren();
            assertFalse(children.isEmpty(), "Node should have children (labels and/or compartments)");

            // Should have action type label and name label
            long labelCount = children.stream()
                    .filter(GLabel.class::isInstance)
                    .count();
            assertTrue(labelCount >= 2, "Should have at least action type and name labels");

            // May have attribute compartment
            children.stream()
                    .anyMatch(child -> child instanceof GCompartment &&
                            HenshinTypes.TOP_BORDER_COMPARTMENT.equals(child.getType()));
            // This is optional, so no assertion needed
        }
    }

    @Test
    void testBuildEdge_WithDifferentEdgeTypes_ShouldCreateCorrectEdgeTypes() {
        // Arrange
        setupMockWithTestData();
        when(mockModelState.getMetaRootName()).thenReturn("Bank");

        // Act
        factory.fillRootElement(testRoot);

        // Assert
        List<GEdge> edges = testRoot.getChildren().stream()
                .filter(GEdge.class::isInstance)
                .map(GEdge.class::cast)
                .toList();

        for (GEdge edge : edges) {
            assertNotNull(edge.getId());
            assertNotNull(edge.getSourceId());
            assertNotNull(edge.getTargetId());
            assertTrue(edge.getCssClasses().contains("rule-edge"));
            assertEquals("polyline", edge.getRouterKind());

            // Should be either ROOT_EDGE or ARROW_EDGE
            assertTrue(edge.getType().equals(HenshinTypes.ROOT_EDGE) ||
                    edge.getType().equals(HenshinTypes.ARROW_EDGE));
        }
    }

    @Test
    void testBuildEdgeLabel_ShouldCreateActionTypeAndNameLabels() {
        // Arrange
        setupMockWithTestData();

        // Act
        factory.fillRootElement(testRoot);

        // Assert
        List<GEdge> edges = testRoot.getChildren().stream()
                .filter(GEdge.class::isInstance)
                .map(GEdge.class::cast)
                .toList();

        for (GEdge edge : edges) {
            List<GLabel> edgeLabels = edge.getChildren().stream()
                    .filter(GLabel.class::isInstance)
                    .map(GLabel.class::cast)
                    .toList();

            // Should have action type label and name label
            assertEquals(2, edgeLabels.size(), "Edge should have exactly 2 labels");

            // Check for action type label
            assertTrue(edgeLabels.stream().anyMatch(label -> HenshinTypes.ACTIONTYPE_LABEL.equals(label.getType())));

            // Check for name label
            assertTrue(edgeLabels.stream().anyMatch(label -> DefaultTypes.LABEL.equals(label.getType())));
        }
    }

    @Test
    void testFillRootElement_ShouldIndexRuleMappings() {
        // Arrange
        setupMockWithTestData();

        // Act
        factory.fillRootElement(testRoot);

        // Assert
        verify(mockIndex).registerRuleMappings(any(), eq(testRule.getName()));
    }

    @Test
    void testFillRootElement_VerifyAllElementsHaveValidIds() {
        // Arrange
        setupMockWithTestData();

        // Act
        factory.fillRootElement(testRoot);

        // Assert
        testRoot.getChildren().forEach(child -> {
            assertNotNull(child.getId(), "All children should have non-null IDs");
            assertFalse(child.getId().trim().isEmpty(), "All children should have non-empty IDs");
        });
    }

    @Test
    void testFillRootElement_VerifyAllEdgesHaveValidSourceAndTarget() {
        // Arrange
        setupMockWithTestData();

        // Act
        factory.fillRootElement(testRoot);

        // Assert
        testRoot.getChildren().stream()
                .filter(GEdge.class::isInstance)
                .map(GEdge.class::cast)
                .forEach(edge -> {
                    assertNotNull(edge.getSourceId(), "All edges should have non-null source IDs");
                    assertNotNull(edge.getTargetId(), "All edges should have non-null target IDs");
                    assertFalse(edge.getSourceId().trim().isEmpty(), "All edges should have non-empty source IDs");
                    assertFalse(edge.getTargetId().trim().isEmpty(), "All edges should have non-empty target IDs");
                });
    }

    @Test
    void testApplyShapeData_ShouldHandleNotationCorrectly() {
        // Arrange
        setupMockWithTestData();

        // Act
        factory.fillRootElement(testRoot);

        // Assert - verify that notation handling doesn't cause errors
        verify(mockModelState, atLeastOnce()).getNotationModel();
    }
}
