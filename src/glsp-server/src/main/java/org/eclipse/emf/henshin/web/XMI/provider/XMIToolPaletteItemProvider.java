package org.eclipse.emf.henshin.web.XMI.provider;

import java.util.*;

import com.google.common.collect.Lists;
import com.google.inject.Inject;
import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.ENamedElement;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.emf.ecore.EReference;
import org.eclipse.emf.ecore.impl.EClassImpl;
import org.eclipse.emf.henshin.model.Rule;
import org.eclipse.emf.henshin.web.XMI.actions.OpenParameterFormAction;
import org.eclipse.emf.henshin.web.XMI.model.XMIModelState;
import org.eclipse.emf.henshin.model.Module;
import org.eclipse.emf.henshin.web.base.provider.RulePaletteItem;
import org.eclipse.glsp.graph.DefaultTypes;
import org.eclipse.glsp.server.actions.TriggerEdgeCreationAction;
import org.eclipse.glsp.server.actions.TriggerNodeCreationAction;
import org.eclipse.glsp.server.features.directediting.LabeledAction;
import org.eclipse.glsp.server.features.toolpalette.PaletteItem;
import org.eclipse.glsp.server.features.toolpalette.ToolPaletteItemProvider;
import org.eclipse.glsp.server.types.EditorContext;

public class XMIToolPaletteItemProvider implements ToolPaletteItemProvider {

    @Inject
    private XMIModelState modelState;

    @Override
    public List<PaletteItem> getItems(Map<String, String> args) {
        return nodesAndEdges().stream().toList();
    }

    @Override
    public List<? extends LabeledAction> getActions(final EditorContext editorContext) {
        var allActions = new ArrayList<LabeledAction>();
        LabeledAction rules = rules();
        if (rules != null) {
            allActions.add(rules);
        }
        allActions.addAll(nodesAndEdges());
        return allActions;
    }

    private Collection<PaletteItem> nodesAndEdges() {
        EPackage ePackage = (EPackage) modelState.getMetaModel().getContents().get(0);
        List<PaletteItem> refs = new LinkedList<PaletteItem>();
        List<PaletteItem> containments = new LinkedList<PaletteItem>();

        List<String> classTypes = ePackage.getEClassifiers().stream()
                .filter(c ->  c instanceof EClassImpl eClass && !eClass.isAbstract() && !eClass.isInterface())
                .filter(c -> !Objects.equals(c.getName().toLowerCase(), ePackage.getName().toLowerCase()))
                .peek(c -> {
                    EClassImpl eClass = (EClassImpl) c;
                    for (EReference eReference : eClass.getEReferences()) {
                        boolean b = !eReference.getEType().getName().equalsIgnoreCase(ePackage.getName());
                        if (b) {

                            String itemName = eReference.getName() + " (source: "
                                    + eClass.getName() + ")";
                            if(eReference.isContainment()) {
                                containments.add(new PaletteItem(DefaultTypes.EDGE, itemName,
                                        new TriggerEdgeCreationAction(DefaultTypes.EDGE,
                                                Map.of("edgeType", eReference.getName(),
                                                        "withOpposite", "false"))));
                            } else {
                                refs.add(new PaletteItem(DefaultTypes.EDGE, itemName,
                                        new TriggerEdgeCreationAction(DefaultTypes.EDGE,
                                                Map.of("edgeType", eReference.getName(),
                                                        "withOpposite", "false"))));

                            }
                        }
                    }
                })
                .map(ENamedElement::getName)
                .distinct()
                .toList();
        List<PaletteItem> nodes = new LinkedList<PaletteItem>();
        for (String classType : classTypes) {
            PaletteItem createNode = new PaletteItem(DefaultTypes.NODE, classType, new TriggerNodeCreationAction(DefaultTypes.NODE,Map.of("classType",classType)));
            nodes.add(createNode);
        }
        return Lists.newArrayList(PaletteItem.createPaletteGroup("nodes", "Create Nodes", nodes, "symbol-property","2"),
                PaletteItem.createPaletteGroup("references", "Create References", refs, "references","5"),
                PaletteItem.createPaletteGroup("containments", "Create Containments", containments, "type-hierarchy-sub", "6"),
                PaletteItem.createPaletteGroup("edges", "Create Edges", List.of(), "symbol-class", "3"),

                new PaletteItem(DefaultTypes.EDGE, "Bidirectional Edge (auto)",
                        new TriggerEdgeCreationAction(DefaultTypes.EDGE,
                                Map.of("edgeType", "auto", "withOpposite", "false")),"","4"));
    }




    private LabeledAction rules() {
        List<RulePaletteItem> rulePalleteItems = new ArrayList<RulePaletteItem>();

        Module rules = modelState.getRules();
        if(rules == null) {
            return null;
        }
        for (var unit : rules.getUnits()) {
            if (unit instanceof Rule rule) {
                RulePaletteItem paletteItem = rule(DefaultTypes.FOREIGN_OBJECT, rule.getName());
                rulePalleteItems.add(paletteItem);
            }
        }
        return RulePaletteItem.createPaletteGroup("rules", "Apply rules", rulePalleteItems, "symbol-method","1");
    }

    private RulePaletteItem rule(String elementTypeId, String label) {
        return new RulePaletteItem(elementTypeId, label, new OpenParameterFormAction(label ));
    }

}
