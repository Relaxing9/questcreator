package com.guillaumevdn.questcreator.integration.quantumrpg;

import java.util.List;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPEnum;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPString;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.BranchProgressAttemptResult;
import com.guillaumevdn.questcreator.module.object.TimerObject;
import com.guillaumevdn.questcreator.module.quest.ActiveBranch;
import com.guillaumevdn.questcreator.module.quest.ObjectProgression;
import com.guillaumevdn.questcreator.module.quest.Quest;

import su.nightexpress.quantumrpg.api.ItemAPI;
import su.nightexpress.quantumrpg.modules.EModule;

public class ObjectServerQuantumRPGItemGive extends TimerObject {

	// base
	private PPEnum<EModule> module = addComponent(new PPEnum<EModule>("module", this, null, EModule.class, "module", true, SETTINGS_SLOT_START, EditorGUI.ICON_ENUM, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_QUANTUMRPGMODULELORE.getLines()));
	private PPString itemId = addComponent(new PPString("item_id", this, null, true, SETTINGS_SLOT_START + 1, EditorGUI.ICON_STRING, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_QUANTUMRPGITEMIDLORE.getLines()));
	private PPInteger level = addComponent(new PPInteger("level", this, "1", 0, Integer.MAX_VALUE, false, SETTINGS_SLOT_START + 2, EditorGUI.ICON_NUMBER_LEVEL, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_QUANTUMRPGITEMLEVELLORE.getLines()));
	private PPInteger successRate = addComponent(new PPInteger("success_rate", this, "1", 0, Integer.MAX_VALUE, false, SETTINGS_SLOT_START + 3, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_QUANTUMRPGITEMSUCCESSRATELORE.getLines()));
	private PPInteger amount = addComponent(new PPInteger("amount", this, "1", 0, Integer.MAX_VALUE, false, SETTINGS_SLOT_START + 4, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));

	public ObjectServerQuantumRPGItemGive(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QuestCreator.inst().getIntegrationQuantumRPG().OBJECT_SERVER_QUANTUMRPG_ITEM_GIVE, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPEnum<EModule> getModule() {
		return module;
	}

	public EModule getModule(Player parser) {
		return module.getParsedValue(parser);
	}

	public PPString getItemId() {
		return itemId;
	}

	public String getItemId(Player parser) {
		return itemId.getParsedValue(parser);
	}

	public PPInteger getLevel() {
		return level;
	}

	public Integer getLevel(Player parser) {
		return level.getParsedValue(parser);
	}

	public PPInteger getSuccessRate() {
		return successRate;
	}

	public Integer getSuccessRate(Player parser) {
		return successRate.getParsedValue(parser);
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
		EModule module = getModule(leader);
		String itemId = getItemId(leader);
		Integer amount = getAmount(leader);
		Integer level = getLevel(leader);
		Integer successRate = getSuccessRate(leader);
		try {
			ItemStack item = ItemAPI.getItemByModule(module, itemId, level, successRate);
			if (item.getAmount() != amount) {
				item.setAmount(amount);
			}
			give(quest.getLeader().toPlayer(), item);
		} catch (Throwable ignored) {
			QuestCreator.inst().error("Could not give QuantumRPG item " + itemId + " (module " + (module == null ? "?" : module.name()) + ")");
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
