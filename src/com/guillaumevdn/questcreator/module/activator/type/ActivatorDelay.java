package com.guillaumevdn.questcreator.module.activator.type;

import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.module.activator.Activator;
import com.guillaumevdn.questcreator.module.activator.ActivatorType;

public class ActivatorDelay extends Activator {

	// base
	private PPInteger delay = addComponent(new PPInteger("delay", this, "10000", 0, Integer.MAX_VALUE, false, 1, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_DELAYLORE.getLines()));

	public ActivatorDelay(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, ActivatorType.DELAY, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPInteger getDelay() {
		return delay;
	}

	public Integer getDelay(Player parser) {
		return delay.getParsedValue(parser);
	}

}
