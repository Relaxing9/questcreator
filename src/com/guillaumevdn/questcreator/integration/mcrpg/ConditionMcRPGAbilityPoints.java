package com.guillaumevdn.questcreator.integration.mcrpg;

import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPEnum;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.condition.Condition;
import com.guillaumevdn.questcreator.module.quest.Quest;

import us.eunoians.mcrpg.players.McRPGPlayer;
import us.eunoians.mcrpg.players.PlayerManager;

public class ConditionMcRPGAbilityPoints extends Condition {

	// base
	private PPEnum<Operation> operation = addComponent(new PPEnum<Operation>("operation", this, "EQUALS", Operation.class, "operation", false, 18, EditorGUI.ICON_ENUM, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_OPERATIONLORE.getLines()));
	private PPInteger value = addComponent(new PPInteger("value", this, "1", 0, Integer.MAX_VALUE, false, 19, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_VALUELORE.getLines()));

	public ConditionMcRPGAbilityPoints(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QuestCreator.inst().getIntegrationMcRPG().CONDITION_MCRPG_ABILITY_POINTS, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPEnum<Operation> getOperation() {
		return operation;
	}

	public Operation getOperation(Player parser) {
		return operation.getParsedValue(parser);
	}

	public PPInteger getValue() {
		return value;
	}

	public Integer getValue(Player parser) {
		return value.getParsedValue(parser);
	}

	// methods
	@Override
	public boolean isValid(Player player, Player parser, Quest quest) {
		Operation operation = getOperation(parser);
		Integer value = getValue(parser);
		if (operation.equals(Operation.EQUALS)) {
			return PlayerManager.getPlayer(player.getUniqueId()).getAbilityPoints() == value;
		} else if (operation.equals(Operation.DIFFERENT)) {
			return PlayerManager.getPlayer(player.getUniqueId()).getAbilityPoints() == value ? false : true;
		} else if (operation.equals(Operation.AT_LEAST)) {
			return PlayerManager.getPlayer(player.getUniqueId()).getAbilityPoints() >= value;
		} else if (operation.equals(Operation.LESS_THAN)) {
			return PlayerManager.getPlayer(player.getUniqueId()).getAbilityPoints() < value;
		}
		return false;
	}

	@Override
	public void take(Player player, Player parser, Quest quest) {
		if (getTakeAfterCompletion(parser)) {
			Integer value = getValue(parser);
			McRPGPlayer user = PlayerManager.getPlayer(player.getUniqueId());
			int points = user.getAbilityPoints() - value;// TODO : better than this, "diff", "at least", ...
			user.setAbilityPoints(points < 0 ? 0 : points);
		}
	}

	// type
	public static enum Operation {
		EQUALS,
		DIFFERENT,
		AT_LEAST,
		LESS_THAN,
	}

}
