package com.guillaumevdn.questcreator.module;

public class Cooldown {

	// base
	private Type type;
	private String setting;

	public Cooldown(Type type) {
		this(type, "0");
	}

	public Cooldown(Type type, String setting) {
		this.type = type;
		this.setting = setting;
	}

	// get
	public Type getType() {
		return type;
	}

	public void setType(Type type) {
		this.type = type;
	}

	public String getSetting() {
		return setting;
	}

	public void setSetting(String setting) {
		this.setting = setting;
	}

	// type
	public static enum Type {

		DISABLED(false),
		ENABLED(true),
		ENABLED_SUCCESS(true),
		ENABLED_FAIL(true);

		private boolean setting;

		private Type(boolean setting) {
			this.setting = setting;
		}

		public boolean requireSetting() {
			return setting;
		}

	}

}
