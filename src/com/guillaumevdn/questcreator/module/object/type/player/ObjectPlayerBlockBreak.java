package com.guillaumevdn.questcreator.module.object.type.player;

import java.util.List;

import org.bukkit.block.Block;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.block.BlockBreakEvent;

import com.guillaumevdn.gcore.GLocale;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.messenger.Text;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.list.LPItem;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPBoolean;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPMatList;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPStringList;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPText;
import com.guillaumevdn.gcore.lib.util.BlockCoords;
import com.guillaumevdn.gcore.lib.util.StateSetting;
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

public class ObjectPlayerBlockBreak extends EventObject<BlockBreakEvent> {

	// base
	private PPMatList blockType = addComponent(new PPMatList("block_type", this, null, false, SETTINGS_SLOT_START, EditorGUI.ICON_BLOCK, GLocale.GUI_GENERIC_EDITOR_BLOCKTYPELORE.getLines()));
	private PPInteger amount = addComponent(new PPInteger("amount", this, "1", 1, Integer.MAX_VALUE, false, SETTINGS_SLOT_START + 1, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));
	private PPBoolean ignoreSilkTouch = addComponent(new PPBoolean("ignore_silk_touch", this, "false", false, SETTINGS_SLOT_START + 2, EditorGUI.ICON_BOOLEAN, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_IGNORESILKTOUCHLORE.getLines()));
	private PPInteger sameBlockDelay = addComponent(new PPInteger("ignore_same_block_delay", this, "60", -1, Integer.MAX_VALUE, false, SETTINGS_SLOT_START + 3, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_IGNORESAMEBLOCKDELAYLORE.getLines()));
	private LPItem items = addComponent(new LPItem("items", this, false, SETTINGS_SLOT_START + 4, EditorGUI.ICON_ITEM, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_ITEMLORE.getLines()));
	private PPInteger itemsNeeded = addComponent(new PPInteger("items_needed", this, "100", 1, Integer.MAX_VALUE, false, SETTINGS_SLOT_START + 5, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_ITEMSNEEDEDLORE.getLines()));
	private PPText itemErrorMessage = addComponent(new PPText("items_error_message", this, null, false, SETTINGS_SLOT_START + 6, EditorGUI.ICON_STRING_LIST, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_ITEMERRORMESSAGELORE.getLines()));
	private PPStringList blockStates = addComponent(new PPStringList("block_states", this, null, false, SETTINGS_SLOT_START + 7, EditorGUI.ICON_ENUM, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_BLOCKSTATES.getLines()));

	public ObjectPlayerBlockBreak(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.PLAYER_BLOCK_BREAK, BlockBreakEvent.class, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPMatList getBlockType() {
		return blockType;
	}

	public List<Mat> getBlockType(Player parser) {
		return blockType.getParsedValue(parser);
	}

	public PPInteger getAmount() {
		return amount;
	}

	public Integer getAmount(Player parser) {
		return amount.getParsedValue(parser);
	}

	public PPBoolean getIgnoreSilkTouch() {
		return ignoreSilkTouch;
	}

	public Boolean getIgnoreSilkTouch(Player parser) {
		return ignoreSilkTouch.getParsedValue(parser);
	}

	public PPInteger getSameBlockDelay() {
		return sameBlockDelay;
	}

	public Integer getSameBlockDelay(Player parser) {
		return sameBlockDelay.getParsedValue(parser);
	}

	public LPItem getItems() {
		return items;
	}

	public PPInteger getItemsNeeded() {
		return itemsNeeded;
	}

	public Integer getItemsNeeded(Player parser) {
		return itemsNeeded.getParsedValue(parser);
	}

	public PPText getItemErrorMessage() {
		return itemErrorMessage;
	}

	public Text getItemErrorMessage(Player parser) {
		return itemErrorMessage.getParsedValue(parser);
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
		progress.setGoal(getAmount(quest.getLeader().toPlayer()));
	}

	@Override
	public BranchProgressAttemptResult progressAttempt(Quest quest, ActiveBranch activeBranch, ObjectProgression progress, BlockBreakEvent event, Player player) {
		Block block = event.getBlock();
		Player leader = quest.getLeader().toPlayer();
		if (getLocation().isValid(block.getLocation(), player, leader)
				&& isBlockValid(block, leader)
				&& (getIgnoreSilkTouch(leader) ? !(player.getItemInHand() != null && player.getItemInHand().getEnchantments().containsKey(Enchantment.SILK_TOUCH)) : true)
				&& Utils.isFullyGrown(block, true)) {
			// watcher
			Integer delay = getSameBlockDelay(leader);
			ActionWatcher<BlockCoords> watcher = null;
			BlockCoords coords = new BlockCoords(block);
			if (delay != null && delay > 0) {
				watcher = QuestCreator.inst().getQuestManager().getActionWatcher(player.getUniqueId(), BlockCoords.class);
				if (watcher == null) watcher = new ActionWatcher<BlockCoords>();
				if (!watcher.isOldEnough(this, coords, Utils.getSecondsInMillis(delay))) {
					QCLocale.MSG_QUESTCREATOR_SAMEBLOCKDELAYERROR.send(player);
					return BranchProgressAttemptResult.NONE;
				}
			}
			// hasn't the items
			int itemsNeeded = getItemsNeeded(leader);
			if (!items.contains(player, leader, itemsNeeded)) {
				Text message = getItemErrorMessage(leader);
				if (message != null) message.send(player);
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
			if (watcher != null) {
				watcher.setLast(this, coords, System.currentTimeMillis());
				QuestCreator.inst().getQuestManager().updateActionWatcher(player.getUniqueId(), BlockCoords.class, watcher);
			}
			// take items and progress
			progress.alterCurrent(1D);
			items.take(player, leader, false, itemsNeeded);
			return progress.isComplete() ? BranchProgressAttemptResult.COMPLETE : BranchProgressAttemptResult.PROGRESS;
		}
		return BranchProgressAttemptResult.NONE;
	}

}
