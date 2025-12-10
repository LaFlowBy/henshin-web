package org.eclipse.emf.henshin.web.XMI.handler;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.eclipse.emf.common.command.BasicCommandStack;
import org.eclipse.emf.common.util.EList;
import org.eclipse.emf.ecore.impl.DynamicEObjectImpl;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.edit.domain.AdapterFactoryEditingDomain;
import org.eclipse.emf.edit.domain.EditingDomain;
import org.eclipse.emf.edit.provider.ComposedAdapterFactory;
import org.eclipse.emf.henshin.model.resource.HenshinResourceSet;
import org.eclipse.emf.henshin.web.XMI.TestHelper;
import org.eclipse.emf.henshin.web.XMI.model.XMIModelState;
import org.eclipse.emf.henshin.web.base.model.HenshinModelIndex;
import org.eclipse.emf.henshin.web.base.model.NotationAdapter;
import org.eclipse.emf.henshin.web.base.model.UUIDAdapter;
import org.eclipse.glsp.graph.GPoint;
import org.eclipse.glsp.graph.GraphPackage;
import org.eclipse.glsp.graph.util.GraphUtil;
import org.eclipse.glsp.server.emf.model.notation.Diagram;
import org.eclipse.glsp.server.emf.model.notation.NotationFactory;
import org.eclipse.glsp.server.emf.model.notation.Shape;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
public class CreateXMINodeHandlerTest {

    private CreateXMINodeHandler handler;

    @Mock
    private XMIModelState modelState;

    @Mock
    private HenshinModelIndex index;

    private HenshinResourceSet resourceSet;
    private Resource metaModel;
    private Resource instanceModel;
    private Diagram diagram;
    private EditingDomain editingDomain;
    private DynamicEObjectImpl bankRoot;

    @BeforeEach
    void setup() {
        // Use the existing test resources like XMIGModelFactoryTest
        resourceSet = TestHelper.setupTestRessourceSet();
        metaModel = TestHelper.loadEcoreTestRessource(resourceSet);
        instanceModel = TestHelper.loadXMITestRessource(resourceSet);

        bankRoot = (DynamicEObjectImpl) instanceModel.getContents().get(0);

        diagram = NotationFactory.eINSTANCE.createDiagram();

        editingDomain = new AdapterFactoryEditingDomain(
                new ComposedAdapterFactory(ComposedAdapterFactory.Descriptor.Registry.INSTANCE),
                new BasicCommandStack());

        handler = new CreateXMINodeHandler();
        // Access protected field since we are in the same package
        handler.modelState = modelState;
    }

    @AfterEach
    void tearDown() {
        // Clean static state potentially modified by NotationAdapter/UUIDAdapter
        NotationAdapter.dispose();
        UUIDAdapter.dispose();
    }

    @Test
    void getLabel_returns_Node() {
        assertEquals("Node", handler.getLabel());
    }

    @Test
    void createNode_initializes_client_attributes_correctly() {
        // Setup mocks for this test
        when(modelState.getMetaModel()).thenReturn(metaModel);
        when(modelState.getIndex()).thenReturn(index);
        when(index.getCounter(eq(GraphPackage.Literals.GNODE), any())).thenReturn(1);

        // Create a new Client node using the bank model
        DynamicEObjectImpl node = handler.createNode("Client");
        assertNotNull(node);
        assertEquals("Client", node.eClass().getName());

        // Client extends Person, so it should have a 'name' attribute
        // The mock returns 1 for the counter, so name should be "Newname1"
        Object nameValue = node.eGet(node.eClass().getEStructuralFeature("name"));
        assertEquals("Newname1", nameValue);
    }

