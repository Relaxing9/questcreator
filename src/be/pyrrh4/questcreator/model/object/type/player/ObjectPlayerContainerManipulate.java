package be.pyrrh4.questcreator.model.object.type.player;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingEnum;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingInteger;
import be.pyrrh4.pyrcore.lib.loadable.setting.complex.ItemSetting;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.loadable.setting.complex.LocationSetting;
import be.pyrrh4.questcreator.model.object.AbstractEventQuestObject;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectPlayerContainerManipulate extends AbstractEventQuestObject<InventoryClickEvent> {

	// base
	public ObjectPlayerContainerManipulate(Loadable<?> parent, String id) {
		super(parent, id, QObjectType.PLAYER_CONTAINER_MANIPULATE, InventoryClickEvent.class);
		registerSetting(new ItemSetting(this, "item", false, EditorGUI.ICON_ITEM, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_ITEMLORE.getLines()));
		registerSetting(new SettingEnum<InventoryType>("inventory_type", null, false, InventoryType.class, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_INVENTORYTYPELORE.getLines()));
		registerSetting(new SettingEnum<ManipulationType>("manipulation_type", null, false, ManipulationType.class, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_MANIPULATIONTYPELORE.getLines()));
		registerSetting(new SettingInteger("amount", "1", false, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		progress.setGoal(getSettingInteger("amount").getParsed(quest.getLeader().getPlayer()).doubleValue());
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress, InventoryClickEvent event, Player player) {
		Player leader = quest.getLeader().getPlayer();
		InventoryType inventoryType = getSettingEnum("inventory_type", InventoryType.class).getParsed(leader);
		ManipulationType manipulationType = getSettingEnum("manipulation_type", ManipulationType.class).getParsed(leader);
		LocationSetting loc = getLoadSetting("location");
		ItemSetting item = getLoadSetting("item");
		if (event.getClickedInventory() != null && (inventoryType == null ? true : inventoryType.equals(event.getInventory().getType()))
				&& (manipulationType == null ? true : (event.isShiftClick() ? (event.getClickedInventory().equals(event.getView().getTopInventory()) ? manipulationType.equals(ManipulationType.MOVE_TO_BOTTOM) : manipulationType.equals(ManipulationType.MOVE_TO_TOP))
						: (event.getClickedInventory().equals(event.getView().getTopInventory()) ? manipulationType.equals(ManipulationType.MOVE_TO_TOP) : manipulationType.equals(ManipulationType.MOVE_TO_TOP))))
				&& loc.isValid(player, player.getLocation()) && item.isValid(event.getCurrentItem(), false, leader)) {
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
