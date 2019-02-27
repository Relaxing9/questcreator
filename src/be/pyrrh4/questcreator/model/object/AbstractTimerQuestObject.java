package be.pyrrh4.questcreator.model.object;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.loadable.setting.complex.LocationSetting;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

/**
 * Represents a quest object that reacts to a timer call (null event and player)
 */
public abstract class AbstractTimerQuestObject extends QObject {

	// base
	public AbstractTimerQuestObject(Loadable<?> parent, String id, QObjectType type) {
		this(parent, id, type, LocationSetting.Need.OPTIONAL);
	}

	public AbstractTimerQuestObject(Loadable<?> parent, String id, QObjectType type, LocationSetting.Need locationNeed) {
		super(parent, id, type, locationNeed);
	}

	// progress
	@Override
	public CallResult progress(Quest quest, BranchProgression activeBranch, ObjectProgression progress, Event rawEvent, Player player) {
		if (rawEvent == null && player == null) {
			return progressInner(quest, activeBranch, progress);
		}
		return CallResult.NONE;
	}

	// abstract
	/**
	 * Checks for progress.
	 */
	protected abstract CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress);

}
