package be.pyrrh4.questcreator.model.object.type.server;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.data.PCUser;
import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingFloat;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.loadable.setting.complex.LocationSetting;
import be.pyrrh4.questcreator.model.object.AbstractTimerQuestObject;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectServerExplosionCreate extends AbstractTimerQuestObject {

	// base
	public ObjectServerExplosionCreate(Loadable<?> parent, String id) {
		super(parent, id, QObjectType.SERVER_EXPLOSION_CREATE, LocationSetting.Need.REQUIRED);
		registerSetting(new SettingFloat("power", "2.0", false, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_EXPLOSIONPOWERLORE.getLines()));
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		LocationSetting locSetting = getLoadSetting("location");
		Player leader = quest.getLeader().getPlayer();
		Float power = getSettingFloat("power").getParsed(leader);
		Location loc = locSetting.getLocationOrRandom(leader, PCUser.getOnlinePlayers(quest.getUsers()));
		if (loc != null) {
			loc.getWorld().createExplosion(loc, power);
		}
		progress.setCurrent(1D);
		return CallResult.COMPLETE;
	}

}
