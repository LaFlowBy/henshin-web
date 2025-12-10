package org.eclipse.emf.henshin.web.base;

// Needs to be in sync with the type names used in the client code.
public class HenshinTypes {
    public static final String XMI_ROOT_NODE = "xmiRootNode";
    public static final String ATTRIBUTE_LABEL = "attributeLabel";

    public static final String TOP_BORDER_COMPARTMENT = "top-border-compartment";
    public static final String RULE_ATTRIBUTE_COMP = "rule-attribute-compartment";
    public static final String ACTIONTYPE_LABEL = "actiontype-label";
    public static final String ROOT_EDGE = "root-edge";
    public static final String ARROW_EDGE = "arrow-edge";
    public static final String MULTI_NODE = "multi-node";
    public static final String XMI_EDGE = "xmi-edge";
    public static final String XMI_ROOT_COMPOSITION = "xmi-edge:root-composition";

    public static final String COMMENT = "comment-node";
    public static final String COMMENT_LABEL = "comment-label";

    private HenshinTypes() {
        // Prevent instantiation
        throw new AssertionError("Utility class should not be instantiated");
    }
}
