package com.guillaumevdn.questcreator.integration.mmoitems;

import java.util.List;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import com.guillaumevdn.gcore.lib.gui.ItemData;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPEnum;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPString;
import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.data.Quest;
import com.guillaumevdn.questcreator.module.condition.Condition;

import net.Indyuce.mmoitems.MMOItems;
import net.Indyuce.mmoitems.api.Type;

public class ConditionMMOItemsItem extends Condition {

	// base
	private PPString itemType = addComponent(new PPString("item_type", this, null, true, 18, EditorGUI.ICON_STRING, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_MMOITEMTYPELORE.getLines()));
	private PPString itemId = addComponent(new PPString("item_id", this, null, true, 19, EditorGUI.ICON_STRING, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_MMOITEMIDLORE.getLines()));
	private PPEnum<Operation> operation = addComponent(new PPEnum<Operation>("operation", this, "HAS", Operation.class, "operation", false, 20, EditorGUI.ICON_ENUM, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_OPERATIONLORE.getLines()));
	private PPInteger amount = addComponent(new PPInteger("amount", this, "1", 0, Integer.MAX_VALUE, false, 21, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));

	public ConditionMMOItemsItem(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QuestCreator.inst().getIntegrationMMOItems().CONDITION_MMOITEMS_ITEM, parent, mandatory, editorSlot, editorIcon, editorDescription);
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

	public PPEnum<Operation> getOperation() {
		return operation;
	}

	public Operation getOperation(Player parser) {
		return operation.getParsedValue(parser);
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
		String rawItemType = getItemType(parser);
		Type itemType = rawItemType != null ? Type.safeValueOf(rawItemType) : null;
		String itemId = getItemId(parser);
		Integer amount = getAmount(parser);
		int count = 0;
		ItemData lookItem = itemType != null && itemId != null ? new ItemData(null, MMOItems.getItems().getItem(itemType, itemId)) : null;
		if (lookItem == null || lookItem.getItemStack() == null) {
			return false;
		}
		for (ItemStack item : player.getInventory().getContents()) {
			if (lookItem.isSimilar(item)) {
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
				String rawItemType = getItemType(parser);
				Type itemType = rawItemType != null ? Type.safeValueOf(rawItemType) : null;
				String itemId = getItemId(parser);
				ItemData lookItem = new ItemData(null, MMOItems.getItems().getItem(itemType, itemId));
				Integer amount = getAmount(parser);
				int count = amount;
				for (int slot = 0; slot < player.getInventory().getSize(); slot++) {
					ItemStack item = player.getInventory().getItem(slot);
					if (item != null && lookItem.isSimilar(item)) {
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
