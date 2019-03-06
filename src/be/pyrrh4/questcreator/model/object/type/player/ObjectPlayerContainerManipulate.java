package be.pyrrh4.questcreator.model.object.type.player;

import java.util.List;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;

import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.parseable.Parseable;
import be.pyrrh4.pyrcore.lib.parseable.container.CPItem;
import be.pyrrh4.pyrcore.lib.parseable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPEnum;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPInteger;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.model.object.EventObject;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.model.util.CallResult;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectPlayerContainerManipulate extends EventObject<InventoryClickEvent> {

	// base
	private PPEnum<InventoryType> inventoryType = addComponent(new PPEnum<InventoryType>("inventory_type", this, null, InventoryType.class, "inventory type", false, 18, EditorGUI.ICON_ENUM, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_INVENTORYTYPELORE.getLines()));
	private PPEnum<ManipulationType> manipulationType = addComponent(new PPEnum<ManipulationType>("manipulation_type", this, null, ManipulationType.class, "manipulation type", false, 19, EditorGUI.ICON_ENUM, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_MANIPULATIONTYPELORE.getLines()));
	private CPItem item = addComponent(new CPItem("item", this, false, 20, EditorGUI.ICON_ITEM, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_ITEMLORE.getLines()));
	private PPInteger amount = addComponent(new PPInteger("amount", this, "1", 1, Integer.MAX_VALUE, false, 21, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));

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
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		progress.setGoal(getAmount(quest.getLeader().getPlayer()).doubleValue());
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress, InventoryClickEvent event, Player player) {
		Player leader = quest.getLeader().getPlayer();
		InventoryType inventoryType = getInventoryType(leader);
		ManipulationType manipulationType = getManipulationType(leader);
		CPItem item = getItem();
		// monkaS
		if (event.getClickedInventory() != null && (inventoryType == null ? true : inventoryType.equals(event.getInventory().getType()))
				&& (manipulationType == null ? true : (event.isShiftClick() ? (event.getClickedInventory().equals(event.getView().getTopInventory()) ? manipulationType.equals(ManipulationType.MOVE_TO_BOTTOM) : manipulationType.equals(ManipulationType.MOVE_TO_TOP))
						: (event.getClickedInventory().equals(event.getView().getTopInventory()) ? manipulationType.equals(ManipulationType.MOVE_TO_TOP) : manipulationType.equals(ManipulationType.MOVE_TO_TOP))))
				&& getLocation().isValid(player, leader) && item.isValid(event.getCurrentItem(), false, leader)) {
			progress.alterCurrent(event.getCurrentItem().getAmount());
			return progress.isComplete() ? CallResult.COMPLETE : CallResult.PROGRESS;
		}
		return CallResult.NONE;
	}

	// manipulation type
	public static enum ManipulationType {
		MOVE_TO_TOP,
		MOVE_TO_BOTTOM;
	}

}
