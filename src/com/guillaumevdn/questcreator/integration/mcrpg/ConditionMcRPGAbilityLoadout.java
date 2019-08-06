package com.guillaumevdn.questcreator.integration.mcrpg;

import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPEnum;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.condition.Condition;
import com.guillaumevdn.questcreator.module.quest.Quest;

import us.eunoians.mcrpg.players.PlayerManager;
import us.eunoians.mcrpg.types.UnlockedAbilities;

public class ConditionMcRPGAbilityLoadout extends Condition {

	// base
	private PPEnum<UnlockedAbilities> ability = addComponent(new PPEnum<UnlockedAbilities>("ability", this, null, UnlockedAbilities.class, "ability", true, 18, EditorGUI.ICON_SKILL, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_MCRPGABILITYLORE.getLines()));
	private PPEnum<Operation> operation = addComponent(new PPEnum<Operation>("operation", this, "HAS", Operation.class, "operation", false, 19, EditorGUI.ICON_ENUM, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_OPERATIONLORE.getLines()));

	public ConditionMcRPGAbilityLoadout(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QuestCreator.inst().getIntegrationMcRPG().CONDITION_MCRPG_ABILITY_LOADOUT, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPEnum<UnlockedAbilities> getAbility() {
		return ability;
	}

	public UnlockedAbilities getAbility(Player parser) {
		return ability.getParsedValue(parser);
	}

	public PPEnum<Operation> getOperation() {
		return operation;
	}

	public Operation getOperation(Player parser) {
		return operation.getParsedValue(parser);
	}

	// methods
	@Override
	public boolean isValid(Player player, Player parser, Quest quest) {
		UnlockedAbilities ability = getAbility(parser);
		Operation operation = getOperation(parser);
		return operation.equals(PlayerManager.getPlayer(player.getUniqueId()).getAbilityLoadout().contains(ability) ? Operation.HAS : Operation.HAS_NOT);
	}

	@Override
	public void take(Player player, Player parser, Quest quest) {
	}

	// operation
	public static enum Operation {
		HAS, HAS_NOT;
	}

}
