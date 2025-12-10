package org.eclipse.emf.henshin.web.base.model;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import org.eclipse.emf.ecore.*;
import org.eclipse.glsp.graph.GModelElement;
import org.eclipse.glsp.graph.util.RootAdapterUtil;
import org.eclipse.glsp.server.emf.EMFIdGenerator;
import org.eclipse.glsp.server.emf.EMFModelIndex;
import org.eclipse.glsp.server.emf.model.notation.NotationElement;
import org.eclipse.glsp.server.emf.notation.EMFSemanticIdConverter;
import org.eclipse.glsp.server.utils.BiIndex;

import java.util.*;

public class HenshinModelIndex extends EMFModelIndex {

    protected HenshinModelIndex(EObject target, EMFIdGenerator idGenerator) {
        super(target, idGenerator);
        this.instanceAttributeIndex = HashBiMap.create();
        this.instanceReferenceIndex = HashBiMap.create();
        this.instanceNotationIndex = new BiIndex<>();

    }

    private final BiMap<String, AttributeInstance> instanceAttributeIndex;
    private final BiMap<String, ReferenceInstance> instanceReferenceIndex;

    protected BiIndex<String, NotationElement> instanceNotationIndex;

    @Override
    public void clear() {
        super.clear();
        instanceAttributeIndex.clear();
        instanceReferenceIndex.clear();
        instanceNotationIndex.clear();
    }

    @Override
    public boolean isAdapterForType(Object type) {
        return super.isAdapterForType(type) || HenshinModelIndex.class.equals(type);
    }

    public void indexNodeInstance(String id, EObject semanticElement) {
        eObjectIndex.putIfAbsent(id, semanticElement);
    }

    public void indexAttributeInstance(String id, AttributeInstance semanticElement) {
        instanceAttributeIndex.putIfAbsent(id, semanticElement);
    }

    public void indexReferenceInstance(String id, ReferenceInstance semanticElement) {
        instanceReferenceIndex.putIfAbsent(id, semanticElement);
    }

    public Optional<EObject> getNodeInstance(String id) {
        return Optional.ofNullable(eObjectIndex.get(id));
    }

    public Optional<AttributeInstance> getAttributeInstance(String id) {
        return Optional.ofNullable(instanceAttributeIndex.get(id));
    }

    public void updateAttributeInstance(String id, AttributeInstance updatedInstance) {
        instanceAttributeIndex.remove(id);
        instanceAttributeIndex.put(hashEAttribute(updatedInstance), updatedInstance);
    }

    public void updateNodeInstanceKey(String id, String newKey) {
        EObject eObject = eObjectIndex.get(id);
        eObjectIndex.remove(id);
        eObjectIndex.put(newKey, eObject);
    }

    public Optional<ReferenceInstance> getReferenceInstance(String id) {
        return Optional.ofNullable(instanceReferenceIndex.get(id));
    }

    public Optional<String> getNodeInstanceId(String id) {
        if (eObjectIndex.containsKey(id)) {
            return Optional.of(id);
        }
        return Optional.empty();
    }

    public Optional<String> getAttributeInstanceId(String id) {
        if (instanceAttributeIndex.containsKey(id)) {
            return Optional.of(id);
        }
        return Optional.empty();
    }

    public Optional<String> getAttributeInstanceId(AttributeInstance semanticElement, String nodeId) {
        String id = hashEAttribute(semanticElement);

        return getAttributeInstanceId(id);
    }

    public Optional<String> getReferenceInstanceId(String id) {
        if (instanceReferenceIndex.containsKey(id)) {
            return Optional.of(id);
        }
        return Optional.empty();
    }

    public Optional<String> getReferenceInstanceId(ReferenceInstance referenceInstance) {
        String id = hashEReference(referenceInstance);
        Optional<String> exists = getReferenceInstanceId(id);

        String turnAroundId = hashEReference(ReferenceInstance.turnAround(referenceInstance));
        Optional<String> turnAroundIdExists = getReferenceInstanceId(turnAroundId);

        if (exists.isPresent())
            return exists;
        return turnAroundIdExists;
    }

    public boolean referenceExists(ReferenceInstance referenceInstance) {
        return getReferenceInstanceId(referenceInstance).isPresent();
    }

    public <T extends EObject> Optional<T> getNodeInstance(String id, Class<T> clazz) {
        return safeCast(Optional.ofNullable(eObjectIndex.get(id)), clazz);
    }

    public <T extends AttributeInstance> Optional<T> getAttributeInstance(String id, Class<T> clazz) {
        return safeCast(Optional.ofNullable(instanceAttributeIndex.get(id)), clazz);
    }

    public <T extends ReferenceInstance> Optional<T> getReferenceInstance(String id, Class<T> clazz) {
        return safeCast(Optional.ofNullable(instanceReferenceIndex.get(id)), clazz);
    }

    protected <T> Optional<T> safeCast(Optional<?> toCast, Class<T> clazz) {
        return toCast.filter(clazz::isInstance).map(clazz::cast);
    }

    public static HenshinModelIndex getOrCreate(final GModelElement element,
            final EMFSemanticIdConverter idGenerator) {
        return RootAdapterUtil.getOrCreate(element, root -> new HenshinModelIndex(root, idGenerator),
                HenshinModelIndex.class);
    }

    public static String hashEAttribute(AttributeInstance attributeInstance) {
        StringBuilder result = new StringBuilder();
        result.append(attributeInstance.nodeId());
        result.append("-").append(attributeInstance.attribute().getName());

        return result.toString();
    }

    public static String hashEReference(ReferenceInstance referenceInstance) {
        StringBuilder result = new StringBuilder();

        result.append(referenceInstance.reference().eClass().getName());
        result.append("=").append(referenceInstance.sourceId());
        result.append("->").append(referenceInstance.targetId());

        return result.toString();
    }

    // Notations

    public Optional<NotationElement> getNotation(final String semanticElement) {
        return Optional.ofNullable(instanceNotationIndex.get(semanticElement));
    }

    public NotationElement getNotation(final EObject semanticElement) {
        String id = idGenerator.getOrCreateId(semanticElement);
        return instanceNotationIndex.get(id);
    }

    public <T extends NotationElement> Optional<T> getNotation(final String elementId, final Class<T> clazz) {
        return safeCast(getNotation(elementId), clazz);
    }

    public void indexNotation(final NotationElement notationElement) {
        instanceNotationIndex.put(notationElement.getSemanticElement().getElementId(), notationElement);
    }

    public void indexNotation(final String elementId, final NotationElement notationElement) {
        instanceNotationIndex.put(elementId, notationElement);
    }
}
