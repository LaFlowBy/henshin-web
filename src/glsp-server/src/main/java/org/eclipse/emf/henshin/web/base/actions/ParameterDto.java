package org.eclipse.emf.henshin.web.base.actions;

import org.eclipse.emf.ecore.EClassifier;
import org.eclipse.emf.henshin.model.ParameterKind;

public class ParameterDto {
    private String name;
    private String typeName;
    private String kind;

    public ParameterDto() {}

    public ParameterDto(String name, String typeName, String kind) {
        this.name = name;
        this.typeName = typeName;
        this.kind = kind;
    }
    public String getName() {
        return name;
    }

    public String getTypeName() {
        return typeName;
    }

    public String getKindName() {
        return kind;
    }

    public ParameterKind getKind() {
        switch (kind) {
            case "IN":
                return ParameterKind.IN;
            case "OUT":
                return ParameterKind.OUT;
            case "INOUT":
                return ParameterKind.INOUT;
            default:
                throw new IllegalArgumentException("Unknown parameter kind: " + kind);
        }
    }

    public EClassifier getType(){
        switch (typeName) {
            case "String":
                return org.eclipse.emf.ecore.EcorePackage.Literals.ESTRING;
            case "Integer":
                return org.eclipse.emf.ecore.EcorePackage.Literals.EINT;
            case "Boolean":
                return org.eclipse.emf.ecore.EcorePackage.Literals.EBOOLEAN;
            // Add more types as needed
            default:
                throw new IllegalArgumentException("Unknown type name: " + typeName);
        }
    }
}
