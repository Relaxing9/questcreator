package be.guillaumevdn.questcreator.module.object;

import java.util.List;

import org.bukkit.entity.Player;

import be.guillaumevdn.questcreator.QCLocale;
import be.guillaumevdn.questcreator.module.Goto;
import be.guillaumevdn.questcreator.util.parseable.container.CPConditions;
import be.guillaumevdn.questcreator.util.parseable.primitive.PPGoto;
import be.guillaumevdn.gcore.lib.material.Mat;
import be.guillaumevdn.gcore.lib.parseable.ContainerParseable;
import be.guillaumevdn.gcore.lib.parseable.Parseable;
import be.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import be.guillaumevdn.gcore.lib.parseable.primitive.PPString;

public class DivergencePhysical extends ContainerParseable {

	// base
	private PPString object = addComponent(new PPString("object", this, null, true, 0, EditorGUI.ICON_OBJECT, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_PHYSICALCHOICEOBJECTLORE.getLines()));
	private CPConditions conditions = addComponent(new CPConditions("conditions", this, false, false, 1, EditorGUI.ICON_CONDITION, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_PHYSICALCHOICECONDITIONSLORE.getLines()));
	private PPGoto goto_ = addComponent(new PPGoto("goto", this, null, true, 2, EditorGUI.ICON_GOTO, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_PHYSICALCHOICEGOTOLORE.getLines()));

	public DivergencePhysical(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, parent, "physical divergence choice", mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPString getObject() {
		return object;
	}

	public String getObject(Player parser) {
		return object.getParsedValue(parser);
	}

	public CPConditions getConditions() {
		return conditions;
	}

	public PPGoto getGoto() {
		return goto_;
	}

	public Goto getGoto(Player parser) {
		return goto_.getParsedValue(parser);
	}

}
