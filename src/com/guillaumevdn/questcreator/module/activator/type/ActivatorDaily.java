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

public class ActivatorDaily extends Activator {

	// base
	private PPInteger hourOfDay = addComponent(new PPInteger("hour_of_day", this, "0", 0, 24, false, 1, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_HOUROFDAYLORE.getLines()));

	public ActivatorDaily(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, ActivatorType.DAILY, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPInteger getHourOfDay() {
		return hourOfDay;
	}

	public Integer getHourOfDay(Player parser) {
		return hourOfDay.getParsedValue(parser);
	}

}
