package org.eclipse.emf.henshin.web;

import org.eclipse.emf.henshin.web.base.HenshinTypes;
import org.eclipse.glsp.graph.DefaultTypes;
import org.eclipse.glsp.server.types.EdgeTypeHint;
import org.eclipse.glsp.server.types.ShapeTypeHint;

import java.util.List;

import org.eclipse.glsp.server.diagram.BaseDiagramConfiguration;

public class HenshinViewerDiagramConfiguration extends BaseDiagramConfiguration {

    @Override
    public List<ShapeTypeHint> getShapeTypeHints() {
        return List.of(createDefaultShapeTypeHint(DefaultTypes.NODE),
                new ShapeTypeHint(HenshinTypes.XMI_ROOT_NODE,true,false,false,false));
    }

    @Override
    public List<EdgeTypeHint> getEdgeTypeHints() { return List.of(createDefaultEdgeTypeHint(DefaultTypes.EDGE),
            createDefaultEdgeTypeHint(HenshinTypes.ARROW_EDGE),
            createDefaultEdgeTypeHint(HenshinTypes.ROOT_EDGE)); }


    @Override
    public ShapeTypeHint createDefaultShapeTypeHint(final String elementId) {

        return new ShapeTypeHint(elementId, true, false, false, false);
    }

    @Override
    public EdgeTypeHint createDefaultEdgeTypeHint(final String elementId) {
        return new EdgeTypeHint(elementId, false, false, false, true, List.of(DefaultTypes.NODE), List.of(DefaultTypes.NODE));
    }
}