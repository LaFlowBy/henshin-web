package org.eclipse.emf.henshin.web.rules.model;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.henshin.model.*;
import org.eclipse.emf.henshin.web.rules.actions.ManageRuleParameterMappingsOperation.RuleParameterMappingDto;
import org.eclipse.glsp.graph.GModelElement;
import org.eclipse.glsp.graph.util.RootAdapterUtil;
import org.eclipse.glsp.server.emf.EMFModelIndex;
import org.eclipse.glsp.server.emf.model.notation.NotationElement;
import org.eclipse.glsp.server.emf.notation.EMFSemanticIdConverter;
import org.eclipse.glsp.server.utils.BiIndex;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class RuleModelIndex extends EMFModelIndex {
    protected RuleModelIndex(EObject target, EMFSemanticIdConverter idGenerator) {
        super(target, idGenerator);
        this.ruleElementIndex = HashBiMap.create();
        this.lhrToRhs = new BiIndex<>();
        this.rhsToLhs = new BiIndex<>();
        this.notationIndex = new BiIndex<>();
        this.parameterMappings = new ConcurrentHashMap<>();
    }

    protected BiMap<String, GraphElement> ruleElementIndex;
    protected BiIndex<String, String> rhsToLhs;
    protected BiIndex<String, String> lhrToRhs;

    protected BiIndex<String, NotationElement> notationIndex;

    // Storage for parameter mappings per node
    protected Map<String, List<RuleParameterMappingDto>> parameterMappings;

    public void registerRuleMappings(MappingList mappingList, String ruleName) {
        for (Mapping mapping : mappingList) {
            String lhsId = mapping.eResource().getURIFragment(mapping.getOrigin());
            String rhsId = mapping.eResource().getURIFragment(mapping.getImage());
            if (mapping.getOrigin().getGraph().isLhs()) {
                lhrToRhs.put(lhsId, rhsId);
            } else if (mapping.getOrigin().getGraph().isRhs()) {
                rhsToLhs.put(rhsId, lhsId);
            }
        }
    }

    public void indexRuleElement(String id, GraphElement element) {
        // if(mappingIndex.inverseMap().containsKey(id)) {
        // String lhsId = mappingIndex.inverseMap().get(id);
        // if (ruleIndex.containsKey(lhsId)) {
        // return; // already indexed
        // }
        // ruleIndex.put(lhsId, element);
        // return;
        // }
        if (ruleElementIndex.containsKey(id))
            return;

        ruleElementIndex.put(id, element);
    }

    public GraphElement getRuleElement(String id) {
        if (rhsToLhs.containsKey(id)) {
            String lhsId = rhsToLhs.inverseMap().get(id);
            if (ruleElementIndex.containsKey(lhsId)) {
                return ruleElementIndex.get(lhsId);
            }
        }
        return ruleElementIndex.get(id);
    }

    public String getRuleElementId(GraphElement element) {
        String id = element.eResource().getURIFragment(element);
        if (rhsToLhs.containsKey(id)) {
            id = rhsToLhs.get(id);
        }
        if (lhrToRhs.inverseMap().containsKey(id)) {
            var rhs = lhrToRhs.inverseMap().get(id);
            if (ruleElementIndex.containsKey(rhs)) {
                return rhs;
            } else {
                return lhrToRhs.inverseMap().get(rhs);
            }
        }

        return ruleElementIndex.inverse().get(element);

    }

    public static RuleModelIndex getOrCreate(final GModelElement element,
            final EMFSemanticIdConverter idGenerator) {
        return RootAdapterUtil.getOrCreate(element, root -> new RuleModelIndex(root, idGenerator),
                RuleModelIndex.class);
    }

    public void indexNotation(String elementId, NotationElement notationElement) {
        notationIndex.put(elementId, notationElement);
    }

    protected String getElementId(NotationElement notationElement) {
        return notationIndex.inverseMap().get(notationElement);
    }

    protected GraphElement getElement(NotationElement notationElement) {
        return ruleElementIndex.get(notationIndex.inverseMap().get(notationElement));
    }

    public NotationElement getNotation(GraphElement element) {
        return notationIndex.get(ruleElementIndex.inverse().get(element));
    }

    public NotationElement getNotation(String elementId) {
        return notationIndex.get(elementId);
    }

    /**
     * Store parameter mappings for a specific node
     */
    public void setParameterMappings(String nodeId, List<RuleParameterMappingDto> mappings) {
        if (mappings == null) {
            parameterMappings.put(nodeId, new ArrayList<>());
        } else {
            parameterMappings.put(nodeId, new ArrayList<>(mappings));
        }
    }

    /**
     * Get parameter mappings for a specific node
     */
    public List<RuleParameterMappingDto> getParameterMappings(String nodeId) {
        return parameterMappings.getOrDefault(nodeId, new ArrayList<>());
    }

    /**
     * Clear all parameter mappings for a specific node
     */
    public void clearParameterMappings(String nodeId) {
        parameterMappings.remove(nodeId);
    }
}
