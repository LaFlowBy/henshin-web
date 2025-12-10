package org.eclipse.emf.henshin.web;

import org.eclipse.emf.henshin.model.Action;

public class HenshinCss {

    public static final String XMI_NODE = "xmi-node";
    public static final String XMI_EDGE = "xmi-edge";
    public static final String XMI_ATTRIBUTE= "xmi-attribute-label";
    public static final String XMI_LABEL = "xmi-label";
    public static final String XMI_EDGE_LABEL = "xmi-edge-label";
    public static final String XMI_COMPOSITION = "xmi-composition";
    public static final String XMI_LOW_OPACITY = "xmi-low-opacity";

    public static final String RULE_NODE = "rule-node";
    public static final String RULE_EDGE = "rule-edge";
    public static final String RULE_ATTRIBUTE= "rule-attribute-label";
    public static final String RULE_NAME_LABEL = "rule-name-label";
    public static final String RULE_ACTIONTYPE_LABEL = "rule-actiontype-label";
    public static final String RULE_EDGE_LABEL = "rule-edge-label";
    public static final String RULE_COMPOSITION = "rule-composition";

    public static final String RULE_CREATE = "rule-create";
    public static final String RULE_DELETE = "rule-delete";
    public static final String RULE_PRESERVE = "rule-preserve";
    public static final String RULE_FORBID = "rule-forbid";
    public static final String RULE_REQUIRE = "rule-require";

    public static final String ECORE_NODE = "ecore-node";
    public static final String FOREIGN_PACKAGE = "foreign-package";
    public static final String ABSTRACT = "abstract";
    public static final String INTERFACE = "interface";
    public static final String COMPOSITION = "composition";
    public static final String ECORE_EDGE = "ecore-edge";
    public static final String INHERITANCE = "inheritance";
    public static final String ITALIC = "italic";

    public static String getRuleCss(Action.Type actionType){
        switch (actionType) {
            case CREATE:
                return RULE_CREATE;
            case DELETE:
                return RULE_DELETE;
            case PRESERVE:
                return RULE_PRESERVE;
            case FORBID:
                return RULE_FORBID;
            case REQUIRE:
                return RULE_REQUIRE;
            default:
                throw new IllegalArgumentException("Unknown action type: " + actionType);
        }
    }
}
