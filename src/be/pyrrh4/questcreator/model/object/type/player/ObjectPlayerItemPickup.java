package be.pyrrh4.questcreator.model.object.type.player;

import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerPickupItemEvent;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingBoolean;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingInteger;
import be.pyrrh4.pyrcore.lib.loadable.setting.complex.ItemSetting;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.loadable.setting.complex.LocationSetting;
import be.pyrrh4.questcreator.model.object.AbstractEventQuestObject;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;


public class ObjectPlayerItemPickup extends AbstractEventQuestObject<PlayerPickupItemEvent> {

	// base
	public ObjectPlayerItemPickup(Loadable<?> parent, String id) {
		super(parent, id, QObjectType.PLAYER_ITEM_PICKUP, PlayerPickupItemEvent.class);
		registerSetting(new ItemSetting(this, "item", false, EditorGUI.ICON_ITEM, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_ITEMLORE.getLines()));
		registerSetting(new SettingInteger("amount", "1", false, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		progress.setGoal(getSettingInteger("amount").getParsed(quest.getLeader().getPlayer()).doubleValue());
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress, PlayerPickupItemEvent event, Player player) {
		Item pickup = event.getItem();
		LocationSetting loc = getLoadSetting("location");
		ItemSetting item = getLoadSetting("item");
		Player leader = quest.getLeader().getPlayer();
		if (loc.isValid(player, pickup.getLocation(), false) && item.isValid(pickup.getItemStack(), false, leader)) {
			progress.alterCurrent(pickup.getItemStack().getAmount());
			if (item.getSetting("remove_after_action", SettingBoolean.class).getParsed(leader)) {
				event.setCancelled(true);
				pickup.remove();
			}
			return progress.isComplete() ? CallResult.COMPLETE : CallResult.PROGRESS;
		}
		return CallResult.NONE;
	}

}
