package be.pyrrh4.questcreator.model.object.type.player;

import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerBedEnterEvent;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.loadable.setting.complex.LocationSetting;
import be.pyrrh4.questcreator.model.object.AbstractEventQuestObject;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectPlayerBedEnter extends AbstractEventQuestObject<PlayerBedEnterEvent> {

	// base
	public ObjectPlayerBedEnter(Loadable<?> parent, String id) {
		super(parent, id, QObjectType.PLAYER_BED_ENTER, PlayerBedEnterEvent.class);
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress, PlayerBedEnterEvent event, Player player) {
		LocationSetting loc = getLoadSetting("location");
		if (loc.isValid(player, event.getBed().getLocation())) {
			progress.setCurrent(1D);
			return CallResult.COMPLETE;
		}
		return CallResult.NONE;
	}

}
