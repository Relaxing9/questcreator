package be.pyrrh4.questcreator.module.gui;

import java.util.List;

import be.pyrrh4.pyrcore.lib.gui.ItemData;

public class QcGUIItem {

	private String id;
	private ItemData item;
	private int priority;
	private String link, quest;
	private List<String> questGroup, commands;

	public QcGUIItem(String id, ItemData item) {
		this(id, item, 0, null, null, null, null);
	}

	public QcGUIItem(String id, ItemData item, int priority, String link, String quest, List<String> questGroup, List<String> commands) {
		this.id = id;
		this.item = item;
		this.priority = priority;
		this.link = link;
		this.quest = quest;
		this.questGroup = questGroup;
		this.commands = commands;
	}

	public String getId() {
		return id;
	}

	public ItemData getItemData() {
		return item;
	}

	public int getPriority() {
		return priority;
	}

	public String getLink() {
		return link;
	}

	public String getQuest() {
		return quest;
	}

	public List<String> getQuestGroup() {
		return questGroup;
	}

	public List<String> getCommands() {
		return commands;
	}

	@Override
	public String toString() {
		return id;
	}

}
