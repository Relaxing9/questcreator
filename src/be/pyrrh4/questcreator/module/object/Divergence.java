package be.pyrrh4.questcreator.module.object;

import java.util.List;

import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.parseable.ContainerParseable;
import be.pyrrh4.pyrcore.lib.parseable.Parseable;
import be.pyrrh4.pyrcore.lib.parseable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPEnum;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPString;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.module.Goto;
import be.pyrrh4.questcreator.module.object.type.ObjectConditions;
import be.pyrrh4.questcreator.util.parseable.list.LPCondition;
import be.pyrrh4.questcreator.util.parseable.primitive.PPGoto;

public class Divergence extends ContainerParseable {

	// FIXME v5 : allow physical actions (PLAYER objects)

	// base
	private PPString text = addComponent(new PPString("text", this, null, true, 0, EditorGUI.ICON_STRING_LIST, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_CHOICETEXTLORE.getLines()));
	private PPString redoText = addComponent(new PPString("redo_text", this, null, true, 1, EditorGUI.ICON_STRING_LIST, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_CHOICEREDOTEXTLORE.getLines()));
	private PPGoto goto_ = addComponent(new PPGoto("goto", this, null, true, 2, EditorGUI.ICON_GOTO, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_CHOICEGOTOLORE.getLines()));
	private PPEnum<ObjectConditions.Type> conditionsType = addComponent(new PPEnum<ObjectConditions.Type>("conditions_type", this, "ALL_CORRECT", ObjectConditions.Type.class, "conditions type", false, 3, EditorGUI.ICON_ENUM, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_CONDITIONSTYPELORE.getLines()));
	private LPCondition conditions = addComponent(new LPCondition("conditions", this, false, 4, EditorGUI.ICON_CONDITION, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_CHOICECONDITIONSLORE.getLines()));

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

	public PPEnum<ObjectConditions.Type> getConditionsType() {
		return conditionsType;
	}

	public ObjectConditions.Type getConditionsType(Player parser) {
		return conditionsType.getParsedValue(parser);
	}

	public LPCondition getConditions() {
		return conditions;
	}

}
