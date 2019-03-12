package be.pyrrh4.questcreator.module.gui;

import java.util.List;

public class QcGUISettings {

	private String id, name;
	private int size;
	private List<QcGUIItem> content;

	public QcGUISettings(String id, String name, int size, List<QcGUIItem> content) {
		this.id = id;
		this.name = name;
		this.size = size;
		this.content = content;
	}

	public String getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public int getSize() {
		return size;
	}

	public List<QcGUIItem> getContent() {
		return content;
	}

}
