package be.guillaumevdn.questcreator.module.object.type;

import java.util.List;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;

import be.guillaumevdn.questcreator.QCLocale;
import be.guillaumevdn.questcreator.data.Quest;
import be.guillaumevdn.questcreator.module.CallResult;
import be.guillaumevdn.questcreator.module.object.QObject;
import be.guillaumevdn.questcreator.module.object.QObjectType;
import be.guillaumevdn.questcreator.quest.BranchProgression;
import be.guillaumevdn.questcreator.quest.ObjectProgression;
import be.guillaumevdn.questcreator.util.parseable.list.LPDivergencePhysical;
import be.guillaumevdn.gcore.lib.material.Mat;
import be.guillaumevdn.gcore.lib.parseable.Parseable;
import be.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;

public class ObjectDivergePhysical extends QObject {

	// base
	private LPDivergencePhysical choices = addComponent(new LPDivergencePhysical("choices", this, true, 18, EditorGUI.ICON_CHOICE, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_DIVERGENCESPHYSICALLORE.getLines()));

	public ObjectDivergePhysical(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.DIVERGE_PHYSICAL, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public LPDivergencePhysical getChoices() {
		return choices;
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	public CallResult progress(Quest quest, BranchProgression activeBranch, ObjectProgression progress, Event rawEvent, Player player) {
		return CallResult.NONE;
	}

}
