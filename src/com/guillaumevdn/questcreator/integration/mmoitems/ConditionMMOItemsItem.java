package com.guillaumevdn.questcreator.integration.mmoitems;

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

import net.Indyuce.mmoitems.api.Type;
import net.Indyuce.mmoitems.api.item.NBTItem;

public class ConditionMMOItemsItem extends Condition {

	// base
	private PPString itemType = addComponent(new PPString("item_type", this, null, true, 18, EditorGUI.ICON_STRING, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_MMOITEMTYPELORE.getLines()));
	private PPString itemId = addComponent(new PPString("item_id", this, null, true, 19, EditorGUI.ICON_STRING, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_MMOITEMIDLORE.getLines()));
	private PPEnum<Operation> operation = addComponent(new PPEnum<Operation>("operation", this, "HAS", Operation.class, "operation", false, 20, EditorGUI.ICON_ENUM, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_OPERATIONLORE.getLines()));
	private PPInteger amount = addComponent(new PPInteger("amount", this, "1", 0, Integer.MAX_VALUE, false, 21, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));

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
		Type itemType = rawItemType != null ? Type.get(rawItemType) : null;
		String itemId = getItemId(parser);
		Integer amount = getAmount(parser);
		// count in inventory
		int count = 0;
		for (ItemStack item : player.getInventory()) {
			if (item != null && !Mat.fromItem(item).isAir())  {
				NBTItem nbtItem = NBTItem.get(item);
				if (nbtItem != null && nbtItem.getType() != null && nbtItem.getType().equals(itemType) && (itemId == null ? true : itemId.equals(nbtItem.getString("MMOITEMS_ITEM_ID")))) {
					count += item.getAmount();
				}
			}
		}
		// return result
		return operation.equals(Operation.HAS) ? count >= amount : (operation.equals(Operation.HAS_NOT) ? count < amount : false);
	}

	@Override
	public void take(Player player, Player parser, Quest quest) {
		if (getTakeAfterCompletion(parser)) {
			Operation operation = getOperation(parser);
			if (operation.equals(Operation.HAS)) {
				String rawItemType = getItemType(parser);
				Type itemType = rawItemType != null ? Type.get(rawItemType) : null;
				String itemId = getItemId(parser);
				Integer remaining = getAmount(parser);
				for (int i = 0; i < player.getInventory().getSize(); ++i) {
					ItemStack item = player.getInventory().getItem(i);
					if (item != null && !Mat.fromItem(item).isAir()) {
						NBTItem nbtItem = NBTItem.get(item);
						if (nbtItem != null && nbtItem.getType() != null && nbtItem.getType().equals(itemType) && (itemId == null ? true : itemId.equals(nbtItem.getString("MMOITEMS_ITEM_ID")))) {
							if (remaining >= item.getAmount()) {
								player.getInventory().clear(i);
								remaining -= item.getAmount();
							} else {
								item.setAmount(item.getAmount() - remaining);
								remaining = 0;
								break;
							}
						}
					}
				}
				player.updateInventory();
			}
		}
	}

	// operation
	public static enum Operation {
		HAS, HAS_NOT;
	}

}
