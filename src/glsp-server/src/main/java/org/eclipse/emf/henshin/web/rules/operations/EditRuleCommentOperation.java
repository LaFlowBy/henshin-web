package org.eclipse.emf.henshin.web.rules.operations;

import org.eclipse.glsp.server.operations.Operation;

public class EditRuleCommentOperation extends Operation {
    public static final String KIND = "editRuleComment";

    private String elementId;
    private String newComment;

    public EditRuleCommentOperation() {
        super(KIND);
    }

    public EditRuleCommentOperation(String elementId, String newComment) {
        this();
        this.elementId = elementId;
        this.newComment = newComment;
    }

    public String getElementId() {
        return elementId;
    }

    public void setElementId(String elementId) {
        this.elementId = elementId;
    }

    public String getNewComment() {
        return newComment;
    }

    public void setNewComment(String newComment) {
        this.newComment = newComment;
    }
}