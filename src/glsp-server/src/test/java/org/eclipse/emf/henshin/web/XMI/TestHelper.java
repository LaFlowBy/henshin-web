package org.eclipse.emf.henshin.web.XMI;

import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.emf.ecore.EcorePackage;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.xmi.impl.XMIResourceFactoryImpl;
import org.eclipse.emf.henshin.model.resource.HenshinResourceSet;
import org.eclipse.glsp.server.emf.model.notation.NotationPackage;

public class TestHelper {

    public static final String TEST_MODEL_DIR = "";
    public static final String TEST_ECORE_MODEL = "src/test/resources/bank.ecore";
    public static final String TEST_XMI_MODEL = "src/test/resources/bank-instance.xmi";
    public static final String TEST_HENSHIN_MODEL = "src/test/resources/bank.henshin";

    public static Resource loadXMITestRessource(HenshinResourceSet resourceSet) {
        return resourceSet.getResource(URI.createFileURI(TEST_XMI_MODEL), true);
    }

    public static Resource loadRuleTestRessource(HenshinResourceSet resourceSet) {
        return resourceSet.getResource(URI.createFileURI(TEST_HENSHIN_MODEL), true);
    }

    public static Resource loadEcoreTestRessource(HenshinResourceSet resourceSet) {
        return resourceSet.getResource(URI.createFileURI(TEST_ECORE_MODEL), true);
    }

    public static HenshinResourceSet setupTestRessourceSet() {
        HenshinResourceSet resourceSet = new HenshinResourceSet(TEST_MODEL_DIR);

        EcorePackage.eINSTANCE.eClass();
        NotationPackage.eINSTANCE.eClass();
        resourceSet.getResourceFactoryRegistry().getExtensionToFactoryMap().put("*",
                new XMIResourceFactoryImpl());

        Resource ecoreResource = resourceSet.getResource(URI.createURI(TEST_ECORE_MODEL), true);
        EPackage myPackage = (EPackage) ecoreResource.getContents().get(0);

        resourceSet.getPackageRegistry().put(myPackage.getNsURI(), myPackage);

        return resourceSet;
    }
}
