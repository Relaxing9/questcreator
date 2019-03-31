package be.pyrrh4.questcreator.module.object;

import java.util.List;

import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;

import be.pyrrh4.pyrcore.data.UserInfo;
import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.parseable.Parseable;
import be.pyrrh4.pyrcore.lib.parseable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPBoolean;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.module.CallResult;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

/**
 * Represents a quest object that reacts to an event call (non-null event and player, and event of specific type)
 */
public abstract class EventObject<T extends Event> extends QObject {

	// base
	private Class<T> eventClass;
	private PPBoolean cancelEvent = addComponent(new PPBoolean("cancel_event", this, "false", false, getLocation() != null ? 14 : 13, EditorGUI.ICON_BOOLEAN, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_CANCELEVENTLORE.getLines()));

	public EventObject(String id, QObjectType type, Class<T> eventClass, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, type, parent, mandatory, editorSlot, editorIcon, editorDescription);
		this.eventClass = eventClass;
	}

	// methods
	public Class<T> getEventClass() {
		return eventClass;
	}

	public PPBoolean getCancelEvent() {
		return cancelEvent;
	}

	public Boolean getCancelEvent(Player parser) {
		return cancelEvent.getParsedValue(parser);
	}

	// progress
	@Override
	public CallResult progress(Quest quest, BranchProgression activeBranch, ObjectProgression progress, Event rawEvent, Player player) {
		// quest player and correct event
		if (player != null && quest.isUser(new UserInfo(player)) && Utils.instanceOf(rawEvent, eventClass)) {
			// leader only
			Player leader = quest.getLeader().getPlayer();
			if (getForLeaderOnly(leader) && !player.equals(leader)) {
				return CallResult.NONE;
			}
			// progress
			T event = (T) rawEvent;
			CallResult result = progressInner(quest, activeBranch, progress, event, player);
			// cancel event eventually
			if (result.isAtLeast(CallResult.PROGRESS) && Utils.instanceOf(event, Cancellable.class) && getCancelEvent(quest.getLeader().getPlayer())) {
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

	// clone
	protected EventObject() {
		super();
	}

	@Override
	public EventObject clone() {
		return (EventObject) super.clone();
	}

}
