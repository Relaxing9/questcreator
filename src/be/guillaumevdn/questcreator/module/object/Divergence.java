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

public class Divergence extends ContainerParseable {

	// base
	private PPString text = addComponent(new PPString("text", this, null, true, 0, EditorGUI.ICON_STRING_LIST, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_CHOICETEXTLORE.getLines()));
	private PPString redoText = addComponent(new PPString("redo_text", this, null, true, 1, EditorGUI.ICON_STRING_LIST, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_CHOICEREDOTEXTLORE.getLines()));
	private CPConditions conditions = addComponent(new CPConditions("conditions", this, false, false, 2, EditorGUI.ICON_CONDITION, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_CHOICECONDITIONSLORE.getLines()));
	private PPGoto goto_ = addComponent(new PPGoto("goto", this, null, true, 3, EditorGUI.ICON_GOTO, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_CHOICEGOTOLORE.getLines()));

	public Divergence(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, parent, "divergence choice", mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPString getText() {
		return text;
	}

	public String getText(Player parser) {
		return text.getParsedValue(parser);
	}

	public PPString getRedoText() {
		return redoText;
	}

	public String getRedoText(Player parser) {
		return redoText.getParsedValue(parser);
	}

	public PPGoto getGoto() {
		return goto_;
	}

	public Goto getGoto(Player parser) {
		return goto_.getParsedValue(parser);
	}

	public CPConditions getConditions() {
		return conditions;
	}

}
