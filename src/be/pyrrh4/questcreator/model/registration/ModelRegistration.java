package be.pyrrh4.questcreator.model.registration;

import java.util.List;

import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.parseable.ContainerParseable;
import be.pyrrh4.pyrcore.lib.parseable.Parseable;
import be.pyrrh4.pyrcore.lib.parseable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPString;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPStringList;
import be.pyrrh4.questcreator.QCLocale;

public class ModelRegistration extends ContainerParseable {

	// base
	private PPStringList activators = addComponent(new PPStringList("activators", this, null, true, 0, EditorGUI.ICON_STRING_LIST, QCLocale.GUI_QUESTCREATOR_EDITOR_REGISTEREDMODEL_ACTIVATORSLORE.getLines()));
	private PPString group = addComponent(new PPString("group", this, null, false, 1, EditorGUI.ICON_STRING, QCLocale.GUI_QUESTCREATOR_EDITOR_REGISTEREDMODEL_GROUPLORE.getLines()));

	public ModelRegistration(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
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
	protected ModelRegistration() {
	}

	@Override
	public ModelRegistration clone() {
		return (ModelRegistration) super.clone();
	}

}
