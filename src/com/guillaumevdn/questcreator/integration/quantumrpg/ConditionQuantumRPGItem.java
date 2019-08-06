package com.guillaumevdn.questcreator.integration.quantumrpg;

import java.util.List;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPEnum;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPString;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.condition.Condition;
import com.guillaumevdn.questcreator.module.quest.Quest;

import su.nightexpress.quantumrpg.api.ItemAPI;
import su.nightexpress.quantumrpg.modules.EModule;

public class ConditionQuantumRPGItem extends Condition {

	// base
	private PPEnum<Operation> operation = addComponent(new PPEnum<Operation>("operation", this, "HAS", Operation.class, "operation", false, 18, EditorGUI.ICON_ENUM, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_OPERATIONLORE.getLines()));
	private PPEnum<EModule> module = addComponent(new PPEnum<EModule>("module", this, null, EModule.class, "module", true, 19, EditorGUI.ICON_ENUM, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_QUANTUMRPGMODULELORE.getLines()));
	private PPString itemName = addComponent(new PPString("item_name", this, null, true, 20, EditorGUI.ICON_STRING, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_QUANTUMRPGITEMLORE.getLines()));
	private PPInteger amount = addComponent(new PPInteger("amount", this, "1", 0, Integer.MAX_VALUE, false, 21, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));

	public ConditionQuantumRPGItem(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QuestCreator.inst().getIntegrationQuantumRPG().CONDITION_QUANTUMRPG_ITEM, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPEnum<Operation> getOperation() {
		return operation;
	}

	public Operation getOperation(Player parser) {
		return operation.getParsedValue(parser);
	}

	public PPEnum<EModule> getModule() {
		return module;
	}

	public EModule getModule(Player parser) {
		return module.getParsedValue(parser);
	}

	public PPString getItemName() {
		return itemName;
	}

	public String getItemName(Player parser) {
		return itemName.getParsedValue(parser);
	}

	public PPInteger getAmount() {
		return amount;
	}

	public Integer getAmount(Player parser) {
		return amount.getParsedValue(parser);
	}

	// methods
	@Override
	public boolean isValid(Player player, Player parser, Quest quest) {
		Operation operation = getOperation(parser);
		EModule module = getModule(parser);
		String itemName = getItemName(parser);
		Integer amount = getAmount(parser);
		int count = 0;
		for (ItemStack item : player.getInventory().getContents()) {
			if (item != null && module.equals(ItemAPI.getItemModule(item)) && item.hasItemMeta() && item.getItemMeta().hasDisplayName() && item.getItemMeta().getDisplayName().equals(itemName)) {
				count += item.getAmount();
			}
		}
		return count > 0 ? (operation.equals(Operation.HAS) && count >= amount) : operation.equals(Operation.HAS_NOT);
	}

	@Override
	public void take(Player player, Player parser, Quest quest) {
		if (getTakeAfterCompletion(parser)) {
			Operation operation = getOperation(parser);
			if (operation.equals(Operation.HAS)) {
				EModule module = getModule(parser);
				String itemName = getItemName(parser);
				Integer amount = getAmount(parser);
				int count = amount;
				for (int slot = 0; slot < player.getInventory().getSize(); slot++) {
					ItemStack item = player.getInventory().getItem(slot);
					if (item != null && module.equals(ItemAPI.getItemModule(item)) && item.hasItemMeta() && item.getItemMeta().hasDisplayName() && item.getItemMeta().getDisplayName().equals(itemName)) {
						int newCount = item.getAmount() - count;
						if (newCount <= 0) {
							count = -newCount;
							player.getInventory().setItem(slot, null);
						} else {
							count = 0;
							item.setAmount(newCount);
							player.getInventory().setItem(slot, item);
						}
					}
					if (count == 0) break;
				}
			}
		}
	}

	// operation
	public static enum Operation {
		HAS, HAS_NOT;
	}

}
