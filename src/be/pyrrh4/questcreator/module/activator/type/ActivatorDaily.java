package be.pyrrh4.questcreator.module.activator.type;

import java.util.List;

import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.parseable.Parseable;
import be.pyrrh4.pyrcore.lib.parseable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPInteger;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.module.activator.Activator;
import be.pyrrh4.questcreator.module.activator.ActivatorType;

public class ActivatorDaily extends Activator {

	// base
	private PPInteger hourOfDay = addComponent(new PPInteger("hour_of_day", this, "0", 0, 24, false, 1, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_HOUROFDAYLORE.getLines()));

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
