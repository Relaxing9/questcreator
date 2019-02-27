package be.pyrrh4.questcreator.integration.mythicmobs;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.data.PCUser;
import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingBoolean;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingInteger;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingString;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.loadable.setting.complex.LocationSetting;
import be.pyrrh4.questcreator.model.object.AbstractTimerQuestObject;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;
import io.lumine.xikage.mythicmobs.MythicMobs;
import io.lumine.xikage.mythicmobs.api.bukkit.BukkitAPIHelper;
import io.lumine.xikage.mythicmobs.api.exceptions.InvalidMobTypeException;

public class ObjectServerMythicMobsSpawn extends AbstractTimerQuestObject {

	// base
	public ObjectServerMythicMobsSpawn(Loadable<?> parent, String id) {
		super(parent, id, QuestCreator.inst().getIntegrationMythicMobs().OBJECT_SERVER_MYTHICMOBS_SPAWN);
		registerSetting(new SettingString("mob_name", null, true, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_MYTHICMOBNAMELORE.getLines()));
		registerSetting(new SettingInteger("amount", "1", false, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));
		registerSetting(new SettingBoolean("quest_limited_mob", "false", false, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_QUESTLIMITEDMOBLORE.getLines()));
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		LocationSetting loc = getLoadSetting("location");
		Player leader = quest.getLeader().getPlayer();
		String mobName = getSettingString("mob_name").getParsed(leader);
		Integer amount = getSettingInteger("amount").getParsed(leader);
		Boolean questLimitedMob = getSettingBoolean("quest_limited_mob").getParsed(leader);
		try {
			BukkitAPIHelper api = MythicMobs.inst().getAPIHelper();
			for (int i = 0; i < amount; i++) {
				Entity entity = api.spawnMythicMob(mobName, loc.getLocationOrRandom(quest.getLeader().getPlayer().getPlayer(), PCUser.getOnlinePlayers(quest.getUsers())));
				if (questLimitedMob) {
					quest.linkMob(entity);
				}
			}
		} catch (InvalidMobTypeException ignored) {
			QuestCreator.inst().error("Could not spawn MythicMob " + mobName + ", type not found");
		}
		progress.setCurrent(1D);
		return CallResult.COMPLETE;
	}

}
