package be.pyrrh4.questcreator.model.object;

import java.util.List;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;

import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.parseable.Parseable;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.model.util.CallResult;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

/**
 * Represents a quest object that reacts to a timer call (null event and player)
 */
public abstract class TimerObject extends QObject {

	// base
	public TimerObject(String id, QObjectType type, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, type, parent, mandatory, editorSlot, editorIcon, editorDescription);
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

	// clone
	protected TimerObject() {
		super();
	}

	@Override
	public TimerObject clone() {
		return (TimerObject) super.clone();
	}

}
