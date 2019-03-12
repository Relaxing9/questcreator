package be.pyrrh4.questcreator.module.model;

import java.util.List;

import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.parseable.ContainerParseable;
import be.pyrrh4.pyrcore.lib.parseable.Parseable;
import be.pyrrh4.pyrcore.lib.parseable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPBoolean;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPString;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.module.object.QObject;
import be.pyrrh4.questcreator.util.parseable.list.LPQObject;

/**
 * Represents the configuration and data of a quest branch
 */
public class Branch extends ContainerParseable {

	// base
	// FIXME v5 : rename settings
	private PPString name = addComponent(new PPString("name", this, null, false, 0, EditorGUI.ICON_STRING, QCLocale.GUI_QUESTCREATOR_EDITOR_BRANCH_NAMELORE.getLines()));
	private PPBoolean autoStart = addComponent(new PPBoolean("auto_start", this, "false", false, 1, EditorGUI.ICON_BOOLEAN, QCLocale.GUI_QUESTCREATOR_EDITOR_BRANCH_AUTOSTARTLORE.getLines()));
	private PPBoolean mandatory = addComponent(new PPBoolean("mandatory", this, "false", false, 2, EditorGUI.ICON_BOOLEAN, QCLocale.GUI_QUESTCREATOR_EDITOR_BRANCH_MANDATORYLORE.getLines()));
	private PPString startsAt = addComponent(new PPString("starts_at", this, null, true, 3, EditorGUI.ICON_STRING, QCLocale.GUI_QUESTCREATOR_EDITOR_BRANCH_STARTSATLORE.getLines()));
	private LPQObject objects = addComponent(new LPQObject("objects", this, true, 4, EditorGUI.ICON_OBJECT, QCLocale.GUI_QUESTCREATOR_EDITOR_BRANCH_OBJECTSLORE.getLines()));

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

	public PPBoolean getAutoStart() {
		return autoStart;
	}

	public Boolean getAutoStart(Player parser) {
		return autoStart.getParsedValue(parser);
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
