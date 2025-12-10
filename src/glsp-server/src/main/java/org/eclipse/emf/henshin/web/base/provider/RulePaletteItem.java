package org.eclipse.emf.henshin.web.base.provider;

import org.eclipse.emf.henshin.web.XMI.actions.OpenParameterFormAction;
import org.eclipse.glsp.server.features.directediting.LabeledAction;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class RulePaletteItem extends LabeledAction {

    private String id;
    private String sortString;
    private List<RulePaletteItem> children;

    public RulePaletteItem(final String id, final String label) {
        super(label, Collections.emptyList());
        this.id = id;
        this.sortString = ("" + label.charAt(0));
    }

    public RulePaletteItem(final String id, final String label, final OpenParameterFormAction initalizeAction) {
        this(id, label, initalizeAction, null);
    }

    public RulePaletteItem(final String id, final String label, final OpenParameterFormAction initalizeAction,
                       final String icon) {
        super(label, Arrays.asList(initalizeAction), icon);
        this.id = id;
        this.sortString = ("" + label.charAt(0));
    }

    /**
     * Construct a PaletteItem providing a custom sort string.
     *
     * @param id
     * @param label
     * @param initalizeAction
     * @param icon
     * @param sortString
     */
    public RulePaletteItem(final String id, final String label, final OpenParameterFormAction initalizeAction,
                       final String icon, final String sortString) {
        super(label, Arrays.asList(initalizeAction), icon);
        this.id = id;
        this.sortString = sortString;
    }

    public String getId() { return id; }

    public void setId(final String id) { this.id = id; }

    public String getSortString() { return sortString; }

    public void setSortString(final String sortString) { this.sortString = sortString; }

    public List<RulePaletteItem> getChildren() { return children; }

    public void setChildren(final List<RulePaletteItem> children) { this.children = children; }

    public static RulePaletteItem createPaletteGroup(final String id, final String label, final List<RulePaletteItem> children) {
        RulePaletteItem item = new RulePaletteItem(id, label);
        item.setChildren(children);
        return item;
    }

    public static RulePaletteItem createPaletteGroup(final String id, final String label, final List<RulePaletteItem> children,
                                                 final String icon) {
        RulePaletteItem item = new RulePaletteItem(id, label);
        item.setChildren(children);
        item.setIcon(icon);
        return item;
    }

    public static RulePaletteItem createPaletteGroup(final String id, final String label, final List<RulePaletteItem> children,
                                                 final String icon, final String sortString) {
        RulePaletteItem item = new RulePaletteItem(id, label);
        item.setChildren(children);
        item.setIcon(icon);
        item.setSortString(sortString);
        return item;
    }
}
