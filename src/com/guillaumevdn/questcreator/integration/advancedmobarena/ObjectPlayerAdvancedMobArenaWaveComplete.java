package com.guillaumevdn.questcreator.integration.advancedmobarena;

import java.util.List;

import org.bukkit.entity.Player;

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

import su.nightexpress.ama.api.events.ArenaWaveCompleteEvent;

public class ObjectPlayerAdvancedMobArenaWaveComplete extends EventObject<ArenaWaveCompleteEvent> {

	// base
	private PPString arenaId = addComponent(new PPString("arena_id", this, null, false, SETTINGS_SLOT_START, EditorGUI.ICON_STRING, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_ADVANCEDMOBARENAARENAIDLORE.getLines()));
	private PPString waveId = addComponent(new PPString("wave_id", this, null, false, SETTINGS_SLOT_START + 1, EditorGUI.ICON_STRING, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_ADVANCEDMOBARENAWAVEIDLORE.getLines()));
	private PPInteger amount = addComponent(new PPInteger("amount", this, "1", 1, Integer.MAX_VALUE, false, SETTINGS_SLOT_START + 2, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));

	public ObjectPlayerAdvancedMobArenaWaveComplete(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QuestCreator.inst().getIntegrationAdvancedMobArena().OBJECT_PLAYER_ADVANCEDMOBARENA_WAVE_COMPLETE, ArenaWaveCompleteEvent.class, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPString getArenaId() {
		return arenaId;
	}

	public String getArenaId(Player parser) {
		return arenaId.getParsedValue(parser);
	}

	public PPString getWaveId() {
		return waveId;
	}

	public String getWaveId(Player parser) {
		return waveId.getParsedValue(parser);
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
	public BranchProgressAttemptResult progressAttempt(Quest quest, ActiveBranch activeBranch, ObjectProgression progress, ArenaWaveCompleteEvent event, Player player) {
		Player leader = quest.getLeader().toPlayer();
		String arenaId = getArenaId(leader);
		String waveId = getWaveId(leader);
		if ((arenaId != null ? arenaId.equals(event.getArena().getOptions().getId()) : true)
				&& (waveId != null ? waveId.equals(event.getArena().getWave().getWaveId()) : true)) {
			// check progress conditions
			ProgressConditionsCheckResult progressResult = checkAndTakeProgressConditions(quest, activeBranch, progress);
			if (progressResult.equals(ProgressConditionsCheckResult.CANT_PROGRESS)) {
				return BranchProgressAttemptResult.NONE;
			} else if (progressResult.equals(ProgressConditionsCheckResult.CANT_PROGRESS_GOTO)) {
				return BranchProgressAttemptResult.COMPLETE;
			}
			// progress conditions are valid, continue
			progress.alterCurrent(1d);
			return progress.isComplete() ? BranchProgressAttemptResult.COMPLETE : BranchProgressAttemptResult.PROGRESS;
		}
		return BranchProgressAttemptResult.NONE;
	}

}
