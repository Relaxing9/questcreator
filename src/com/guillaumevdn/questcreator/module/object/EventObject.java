package com.guillaumevdn.questcreator.module.object;

import java.util.List;

import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;

import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPBoolean;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.data.Quest;
import com.guillaumevdn.questcreator.module.CallResult;
import com.guillaumevdn.questcreator.module.QuestUserRole;
import com.guillaumevdn.questcreator.quest.BranchProgression;
import com.guillaumevdn.questcreator.quest.ObjectProgression;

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
			// restricted role
			Player leader = quest.getLeader().toPlayer();
			QuestUserRole restrictedRole = getOnlyForRole(leader);
			if (restrictedRole != null) {
				if (restrictedRole.equals(QuestUserRole.LEADER)) {// leader only
					if (!player.equals(leader)) {// it's a coop player, can't
						return CallResult.NONE;
					}
				} else if (restrictedRole.equals(QuestUserRole.PLAYER)) {// coop only
					if (player.equals(leader)) {// it's the leader, can't
						return CallResult.NONE;
					}
				}
			}
			// progress
			T event = (T) rawEvent;
			CallResult result = progressInner(quest, activeBranch, progress, event, player);
			// cancel event eventually
			if (result.isAtLeast(CallResult.PROGRESS) && Utils.instanceOf(event, Cancellable.class) && getCancelEvent(quest.getLeader().toPlayer())) {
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
