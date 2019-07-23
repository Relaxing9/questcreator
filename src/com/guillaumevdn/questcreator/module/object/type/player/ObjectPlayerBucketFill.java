package com.guillaumevdn.questcreator.module.object.type.player;

import java.util.List;

import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerBucketFillEvent;

import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPEnum;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;
import com.guillaumevdn.gcore.lib.util.BlockCoords;
import com.guillaumevdn.gcore.lib.util.BucketType;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.data.BranchProgression;
import com.guillaumevdn.questcreator.data.ObjectProgression;
import com.guillaumevdn.questcreator.data.Quest;
import com.guillaumevdn.questcreator.data.watcher.ObjectActionWatcher;
import com.guillaumevdn.questcreator.module.CallResult;
import com.guillaumevdn.questcreator.module.object.EventObject;
import com.guillaumevdn.questcreator.module.object.QObject;
import com.guillaumevdn.questcreator.module.object.QObjectType;

public class ObjectPlayerBucketFill extends EventObject<PlayerBucketFillEvent> {

	// base
	private PPEnum<BucketType> bucketType = addComponent(new PPEnum<BucketType>("bucket_type", this, null, BucketType.class, "bucket type", false, QObject.SETTINGS_SLOT_START_36, EditorGUI.ICON_ENUM, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_BUCKETTYPELORE.getLines()));
	private PPInteger amount = addComponent(new PPInteger("amount", this, "1", 1, Integer.MAX_VALUE, false, QObject.SETTINGS_SLOT_START_36 + 1, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));
	private PPInteger sameBlockDelay = addComponent(new PPInteger("ignore_same_block_delay", this, null, -1, Integer.MAX_VALUE, false, QObject.SETTINGS_SLOT_START_36 + 2, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_IGNORESAMEBLOCKDELAYLORE.getLines()));

	public ObjectPlayerBucketFill(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.PLAYER_BUCKET_FILL, PlayerBucketFillEvent.class, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPEnum<BucketType> getBucketType() {
		return bucketType;
	}

	public BucketType getBucketType(Player parser) {
		return bucketType.getParsedValue(parser);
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

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		progress.setGoal(getAmount(quest.getLeader().toPlayer()).doubleValue());
	}

	@Override
	public CallResult checkProgress(Quest quest, BranchProgression activeBranch, ObjectProgression progress, PlayerBucketFillEvent event, Player player) {
		Player leader = quest.getLeader().toPlayer();
		BucketType blockBucketType = BucketType.get(event.getBlockClicked());
		BucketType bucketType = getBucketType(leader);
		if (getLocation().isValid(player, leader)
				&& (bucketType != null ? bucketType.equals(blockBucketType != null ? blockBucketType : BucketType.MILK) : true)) {
			// watcher and progress conditions
			Integer delay = getSameBlockDelay(leader);
			if (delay != null && delay > 0) {
				ObjectActionWatcher<BlockCoords> watcher = QuestCreator.inst().getData().getBoard().getObjectActionWatcher(player.getUniqueId(), BlockCoords.class);
				if (watcher == null) watcher = new ObjectActionWatcher<BlockCoords>();
				BlockCoords coords = new BlockCoords(event.getBlockClicked());
				if (!watcher.isOldEnough(getType().getId(), coords, Utils.getSecondsInMillis(delay))) {
					QCLocale.MSG_QUESTCREATOR_SAMEBLOCKDELAYERROR.send(player);
					return CallResult.NONE;
				}
				// progress conditions
				if (!checkAndTakeProgressConditions(quest)) {
					return CallResult.NONE;
				}
				// set watcher data
				watcher.setLast(getType().getId(), coords, System.currentTimeMillis());
				QuestCreator.inst().getData().getBoard().updateObjectActionWatcher(player.getUniqueId(), BlockCoords.class, watcher);
			} else {
				if (!checkAndTakeProgressConditions(quest)) {
					return CallResult.NONE;
				}
			}
			// progress
			progress.alterCurrent(1D);
			return progress.isComplete() ? CallResult.COMPLETE : CallResult.PROGRESS;
		}
		return CallResult.NONE;
	}

}
