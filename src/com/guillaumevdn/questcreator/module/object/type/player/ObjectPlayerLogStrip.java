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
import com.guillaumevdn.gcore.lib.util.BlockCoords;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.data.BranchProgression;
import com.guillaumevdn.questcreator.data.ObjectProgression;
import com.guillaumevdn.questcreator.data.Quest;
import com.guillaumevdn.questcreator.data.watcher.ObjectActionWatcher;
import com.guillaumevdn.questcreator.module.CallResult;
import com.guillaumevdn.questcreator.module.object.EventObject;
import com.guillaumevdn.questcreator.module.object.QObjectType;

public class ObjectPlayerLogStrip extends EventObject<PlayerInteractEvent> {

	// base
	private PPMatList blockType = addComponent(new PPMatList("block_type", this, null, false, 18, EditorGUI.ICON_BLOCK, GLocale.GUI_GENERIC_EDITOR_BLOCKTYPELORE.getLines()));
	private PPInteger amount = addComponent(new PPInteger("amount", this, "1", 1, Integer.MAX_VALUE, false, 19, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));
	private PPInteger sameBlockDelay = addComponent(new PPInteger("ignore_same_block_delay", this, null, -1, Integer.MAX_VALUE, false, 22, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_IGNORESAMEBLOCKDELAYLORE.getLines()));

	public ObjectPlayerLogStrip(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.PLAYER_LOG_STRIP, PlayerInteractEvent.class, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPMatList getBlockType() {
		return blockType;
	}

	public List<Mat> getBlockType(Player parser) {
		return blockType.getParsedValue(parser);
	}

	public boolean isBlockType(Mat mat, Player parser) {
		List<Mat> types = getBlockType(parser);
		return types != null ? types.contains(mat) : true;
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
		progress.setGoal(getAmount(quest.getLeader().toPlayer()));
	}

	private static final List<Mat> AXES = Utils.asList(Mat.DIAMOND_AXE, Mat.GOLDEN_AXE, Mat.IRON_AXE, Mat.STONE_AXE, Mat.WOODEN_AXE);

	@Override
	public CallResult checkProgress(Quest quest, BranchProgression activeBranch, ObjectProgression progress, PlayerInteractEvent event, Player player) {
		if (event.getAction().equals(Action.RIGHT_CLICK_BLOCK) && AXES.contains(Mat.from(player.getItemInHand()))) {
			Block block = event.getClickedBlock();
			Player leader = quest.getLeader().toPlayer();
			if (getLocation().isValid(block.getLocation(), player, leader)
					&& isBlockType(Mat.from(block), leader)) {
				// watcher and progress conditions
				Integer delay = getSameBlockDelay(leader);
				if (delay != null && delay > 0) {
					ObjectActionWatcher<BlockCoords> watcher = QuestCreator.inst().getData().getBoard().getObjectActionWatcher(player.getUniqueId(), BlockCoords.class);
					if (watcher == null) watcher = new ObjectActionWatcher<BlockCoords>();
					BlockCoords coords = new BlockCoords(block);
					if (!watcher.isOldEnough(getType().getId(), coords, Utils.getSecondsInMillis(delay))) {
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
		}
		return CallResult.NONE;
	}

	// click type
	public static enum ClickType {
		RIGHT_CLICK,
		LEFT_CLICK;
	}

}