    @Test
    void createNode_initializes_account_attributes_correctly() {
        // Setup mocks for this test
        when(modelState.getMetaModel()).thenReturn(metaModel);
        when(modelState.getIndex()).thenReturn(index);
        when(index.getCounter(eq(GraphPackage.Literals.GNODE), any())).thenReturn(1, 42);

        // Create a new Account node using the bank model
        DynamicEObjectImpl node = handler.createNode("Account");
        assertNotNull(node);
        assertEquals("Account", node.eClass().getName());

        // Account has 'id' (EInt) and 'credit' (EDouble) attributes
        // The mock returns 1, then 42 for subsequent counter calls
        Object idValue = node.eGet(node.eClass().getEStructuralFeature("id"));
        assertEquals(1, idValue); // Second call to getCounter

        Object creditValue = node.eGet(node.eClass().getEStructuralFeature("credit"));
        assertEquals(0.0, (Double) creditValue, 0.00001);
    }

    @Test
    void createNodeAndShape_creates_client_and_executes_compound_command() {
        // Setup mocks for this test
        when(modelState.getMetaModel()).thenReturn(metaModel);
        when(modelState.getInstanceModel()).thenReturn(instanceModel);
        when(modelState.getInstanceNotationModel()).thenReturn(diagram);
        when(modelState.getEditingDomain()).thenReturn(editingDomain);
        when(modelState.getIndex()).thenReturn(index);
        when(index.getCounter(eq(GraphPackage.Literals.GNODE), any())).thenReturn(1, 42);

        Optional<GPoint> loc = Optional.of(GraphUtil.point(11, 22));

        var cmd = handler.createNodeAndShape(loc, "Client");
        assertNotNull(cmd);
        assertTrue(cmd.canExecute());

        // Execute the command, it should add the semantic node and the notation shape
        cmd.execute();

        // Verify semantic model updated - Client should be added to Bank's clients
        // reference
        EList<?> clients = (EList<?>) bankRoot.eGet(bankRoot.eClass().getEStructuralFeature("clients"));
        assertEquals(3, clients.size()); // Was 2 before, now 3
        Object createdObj = clients.get(2); // Last added
        assertTrue(createdObj instanceof DynamicEObjectImpl);
        DynamicEObjectImpl created = (DynamicEObjectImpl) createdObj;
        assertEquals("Newname1", created.eGet(created.eClass().getEStructuralFeature("name")));

        // Verify notation model updated
        assertEquals(1, diagram.getElements().size());
        Shape shape = (Shape) diagram.getElements().get(0);
        assertEquals(11, shape.getPosition().getX());
        assertEquals(22, shape.getPosition().getY());
        assertEquals(60, shape.getSize().getWidth());
        assertEquals(25, shape.getSize().getHeight());

        String expectedId = NotationAdapter.hashENodeObject(created);
        assertEquals(expectedId, shape.getSemanticElement().getElementId());
    }

    @Test
    void createNodeAndShape_defaults_position_when_location_absent() {
        // Setup mocks for this test
        when(modelState.getMetaModel()).thenReturn(metaModel);
        when(modelState.getInstanceModel()).thenReturn(instanceModel);
        when(modelState.getInstanceNotationModel()).thenReturn(diagram);
        when(modelState.getEditingDomain()).thenReturn(editingDomain);
        when(modelState.getIndex()).thenReturn(index);
        when(index.getCounter(eq(GraphPackage.Literals.GNODE), any())).thenReturn(1, 42);

        var cmd = handler.createNodeAndShape(Optional.empty(), "Manager");
        assertTrue(cmd.canExecute());
        cmd.execute();

        // Verify semantic model updated - Manager should be added to Bank's managers
        // reference
        EList<?> managers = (EList<?>) bankRoot.eGet(bankRoot.eClass().getEStructuralFeature("managers"));
        assertEquals(2, managers.size()); // Was 1 before, now 2

        // Verify notation model updated with default position 0,0
        assertEquals(1, diagram.getElements().size());
        Shape shape = (Shape) diagram.getElements().get(0);
        assertEquals(0, shape.getPosition().getX());
        assertEquals(0, shape.getPosition().getY());
    }
}
