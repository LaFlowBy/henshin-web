package org.eclipse.emf.henshin.web.XMI.commands;

import com.google.inject.Inject;
import org.eclipse.emf.common.notify.Notifier;
import org.eclipse.emf.ecore.change.ChangeDescription;
import org.eclipse.emf.ecore.change.util.ChangeRecorder;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.edit.command.ChangeCommand;
import org.eclipse.emf.edit.domain.EditingDomain;
import org.eclipse.emf.henshin.interpreter.Assignment;
import org.eclipse.emf.henshin.interpreter.EGraph;
import org.eclipse.emf.henshin.interpreter.Engine;
import org.eclipse.emf.henshin.interpreter.UnitApplication;
import org.eclipse.emf.henshin.interpreter.impl.EGraphImpl;
import org.eclipse.emf.henshin.interpreter.impl.UnitApplicationImpl;
import org.eclipse.emf.henshin.model.ParameterKind;
import org.eclipse.emf.henshin.model.Rule;
import org.eclipse.glsp.server.actions.ActionDispatcher;
import org.eclipse.glsp.server.actions.MessageAction;
import org.eclipse.glsp.server.utils.MessageActionUtil;

import java.util.Collections;
import java.util.Map;

public class ApplyRuleCommand extends ChangeCommand {
    Resource resource;
    Rule rule;
    Map<String, Object> parameters;
    Engine engine;
    UnitApplication application;
    private ActionDispatcher actionDispatcher;

    public ApplyRuleCommand(Notifier notifier, Resource resource, Rule rule, Map<String, Object> parameters,
            Engine engine, ActionDispatcher actionDispatcher) {
        super(notifier);
        this.resource = resource;
        this.rule = rule;
        this.parameters = parameters;
        this.engine = engine;
        this.actionDispatcher = actionDispatcher;
    }

    @Override
    protected void doExecute() {
        EGraph graph = new EGraphImpl(resource);
        application = new UnitApplicationImpl(engine, graph, rule, null);

        for (var parameter : rule.getParameters()) {
            if (parameter.getKind().equals(ParameterKind.IN)) {
                Object parameterValue = parameters.get(parameter.getName());
                if (parameterValue != null) {
                    application.setParameterValue(parameter.getName(), parameterValue);
                } else {
                    throw new IllegalArgumentException("Parameter " + parameter.getName() + " is not set");
                }
            }
        }
        try {
            boolean result = application.execute(null);
            if (result) {
                this.actionDispatcher
                        .dispatch(MessageActionUtil.info("The rule '" + rule.getName() + "' was applied successfully."));
            } else {
                this.actionDispatcher.dispatch(
                        MessageActionUtil.warn("The rule '" + rule.getName() + "' could not be applied successfully."));

            }
        } catch (Exception e) {
            this.actionDispatcher.dispatch(MessageActionUtil.warn("An exception occured in the Henshin SDK: "+e.getMessage()));
        }
    }

    @Override
    public void undo() {
        application.undo(null);
        this.actionDispatcher
                .dispatch(MessageActionUtil.info("Undo of the rule '" + rule.getName() + "' was done successfully."));

    }

    @Override
    public void redo() {
        application.redo(null);
        this.actionDispatcher
                .dispatch(MessageActionUtil.info("Redo of the rule '" + rule.getName() + "' was done successfully."));

    }

}
