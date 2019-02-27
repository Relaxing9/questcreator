package be.pyrrh4.questcreator.model.object.type.server;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.data.PCUser;
import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingBoolean;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingInteger;
import be.pyrrh4.pyrcore.lib.loadable.setting.complex.MobSetting;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.loadable.setting.complex.LocationSetting;
import be.pyrrh4.questcreator.model.object.AbstractTimerQuestObject;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.model.util.QuestUserRole;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectServerMobSpawn extends AbstractTimerQuestObject {

	// base
	public ObjectServerMobSpawn(Loadable<?> parent, String id) {
		super(parent, id, QObjectType.SERVER_MOB_SPAWN, LocationSetting.Need.REQUIRED);
		registerSetting(new MobSetting(this, "mob", true, EditorGUI.ICON_MOB, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_MOBLORE.getLines()));
		registerSetting(new SettingInteger("amount", "1", false, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));
		registerSetting(new SettingBoolean("quest_limited_mob", "false", true, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_QUESTLIMITEDMOBLORE.getLines()));
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		LocationSetting loc = getLoadSetting("location");
		MobSetting mob = getLoadSetting("mob");
		Player leader = quest.getLeader().getPlayer();
		Integer amount = getSettingInteger("amount").getParsed(leader);
		Boolean questLimitedMob = getSettingBoolean("quest_limited_mob").getParsed(leader);
		for (int i = 0; i < amount; i++) {
			Entity entity = mob.spawn(loc.getLocationOrRandom(leader, PCUser.getOnlinePlayers(quest.getUsers(QuestUserRole.PLAYER))), leader);
			if (questLimitedMob) {
				quest.linkMob(entity);
			}
		}
		progress.setCurrent(1D);
		return CallResult.COMPLETE;
	}

}
