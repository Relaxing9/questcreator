package com.guillaumevdn.questcreator.module.condition.type;

import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.module.condition.Condition;
import com.guillaumevdn.questcreator.module.condition.ConditionType;
import com.guillaumevdn.questcreator.module.quest.Quest;
import com.guillaumevdn.questcreator.util.parseable.container.CPLocation;

public class ConditionLocation extends Condition {

	// base
	private CPLocation location = addComponent(new CPLocation("location", this, true, 16, EditorGUI.ICON_LOCATION, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_LOCATIONLORE.getLines()));

	public ConditionLocation(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, ConditionType.LOCATION, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public CPLocation getLocation() {
		return location;
	}

	// methods
	@Override
	public boolean isValid(Player player, Player parser, Quest quest) {
		return location.isValid(player, parser);
	}

	@Override
	public void take(Player player, Player parser, Quest quest) {
	}

}
