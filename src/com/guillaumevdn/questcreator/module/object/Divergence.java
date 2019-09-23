package com.guillaumevdn.questcreator.module.object;

import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.ContainerParseable;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPStringList;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.module.Goto;
import com.guillaumevdn.questcreator.util.parseable.container.CPConditions;
import com.guillaumevdn.questcreator.util.parseable.primitive.PPGoto;

public class Divergence extends ContainerParseable {

	// base
	private PPStringList text = addComponent(new PPStringList("text", this, null, true, 0, EditorGUI.ICON_STRING_LIST, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_CHOICETEXTLORE.getLines()));
	private PPStringList redoText = addComponent(new PPStringList("redo_text", this, null, false, 1, EditorGUI.ICON_STRING_LIST, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_CHOICEREDOTEXTLORE.getLines()));
	private CPConditions conditions = addComponent(new CPConditions("conditions", this, false, false, 2, EditorGUI.ICON_CONDITION, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_CHOICECONDITIONSLORE.getLines()));
	private PPGoto goto_ = addComponent(new PPGoto("goto", this, null, true, 3, EditorGUI.ICON_GOTO, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_CHOICEGOTOLORE.getLines()));

	public Divergence(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, parent, "divergence choice", mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPStringList getText() {
		return text;
	}

	public List<String> getText(Player parser) {
		return text.getParsedValue(parser);
	}

	public PPStringList getRedoText() {
		return redoText;
	}

	public List<String> getRedoText(Player parser) {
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
