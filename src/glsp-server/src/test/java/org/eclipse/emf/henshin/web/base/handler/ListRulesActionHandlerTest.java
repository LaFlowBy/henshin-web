package org.eclipse.emf.henshin.web.base.handler;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.eclipse.emf.henshin.web.base.actions.ListRulesAction;
import org.eclipse.emf.henshin.web.base.actions.ListRulesResponseAction;
import org.eclipse.emf.henshin.web.base.model.HenshinModelState;
import org.eclipse.glsp.server.actions.Action;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@MockitoSettings(strictness = Strictness.LENIENT)
public class ListRulesActionHandlerTest {

    private ListRulesActionHandler handler;

    @Mock
    private HenshinModelState modelState;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);

        handler = new ListRulesActionHandler();

        // Use reflection to set the private field since we are testing
        try {
            Field modelStateField = ListRulesActionHandler.class.getDeclaredField("modelState");
            modelStateField.setAccessible(true);
            modelStateField.set(handler, modelState);
        } catch (Exception e) {
            fail("Failed to inject mock field");
        }
    }

    @Test
    public void testExecuteAction_WithRuleNames() {
        // Arrange
        List<String> ruleNames = Arrays.asList("Rule1", "Rule2", "Rule3");
        when(modelState.getRuleNames()).thenReturn(ruleNames);

        ListRulesAction action = new ListRulesAction();

        // Act
        List<Action> result = handler.executeAction(action);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());

        Action responseAction = result.get(0);
        assertTrue(responseAction instanceof ListRulesResponseAction);

        ListRulesResponseAction rulesResponse = (ListRulesResponseAction) responseAction;
        assertEquals(ruleNames, rulesResponse.ruleNames);
        assertEquals(ListRulesResponseAction.KIND, rulesResponse.getKind());
    }

    @Test
    public void testExecuteAction_WithEmptyRuleNames() {
        // Arrange
        List<String> emptyRuleNames = Collections.emptyList();
        when(modelState.getRuleNames()).thenReturn(emptyRuleNames);

        ListRulesAction action = new ListRulesAction();

        // Act
        List<Action> result = handler.executeAction(action);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());

        Action responseAction = result.get(0);
        assertTrue(responseAction instanceof ListRulesResponseAction);

        ListRulesResponseAction rulesResponse = (ListRulesResponseAction) responseAction;
        assertEquals(emptyRuleNames, rulesResponse.ruleNames);
        assertTrue(rulesResponse.ruleNames.isEmpty());
    }

    @Test
    public void testExecuteAction_WithNullRuleNames() {
        // Arrange
        when(modelState.getRuleNames()).thenReturn(null);

        ListRulesAction action = new ListRulesAction();

        // Act
        List<Action> result = handler.executeAction(action);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());

        Action responseAction = result.get(0);
        assertTrue(responseAction instanceof ListRulesResponseAction);

        ListRulesResponseAction rulesResponse = (ListRulesResponseAction) responseAction;
        assertNull(rulesResponse.ruleNames);
    }

    @Test
    public void testExecuteAction_WithSingleRule() {
        // Arrange
        List<String> singleRule = Arrays.asList("OnlyRule");
        when(modelState.getRuleNames()).thenReturn(singleRule);

        ListRulesAction action = new ListRulesAction();

        // Act
        List<Action> result = handler.executeAction(action);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());

        Action responseAction = result.get(0);
        assertTrue(responseAction instanceof ListRulesResponseAction);

        ListRulesResponseAction rulesResponse = (ListRulesResponseAction) responseAction;
        assertEquals(singleRule, rulesResponse.ruleNames);
        assertEquals(1, rulesResponse.ruleNames.size());
        assertEquals("OnlyRule", rulesResponse.ruleNames.get(0));
    }

    @Test
    public void testExecuteAction_VerifyKind() {
        // Arrange
        List<String> ruleNames = Arrays.asList("TestRule");
        when(modelState.getRuleNames()).thenReturn(ruleNames);

        ListRulesAction action = new ListRulesAction();

        // Verify action kind
        assertEquals(ListRulesAction.KIND, action.getKind());
        assertEquals("requestHenshinRules", action.getKind());

        // Act
        List<Action> result = handler.executeAction(action);

        // Assert
        ListRulesResponseAction rulesResponse = (ListRulesResponseAction) result.get(0);
        assertEquals("henshinRulesResponse", rulesResponse.getKind());
    }
}
