package org.eclipse.emf.henshin.web.base.model;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import org.eclipse.emf.common.notify.impl.AdapterImpl;
import org.eclipse.emf.ecore.EAttribute;
import org.eclipse.emf.ecore.EStructuralFeature;
import org.eclipse.emf.ecore.impl.DynamicEObjectImpl;
import org.eclipse.emf.henshin.web.base.layout.XMINotationFactory;
import org.eclipse.glsp.server.emf.model.notation.NotationElement;
import org.eclipse.glsp.server.emf.model.notation.Shape;

import java.util.List;

public class NotationAdapter extends AdapterImpl {

    private Shape shape;

    private static final BiMap<String, Shape> notationMap = HashBiMap.create();

    public NotationAdapter(Shape shape) {
        this.shape = shape;
    }

    public Shape getShape() {
        return shape;
    }

    @Override
    public boolean isAdapterForType(Object type) {
        return type == NotationAdapter.class;
    }

    public static Shape getOrAssignNotation(String elementId) {
        DynamicEObjectImpl element = (DynamicEObjectImpl) UUIDAdapter.getEObjectById(elementId);
        if (element == null) {
            return null;
        }
        return getOrAssignNotation(element);
    }

    public static Shape getOrAssignNotation(DynamicEObjectImpl obj) {
        if (obj == null) {
            return null;
        }
        for (var adapter : obj.eAdapters()) {
            if (adapter instanceof NotationAdapter) {
                return ((NotationAdapter) adapter).getShape();
            }
        }

        String hashId = hashENodeObject(obj);
        Shape shape = notationMap.get(hashId);
        if (shape == null) {
            shape = XMINotationFactory.createNewShape(obj);
        }
        NotationAdapter newAdapter = new NotationAdapter(shape);
        obj.eAdapters().add(newAdapter);

        return shape;
    }

    public static String getEObjectIdByNotation(String uuid) {
        return notationMap.inverse().get(uuid);
    }

    public static boolean hasNotation(DynamicEObjectImpl obj) {
        return notationMap.containsKey(obj);
    }

    public static void indexShapes(List<NotationElement> notationElements) {
        for (NotationElement element : notationElements) {
            if (element instanceof Shape) {
                Shape shape = (Shape) element;
                notationMap.put(shape.getSemanticElement().getElementId(), shape);
            }
            // Note: We could also index Edge elements here if needed for other purposes
            // For now, edges are handled separately through the model index
        }
    }

    public static void indexShape(Shape shape) {
        notationMap.put(shape.getSemanticElement().getElementId(), shape);
    }

    public static Shape updateNotationHash(DynamicEObjectImpl node, String oldId, String newId) {

        if (notationMap.containsKey(oldId)) {
            Shape shape = notationMap.remove(oldId);
            shape.getSemanticElement().setElementId(newId);
            for (var adapter : node.eAdapters()) {
                if (adapter instanceof NotationAdapter) {
                    ((NotationAdapter) adapter).shape = shape;
                }
            }

            notationMap.put(newId, shape);

            return shape;
        } else
            throw new IllegalArgumentException("No such notation found in index: " + oldId);
    }

    public static void removeNotationIndex(String elementId) {
        notationMap.remove(elementId);
    }

    public static String hashENodeObject(DynamicEObjectImpl eObject) {
        StringBuilder result = new StringBuilder();

        result.append(eObject.eClass().getName()).append(":");
        result.append(DynamicEObjectImpl.class.getSimpleName());

        for (EStructuralFeature feature : eObject.eClass().getEAllStructuralFeatures()) {
            if (feature instanceof EAttribute) {
                result.append("-").append(feature.getName());
                result.append(":").append(feature.getEType().getName());
                Object value = eObject.eGet(feature);
                result.append("=").append(value != null ? value.toString() : "");
            }
        }

        return result.toString();
    }

    public static void dispose() {
        notationMap.clear();
    }
}
