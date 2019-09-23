package com.guillaumevdn.questcreator.integration.mmoitems;

import java.util.List;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPString;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.BranchProgressAttemptResult;
import com.guillaumevdn.questcreator.module.object.TimerObject;
import com.guillaumevdn.questcreator.module.quest.ActiveBranch;
import com.guillaumevdn.questcreator.module.quest.ObjectProgression;
import com.guillaumevdn.questcreator.module.quest.Quest;

import net.Indyuce.mmoitems.MMOItems;
import net.Indyuce.mmoitems.api.Type;

public class ObjectServerMMOItemsItemGive extends TimerObject {

	// base
	private PPString itemType = addComponent(new PPString("item_type", this, null, true, SETTINGS_SLOT_START, EditorGUI.ICON_STRING, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_MMOITEMTYPELORE.getLines()));
	private PPString itemId = addComponent(new PPString("item_id", this, null, true, SETTINGS_SLOT_START + 1, EditorGUI.ICON_STRING, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_MMOITEMIDLORE.getLines()));
	private PPInteger amount = addComponent(new PPInteger("amount", this, "1", 0, Integer.MAX_VALUE, false, SETTINGS_SLOT_START + 2, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));

	public ObjectServerMMOItemsItemGive(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QuestCreator.inst().getIntegrationMMOItems().OBJECT_SERVER_MMOITEMS_ITEM_GIVE, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPString getItemType() {
		return itemType;
	}

	public String getItemType(Player parser) {
		return itemType.getParsedValue(parser);
	}

	public PPString getItemId() {
		return itemId;
	}

	public String getItemId(Player parser) {
		return itemId.getParsedValue(parser);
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
	}

	@Override
	public BranchProgressAttemptResult progressAttempt(Quest quest, ActiveBranch activeBranch, ObjectProgression progress, List<UserInfo> affectedUsers, List<Player> affected) {
		// check progress conditions
		ProgressConditionsCheckResult progressResult = checkAndTakeProgressConditions(quest, activeBranch, progress);
		if (progressResult.equals(ProgressConditionsCheckResult.CANT_PROGRESS)) {
			return BranchProgressAttemptResult.NONE;
		} else if (progressResult.equals(ProgressConditionsCheckResult.CANT_PROGRESS_GOTO)) {
			return BranchProgressAttemptResult.COMPLETE;
		}
		// progress conditions are valid, continue
		Player leader = quest.getLeader().toPlayer();
		String rawItemType = getItemType(leader);
		Type itemType = rawItemType != null ? Type.get(rawItemType) : null;
		String itemId = getItemId(leader);
		Integer amount = getAmount(leader);
		try {
			ItemStack item = MMOItems.plugin.getItems().getItem(itemType, itemId);
			if (item.getAmount() != amount) {
				item.setAmount(amount);
			}
			give(quest.getLeader().toPlayer(), item);
		} catch (Throwable ignored) {
			QuestCreator.inst().error("Could not give MMOItems item " + itemId + " (type : " + itemType + ")");
		}
		progress.setCurrent(1D);
		return BranchProgressAttemptResult.COMPLETE;
	}

	private static void give(Player player, ItemStack item) {
		if (item == null) return;
		// add to inventory
		int count = item.getAmount();
		for (int slot = 0; slot < player.getInventory().getSize() && count > 0; slot++) {
			ItemStack slotItem = player.getInventory().getItem(slot);
			if (slotItem == null || Mat.fromItem(slotItem).isAir()) {
				int newSlotCount = count;
				if (newSlotCount > item.getMaxStackSize()) {
					count = newSlotCount - item.getMaxStackSize();
					slotItem = item.clone();
					slotItem.setAmount(slotItem.getMaxStackSize());
					player.getInventory().setItem(slot, slotItem);
					continue;
				} else {
					slotItem = item.clone();
					slotItem.setAmount(newSlotCount);
					player.getInventory().setItem(slot, slotItem);
					player.updateInventory();
					return;
				}
			}
			if (item.isSimilar(slotItem)) {
				int newSlotCount = slotItem.getAmount() + count;
				if (newSlotCount > slotItem.getMaxStackSize()) {
					count = newSlotCount - slotItem.getMaxStackSize();
					slotItem.setAmount(slotItem.getMaxStackSize());
					continue;
				} else {
					slotItem.setAmount(newSlotCount);
					player.updateInventory();
					return;
				}
			}
		}
		// remaining, so drop it
		item.setAmount(count);
		player.getWorld().dropItem(player.getEyeLocation(), item);
	}

}
