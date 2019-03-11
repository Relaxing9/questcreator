package be.pyrrh4.questcreator.model.registration;

import java.util.List;

import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.parseable.ContainerParseable;
import be.pyrrh4.pyrcore.lib.parseable.Parseable;
import be.pyrrh4.pyrcore.lib.parseable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPBoolean;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPInteger;
import be.pyrrh4.questcreator.QCLocale;

public class Group extends ContainerParseable {

	// base
	private PPInteger maxConcurrent = addComponent(new PPInteger("max_concurrent", this, "1", 1, Integer.MAX_VALUE, false, 0, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_QUESTGROUP_MAXCONCURRENTLORE.getLines()));
	private PPBoolean executionOrder = addComponent(new PPBoolean("execution_order", this, "true", false, 1, EditorGUI.ICON_BOOLEAN, QCLocale.GUI_QUESTCREATOR_EDITOR_QUESTGROUP_EXECUTIONORDERLORE.getLines()));

	public Group(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, parent, "quest group", mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPInteger getMaxConcurrent() {
		return maxConcurrent;
	}

	public Integer getMaxConcurrent(Player parser) {
		return maxConcurrent.getParsedValue(parser);
	}

	public PPBoolean getExecutionOrder() {
		return executionOrder;
	}

	public Boolean getExecutionOrder(Player parser) {
		return executionOrder.getParsedValue(parser);
	}

	// clone
	protected Group() {
	}

	@Override
	public Group clone() {
		return (Group) super.clone();
	}

}
