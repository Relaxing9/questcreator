package be.pyrrh4.questcreator.module.gui.v2;

import java.util.List;

import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.parseable.ContainerParseable;
import be.pyrrh4.pyrcore.lib.parseable.Parseable;
import be.pyrrh4.pyrcore.lib.parseable.container.CPItem;
import be.pyrrh4.pyrcore.lib.parseable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPStringList;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.util.parseable.primitive.PPQGuiItemType;

public class QGuiItem extends ContainerParseable {

	// base
	private PPQGuiItemType type = addComponent(new PPQGuiItemType("type", this, null, false, 0, EditorGUI.ICON_TECHNICAL, QCLocale.GUI_QUESTCREATOR_EDITOR_GUI_CONTENT_TYPELORE.getLines()));
	private CPItem item = addComponent(new CPItem("item", this, false, 1, EditorGUI.ICON_STRING, QCLocale.GUI_QUESTCREATOR_EDITOR_GUI_CONTENT_ITEMLORE.getLines()));
	private PPStringList commands = addComponent(new PPStringList("commands", this, null, true, 2, EditorGUI.ICON_STRING_LIST, QCLocale.GUI_QUESTCREATOR_EDITOR_GUI_CONTENT_COMMANDSLORE.getLines()));

	public QGuiItem(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, parent, "gui content item", mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPQGuiItemType getType() {
		return type;
	}

	public QGuiItemType getType(Player parser) {
		return type.getParsedValue(parser);
	}

	public CPItem getItem() {
		return item;
	}

	public PPStringList getCommands() {
		return commands;
	}

	public List<String> getCommands(Player parser) {
		return commands.getParsedValue(parser);
	}

	// clone
	protected QGuiItem() {
	}

	@Override
	public QGuiItem clone() {
		return (QGuiItem) super.clone();
	}

}
