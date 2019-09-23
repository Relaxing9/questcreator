package com.guillaumevdn.questcreator.module.object.type.player;

import java.util.List;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;

import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.container.CPItem;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPEnum;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.module.BranchProgressAttemptResult;
import com.guillaumevdn.questcreator.module.object.EventObject;
import com.guillaumevdn.questcreator.module.object.QObjectType;
import com.guillaumevdn.questcreator.module.quest.ActiveBranch;
import com.guillaumevdn.questcreator.module.quest.ObjectProgression;
import com.guillaumevdn.questcreator.module.quest.Quest;

public class ObjectPlayerContainerManipulate extends EventObject<InventoryClickEvent> {

	// base
	private PPEnum<InventoryType> inventoryType = addComponent(new PPEnum<InventoryType>("inventory_type", this, null, InventoryType.class, "inventory type", false, SETTINGS_SLOT_START, EditorGUI.ICON_ENUM, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_INVENTORYTYPELORE.getLines()));
	private PPEnum<ManipulationType> manipulationType = addComponent(new PPEnum<ManipulationType>("manipulation_type", this, null, ManipulationType.class, "manipulation type", false, SETTINGS_SLOT_START + 1, EditorGUI.ICON_ENUM, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_MANIPULATIONTYPELORE.getLines()));
	private CPItem item = addComponent(new CPItem("item", this, false, SETTINGS_SLOT_START + 2, EditorGUI.ICON_ITEM, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_ITEMLORE.getLines()));
	private PPInteger amount = addComponent(new PPInteger("amount", this, "1", 1, Integer.MAX_VALUE, false, SETTINGS_SLOT_START + 3, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));

	public ObjectPlayerContainerManipulate(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.PLAYER_CONTAINER_MANIPULATE, InventoryClickEvent.class, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPEnum<InventoryType> getInventoryType() {
		return inventoryType;
	}

	public InventoryType getInventoryType(Player parser) {
		return inventoryType.getParsedValue(parser);
	}

	public PPEnum<ManipulationType> getManipulationType() {
		return manipulationType;
	}

	public ManipulationType getManipulationType(Player parser) {
		return manipulationType.getParsedValue(parser);
	}

	public CPItem getItem() {
		return item;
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
		progress.setGoal(getAmount(quest.getLeader().toPlayer()).doubleValue());
	}

	@Override
	public BranchProgressAttemptResult progressAttempt(Quest quest, ActiveBranch activeBranch, ObjectProgression progress, InventoryClickEvent event, Player player) {
		Player leader = quest.getLeader().toPlayer();
		InventoryType inventoryType = getInventoryType(leader);
		ManipulationType manipulationType = getManipulationType(leader);
		CPItem item = getItem();
		// monkaS
		if (event.getClickedInventory() != null && (inventoryType == null ? true : inventoryType.equals(event.getInventory().getType()))
				&& (manipulationType == null ? true : (event.isShiftClick() ? (event.getClickedInventory().equals(event.getView().getTopInventory()) ? manipulationType.equals(ManipulationType.MOVE_TO_BOTTOM) : manipulationType.equals(ManipulationType.MOVE_TO_TOP))
						: (event.getClickedInventory().equals(event.getView().getTopInventory()) ? manipulationType.equals(ManipulationType.MOVE_TO_TOP) : manipulationType.equals(ManipulationType.MOVE_TO_TOP))))
				&& getLocation().isValid(player, leader) && item.isValid(event.getCurrentItem(), false, leader)) {
			// check progress conditions
			ProgressConditionsCheckResult progressResult = checkAndTakeProgressConditions(quest, activeBranch, progress);
			if (progressResult.equals(ProgressConditionsCheckResult.CANT_PROGRESS)) {
				return BranchProgressAttemptResult.NONE;
			} else if (progressResult.equals(ProgressConditionsCheckResult.CANT_PROGRESS_GOTO)) {
				return BranchProgressAttemptResult.COMPLETE;
			}
			// progress conditions are valid, continue
			progress.alterCurrent(event.getCurrentItem().getAmount());
			return progress.isComplete() ? BranchProgressAttemptResult.COMPLETE : BranchProgressAttemptResult.PROGRESS;
		}
		return BranchProgressAttemptResult.NONE;
	}

	// manipulation type
	public static enum ManipulationType {
		MOVE_TO_TOP,
		MOVE_TO_BOTTOM;
	}

}
