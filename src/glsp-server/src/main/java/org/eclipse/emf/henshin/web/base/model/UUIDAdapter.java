package org.eclipse.emf.henshin.web.base.model;

import org.eclipse.emf.common.notify.impl.AdapterImpl;
import org.eclipse.emf.ecore.EAttribute;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.impl.DynamicEObjectImpl;

import java.util.*;

public class UUIDAdapter extends AdapterImpl {

    private final String uuid;

    private static final Map<String, EObject> uuidMap = new HashMap<>();
    private static final Map<String, ReferenceInstance> edgesMap = new HashMap<>();

    public UUIDAdapter() {
        this.uuid = UUID.randomUUID().toString();
    }

    public String getUUID() {
        return uuid;
    }

    @Override
    public boolean isAdapterForType(Object type) {
        return type == UUIDAdapter.class;
    }

    public static String getOrAssignId(ReferenceInstance obj) {
        for (var adapter : obj.reference().eAdapters()) {
            if (adapter instanceof UUIDAdapter) {
                return ((UUIDAdapter) adapter).getUUID();
            }
        }

        UUIDAdapter newAdapter = new UUIDAdapter();
        obj.reference().eAdapters().add(newAdapter);

        String uuid = newAdapter.getUUID();

        edgesMap.put(uuid, obj);

        return uuid;
    }

    public static String getOrAssignId(EObject obj) {
        for (var adapter : obj.eAdapters()) {
            if (adapter instanceof UUIDAdapter) {
                return ((UUIDAdapter) adapter).getUUID();
            }
        }

        UUIDAdapter newAdapter = new UUIDAdapter();
        obj.eAdapters().add(newAdapter);

        String uuid = newAdapter.getUUID();

        uuidMap.put(uuid, obj);

        return uuid;
    }

    public static void removeIndex(String elementId) {
        uuidMap.remove(elementId);
    }

    public static void removeEdgeIndex(String elementId) {
        edgesMap.remove(elementId);
    }

    public static EObject getEObjectById(String uuid) {
        return uuidMap.get(uuid);
    }

    public static ReferenceInstance getReferenceInstanceById(String uuid) {
        return edgesMap.get(uuid);
    }

    public static boolean hasUUID(EObject obj) {
        return uuidMap.containsValue(obj);
    }

    public static boolean hasEdge(ReferenceInstance ref) {
        var result = edgesMap.values().stream()
                .anyMatch(existing -> Objects.equals(ref.sourceId(), existing.sourceId())
                        && Objects.equals(ref.targetId(), existing.targetId())
                        || Objects.equals(ref.sourceId(), existing.targetId())
                                && Objects.equals(ref.targetId(), existing.sourceId()));
        return result;
    }

    public static void dispose() {
        edgesMap.clear();
        uuidMap.clear();
    }

    public static String toAttributeId(EAttribute attribute, DynamicEObjectImpl parent, int count) {
        String id = attributeOf(getOrAssignId(parent), count);
        uuidMap.putIfAbsent(id, attribute);
        return id;
    }

    public static String toLabelId(EObject node) {
        return labelOf(getOrAssignId(node));
    }

    public static String toCompartmentId(EObject node) {
        return compartmentOf(getOrAssignId(node));
    }

    public static String toEdgeId(ReferenceInstance edge, int count) {

        String id = edgeOf(getOrAssignId(edge), count);
        if (!edgesMap.containsValue(edge)) {
        }
        edgesMap.put(id, edge);
        return id;
    }

    public static String toEdgeLabelId(EObject edge, int count) {
        return edgeLabelOf(getOrAssignId(edge), count);
    }

    public static String attributeOf(String uuid, int count) {
        return uuid + "_attribute" + count;
    }

    public static String labelOf(String uuid) {
        return uuid + "_label";
    }

    public static String compartmentOf(String uuid) {
        return uuid + "_compartment";
    }

    public static String edgeOf(String uuid, int count) {
        return uuid + "E" + count;
    }

    public static String edgeLabelOf(String uuid, int count) {
        return uuid + "E" + count + "_label";
    }

    public static String nodeIdOf(String uuid) {
        if (uuid.contains("_attribute"))
            return uuid.substring(0, uuid.indexOf("_attribute"));
        if (uuid.contains("_label"))
            return uuid.substring(0, uuid.indexOf("_label"));
        if (uuid.contains("_compartment"))
            return uuid.substring(0, uuid.indexOf("_compartment"));
        else
            return uuid;
    }
}
