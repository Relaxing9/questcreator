package com.guillaumevdn.questcreator.module.model;

import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.ContainerParseable;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPString;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPStringList;
import com.guillaumevdn.questcreator.QCEditorLocale;

public class RegModel extends ContainerParseable {

	// base
	private PPStringList activators = addComponent(new PPStringList("activators", this, null, true, 0, EditorGUI.ICON_STRING_LIST, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_REGISTEREDMODEL_ACTIVATORSLORE.getLines()));
	private PPString group = addComponent(new PPString("group", this, null, false, 1, EditorGUI.ICON_STRING, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_REGISTEREDMODEL_GROUPLORE.getLines()));

	public RegModel(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, parent, "registered quest model", mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPStringList getActivators() {
		return activators;
	}

	public List<String> getActivators(Player parser) {
		return activators.getParsedValue(parser);
	}

	public PPString getGroup() {
		return group;
	}

	public String getGroup(Player parser) {
		return group.getParsedValue(parser);
	}

	// clone
	protected RegModel() {
	}

	@Override
	public RegModel clone() {
		return (RegModel) super.clone();
	}

}
