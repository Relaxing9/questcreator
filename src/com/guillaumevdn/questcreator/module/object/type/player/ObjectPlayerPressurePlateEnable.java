package com.guillaumevdn.questcreator.module.object.type.player;

import java.util.List;

import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;

import com.guillaumevdn.gcore.GLocale;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPMatList;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPStringList;
import com.guillaumevdn.gcore.lib.util.BlockCoords;
import com.guillaumevdn.gcore.lib.util.StateSetting;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.BranchProgressAttemptResult;
import com.guillaumevdn.questcreator.module.Goto;
import com.guillaumevdn.questcreator.module.object.EventObject;
import com.guillaumevdn.questcreator.module.object.QObjectType;
import com.guillaumevdn.questcreator.module.quest.ActiveBranch;
import com.guillaumevdn.questcreator.module.quest.ObjectProgression;
import com.guillaumevdn.questcreator.module.quest.Quest;
import com.guillaumevdn.questcreator.util.ActionWatcher;
import com.guillaumevdn.questcreator.util.parseable.primitive.PPGoto;

public class ObjectPlayerPressurePlateEnable extends EventObject<PlayerInteractEvent> {

	// base
	private PPMatList blockType = addComponent(new PPMatList("block_type", this, null, false, SETTINGS_SLOT_START, EditorGUI.ICON_BLOCK, GLocale.GUI_GENERIC_EDITOR_BLOCKTYPELORE.getLines()));
	private PPGoto gotoIfNotValid = addComponent(new PPGoto("goto_if_not_valid", this, null, false, SETTINGS_SLOT_START + 1, EditorGUI.ICON_GOTO, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_FAILGOTOPRESSUREPLATELORE.getLines()));
	private PPInteger amount = addComponent(new PPInteger("amount", this, "1", 1, Integer.MAX_VALUE, false, SETTINGS_SLOT_START + 2, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));
	private PPInteger sameBlockDelay = addComponent(new PPInteger("ignore_same_block_delay", this, null, -1, Integer.MAX_VALUE, false, SETTINGS_SLOT_START + 3, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_IGNORESAMEBLOCKDELAYLORE.getLines()));
	private PPStringList blockStates = addComponent(new PPStringList("block_states", this, null, false, SETTINGS_SLOT_START + 4, EditorGUI.ICON_ENUM, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_BLOCKSTATES.getLines()));

	public ObjectPlayerPressurePlateEnable(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.PLAYER_PRESSURE_PLATE_ENABLE, PlayerInteractEvent.class, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPMatList getBlockType() {
		return blockType;
	}

	public List<Mat> getBlockType(Player parser) {
		return blockType.getParsedValue(parser);
	}

	public PPGoto getGotoIfNotValid() {
		return gotoIfNotValid;
	}

	public Goto getGotoIfNotValid(Player parser) {
		return gotoIfNotValid.getParsedValue(parser);
	}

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

	public PPStringList getBlockStates() {
		return blockStates;
	}

	public List<String> getBlockStates(Player parser) {
		return blockStates.getParsedValue(parser);
	}

	public boolean isBlockValid(Block block, Player parser) {
		List<Mat> types = getBlockType(parser);
		return types == null ? false : (types.contains(Mat.fromBlock(block)) ? StateSetting.hasAll(StateSetting.decode(getBlockStates(parser)), block) : false);
	}

	// methods
	@Override
	public void initialize(Quest quest, ActiveBranch activeBranch, ObjectProgression progress) {
		progress.setGoal(getAmount(quest.getLeader().toPlayer()).doubleValue());
	}

	@Override
	public BranchProgressAttemptResult progressAttempt(Quest quest, ActiveBranch activeBranch, ObjectProgression progress, PlayerInteractEvent event, Player player) {
		if (event.getClickedBlock() != null && event.getAction().equals(Action.PHYSICAL) ) {
			Player leader = quest.getLeader().toPlayer();
			Block block = event.getClickedBlock();
			if (isBlockValid(block, leader)) {
				// correct plate
				if (getLocation().isValid(player, leader)) {
					// watcher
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
				// fail
				else {
					Goto failGoto = getGotoIfNotValid(leader);
					if (failGoto != null
							&& !failGoto.getType().equals(Goto.Type.NONE)) {
						// check progress conditions
						ProgressConditionsCheckResult progressResult = checkAndTakeProgressConditions(quest, activeBranch, progress);
						if (progressResult.equals(ProgressConditionsCheckResult.CANT_PROGRESS)) {
							return BranchProgressAttemptResult.NONE;
						} else if (progressResult.equals(ProgressConditionsCheckResult.CANT_PROGRESS_GOTO)) {
							return BranchProgressAttemptResult.COMPLETE;
						}
						// progress conditions are valid, continue
						activeBranch.getActiveObject().setCustomGoto(failGoto);
						progress.setCurrent(progress.getGoal());
						return BranchProgressAttemptResult.COMPLETE;
					}
				}
			}
		}
		return BranchProgressAttemptResult.NONE;
	}

}
