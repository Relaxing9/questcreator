package com.guillaumevdn.questcreator.module.model;

import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.ContainerParseable;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPBoolean;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPString;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.module.object.QObject;
import com.guillaumevdn.questcreator.util.parseable.list.LPQObject;

/**
 * Represents the configuration and data of a quest branch
 */
public class Branch extends ContainerParseable {

	// base
	private PPString name = addComponent(new PPString("name", this, null, false, 0, EditorGUI.ICON_STRING, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_BRANCH_NAMELORE.getLines()));
	private PPBoolean startsDirectly = addComponent(new PPBoolean("starts_directly", this, "true", false, 1, EditorGUI.ICON_BOOLEAN, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_BRANCH_AUTOSTARTLORE.getLines()));
	private PPBoolean mandatory = addComponent(new PPBoolean("mandatory", this, "false", false, 2, EditorGUI.ICON_BOOLEAN, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_BRANCH_MANDATORYLORE.getLines()));
	private PPString startsAt = addComponent(new PPString("starts_at", this, null, true, 3, EditorGUI.ICON_STRING, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_BRANCH_STARTSATLORE.getLines()));
	private LPQObject objects = addComponent(new LPQObject("objects", this, true, 4, EditorGUI.ICON_OBJECT, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_BRANCH_OBJECTSLORE.getLines()));

	public Branch(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, parent, "quest branch", mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPString getName() {
		return name;
	}

	public String getName(Player parser) {
		return name.getParsedValue(parser);
	}

	public PPBoolean getStartsDirectly() {
		return startsDirectly;
	}

	public Boolean getStartsDirectly(Player parser) {
		return startsDirectly.getParsedValue(parser);
	}

	public PPBoolean getMandatory() {
		return mandatory;
	}

	public Boolean getMandatory(Player parser) {
		return mandatory.getParsedValue(parser);
	}

	public PPString getStartsAt() {
		return startsAt;
	}

	public String getStartsAt(Player parser) {
		return startsAt.getParsedValue(parser);
	}

	public LPQObject getObjects() {
		return objects;
	}

	public QObject getObject(String id) {
		return objects.getElement(id);
	}

}
