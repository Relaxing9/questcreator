package be.pyrrh4.questcreator.model.activator.type;

import java.util.List;

import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.parseable.Parseable;
import be.pyrrh4.pyrcore.lib.parseable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPInteger;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.model.activator.Activator;
import be.pyrrh4.questcreator.model.activator.ActivatorType;
import be.pyrrh4.questcreator.model.util.StartCause;

public class ActivatorDaily extends Activator {

	// base
	private PPInteger hourOfDay = addComponent(new PPInteger("hour_of_day", this, "0", 0, 24, false, 1, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_HOUROFDAYLORE.getLines()));

	public ActivatorDaily(String id, Parseable parent, String typeName, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, ActivatorType.DAILY, Utils.asList(StartCause.AUTO_START, StartCause.COMMAND, StartCause.COMMAND_ADMIN, StartCause.PLUGIN), parent, typeName, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPInteger getHourOfDay() {
		return hourOfDay;
	}

	public Integer getHourOfDay(Player parser) {
		return hourOfDay.getParsedValue(parser);
	}

}
