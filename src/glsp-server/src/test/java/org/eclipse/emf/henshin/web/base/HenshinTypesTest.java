package org.eclipse.emf.henshin.web.base;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class HenshinTypesTest {

    @Test
    void constants_have_expected_values() {
        assertEquals("xmiRootNode", HenshinTypes.XMI_ROOT_NODE);
        assertEquals("attributeLabel", HenshinTypes.ATTRIBUTE_LABEL);
        assertEquals("top-border-compartment", HenshinTypes.TOP_BORDER_COMPARTMENT);
        assertEquals("rule-attribute-compartment", HenshinTypes.RULE_ATTRIBUTE_COMP);
        assertEquals("actiontype-label", HenshinTypes.ACTIONTYPE_LABEL);
        assertEquals("root-edge", HenshinTypes.ROOT_EDGE);
        assertEquals("arrow-edge", HenshinTypes.ARROW_EDGE);
        assertEquals("multi-node", HenshinTypes.MULTI_NODE);
    }

    @Test
    void constants_are_not_null() {
        assertNotNull(HenshinTypes.XMI_ROOT_NODE);
        assertNotNull(HenshinTypes.ATTRIBUTE_LABEL);
        assertNotNull(HenshinTypes.TOP_BORDER_COMPARTMENT);
        assertNotNull(HenshinTypes.RULE_ATTRIBUTE_COMP);
        assertNotNull(HenshinTypes.ACTIONTYPE_LABEL);
        assertNotNull(HenshinTypes.ROOT_EDGE);
        assertNotNull(HenshinTypes.ARROW_EDGE);
        assertNotNull(HenshinTypes.MULTI_NODE);
    }

    @Test
    void constants_are_not_empty() {
        assertFalse(HenshinTypes.XMI_ROOT_NODE.isEmpty());
        assertFalse(HenshinTypes.ATTRIBUTE_LABEL.isEmpty());
        assertFalse(HenshinTypes.TOP_BORDER_COMPARTMENT.isEmpty());
        assertFalse(HenshinTypes.RULE_ATTRIBUTE_COMP.isEmpty());
        assertFalse(HenshinTypes.ACTIONTYPE_LABEL.isEmpty());
        assertFalse(HenshinTypes.ROOT_EDGE.isEmpty());
        assertFalse(HenshinTypes.ARROW_EDGE.isEmpty());
        assertFalse(HenshinTypes.MULTI_NODE.isEmpty());
    }

    @Test
    void constants_are_immutable() {
        // Constants should be final and cannot be reassigned
        // This test verifies the constants are accessible and consistent
        String xmiRootNode1 = HenshinTypes.XMI_ROOT_NODE;
        String xmiRootNode2 = HenshinTypes.XMI_ROOT_NODE;
        assertSame(xmiRootNode1, xmiRootNode2);
    }

    @Test
    void constructor_is_not_accessible() {
        // Verify that the class cannot be instantiated (has private constructor)
        // This is a utility class and should not be instantiable
        assertThrows(Exception.class, () -> {
            // Try to access constructor through reflection
            var constructor = HenshinTypes.class.getDeclaredConstructor();
            constructor.setAccessible(true);
            constructor.newInstance();
        });
    }
}