package be.pyrrh4.questcreator.module.object.type;

import java.util.List;

import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.parseable.Parseable;
import be.pyrrh4.pyrcore.lib.parseable.editor.EditorGUI;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.module.CallResult;
import be.pyrrh4.questcreator.module.Goto;
import be.pyrrh4.questcreator.module.object.QObjectType;
import be.pyrrh4.questcreator.module.object.TimerObject;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;
import be.pyrrh4.questcreator.util.parseable.container.CPConditions;
import be.pyrrh4.questcreator.util.parseable.container.CPConditions.TakeContext;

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
		Player leader = quest.getLeader().getPlayer();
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
