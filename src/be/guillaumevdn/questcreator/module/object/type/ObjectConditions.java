package be.guillaumevdn.questcreator.module.object.type;

import java.util.List;

import org.bukkit.entity.Player;

import be.guillaumevdn.questcreator.QCLocale;
import be.guillaumevdn.questcreator.data.Quest;
import be.guillaumevdn.questcreator.module.CallResult;
import be.guillaumevdn.questcreator.module.Goto;
import be.guillaumevdn.questcreator.module.object.QObjectType;
import be.guillaumevdn.questcreator.module.object.TimerObject;
import be.guillaumevdn.questcreator.quest.BranchProgression;
import be.guillaumevdn.questcreator.quest.ObjectProgression;
import be.guillaumevdn.questcreator.util.parseable.container.CPConditions;
import be.guillaumevdn.questcreator.util.parseable.container.CPConditions.TakeContext;
import be.guillaumevdn.gcore.lib.material.Mat;
import be.guillaumevdn.gcore.lib.parseable.Parseable;
import be.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;

public class ObjectConditions extends TimerObject {

	// base
	private CPConditions conditions = addComponent(new CPConditions("conditions", this, true, false, 18, EditorGUI.ICON_CONDITION, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_CONDITIONSLORE.getLines()));

	public ObjectConditions(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.CONDITIONS, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public CPConditions getConditions() {
		return conditions;
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	public CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		// location setting
		Player leader = quest.getLeader().toPlayer();
		if (!getLocation().isValid(leader, leader)) {
			return CallResult.NONE;
		}
		// success
		if (conditions.isValid(quest, false)) {
			// take
			conditions.take(quest, TakeContext.AFTER_COMPLETION);
			// complete
			progress.setCurrent(1D);
			return CallResult.COMPLETE;
		}
		// fail
		else {
			Goto failGoto = conditions.getGotoIfNotValid(leader);
			if (failGoto != null && !failGoto.getType().equals(Goto.Type.NONE)) {
				activeBranch.getActiveObject().setCustomGoto(failGoto);
				progress.setCurrent(1D);
				return CallResult.COMPLETE;
			}
		}
		// no fail goto, so just wait until the conditions are completed
		return CallResult.NONE;
	}

}
