package org.eclipse.emf.henshin.web.base.layout;

import org.eclipse.glsp.graph.GPoint;
import org.eclipse.glsp.graph.util.GraphUtil;

public class HenshinNotationFactory {

    private static int x;
    private static int xCounter;
    private static int y;

    public static GPoint getIncrementedPosition() {
        x += 300;
        xCounter = (xCounter + 1) % 4;
        if (xCounter == 0) {
            y += 200;
            x = 0;
        }

        return GraphUtil.point(x, y);
    }
}
