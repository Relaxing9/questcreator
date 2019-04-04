package be.guillaumevdn.questcreator.module.object.type.player;

import java.util.List;

import org.bukkit.entity.Player;

import be.guillaumevdn.questcreator.QCLocale;
import be.guillaumevdn.questcreator.data.Quest;
import be.guillaumevdn.questcreator.module.CallResult;
import be.guillaumevdn.questcreator.module.object.QObjectType;
import be.guillaumevdn.questcreator.module.object.TimerObject;
import be.guillaumevdn.questcreator.quest.BranchProgression;
import be.guillaumevdn.questcreator.quest.ObjectProgression;
import be.guillaumevdn.gcore.data.UserInfo;
import be.guillaumevdn.gcore.lib.material.Mat;
import be.guillaumevdn.gcore.lib.parseable.Parseable;
import be.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import be.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;

public class ObjectPlayerWait extends TimerObject {

	// base
	private PPInteger time = addComponent(new PPInteger("time", this, "1", 1, Integer.MAX_VALUE, false, 18, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_TIMELORE.getLines()));

	public ObjectPlayerWait(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.PLAYER_WAIT, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPInteger getTime() {
		return time;
	}

	public Integer getTime(Player parser) {
		return time.getParsedValue(parser);
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		progress.setGoal(getTime(quest.getLeader().toPlayer()));
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		// not everybody is in a valid zone
		Player leader = quest.getLeader().toPlayer();
		for (Player pl : UserInfo.getOnlinePlayers(quest.getUsers())) {
			if (!getLocation().isValid(pl, leader)) {
				return CallResult.NONE;
			}
		}
		// progress
		progress.alterCurrent(1D);
		return progress.isComplete() ? CallResult.COMPLETE : CallResult.PROGRESS;
	}

}
