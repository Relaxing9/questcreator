package be.pyrrh4.questcreator.module.gui.v2;

public class QGuiItemType {

	// base
	private Type type;
	private String setting;

	public QGuiItemType(Type type) {
		this(type, null);
	}

	public QGuiItemType(Type type, String setting) {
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
		return "QGuiItemType{type=" + (type == null ? "null" : type.toString()) + ",setting=" + setting + "}";
	}

	// type
	public static enum Type {

		// FIXME v5 : do all of those
		QUEST(true),
		QUEST_GROUP(true),
		GUI(true),
		GUI_GROUP(true),
		GUI_ACTIVE_QUESTS(false),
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
