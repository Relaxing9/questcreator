package be.guillaumevdn.questcreator.integration.mcrpg;

import java.util.List;

import org.bukkit.entity.Player;

import be.guillaumevdn.questcreator.QCLocale;
import be.guillaumevdn.questcreator.QuestCreator;
import be.guillaumevdn.questcreator.data.Quest;
import be.guillaumevdn.questcreator.module.CallResult;
import be.guillaumevdn.questcreator.module.object.EventObject;
import be.guillaumevdn.questcreator.quest.BranchProgression;
import be.guillaumevdn.questcreator.quest.ObjectProgression;
import be.guillaumevdn.gcore.lib.material.Mat;
import be.guillaumevdn.gcore.lib.parseable.Parseable;
import be.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import be.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;
import be.guillaumevdn.gcore.lib.parseable.primitive.PPString;
import us.eunoians.mcrpg.api.events.mcrpg.AbilityUpgradeEvent;

public class ObjectPlayerMcRPGAbilityUpgrade extends EventObject<AbilityUpgradeEvent> {

	// base
	private PPString skillName = addComponent(new PPString("skill_name", this, null, true, 18, EditorGUI.ICON_SKILL, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_SKILLAPISKILLLORE.getLines()));
	private PPInteger amount = addComponent(new PPInteger("amount", this, "1", 1, Integer.MAX_VALUE, false, 19, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));

	public ObjectPlayerMcRPGAbilityUpgrade(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QuestCreator.inst().getIntegrationMcRPG().OBJECT_PLAYER_MCRPG_ABILITY_UPGRADE, AbilityUpgradeEvent.class, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPString getSkillName() {
		return skillName;
	}

	public String getSkillName(Player parser) {
		return skillName.getParsedValue(parser);
	}

	public PPInteger getAmount() {
		return amount;
	}

	public Integer getAmount(Player parser) {
		return amount.getParsedValue(parser);
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		progress.setGoal(getAmount(quest.getLeader().toPlayer()).doubleValue());
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress, AbilityUpgradeEvent event, Player player) {
		Player leader = quest.getLeader().toPlayer();
		String skillName = getSkillName(leader);
		if (getLocation().isValid(player, leader) && event.getAbilityUpgrading().getGenericAbility().getSkill().equalsIgnoreCase(skillName)) {
			progress.alterCurrent(1);
			return progress.isComplete() ? CallResult.COMPLETE : CallResult.PROGRESS;
		}
		return CallResult.NONE;
	}

}
