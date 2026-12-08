package com.intellij.openapi.wm.impl.welcomeScreen;

import com.intellij.ide.IdeBundle;
import com.intellij.openapi.actionSystem.*;
import com.intellij.openapi.actionSystem.ex.ActionUtil;
import com.intellij.openapi.util.Couple;
import com.intellij.openapi.util.text.StringUtil;
import org.jetbrains.annotations.NotNull;
import java.util.function.Function;

public final class WelcomeScreenActionsUtil {

    public static void collectAllActions(@NotNull DefaultActionGroup group, @NotNull ActionGroup actionGroup) {
        for (AnAction action : actionGroup.getChildren(null)) {
            if (action instanceof ActionGroup && !((ActionGroup)action).isPopup()) {
                collectAllActions(group, (ActionGroup)action);
            } else {
                group.add(action);
            }
        }
    }

    static boolean isActionAvailable(@NotNull AnAction action) {
        AnActionEvent event = AnActionEvent.createFromAnAction(action, null, ActionPlaces.WELCOME_SCREEN, DataContext.EMPTY_CONTEXT);
        action.update(event);
        return event.getPresentation().isVisible();
    }

    static void performAnActionForComponent(@NotNull AnAction action, @NotNull java.awt.Component component) {
        DataContext context = ActionToolbar.getDataContextFor(component);
        AnActionEvent actionEvent = AnActionEvent.createFromAnAction(action, null, ActionPlaces.WELCOME_SCREEN, context);
        ActionUtil.performActionDumbAwareWithCallbacks(action, actionEvent);
    }

    public static Couple<DefaultActionGroup> splitAndWrapActions(@NotNull ActionGroup actionGroup,
                                                                 @NotNull Function<? super AnAction, ? extends AnAction> wrapper,
                                                                 int mainButtonsNum) {
        DefaultActionGroup group = new DefaultActionGroup();
        collectAllActions(group, actionGroup);
        AnAction[] actions = group.getChildren(null);

        DefaultActionGroup main = new DefaultActionGroup();
        DefaultActionGroup more = new DefaultActionGroup(IdeBundle.message("welcome.screen.more.actions.link.text"), true);
        more.getTemplatePresentation().setHideGroupIfEmpty(true);
        for (AnAction child : actions) {
            if (!isActionAvailable(child)) continue;
            if (main.getChildrenCount() < mainButtonsNum) {
                main.addAction(wrapper.apply(child));
            } else {
                more.addAction(wrapper.apply(child));
            }
        }
        return Couple.of(main, more);
    }
}