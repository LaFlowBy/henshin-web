package org.eclipse.emf.henshin.web.ecore.model;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.ENamedElement;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.henshin.web.ecore.EcoreTypes;
import org.eclipse.glsp.graph.GEdge;
import org.eclipse.glsp.graph.GModelElement;
import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import org.eclipse.glsp.graph.util.RootAdapterUtil;
import org.eclipse.glsp.server.emf.EMFIdGenerator;
import org.eclipse.glsp.server.emf.EMFModelIndex;
import org.eclipse.glsp.server.emf.model.notation.Diagram;
import org.eclipse.glsp.server.emf.model.notation.Edge;
import org.eclipse.glsp.server.emf.model.notation.NotationElement;
import org.eclipse.glsp.server.emf.notation.EMFSemanticIdConverter;

public class EcoreModelIndex extends EMFModelIndex {
    private BiMap<String, EObject> semanticIndex;
    private BiMap<String, NotationElement> notationIndex;
    private Set<String> bidirectionalReferences;
    private BiMap<String, GEdge> inheritanceEdges;

    private EcoreModelIndex(EObject target, EMFIdGenerator idGenerator) {
        super(target, idGenerator);
        semanticIndex = HashBiMap.create();
        notationIndex = HashBiMap.create();
        bidirectionalReferences = new HashSet<>();
        inheritanceEdges = HashBiMap.create();
    }

    @Override
    public boolean isAdapterForType(Object type) {
        return super.isAdapterForType(type) || EcoreModelIndex.class.equals(type);
    }

    public void indexSemantic(String id, EObject semanticElement) {
        semanticIndex.putIfAbsent(id, semanticElement);
    }

    public void indexNotation(NotationElement notationElement) {
        if (notationElement.getSemanticElement() != null) {
                notationIndex.put(notationElement.getSemanticElement().getElementId(), notationElement);
        }
    }

    public void updateNotation(String oldName, String newName) {
        NotationElement oldElement = notationIndex.get(oldName);
        oldElement.getSemanticElement().setElementId(newName);
        notationIndex.remove(oldName);
        notationIndex.put(newName, oldElement);
    }

    public void indexNotations(Diagram diagram) {
        if (diagram == null) {
            return;
        }
        diagram.getElements().forEach(this::indexNotation);
    }


    public Optional<EObject> getSemantic(String id) {
        var result = Optional.ofNullable(semanticIndex.get(id));
        return result;
    }

    public Optional<String> getSemanticId(EObject semanticElement) {
        return Optional.ofNullable(semanticIndex.inverse().get(semanticElement));
    }

    public <T extends EObject> Optional<T> getSemantic(String id, Class<T> clazz) {
        return safeCast(Optional.ofNullable(semanticIndex.get(id)), clazz);
    }

    public Optional<EObject> getSemantic(GModelElement gModelElement) {
        return getSemantic(gModelElement.getId());
    }

    public <T extends EObject> Optional<T> getSemantic(GModelElement gModelElement, Class<T> clazz) {
        return getSemantic(gModelElement.getId(), clazz);
    }

    public Optional<NotationElement> getNotation(EObject semanticElement) {
        return Optional.ofNullable(notationIndex.get(semanticElement.eClass().getName()));
    }

    public <T extends NotationElement> Optional<T> getNotation(EObject semanticElement, Class<T> clazz) {
        return safeCast(getNotation(semanticElement), clazz);
    }

    public Optional<NotationElement> getNotation(String id) {
        return Optional.ofNullable(notationIndex.get(id));
    }

    public <T extends NotationElement> Optional<T> getNotation(String id, Class<T> clazz) {
        return safeCast(getNotation(id), clazz);
    }

    public Optional<NotationElement> getNotation(GModelElement gModelElement) {
        return getNotation(gModelElement.getId());
    }

    public <T extends NotationElement> Optional<T> getNotation(GModelElement element, Class<T> clazz) {
        return safeCast(getNotation(element), clazz);
    }

    protected <T> Optional<T> safeCast(Optional<?> toCast, Class<T> clazz) {
        return toCast.filter(clazz::isInstance).map(clazz::cast);
    }

    public Set<String> getBidirectionalReferences() {
        return bidirectionalReferences;
    }

    public void indexInheritanceEdge(GEdge inheritanceEdge) {
        String sourceId = inheritanceEdge.getSourceId();
        String targetId = inheritanceEdge.getTargetId();
        String inheritanceEdgeId = getInheritanceEdgeId(sourceId, targetId);
        inheritanceEdges.putIfAbsent(inheritanceEdgeId, inheritanceEdge);
    }

    public Optional<GEdge> getInheritanceEdge(String elementId) {
        return Optional.ofNullable(inheritanceEdges.get(elementId));
    }

    public Optional<GEdge> getInheritanceEdge(EClass eClass, EClass eSuperType) {
        String sourceId = semanticIndex.inverse().get(eClass);
        String targetId = semanticIndex.inverse().get(eSuperType);
        String inheritanceEdgeId = getInheritanceEdgeId(sourceId, targetId);
        return Optional.ofNullable(inheritanceEdges.get(inheritanceEdgeId));
    }

    protected Optional<String> getElementId(NotationElement notationElement) {
        return Optional.of(notationIndex.inverse().get(notationElement));
    }

    public static EcoreModelIndex getOrCreate(final GModelElement element,
            final EMFSemanticIdConverter idGenerator) {
        return RootAdapterUtil.getOrCreate(element, root -> new EcoreModelIndex(root, idGenerator),
                EcoreModelIndex.class);
    }

    public static String getEdgeId(String labelId) {
        return labelId.split("_")[0];
    }

    public static String getInheritanceEdgeId(String sourceId, String targetId) {
        return sourceId + "_" + targetId;
    }
}
