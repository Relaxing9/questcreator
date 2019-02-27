package be.pyrrh4.questcreator.model.object.type.server;

import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.data.PCUser;
import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingBoolean;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingInteger;
import be.pyrrh4.pyrcore.lib.loadable.setting.complex.ItemListSetting;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.loadable.setting.complex.LocationSetting;
import be.pyrrh4.questcreator.model.object.AbstractTimerQuestObject;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.model.util.QuestUserRole;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectServerItemsRemove extends AbstractTimerQuestObject {

	// base
	public ObjectServerItemsRemove(Loadable<?> parent, String id) {
		super(parent, id, QObjectType.SERVER_ITEMS_REMOVE, LocationSetting.Need.USELESS);
		registerSetting(new ItemListSetting(this, "items", true, EditorGUI.ICON_ITEM, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_ITEMLORE.getLines()));
		registerSetting(new SettingInteger("amount", "1", false, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));
		registerSetting(new SettingBoolean("leader_only", "false", false, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_ACTIONLEADERONLYLORE.getLines()));
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		Player leader = quest.getLeader().getPlayer();
		ItemListSetting items = getLoadSetting("items");
		Integer amount = getSettingInteger("amount").getParsed(leader);
		Boolean leaderOnly = getSettingBoolean("leader_only").getParsed(leader);
		for (Player player : PCUser.getOnlinePlayers(quest.getUsers(leaderOnly ? Utils.asList(QuestUserRole.LEADER) : null))) {
			for (int i = 0; i < amount; ++i) {
				items.remove(player, leader, true);
			}
		}
		progress.setCurrent(1D);
		return CallResult.COMPLETE;
	}

}
