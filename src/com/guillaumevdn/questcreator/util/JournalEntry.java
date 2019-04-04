package com.guillaumevdn.questcreator.util;

public class JournalEntry {

	// base
	private String id, title, detail;

	public JournalEntry(String id, String title, String detail) {
		this.id = id;
		this.title = title;
		this.detail = detail;
	}

	// methods
	public String getId() {
		return id;
	}

	public String getTitle() {
		return title;
	}

	public String getDetail() {
		return detail;
	}

}
