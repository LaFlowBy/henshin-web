package org.eclipse.emf.henshin.web.XMI.actions;

import org.eclipse.glsp.server.operations.Operation;
import java.util.Map;

public class CreateInstanceFileOperation extends Operation {
    public static final String KIND = "create-instance-file";
    private String folderPath;
    private String fileName;
    private String ecoreFilePath;
    private Map<String, Object> args;

    public CreateInstanceFileOperation() {
        super(KIND);
    }

    public CreateInstanceFileOperation(String folderPath, String fileName, String ecoreFilePath) {
        super(KIND);
        this.folderPath = folderPath;
        this.fileName = fileName;
        this.ecoreFilePath = ecoreFilePath;
    }

    public CreateInstanceFileOperation(String folderPath, String fileName, String ecoreFilePath,
            Map<String, Object> args) {
        super(KIND);
        this.folderPath = folderPath;
        this.fileName = fileName;
        this.ecoreFilePath = ecoreFilePath;
        this.args = args;
    }

    public String getFolderPath() {
        return folderPath;
    }

    public void setFolderPath(String folderPath) {
        this.folderPath = folderPath;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getEcoreFilePath() {
        return ecoreFilePath;
    }

    public void setEcoreFilePath(String ecoreFilePath) {
        this.ecoreFilePath = ecoreFilePath;
    }

    public Map<String, Object> getArgs() {
        return args;
    }

    public void setArgs(Map<String, Object> args) {
        this.args = args;
    }
}