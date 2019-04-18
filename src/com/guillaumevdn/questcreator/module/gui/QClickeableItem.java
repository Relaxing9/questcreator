package com.guillaumevdn.questcreator.module.gui;

import org.bukkit.entity.Player;

import com.guillaumevdn.questcreator.module.model.Model;

import com.guillaumevdn.gcore.lib.gui.ClickeableItem;
import com.guillaumevdn.gcore.lib.gui.ItemData;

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
		QUEST_COMPLETED,
		NONE;

	}

}
