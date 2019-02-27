package be.pyrrh4.questcreator.model.object.type.server;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.data.PCUser;
import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingBoolean;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingInteger;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.loadable.setting.complex.LocationSetting;
import be.pyrrh4.questcreator.model.object.AbstractTimerQuestObject;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectServerLightningStrike extends AbstractTimerQuestObject {

	// base
	public ObjectServerLightningStrike(Loadable<?> parent, String id) {
		super(parent, id, QObjectType.SERVER_LIGHTNING_STRIKE, LocationSetting.Need.REQUIRED);
		registerSetting(new SettingInteger("amount", "1", false, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));
		registerSetting(new SettingBoolean("damage", "true", true, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_LIGHTNINGDAMAGELORE.getLines()));
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		LocationSetting loc = getLoadSetting("location");
		Player leader = quest.getLeader().getPlayer();
		Integer amount = getSettingInteger("amount").getParsed(leader);
		Boolean damage = getSettingBoolean("damage").getParsed(leader);
		for (int i = 0; i < amount; i++) {
			Location location = loc.getLocationOrRandom(leader, PCUser.getOnlinePlayers(quest.getUsers()));
			if (damage) {
				location.getWorld().strikeLightning(location);
			} else {
				location.getWorld().strikeLightningEffect(location);
			}
		}
		progress.setCurrent(1D);
		return CallResult.COMPLETE;
	}

}
