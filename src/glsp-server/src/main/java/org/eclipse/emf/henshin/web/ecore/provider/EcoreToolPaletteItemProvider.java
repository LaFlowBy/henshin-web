package org.eclipse.emf.henshin.web.ecore.provider;

import com.google.common.collect.Lists;
import org.eclipse.emf.henshin.web.ecore.EcoreTypes;
import org.eclipse.glsp.graph.DefaultTypes;
import org.eclipse.glsp.server.actions.TriggerEdgeCreationAction;
import org.eclipse.glsp.server.actions.TriggerNodeCreationAction;
import org.eclipse.glsp.server.features.directediting.LabeledAction;
import org.eclipse.glsp.server.features.toolpalette.PaletteItem;
import org.eclipse.glsp.server.features.toolpalette.ToolPaletteItemProvider;
import org.eclipse.glsp.server.types.EditorContext;

import java.util.List;
import java.util.Map;

public class EcoreToolPaletteItemProvider implements ToolPaletteItemProvider {

    @Override
    public List<PaletteItem> getItems(Map<String, String> args) {
        return Lists.newArrayList(nodes(), edges());
    }

    private PaletteItem nodes() {
        List<PaletteItem> nodeItems = List.of(
                new PaletteItem(EcoreTypes.ECLASS, "Create Class",
                        new TriggerNodeCreationAction(DefaultTypes.NODE, Map.of("nodeType", EcoreTypes.ECLASS))),
                new PaletteItem(EcoreTypes.ABSTRACT, "Create Abstract Class",
                        new TriggerNodeCreationAction(DefaultTypes.NODE, Map.of("nodeType", EcoreTypes.ABSTRACT))),
                new PaletteItem(EcoreTypes.INTERFACE, "Create Interface",
                        new TriggerNodeCreationAction(DefaultTypes.NODE, Map.of("nodeType", EcoreTypes.INTERFACE))),
                new PaletteItem(EcoreTypes.ENUM, "Create Enumeration",
                        new TriggerNodeCreationAction(DefaultTypes.NODE, Map.of("nodeType", EcoreTypes.ENUM))),
                new PaletteItem(EcoreTypes.DATATYPE, "Create Data Type",
                        new TriggerNodeCreationAction(DefaultTypes.NODE, Map.of("nodeType", EcoreTypes.DATATYPE))));
        return PaletteItem.createPaletteGroup("nodes", "Create Ecore Elements", nodeItems, "symbol-class");
    }

    private PaletteItem edges() {
        List<PaletteItem> edgeItems = List.of(
                new PaletteItem(EcoreTypes.REFERENCE, "Create Reference",
                        new TriggerEdgeCreationAction(DefaultTypes.EDGE, Map.of("edgeType", EcoreTypes.REFERENCE))),
                new PaletteItem(EcoreTypes.REFERENCE, "Create Reference (with Opposite)",
                        new TriggerEdgeCreationAction(DefaultTypes.EDGE,
                                Map.of("edgeType", EcoreTypes.REFERENCE, "createOpposite", "true"))),
                new PaletteItem(EcoreTypes.COMPOSITION, "Create Composition",
                        new TriggerEdgeCreationAction(DefaultTypes.EDGE, Map.of("edgeType", EcoreTypes.COMPOSITION))),
                new PaletteItem(EcoreTypes.INHERITANCE, "Create Inheritance",
                        new TriggerEdgeCreationAction(DefaultTypes.EDGE, Map.of("edgeType", EcoreTypes.INHERITANCE))));
        return PaletteItem.createPaletteGroup("edges", "Create Relationships", edgeItems, "debug-disconnect");
    }

    @Override
    public List<? extends LabeledAction> getActions(final EditorContext editorContext) {
        return Lists.newArrayList(nodes(), edges());
    }
}
