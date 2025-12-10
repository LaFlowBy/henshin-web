package org.eclipse.emf.henshin.web.rules.provider;

import com.google.common.collect.Lists;
import com.google.inject.Inject;
import org.eclipse.emf.ecore.ENamedElement;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.emf.ecore.EReference;
import org.eclipse.emf.ecore.impl.EClassImpl;
import org.eclipse.emf.henshin.web.base.HenshinTypes;
import org.eclipse.emf.henshin.web.rules.model.RuleModelState;
import org.eclipse.glsp.graph.DefaultTypes;
import org.eclipse.glsp.server.actions.TriggerEdgeCreationAction;
import org.eclipse.glsp.server.actions.TriggerNodeCreationAction;
import org.eclipse.glsp.server.features.directediting.LabeledAction;
import org.eclipse.glsp.server.features.toolpalette.PaletteItem;
import org.eclipse.glsp.server.features.toolpalette.ToolPaletteItemProvider;
import org.eclipse.glsp.server.types.EditorContext;

import java.util.*;

public class RuleToolPaletteItemProvider implements ToolPaletteItemProvider {

        @Inject
        private RuleModelState modelState;

        @Override
        public List<PaletteItem> getItems(Map<String, String> args) {
                return Lists.newArrayList();
        }

        @Override
        public List<? extends LabeledAction> getActions(final EditorContext editorContext) {
                return Lists.newArrayList(nodesAndEdges());
        }

        private Collection<PaletteItem> nodesAndEdges() {
                EPackage ePackage = (EPackage) modelState.getMetaModel().getContents().get(0);
                List<PaletteItem> refs = new LinkedList<PaletteItem>();
                List<PaletteItem> containments = new LinkedList<PaletteItem>();

                List<String> classTypes = ePackage.getEClassifiers().stream()
                                .filter(c -> c instanceof EClassImpl eClass && !eClass.isAbstract()
                                                && !eClass.isInterface())
                                .peek(c -> {
                                        EClassImpl eClass = (EClassImpl) c;
                                        for (EReference eReference : eClass.getEReferences()) {
                                                boolean b = !eReference.getEType().getName()
                                                                .equalsIgnoreCase(ePackage.getName());
                                                if (b) {

                                                        String itemName = eReference.getName() + " (source: "
                                                                        + eClass.getName() + ")";
                                                        if (eReference.isContainment()) {
                                                                containments.add(new PaletteItem(DefaultTypes.EDGE,
                                                                                itemName,
                                                                                new TriggerEdgeCreationAction(
                                                                                                DefaultTypes.EDGE,
                                                                                                Map.of("edgeType",
                                                                                                                eReference.getName(),
                                                                                                                "withOpposite",
                                                                                                                "false"))));
                                                        } else {
                                                                refs.add(new PaletteItem(DefaultTypes.EDGE, itemName,
                                                                                new TriggerEdgeCreationAction(
                                                                                                DefaultTypes.EDGE,
                                                                                                Map.of("edgeType",
                                                                                                                eReference.getName(),
                                                                                                                "withOpposite",
                                                                                                                "false"))));

                                                        }
                                                }
                                        }
                                })
                                .map(ENamedElement::getName)
                                .distinct()
                                .toList();
                List<PaletteItem> nodes = new LinkedList<PaletteItem>();
                for (String classType : classTypes) {
                        PaletteItem createNode = new PaletteItem(DefaultTypes.NODE, classType,
                                        new TriggerNodeCreationAction(DefaultTypes.NODE,
                                                        Map.of("classType", classType)));
                        nodes.add(createNode);
                }
                return Lists.newArrayList(
                                PaletteItem.createPaletteGroup("nodes", "Create Nodes", nodes, "symbol-property", "1"),
                                PaletteItem.createPaletteGroup("references", "Create References", refs, "references",
                                                "5"),
                                PaletteItem.createPaletteGroup("containments", "Create Containments", containments,
                                                "type-hierarchy-sub", "6"),
                                PaletteItem.createPaletteGroup("edges", "Create Edges", List.of(), "symbol-class", "2"),

                                new PaletteItem(HenshinTypes.COMMENT, "Comment",
                                                new TriggerNodeCreationAction(HenshinTypes.COMMENT), "comment", "7"),

                                new PaletteItem(DefaultTypes.EDGE, "Unidirectional Edge (auto)",
                                                new TriggerEdgeCreationAction(DefaultTypes.EDGE,
                                                                Map.of("edgeType", "auto", "withOpposite", "false")),
                                                "", "3"),
                                new PaletteItem(DefaultTypes.EDGE, "Bidirectional Edge (auto)",
                                                new TriggerEdgeCreationAction(DefaultTypes.EDGE,
                                                                Map.of("edgeType", "auto", "withOpposite", "true")),
                                                "", "4"));
        }

}
