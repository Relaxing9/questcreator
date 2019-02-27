package be.pyrrh4.questcreator.model.object.type.player;

import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerBedLeaveEvent;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.loadable.setting.complex.LocationSetting;
import be.pyrrh4.questcreator.model.object.AbstractEventQuestObject;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectPlayerBedLeave extends AbstractEventQuestObject<PlayerBedLeaveEvent> {

	// base
	public ObjectPlayerBedLeave(Loadable<?> parent, String id) {
		super(parent, id, QObjectType.PLAYER_BED_LEAVE, PlayerBedLeaveEvent.class);
	}

	// progress
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress, PlayerBedLeaveEvent event, Player player) {
		LocationSetting loc = getLoadSetting("location");
		if (loc.isValid(player, event.getBed().getLocation())) {
			progress.setCurrent(1D);
			return CallResult.COMPLETE;
		}
		return CallResult.NONE;
	}

}
