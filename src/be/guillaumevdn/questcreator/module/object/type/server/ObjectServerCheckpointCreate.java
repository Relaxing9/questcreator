package be.guillaumevdn.questcreator.module.object.type.server;

import java.util.List;

import org.bukkit.entity.Player;

import be.guillaumevdn.questcreator.QCLocale;
import be.guillaumevdn.questcreator.QuestCreator;
import be.guillaumevdn.questcreator.data.Quest;
import be.guillaumevdn.questcreator.module.CallResult;
import be.guillaumevdn.questcreator.module.Goto;
import be.guillaumevdn.questcreator.module.object.QObjectType;
import be.guillaumevdn.questcreator.module.object.TimerObject;
import be.guillaumevdn.questcreator.quest.BranchProgression;
import be.guillaumevdn.questcreator.quest.ObjectProgression;
import be.guillaumevdn.questcreator.util.parseable.primitive.PPGoto;
import be.guillaumevdn.gcore.lib.material.Mat;
import be.guillaumevdn.gcore.lib.parseable.Parseable;
import be.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;

public class ObjectServerCheckpointCreate extends TimerObject {

	// base
	private PPGoto restartGoto = addComponent(new PPGoto("restart_goto", this, null, true, 18, EditorGUI.ICON_GOTO, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_RESTARTGOTOLORE.getLines()));

	public ObjectServerCheckpointCreate(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.SERVER_CHECKPOINT_CREATE, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPGoto getRestartGoto() {
		return restartGoto;
	}

	public Goto getRestartGoto(Player parser) {
		return restartGoto.getParsedValue(parser);
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		// set checkpoing
		activeBranch.setLatestCheckpointId(this.getId());
		// log
		QuestCreator.inst().advancedDebug("Set latest checkpoint to object " + this.getId() + " for branch " + activeBranch.getBranchId() + " in quest " + quest.getModel().getId() + " (leader " + quest.getLeader().toPlayer().getName() + ")");
		// return
		progress.setCurrent(1D);
		return CallResult.COMPLETE;
	}

}
