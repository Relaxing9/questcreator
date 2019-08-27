package com.guillaumevdn.questcreator.util.parseable.container;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.messenger.Text;
import com.guillaumevdn.gcore.lib.parseable.ContainerParseable;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPText;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.module.Goto;
import com.guillaumevdn.questcreator.module.QuestUserRole;
import com.guillaumevdn.questcreator.module.condition.Condition;
import com.guillaumevdn.questcreator.module.condition.ConditionErrorMessageType;
import com.guillaumevdn.questcreator.module.quest.Quest;
import com.guillaumevdn.questcreator.util.parseable.list.LPCondition;
import com.guillaumevdn.questcreator.util.parseable.primitive.PPGoto;

public class CPConditions extends ContainerParseable {

	// base
	private LPCondition conditions = addComponent(new LPCondition("conditions", this, true, 0, EditorGUI.ICON_CONDITION, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_CONDITIONSLORE.getLines()));
	private PPInteger requiredValid = addComponent(new PPInteger("required_valid", this, "9999", 0, Integer.MAX_VALUE, false, 1, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_CONDITIONSREQUIREDVALIDLORE.getLines()));
	private PPInteger requiredNotValid = addComponent(new PPInteger("required_not_valid", this, "0", 0, Integer.MAX_VALUE, false, 2, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_CONDITIONSREQUIREDNOTVALIDLORE.getLines()));
	private PPText generalErrorMessage = addComponent(new PPText("general_error_message", this, null, false, 3, EditorGUI.ICON_STRING_LIST, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_CONDITIONSGENERALERRORMESSAGELORE.getLines()));
	private PPGoto gotoIfNotValid = null;

	public CPConditions(String id, Parseable parent, boolean gotoIfNotValid, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, parent, "conditions settings", mandatory, editorSlot, editorIcon, editorDescription);
		if (gotoIfNotValid) {
			this.gotoIfNotValid = addComponent(new PPGoto("goto_if_not_valid", this, null, false, 4, EditorGUI.ICON_GOTO, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_CONDITIONSGOTOIFNOTVALIDLORE.getLines()));
		}
	}

	// get
	public LPCondition getConditions() {
		return conditions;
	}

	public PPInteger getRequiredValid() {
		return requiredValid;
	}

	public Integer getRequiredValid(Player parser) {
		return requiredValid.getParsedValue(parser);
	}

	public PPInteger getRequiredNotValid() {
		return requiredNotValid;
	}

	public Integer getRequiredNotValid(Player parser) {
		return requiredNotValid.getParsedValue(parser);
	}

	public PPText getGeneralErrorMessage() {
		return generalErrorMessage;
	}

	public Text getGeneralErrorMessage(Player parser) {
		return generalErrorMessage.getParsedValue(parser);
	}

	public PPGoto getGotoIfNotValid() {
		return gotoIfNotValid;
	}

	public Goto getGotoIfNotValid(Player parser) {
		return gotoIfNotValid != null ? gotoIfNotValid.getParsedValue(parser) : null;
	}

	// methods
	public boolean isValid(Quest quest, boolean errorMessage) {
		return isValid(quest.getLeader().toPlayer(), UserInfo.getOnlinePlayers(quest.getUsers()), errorMessage, quest);
	}

	public boolean isValid(Player leader, Collection<Player> allPlayers, boolean errorMessage, Quest quest) {
		// no conditions
		if (conditions.getElements().isEmpty()) {
			return true;
		}
		// check
		List<Player> coopPlayers = Utils.asList(allPlayers);
		coopPlayers.remove(leader);
		List<Condition> valid = new ArrayList<Condition>(), invalid = new ArrayList<Condition>();
		for (Condition condition : conditions.getElements().values()) {
			QuestUserRole restrictedRole = condition.getOnlyForRole(leader);
			((restrictedRole == null ? condition.isValid(allPlayers, leader, quest) : (restrictedRole.equals(QuestUserRole.LEADER) ? condition.isValid(leader, leader, quest) : condition.isValid(coopPlayers, leader, quest)))
					? valid : invalid).add(condition);
		}
		// success
		int requiredValid = getRequiredValid(leader);
		if (requiredValid > conditions.getElements().size()) requiredValid = conditions.getElements().size();
		int requiredNotValid = getRequiredNotValid(leader);
		if (requiredNotValid > conditions.getElements().size()) requiredNotValid = conditions.getElements().size();
		if (valid.size() >= requiredValid && invalid.size() >= requiredNotValid) {
			return true;
		}
		// invalid
		else {
			if (errorMessage) {
				// general error message
				Text general = generalErrorMessage.getValue() == null || generalErrorMessage.getValue().isEmpty() ? null : generalErrorMessage.getParsedValue(leader);
				if (general != null) {
					general.send(allPlayers);
				}
				// all other messages
				else {
					for (Condition condition : conditions.getElements().values()) {
						Text message = condition.getErrorMessage(leader);
						if (message != null) {
							if (ConditionErrorMessageType.RANDOM.equals(condition.getErrorMessageType(leader))) {
								List<String> lines = message.getLines();
								if (!lines.isEmpty()) {
									String line = Utils.random(lines);
									for (Player pl : allPlayers) {
										pl.sendMessage(line);
									}
								}
							} else {
								message.send(allPlayers);
							}
						}
					}
				}
			}
			return false;
		}
	}

	public void take(Quest quest, TakeContext context) {
		take(quest.getLeader().toPlayer(), UserInfo.getOnlinePlayers(quest.getUsers()), context, quest);
	}

	public void take(Player leader, Collection<Player> allPlayers, TakeContext context, Quest quest) {
		List<Player> coopPlayers = Utils.asList(allPlayers);
		coopPlayers.remove(leader);
		for (Condition condition : getConditions().getElements().values()) {
			if (context.equals(TakeContext.AFTER_COMPLETION) ? condition.getTakeAfterCompletion(leader) : context.equals(TakeContext.FORCE)) {
				QuestUserRole restrictedRole = condition.getOnlyForRole(leader);
				if (restrictedRole == null) {
					condition.take(allPlayers, leader, quest);
				} else if (restrictedRole.equals(QuestUserRole.LEADER)) {
					condition.take(leader, leader, quest);
				} else {
					condition.take(coopPlayers, leader, quest);
				}
			}
		}
	}

	// take context
	public static enum TakeContext {
		AFTER_COMPLETION, FORCE;
	}

	// clone
	protected CPConditions() {
		super();
	}

	@Override
	public CPConditions clone() {
		return (CPConditions) super.clone();
	}

}
