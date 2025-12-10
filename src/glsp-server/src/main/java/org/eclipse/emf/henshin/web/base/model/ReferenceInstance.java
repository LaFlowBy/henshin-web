package org.eclipse.emf.henshin.web.base.model;

import org.eclipse.emf.ecore.EReference;

public record ReferenceInstance(EReference reference, String sourceId, String targetId) {

    public static ReferenceInstance turnAround(ReferenceInstance instance) {
        return new ReferenceInstance(instance.reference, instance.targetId, instance.sourceId);
    }
}
