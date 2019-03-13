package be.pyrrh4.questcreator.module.gui;

import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.lib.gui.ClickeableItem;
import be.pyrrh4.pyrcore.lib.gui.ItemData;
import be.pyrrh4.questcreator.module.model.Model;

public class QClickeableItem extends ClickeableItem {

	// base
	private Player parser;
	private Model model;
	private Type type;

	public QClickeableItem(Player parser, Model model, Type type, ItemData item) {
		super(item);
		this.parser = parser;
		this.model = model;
		this.type = type;
	}

	// get
	public Player getParser() {
		return parser;
	}

	public Model getModel() {
		return model;
	}

	public Type getType() {
		return type;
	}

	// type
	public static enum Type {

		GUI,
		QUEST_PROGRESS,
		QUEST_AVAILABLE,
		QUEST_COOLDOWN,
		QUEST_UNAVAILABLE,
		QUEST_COMPLETED;

	}

}
