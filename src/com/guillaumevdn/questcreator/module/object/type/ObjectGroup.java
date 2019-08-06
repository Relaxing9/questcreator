package com.guillaumevdn.questcreator.module.object.type;

import java.util.List;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;

import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPBoolean;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPStringList;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.module.BranchProgressAttemptResult;
import com.guillaumevdn.questcreator.module.object.QObject;
import com.guillaumevdn.questcreator.module.object.QObjectType;
import com.guillaumevdn.questcreator.module.quest.ActiveBranch;
import com.guillaumevdn.questcreator.module.quest.ObjectProgression;
import com.guillaumevdn.questcreator.module.quest.Quest;

public class ObjectGroup extends QObject {

	// base
	private PPInteger objectsRequired = addComponent(new PPInteger("objects_required", this, "9999", 1, Integer.MAX_VALUE, false, SETTINGS_SLOT_START, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_GROUPREQUIREDOBJECTSLORE.getLines()));
	private PPStringList groupObjects = addComponent(new PPStringList("group_objects", this, Utils.emptyList(), true, SETTINGS_SLOT_START + 1, EditorGUI.ICON_STRING_LIST, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_GROUPOBJECTSLORE.getLines()));
	private PPBoolean executionOrder = addComponent(new PPBoolean("execution_order", this, "false", false, SETTINGS_SLOT_START + 2, EditorGUI.ICON_BOOLEAN, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_EXECUTIONORDERLORE.getLines()));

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
	public void initialize(Quest quest, ActiveBranch activeBranch, ObjectProgression progress) {
	}

	@Override
	public BranchProgressAttemptResult progressAttempt(Quest quest, ActiveBranch activeBranch, ObjectProgression progress, Event rawEvent, Player player, boolean playerChecks) {
		return BranchProgressAttemptResult.NONE;
	}

}
