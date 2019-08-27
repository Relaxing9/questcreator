package com.guillaumevdn.questcreator.module.object.type;

import java.util.List;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;

import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.module.BranchProgressAttemptResult;
import com.guillaumevdn.questcreator.module.object.QObject;
import com.guillaumevdn.questcreator.module.object.QObjectType;
import com.guillaumevdn.questcreator.module.quest.ActiveBranch;
import com.guillaumevdn.questcreator.module.quest.ObjectProgression;
import com.guillaumevdn.questcreator.module.quest.Quest;
import com.guillaumevdn.questcreator.util.parseable.list.LPDivergencePhysical;

public class ObjectDivergePhysical extends QObject {

	// base
	private LPDivergencePhysical choices = addComponent(new LPDivergencePhysical("choices", this, true, SETTINGS_SLOT_START, EditorGUI.ICON_CHOICE, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_DIVERGENCESPHYSICALLORE.getLines()));

	public ObjectDivergePhysical(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.DIVERGE_PHYSICAL, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public LPDivergencePhysical getChoices() {
		return choices;
	}

	// methods
	@Override
	public void initialize(Quest quest, ActiveBranch activeBranch, ObjectProgression progress) {
	}

	@Override
	public BranchProgressAttemptResult progressAttempt(Quest quest, ActiveBranch activeBranch, ObjectProgression progress, Event rawEvent, Player player, boolean playerChecks) {
		return BranchProgressAttemptResult.NONE;
	}

}
