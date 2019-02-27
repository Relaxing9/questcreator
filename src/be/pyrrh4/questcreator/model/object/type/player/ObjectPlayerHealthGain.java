package be.pyrrh4.questcreator.model.object.type.player;

import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityRegainHealthEvent;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingDouble;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.loadable.setting.complex.LocationSetting;
import be.pyrrh4.questcreator.model.object.AbstractEventQuestObject;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectPlayerHealthGain extends AbstractEventQuestObject<EntityRegainHealthEvent> {

	// base
	public ObjectPlayerHealthGain(Loadable<?> parent, String id) {
		super(parent, id, QObjectType.PLAYER_HEALTH_GAIN, EntityRegainHealthEvent.class);
		registerSetting(new SettingDouble("end_health", "20.0", false, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_ENDHEALTHLORE.getLines()));
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		progress.setGoal(getSettingDouble("end_health").getParsed(quest.getLeader().getPlayer()));
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress, EntityRegainHealthEvent event, Player player) {
		LocationSetting loc = getLoadSetting("location");
		if (loc.isValid(player, player.getLocation())) {
			progress.setCurrent(player.getHealth() + event.getAmount());
			return progress.isComplete() ? CallResult.COMPLETE : CallResult.PROGRESS;
		}
		return CallResult.NONE;
	}

}
