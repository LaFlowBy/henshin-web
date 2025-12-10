package org.eclipse.emf.henshin.web.XMI.actions;

import org.eclipse.glsp.graph.GPoint;
import org.eclipse.glsp.server.operations.CreateOperation;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class CreateXMINodeOperation extends CreateOperation {

    public static final String KIND = "createXMINode";

    private GPoint location;

    private String containerId;

    public CreateXMINodeOperation() {
        super(KIND);
    }

    public CreateXMINodeOperation(final String elementTypeId) {
        this(elementTypeId, null, null, new HashMap<>());
    }

    public CreateXMINodeOperation(final String elementTypeId, final GPoint location) {
        this(elementTypeId, location, null, new HashMap<>());
    }

    public CreateXMINodeOperation(final String elementTypeId, final String containerId) {
        this(elementTypeId, null, containerId, new HashMap<>());
    }

    public CreateXMINodeOperation(final String elementTypeId, final GPoint location, final String containerId) {
        this(elementTypeId, location, containerId, new HashMap<>());
    }

    public CreateXMINodeOperation(final String elementTypeId, final GPoint location, final String containerId,
                               final Map<String, String> args) {
        super(KIND, elementTypeId, args);
        this.location = location;
        this.containerId = containerId;
    }

    public Optional<GPoint> getLocation() { return Optional.ofNullable(location); }

    public void setLocation(final GPoint location) { this.location = location; }

    public String getContainerId() { return containerId; }

    public void setContainerId(final String containerId) { this.containerId = containerId; }
}
