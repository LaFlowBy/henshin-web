package org.eclipse.emf.henshin.web.XMI.handler;

import com.google.inject.Inject;
import org.eclipse.emf.common.command.Command;
import org.eclipse.emf.common.notify.Notifier;
import org.eclipse.emf.common.notify.impl.NotifierImpl;
import org.eclipse.emf.ecore.change.util.ChangeRecorder;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.edit.domain.EditingDomain;
import org.eclipse.emf.henshin.commands.GraphComplexUnsetCommand;
import org.eclipse.emf.henshin.interpreter.EGraph;
import org.eclipse.emf.henshin.interpreter.Engine;
import org.eclipse.emf.henshin.interpreter.UnitApplication;
import org.eclipse.emf.henshin.interpreter.impl.UnitApplicationImpl;
import org.eclipse.emf.henshin.model.Module;
import org.eclipse.emf.henshin.model.Rule;
import org.eclipse.emf.henshin.model.Unit;
import org.eclipse.emf.henshin.web.XMI.actions.ApplyRuleOperation;
import org.eclipse.emf.henshin.web.XMI.commands.ApplyRuleCommand;
import org.eclipse.emf.henshin.web.XMI.model.XMIModelState;
import org.eclipse.glsp.server.actions.ActionDispatcher;
import org.eclipse.glsp.server.emf.EMFOperationHandler;

import java.io.IOException;
import java.util.Optional;

public class ApplyRuleHandler extends EMFOperationHandler<ApplyRuleOperation> {

    @Inject
    private XMIModelState modelState;

    @Inject
    private ActionDispatcher actionDispatcher;

    public Optional<Command> createCommand(ApplyRuleOperation operation) {

        if (operation == null) {
            return Optional.empty();
        }

        Unit unit = modelState.getRules().getUnit(operation.getRuleName());

        Engine engine = modelState.getEngine();
        Resource resource = modelState.getInstanceModel();
        Notifier notifier = new NotifierImpl() {
        };

        Rule rule = (Rule) unit;
        return Optional.of(
                new ApplyRuleCommand(notifier, resource, rule, operation.getParameters(), engine, actionDispatcher));
    }
}
