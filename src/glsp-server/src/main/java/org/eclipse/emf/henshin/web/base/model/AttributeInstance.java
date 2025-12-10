package org.eclipse.emf.henshin.web.base.model;

import org.eclipse.emf.ecore.EAttribute;

public record AttributeInstance(String nodeId, EAttribute attribute, String value) {

    public void setValue(String newValue) {
        new AttributeInstance(nodeId, attribute, newValue);
    }
}

