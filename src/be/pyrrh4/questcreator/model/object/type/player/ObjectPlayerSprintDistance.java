package be.pyrrh4.questcreator.model.object.type.player;

import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerMoveEvent;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingDouble;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.loadable.setting.complex.LocationSetting;
import be.pyrrh4.questcreator.model.object.AbstractEventQuestObject;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectPlayerSprintDistance extends AbstractEventQuestObject<PlayerMoveEvent> {

	// base
	public ObjectPlayerSprintDistance(Loadable<?> parent, String id) {
		super(parent, id, QObjectType.PLAYER_WALK_DISTANCE, PlayerMoveEvent.class);
		registerSetting(new SettingDouble("distance", "1.0", false, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_SPRINTDISTANCELORE.getLines()));
	}

	// get
	public Double getDistance(Player parsing) {
		return getSettingDouble("distance").getParsed(parsing);
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		progress.setGoal(getDistance(quest.getLeader().getPlayer()));
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress, PlayerMoveEvent event, Player player) {
		LocationSetting loc = getLoadSetting("location");
		if (player.isSprinting() && loc.isValid(player, event.getFrom())) {
			double distance = Utils.distance(event.getFrom(), event.getTo());
			if (distance > 0D) {
				progress.alterCurrent(distance);
				return progress.isComplete() ? CallResult.COMPLETE : CallResult.PROGRESS;
			}
		}
		return CallResult.NONE;
	}

}
