package com.guillaumevdn.questcreator.module.object.type.player;

import java.util.List;

import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;

import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;
import com.guillaumevdn.gcore.lib.util.BlockCoords;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.BranchProgressAttemptResult;
import com.guillaumevdn.questcreator.module.object.EventObject;
import com.guillaumevdn.questcreator.module.object.QObjectType;
import com.guillaumevdn.questcreator.module.quest.ActiveBranch;
import com.guillaumevdn.questcreator.module.quest.ObjectProgression;
import com.guillaumevdn.questcreator.module.quest.Quest;
import com.guillaumevdn.questcreator.util.ActionWatcher;

public class ObjectPlayerLeverClick extends EventObject<PlayerInteractEvent> {

	// base
	private PPInteger amount = addComponent(new PPInteger("amount", this, "1", 1, Integer.MAX_VALUE, false, SETTINGS_SLOT_START, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));
	private PPInteger sameBlockDelay = addComponent(new PPInteger("ignore_same_block_delay", this, null, -1, Integer.MAX_VALUE, false, SETTINGS_SLOT_START + 1, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_IGNORESAMEBLOCKDELAYLORE.getLines()));

	public ObjectPlayerLeverClick(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.PLAYER_LEVER_CLICK, PlayerInteractEvent.class, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPInteger getAmount() {
		return amount;
	}

	public Integer getAmount(Player parser) {
		return amount.getParsedValue(parser);
	}

	public PPInteger getSameBlockDelay() {
		return sameBlockDelay;
	}

	public Integer getSameBlockDelay(Player parser) {
		return sameBlockDelay.getParsedValue(parser);
	}

	// methods
	@Override
	public void initialize(Quest quest, ActiveBranch activeBranch, ObjectProgression progress) {
		progress.setGoal(getAmount(quest.getLeader().toPlayer()).doubleValue());
	}

	@Override
	public BranchProgressAttemptResult progressAttempt(Quest quest, ActiveBranch activeBranch, ObjectProgression progress, PlayerInteractEvent event, Player player) {
		if (event.getClickedBlock() != null && event.getAction().equals(Action.RIGHT_CLICK_BLOCK) ) {
			Block block = event.getClickedBlock();
			Player leader = quest.getLeader().toPlayer();
			if (block.getType().toString().contains("LEVER") && getLocation().isValid(block.getLocation(), player, leader)) {
				// watcher and progress conditions
				Integer delay = getSameBlockDelay(leader);
				if (delay != null && delay > 0) {
					ActionWatcher<BlockCoords> watcher = QuestCreator.inst().getQuestManager().getActionWatcher(player.getUniqueId(), BlockCoords.class);
					if (watcher == null) watcher = new ActionWatcher<BlockCoords>();
					BlockCoords coords = new BlockCoords(block);
					if (!watcher.isOldEnough(this, coords, Utils.getSecondsInMillis(delay))) {
						QCLocale.MSG_QUESTCREATOR_SAMEBLOCKDELAYERROR.send(player);
						return BranchProgressAttemptResult.NONE;
					}
					// check progress conditions
					ProgressConditionsCheckResult progressResult = checkAndTakeProgressConditions(quest, activeBranch, progress);
					if (progressResult.equals(ProgressConditionsCheckResult.CANT_PROGRESS)) {
						return BranchProgressAttemptResult.NONE;
					} else if (progressResult.equals(ProgressConditionsCheckResult.CANT_PROGRESS_GOTO)) {
						return BranchProgressAttemptResult.COMPLETE;
					}
					// progress conditions are valid, continue
					// set watcher data
					watcher.setLast(this, coords, System.currentTimeMillis());
					QuestCreator.inst().getQuestManager().updateActionWatcher(player.getUniqueId(), BlockCoords.class, watcher);
				} else {
					// check progress conditions
					ProgressConditionsCheckResult progressResult = checkAndTakeProgressConditions(quest, activeBranch, progress);
					if (progressResult.equals(ProgressConditionsCheckResult.CANT_PROGRESS)) {
						return BranchProgressAttemptResult.NONE;
					} else if (progressResult.equals(ProgressConditionsCheckResult.CANT_PROGRESS_GOTO)) {
						return BranchProgressAttemptResult.COMPLETE;
					}
					// progress conditions are valid, continue
				}
				// progress
				progress.alterCurrent(1D);
				return progress.isComplete() ? BranchProgressAttemptResult.COMPLETE : BranchProgressAttemptResult.PROGRESS;
			}
		}
		return BranchProgressAttemptResult.NONE;
	}

}
