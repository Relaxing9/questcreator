package com.guillaumevdn.questcreator.module;

import com.guillaumevdn.gcore.lib.util.Pair;
import com.guillaumevdn.gcore.lib.util.Utils;

public class Goto {

	// base
	private Type type;
	private String setting;

	public Goto(Type type) {
		this(type, null);
	}

	public Goto(Type type, String setting) {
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

	@Override
	public String toString() {
		return "Goto{type=" + (type == null ? "null" : type.toString()) + ",setting=" + setting + "}";
	}
	
	// serialization
	public String serialize() {
		return type.name() + (setting == null ? "" : " " + setting);
	}
	
	public static Goto unserialize(String serialized) {
		Pair<String, String> separated = Utils.separateRootAtChar(serialized, ' ');
		return new Goto(Type.valueOf(separated.getA()), separated.getB());
	}

	// type
	public static enum Type {

		OBJECT(true),
		BRANCH(true),
		QUEST_SUCCESS(false),
		QUEST_FAIL(false),
		QUEST_CANCEL(false),
		NONE(false);

		private boolean setting;

		private Type(boolean setting) {
			this.setting = setting;
		}

		public boolean requireSetting() {
			return setting;
		}

	}

}
