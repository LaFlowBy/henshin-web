package org.eclipse.emf.henshin.web;

import org.eclipse.emf.henshin.web.base.HenshinTypes;
import org.eclipse.glsp.graph.DefaultTypes;
import org.eclipse.glsp.server.types.EdgeTypeHint;
import org.eclipse.glsp.server.types.ShapeTypeHint;

import java.util.List;

import org.eclipse.glsp.server.diagram.BaseDiagramConfiguration;

public class HenshinEditorDiagramConfiguration extends BaseDiagramConfiguration {

    @Override
    public List<ShapeTypeHint> getShapeTypeHints() {
        return List.of(createDefaultShapeTypeHint(DefaultTypes.NODE),
                new ShapeTypeHint(HenshinTypes.XMI_ROOT_NODE, true, false, false, false),
                new ShapeTypeHint(HenshinTypes.COMMENT, true, true, true, true));
    }

    @Override
    public List<EdgeTypeHint> getEdgeTypeHints() {
        return List.of(createDefaultEdgeTypeHint(DefaultTypes.EDGE));
    }

    @Override
    public ShapeTypeHint createDefaultShapeTypeHint(final String elementId) {

        return new ShapeTypeHint(elementId, true, true, false, true);
    }

    @Override
    public EdgeTypeHint createDefaultEdgeTypeHint(final String elementId) {
        return new EdgeTypeHint(elementId, true, true, true, true, List.of(DefaultTypes.NODE),
                List.of(DefaultTypes.NODE));
    }
}
