package com.guillaumevdn.questcreator.integration.magic;

import java.util.List;

import org.bukkit.entity.Player;

import com.elmakers.mine.bukkit.api.event.SpellUpgradeEvent;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPString;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.BranchProgressAttemptResult;
import com.guillaumevdn.questcreator.module.object.EventObject;
import com.guillaumevdn.questcreator.module.quest.ActiveBranch;
import com.guillaumevdn.questcreator.module.quest.ObjectProgression;
import com.guillaumevdn.questcreator.module.quest.Quest;

public class ObjectPlayerMagicSpellUpgrade extends EventObject<SpellUpgradeEvent> {

	// base
	private PPString spellId = addComponent(new PPString("spell_id", this, null, true, SETTINGS_SLOT_START, EditorGUI.ICON_STRING, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_MAGICSPELLIDLORE.getLines()));
	private PPString wandId = addComponent(new PPString("wand_id", this, null, true, SETTINGS_SLOT_START + 1, EditorGUI.ICON_STRING, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_MAGICWANDIDLORE.getLines()));
	private PPInteger amount = addComponent(new PPInteger("amount", this, "1", 1, Integer.MAX_VALUE, false, SETTINGS_SLOT_START + 2, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));

	public ObjectPlayerMagicSpellUpgrade(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QuestCreator.inst().getIntegrationMagic().OBJECT_PLAYER_MAGIC_SPELL_UPGRADE, SpellUpgradeEvent.class, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPString getSpellId() {
		return spellId;
	}

	public String getSpellId(Player parser) {
		return spellId.getParsedValue(parser);
	}

	public PPString getWandId() {
		return wandId;
	}

	public String getWandId(Player parser) {
		return wandId.getParsedValue(parser);
	}

	public PPInteger getAmount() {
		return amount;
	}

	public Integer getAmount(Player parser) {
		return amount.getParsedValue(parser);
	}

	// methods
	@Override
	public void initialize(Quest quest, ActiveBranch activeBranch, ObjectProgression progress) {
		progress.setGoal(getAmount(quest.getLeader().toPlayer()).doubleValue());
	}

	@Override
	public BranchProgressAttemptResult progressAttempt(Quest quest, ActiveBranch activeBranch, ObjectProgression progress, SpellUpgradeEvent event, Player player) {
		Player leader = quest.getLeader().toPlayer();
		String spellId = getSpellId(leader);
		String wandId = getWandId(leader);
		if ((spellId == null ? true : spellId.equals(event.getNewSpell().getKey()))
				&& (wandId == null ? true : wandId.equals(event.getWand().getId()))
				&& getLocation().isValid(player, leader)) {
			// check progress conditions
			ProgressConditionsCheckResult progressResult = checkAndTakeProgressConditions(quest, activeBranch, progress);
			if (progressResult.equals(ProgressConditionsCheckResult.CANT_PROGRESS)) {
				return BranchProgressAttemptResult.NONE;
			} else if (progressResult.equals(ProgressConditionsCheckResult.CANT_PROGRESS_GOTO)) {
				return BranchProgressAttemptResult.COMPLETE;
			}
			// progress conditions are valid, continue
			progress.alterCurrent(1D);
			return progress.isComplete() ? BranchProgressAttemptResult.COMPLETE : BranchProgressAttemptResult.PROGRESS;
		}
		return BranchProgressAttemptResult.NONE;
	}

}
