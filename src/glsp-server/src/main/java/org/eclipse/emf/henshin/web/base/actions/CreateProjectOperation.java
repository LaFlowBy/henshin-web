package org.eclipse.emf.henshin.web.base.actions;

import org.eclipse.glsp.server.operations.Operation;
import java.util.Map;

public class CreateProjectOperation extends Operation {
    public static final String KIND = "create-project";
    private String folderPath;
    private String projectName;
    private Map<String, Object> args;

    public CreateProjectOperation() {
        super(KIND);
    }

    public CreateProjectOperation(String folderPath, String projectName) {
        super(KIND);
        this.folderPath = folderPath;
        this.projectName = projectName;
    }

    public CreateProjectOperation(String folderPath, String projectName, Map<String, Object> args) {
        super(KIND);
        this.folderPath = folderPath;
        this.projectName = projectName;
        this.args = args;
    }

    public String getFolderPath() {
        return folderPath;
    }

    public void setFolderPath(String folderPath) {
        this.folderPath = folderPath;
    }

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public Map<String, Object> getArgs() {
        return args;
    }

    public void setArgs(Map<String, Object> args) {
        this.args = args;
    }
}
