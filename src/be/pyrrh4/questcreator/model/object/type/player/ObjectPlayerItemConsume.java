package be.pyrrh4.questcreator.model.object.type.player;

import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerItemConsumeEvent;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingInteger;
import be.pyrrh4.pyrcore.lib.loadable.setting.complex.ItemSetting;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.loadable.setting.complex.LocationSetting;
import be.pyrrh4.questcreator.model.object.AbstractEventQuestObject;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectPlayerItemConsume extends AbstractEventQuestObject<PlayerItemConsumeEvent> {

	// base
	public ObjectPlayerItemConsume(Loadable<?> parent, String id) {
		super(parent, id, QObjectType.PLAYER_ITEM_CONSUME, PlayerItemConsumeEvent.class);
		registerSetting(new ItemSetting(this, "item", false, EditorGUI.ICON_ITEM, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_ITEMLORE.getLines()));
		registerSetting(new SettingInteger("amount", "1", false, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		Player leader = quest.getLeader().getPlayer();
		Integer itemAmount = getLoadSetting("item").getSetting("amount", SettingInteger.class).getParsed(leader);
		progress.setGoal(itemAmount == null || itemAmount <= 1 ? getSettingInteger("amount").getParsed(quest.getLeader().getPlayer()).doubleValue() : itemAmount.doubleValue());
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress, PlayerItemConsumeEvent event, Player player) {
		LocationSetting loc = getLoadSetting("location");
		ItemSetting item = getLoadSetting("item");
		if (loc.isValid(player, player.getLocation()) && item.isValid(event.getItem(), false, quest.getLeader().getPlayer())) {
			progress.alterCurrent(event.getItem().getAmount());
			return progress.isComplete() ? CallResult.COMPLETE : CallResult.PROGRESS;
		}
		return CallResult.NONE;
	}

}
