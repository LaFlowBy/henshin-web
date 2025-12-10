
package org.eclipse.emf.henshin.web.ecore.model.gmodel;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.eclipse.emf.ecore.EAttribute;
import org.eclipse.emf.ecore.EClassifier;
import org.eclipse.emf.ecore.EEnumLiteral;
import org.eclipse.emf.ecore.ENamedElement;
import org.eclipse.emf.ecore.EOperation;
import org.eclipse.emf.henshin.web.ecore.EcoreTypes;
import org.eclipse.emf.henshin.web.ecore.model.EcoreModelState;
import org.eclipse.glsp.graph.GLabel;
import org.eclipse.glsp.graph.builder.impl.GLabelBuilder;

public class LabelFactory extends AbstractIndexedFactory {

	public LabelFactory(EcoreModelState modelState) {
		super(modelState);
	}

	public GLabel create(ENamedElement semanticElement) {
		if (semanticElement instanceof EAttribute) {
			return create((EAttribute) semanticElement);
		} else if (semanticElement instanceof EEnumLiteral) {
			return create((EEnumLiteral) semanticElement);
		} else if (semanticElement instanceof EOperation) {
			return create((EOperation) semanticElement);
		}
		return null;
	}

	public GLabel create(EAttribute eAttribute) {
		String label = eAttribute.getName();
		if (eAttribute.getEType() != null) {
			label = label.concat(" : " + eAttribute.getEType().getName());
		}
		return new GLabelBuilder(EcoreTypes.ATTRIBUTE) //
				.id(toId(eAttribute))//
				.text(label) //
				.alignment(0,0)
				.addCssClass(getOccurrenceClass(eAttribute.getLowerBound(), eAttribute.getUpperBound())) //
				.build();
	}

	public GLabel create(EEnumLiteral eEnumLiteral) {
		String label = eEnumLiteral.getName();

		return new GLabelBuilder(EcoreTypes.ENUMLITERAL) //
				.id(toId(eEnumLiteral)) //
				.text(label) //
				.build();
	}

	public GLabel create(EOperation eOperation) {
		String label = eOperation.getName().concat("()");
		if (eOperation.getEType() != null) {
			label = label.concat(" : " + eOperation.getEType().getName());
		}
		return new GLabelBuilder(EcoreTypes.OPERATION) //
				.id(toId(eOperation))//
				.text(label) //
				.addCssClass(getOccurrenceClass(eOperation.getLowerBound(), eOperation.getUpperBound())) //
				.addCssClass(getEExceptionsClass(eOperation.getEExceptions())) //
				.build();
	}

	private String getEExceptionsClass(List<EClassifier> exceptions) {
		if (!exceptions.isEmpty()) {
			return String.join("-", exceptions.stream().map(EClassifier::getName).collect(Collectors.toList()));
		}
		return "none";
	}

	private String getOccurrenceClass(int lowerBound, int upperBound) {
		if (lowerBound == 0) {
			if (upperBound == 0) {
				return "eoccurrencezero";
			} else if (upperBound == 1) {
				return "eoccurrencezerotoone";
			} else if (upperBound > 1) {
				return "eoccurrencezeroton";
			} else if (upperBound < 0) {
				return "eoccurrencezerotounbounded";
			} else {
				return "eoccurrencezerotounspecified";
			}
		} else if (lowerBound == 1) {
			if (upperBound == 1) {
				return "eoccurrenceone";
			} else if (upperBound > 1) {
				return "eoccurrenceoneton";
			} else if (upperBound < 0) {
				return "eoccurrenceonetounbounded";
			} else {
				return "eoccurrenceoneunspecified";
			}
		} else if (lowerBound > 1) {
			if (lowerBound == upperBound) {
				return "eoccurrencen";
			} else if (upperBound > 1) {
				return "eoccurrencentom";
			} else if (upperBound < 0) {
				return "eoccurrencentounbounded";
			} else {
				return "eoccurrencentounspecified";
			}
		}
		return "none";
	}

}