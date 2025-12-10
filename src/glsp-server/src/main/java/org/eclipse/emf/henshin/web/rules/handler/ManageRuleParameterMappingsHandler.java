package org.eclipse.emf.henshin.web.rules.handler;

import com.google.inject.Inject;
import org.eclipse.emf.common.command.Command;
import org.eclipse.emf.common.command.CompoundCommand;
import org.eclipse.emf.edit.command.AddCommand;
import org.eclipse.emf.edit.command.RemoveCommand;
import org.eclipse.emf.henshin.model.Attribute;
import org.eclipse.emf.henshin.model.HenshinFactory;
import org.eclipse.emf.henshin.model.HenshinPackage;
import org.eclipse.emf.henshin.model.Node;
import org.eclipse.emf.henshin.web.rules.actions.ManageRuleParameterMappingsOperation;
import org.eclipse.emf.henshin.web.rules.model.RuleModelState;
import org.eclipse.glsp.server.emf.EMFOperationHandler;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Handler for managing parameter mappings in rule nodes.
 * This handler processes operations to create, update, and delete parameter
 * mappings for rule node elements.
 * 
 * Parameter mappings are stored as special attributes on the node with the
 * naming
 * convention: "__param_mapping__" + attributeName = parameterName
 */
public class ManageRuleParameterMappingsHandler extends EMFOperationHandler<ManageRuleParameterMappingsOperation> {

    @Inject
    protected RuleModelState modelState;

    @Override
    public Optional<Command> createCommand(ManageRuleParameterMappingsOperation operation) {
        if (operation == null) {
            return Optional.empty();
        }

        String nodeId = operation.getNodeId();
        List<ManageRuleParameterMappingsOperation.RuleParameterMappingDto> newMappings = operation.getMappings();

        Object ruleElement = null;
        try {
            ruleElement = modelState.getIndex().getRuleElement(nodeId);
        } catch (Exception e) {
        }

        try {
            if (ruleElement == null) {
                var opt = modelState.getIndex().get(nodeId);
                if (opt != null && opt.isPresent()) {
                    ruleElement = opt.get();
                }
            }
        } catch (Exception e) {
        }

        if (ruleElement == null || !(ruleElement instanceof Node)) {
            return Optional.empty();
        }

        Node node = (Node) ruleElement;
        CompoundCommand compoundCommand = new CompoundCommand("Manage Rule Parameter Mappings");

        // Apply mappings to the current node
        replaceAllParameterMappings(node, newMappings, compoundCommand);

        // Find and apply mappings to the mapped node (LHS <-> RHS)
        Node mappedNode = findMappedNode(node, nodeId);
        if (mappedNode != null && mappedNode != node) {
            replaceAllParameterMappings(mappedNode, newMappings, compoundCommand);
        }

        return compoundCommand.getCommandList().isEmpty() ? Optional.empty() : Optional.of(compoundCommand);
    }

    /**
     * Replaces all parameter mappings in the Node with the new mappings from the
     * operation.
     * This is simpler and more reliable than trying to match and update existing
     * mappings.
     */
    private void replaceAllParameterMappings(Node node,
            List<ManageRuleParameterMappingsOperation.RuleParameterMappingDto> newMappings,
            CompoundCommand compoundCommand) {

        List<Attribute> existingMappingAttributes = new ArrayList<>();
        if (node.getAttributes() != null) {
            for (Attribute attr : node.getAttributes()) {
                if (attr != null && attr.getValue() != null) {
                    existingMappingAttributes.add(attr);
                }
            }
        }

        if (!existingMappingAttributes.isEmpty()) {
            Command removeAllCommand = RemoveCommand.create(modelState.getEditingDomain(),
                    node, HenshinPackage.Literals.NODE__ATTRIBUTES, existingMappingAttributes);
            compoundCommand.append(removeAllCommand);
        }

        if (newMappings != null) {
            for (ManageRuleParameterMappingsOperation.RuleParameterMappingDto mapping : newMappings) {

                createNewParameterMapping(node, mapping, compoundCommand);
            }
        }
    }

    /**
     * Finds the mapped node (LHS <-> RHS) for the given node.
     * 
     * @param node   The node to find the mapping for
     * @param nodeId The ID of the node
     * @return The mapped node if found, null otherwise
     */
    private Node findMappedNode(Node node, String nodeId) {
        try {
            // Try to find mapping via rule structure
            if (node.getGraph() != null && node.getGraph().getRule() != null) {
                var rule = node.getGraph().getRule();

                // Check if this is a preserve mapping case by looking at rule mappings
                for (var mapping : rule.getMappings()) {
                    if (mapping.getOrigin() == node) {
                        // This node is LHS, return RHS
                        return mapping.getImage();
                    } else if (mapping.getImage() == node) {
                        // This node is RHS, return LHS
                        return mapping.getOrigin();
                    }
                }
            }
        } catch (Exception e) {
            // Ignore and return null
        }

        return null;
    }

    /**
     * Creates a new parameter mapping attribute and adds it to the node.
     */
    private void createNewParameterMapping(Node node,
            ManageRuleParameterMappingsOperation.RuleParameterMappingDto mapping,
            CompoundCommand compoundCommand) {

        if (mapping.getAttributeName() != null && !mapping.getAttributeName().trim().isEmpty() &&
                mapping.getParameterName() != null && !mapping.getParameterName().trim().isEmpty()) {

            Attribute mappingAttribute = HenshinFactory.eINSTANCE.createAttribute();

            if (node.getType() != null && node.getType().getEAllAttributes() != null &&
                    !node.getType().getEAllAttributes().isEmpty()) {

                var stringAttr = node.getType().getEAllAttributes().stream()
                        .filter(attr -> attr.getName().equals(mapping.getAttributeName()))
                        .findFirst()
                        .orElse(node.getType().getEAllAttributes().get(0));

                mappingAttribute.setType(stringAttr);
            }

            String mappingValue = mapping.getParameterName();
            mappingAttribute.setValue(mappingValue);

            Command addCommand = AddCommand.create(modelState.getEditingDomain(),
                    node, HenshinPackage.Literals.NODE__ATTRIBUTES, mappingAttribute);
            compoundCommand.append(addCommand);
        }
    }

    @Override
    public String getLabel() {
        return "Manage Rule Parameter Mappings";
    }
}