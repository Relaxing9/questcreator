package be.pyrrh4.questcreator.module.object.type;

import java.util.List;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;

import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.parseable.Parseable;
import be.pyrrh4.pyrcore.lib.parseable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPBoolean;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPInteger;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPStringList;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.module.CallResult;
import be.pyrrh4.questcreator.module.Goto;
import be.pyrrh4.questcreator.module.object.QObject;
import be.pyrrh4.questcreator.module.object.QObjectType;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectGroup extends QObject {

	// base
	private PPInteger objectsRequired = addComponent(new PPInteger("objects_required", this, "9999", 1, Integer.MAX_VALUE, false, 18, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_GROUPREQUIREDOBJECTSLORE.getLines()));
	private PPStringList groupObjects = addComponent(new PPStringList("group_objects", this, Utils.emptyList(), true, 19, EditorGUI.ICON_STRING_LIST, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_GROUPOBJECTSLORE.getLines()));
	private PPBoolean executionOrder = addComponent(new PPBoolean("execution_order", this, "false", false, 20, EditorGUI.ICON_BOOLEAN, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_EXECUTIONORDERLORE.getLines()));

	public ObjectGroup(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.GROUP, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPInteger getObjectsRequired() {
		return objectsRequired;
	}

	public Integer getObjectsRequired(Player parser) {
		return objectsRequired.getParsedValue(parser);
	}

	public PPStringList getGroupObjects() {
		return groupObjects;
	}

	public List<String> getGroupObjects(Player parser) {
		return groupObjects.getParsedValue(parser);
	}

	public PPBoolean getExecutionOrder() {
		return executionOrder;
	}

	public Boolean getExecutionOrder(Player parser) {
		return executionOrder.getParsedValue(parser);
	}

	// base : custom goto
	private transient Goto customGoto = null;
	public Goto getCustomGoto() {
		return customGoto;
	}
	public void setCustomGoto(Goto customGoto) {
		this.customGoto = customGoto;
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
