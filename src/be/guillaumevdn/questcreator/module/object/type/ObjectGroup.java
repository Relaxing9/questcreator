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
import be.guillaumevdn.gcore.lib.material.Mat;
import be.guillaumevdn.gcore.lib.parseable.Parseable;
import be.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import be.guillaumevdn.gcore.lib.parseable.primitive.PPBoolean;
import be.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;
import be.guillaumevdn.gcore.lib.parseable.primitive.PPStringList;
import be.guillaumevdn.gcore.lib.util.Utils;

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

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	public CallResult progress(Quest quest, BranchProgression activeBranch, ObjectProgression progress, Event rawEvent, Player player) {
		return CallResult.NONE;
	}

}
