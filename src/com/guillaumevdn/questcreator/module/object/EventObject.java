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
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.module.BranchProgressAttemptResult;
import com.guillaumevdn.questcreator.module.QuestUserRole;
import com.guillaumevdn.questcreator.module.quest.ActiveBranch;
import com.guillaumevdn.questcreator.module.quest.ObjectProgression;
import com.guillaumevdn.questcreator.module.quest.Quest;

/**
 * Represents a quest object that reacts to an event call (non-null event and player, and event of specific type)
 */
public abstract class EventObject<T extends Event> extends QObject {

	// base
	private Class<T> eventClass;
	private PPBoolean cancelEvent = addComponent(new PPBoolean("cancel_event", this, "false", false, 16, EditorGUI.ICON_BOOLEAN, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_CANCELEVENTLORE.getLines()));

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
	public BranchProgressAttemptResult progressAttempt(Quest quest, ActiveBranch activeBranch, ObjectProgression progress, Event rawEvent, Player player, boolean playerChecks) {
		// event check
		if (!Utils.instanceOf(rawEvent, eventClass)) {
			return BranchProgressAttemptResult.NONE;
		}
		// player checks
		if (playerChecks && player != null) {
			// not in quest
			if (!quest.isUser(new UserInfo(player))) {
				return BranchProgressAttemptResult.NONE;
			}
			// not the individual player
			if (activeBranch.getIndividual() != null) {
				if (!activeBranch.getIndividual().equals(new UserInfo(player))) {
					return BranchProgressAttemptResult.NONE;
				}
			}
			// restricted role (only if it's a general branch)
			else {
				Player leader = quest.getLeader().toPlayer();
				QuestUserRole restrictedRole = getOnlyForRole(leader);
				if (restrictedRole != null) {
					if (restrictedRole.equals(QuestUserRole.LEADER)) {// leader only
						if (!player.equals(leader)) {// it's a coop player, can't
							return BranchProgressAttemptResult.NONE;
						}
					} else if (restrictedRole.equals(QuestUserRole.PLAYER)) {// coop only
						if (player.equals(leader)) {// it's the leader, can't
							return BranchProgressAttemptResult.NONE;
						}
					}
				}
			}
		}
		// progress chance
		T event = (T) rawEvent;
		Integer progressChance = getProgressChance(quest.getLeader().toPlayer());
		if (progressChance != null && progressChance >= 0 && progressChance < 100 && Utils.random(0, 99) >= progressChance) {
			// eventually cancel event
			if (Utils.instanceOf(event, Cancellable.class) && getProgressChanceFailCancelEvent(quest.getLeader().toPlayer())) {
				((Cancellable) event).setCancelled(true);
			}
			// return none
			return BranchProgressAttemptResult.NONE;
		}
		// progress
		BranchProgressAttemptResult result = progressAttempt(quest, activeBranch, progress, event, player);
		// eventually cancel event
		if (result.isAtLeast(BranchProgressAttemptResult.PROGRESS) && Utils.instanceOf(event, Cancellable.class) && getCancelEvent(quest.getLeader().toPlayer())) {
			((Cancellable) event).setCancelled(true);
		}
		return result;
	}

	// abstract
	/**
	 * Checks for progress and eventually progress the quest
	 * <br>This method is usually called after {@link #progressAttempt(Quest, ActiveBranch, ObjectProgression, Event, Player, boolean)} - event type check was done, and potentially the player check type
	 */
	public abstract BranchProgressAttemptResult progressAttempt(Quest quest, ActiveBranch activeBranch, ObjectProgression progress, T event, Player player);

	// clone
	protected EventObject() {
		super();
	}

	@Override
	public EventObject clone() {
		return (EventObject) super.clone();
	}

}
