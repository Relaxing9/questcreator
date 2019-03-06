package be.pyrrh4.questcreator.integration.mcmmo;

import java.util.List;

import org.bukkit.entity.Player;

import com.gmail.nossr50.events.experience.McMMOPlayerLevelUpEvent ;

import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.parseable.Parseable;
import be.pyrrh4.pyrcore.lib.parseable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPInteger;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPString;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.model.object.EventObject;
import be.pyrrh4.questcreator.model.util.CallResult;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectPlayerMcMMOLevelGain extends EventObject<McMMOPlayerLevelUpEvent> {

	// base
	private PPString skillName = addComponent(new PPString("skill_name", this, null, false, 18, EditorGUI.ICON_STRING, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_MCMMOSKILLLORE.getLines()));
	private PPInteger amount = addComponent(new PPInteger("amount", this, "1", 1, Integer.MAX_VALUE, false, 19, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));

	public ObjectPlayerMcMMOLevelGain(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QuestCreator.inst().getIntegrationMcMMO().OBJECT_PLAYER_MCMMO_LEVEL_GAIN, McMMOPlayerLevelUpEvent.class, parent, mandatory, editorSlot, editorIcon, editorDescription);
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
		progress.setGoal(getAmount(quest.getLeader().getPlayer()).doubleValue());
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress, McMMOPlayerLevelUpEvent  event, Player player) {
		Player leader = quest.getLeader().getPlayer();
		String skillName = getSkillName(leader);
		if (getLocation().isValid(player, leader) && event.getSkill().getName().equalsIgnoreCase(skillName) && event.getLevelsGained() > 0) {
			progress.alterCurrent((double) event.getLevelsGained());
			return progress.isComplete() ? CallResult.COMPLETE : CallResult.PROGRESS;
		}
		return CallResult.NONE;
	}

}
