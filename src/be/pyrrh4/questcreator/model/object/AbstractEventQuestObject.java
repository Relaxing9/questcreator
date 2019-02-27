package be.pyrrh4.questcreator.model.object;

import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;

import be.pyrrh4.pyrcore.data.PCUser;
import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingBoolean;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.loadable.setting.complex.LocationSetting;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

/**
 * Represents a quest object that reacts to an event call (non-null event and player, and event of specific type)
 */
public abstract class AbstractEventQuestObject<T extends Event> extends QObject {

	// base
	private Class<T> eventClass;

	public AbstractEventQuestObject(Loadable<?> parent, String id, QObjectType type, Class<T> eventClass) {
		this(parent, id, type, eventClass, LocationSetting.Need.OPTIONAL);
	}

	public AbstractEventQuestObject(Loadable<?> parent, String id, QObjectType type, Class<T> eventClass, LocationSetting.Need locationNeed) {
		super(parent, id, type, locationNeed);
		this.eventClass = eventClass;
		registerSetting(new SettingBoolean("cancel_event", "false", false, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_CANCELEVENTLORE.getLines()));
	}

	// methods
	public Class<T> getEventClass() {
		return eventClass;
	}

	// progress
	@Override
	public CallResult progress(Quest quest, BranchProgression activeBranch, ObjectProgression progress, Event rawEvent, Player player) {
		if (player != null && quest.isUser(new PCUser(player)) && Utils.instanceOf(rawEvent, eventClass)) {
			T event = (T) rawEvent;
			CallResult result = progressInner(quest, activeBranch, progress, event, player);
			if (result.isAtLeast(CallResult.PROGRESS) && getSettingBoolean("cancel_event").getParsed(player) && Utils.instanceOf(event, Cancellable.class)) {
				((Cancellable) event).setCancelled(true);
			}
			return result;
		}
		return CallResult.NONE;
	}

	// abstract
	/**
	 * Checks for progress. This method is called after the following checks have been performed : event is non-null and type corresponds, player is non-null and is in the quest
	 */
	protected abstract CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress, T event, Player player);

}
