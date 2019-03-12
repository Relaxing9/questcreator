package be.pyrrh4.questcreator.module.group;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.parseable.ContainerParseable;
import be.pyrrh4.pyrcore.lib.parseable.Parseable;
import be.pyrrh4.pyrcore.lib.parseable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPBoolean;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPInteger;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPString;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.module.model.RegModel;

public class Group extends ContainerParseable {

	// base
	private PPInteger maxConcurrent = addComponent(new PPInteger("max_concurrent", this, "1", 1, Integer.MAX_VALUE, false, 0, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_QUESTGROUP_MAXCONCURRENTLORE.getLines()));
	private PPBoolean executionOrder = addComponent(new PPBoolean("execution_order", this, "true", false, 1, EditorGUI.ICON_BOOLEAN, QCLocale.GUI_QUESTCREATOR_EDITOR_QUESTGROUP_EXECUTIONORDERLORE.getLines()));
	private PPString gui = addComponent(new PPString("gui", this, null, false, 2, EditorGUI.ICON_TECHNICAL, QCLocale.GUI_QUESTCREATOR_EDITOR_QUESTGROUP_GUILORE.getLines()));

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

	public PPString getGui() {
		return gui;
	}

	public String getGui(Player parser) {
		return gui.getParsedValue(parser);
	}

	public List<String> getQuests(Player parser) {
		List<String> quests = new ArrayList<String>();
		for (RegModel model : QuestCreator.inst().getModuleManager().getModelRegistration().values()) {
			if (model.getGroup(parser).equals(getId())) {
				quests.add(model.getId());
			}
		}
		return quests;
	}

	// clone
	protected Group() {
	}

	@Override
	public Group clone() {
		return (Group) super.clone();
	}

}
