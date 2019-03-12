package be.pyrrh4.questcreator.module.gui.v2;

import java.util.List;

import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.parseable.ContainerParseable;
import be.pyrrh4.pyrcore.lib.parseable.Parseable;
import be.pyrrh4.pyrcore.lib.parseable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPBoolean;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPInteger;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPString;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPStringList;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.util.parseable.list.LPQGuiItem;

public class QGui extends ContainerParseable {

	// base
	private PPString name = addComponent(new PPString("name", this, null, true, 0, EditorGUI.ICON_STRING, QCLocale.GUI_QUESTCREATOR_EDITOR_GUI_NAMELORE.getLines()));
	private PPInteger size = addComponent(new PPInteger("size", this, "9", 9, 54, false, 1, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_GUI_SIZELORE.getLines()));
	private LPQGuiItem content = addComponent(new LPQGuiItem("content", this, false, 2, EditorGUI.ICON_ITEM, QCLocale.GUI_QUESTCREATOR_EDITOR_GUI_CONTENTLORE.getLines()));
	private PPStringList quests = addComponent(new PPStringList("quests", this, null, false, 3, EditorGUI.ICON_STRING_LIST, QCLocale.GUI_QUESTCREATOR_EDITOR_GUI_QUESTSLORE.getLines()));
	private PPBoolean showQuestAvailable = addComponent(new PPBoolean("show_quest_available", this, "true", false, 4, EditorGUI.ICON_BOOLEAN, QCLocale.GUI_QUESTCREATOR_EDITOR_GUI_SHOWQUESTAVAILABLELORE.getLines()));
	private PPBoolean showQuestProgress = addComponent(new PPBoolean("show_quest_progress", this, "true", false, 5, EditorGUI.ICON_BOOLEAN, QCLocale.GUI_QUESTCREATOR_EDITOR_GUI_SHOWQUESTPROGRESSLORE.getLines()));
	private PPBoolean showQuestCooldown = addComponent(new PPBoolean("show_quest_cooldown", this, "true", false, 6, EditorGUI.ICON_BOOLEAN, QCLocale.GUI_QUESTCREATOR_EDITOR_GUI_SHOWQUESTCOOLDOWNLORE.getLines()));
	private PPBoolean showQuestCompleted = addComponent(new PPBoolean("show_quest_completed", this, "true", false, 7, EditorGUI.ICON_BOOLEAN, QCLocale.GUI_QUESTCREATOR_EDITOR_GUI_SHOWQUESTCOMPLETEDLORE.getLines()));
	private PPBoolean showQuestUnavailable = addComponent(new PPBoolean("show_quest_unavailable", this, "true", false, 8, EditorGUI.ICON_BOOLEAN, QCLocale.GUI_QUESTCREATOR_EDITOR_GUI_SHOWQUESTUNAVAILABLELORE.getLines()));

	public QGui(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, parent, "gui", mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPString getName() {
		return name;
	}

	public String getName(Player parser) {
		return name.getParsedValue(parser);
	}

	public PPInteger getSize() {
		return size;
	}

	public Integer getSize(Player parser) {
		return size.getParsedValue(parser);
	}

	public LPQGuiItem getContent() {
		return content;
	}

	public PPStringList getQuests() {
		return quests;
	}

	public List<String> getQuests(Player parser) {
		return quests.getParsedValue(parser);
	}

	public PPBoolean getShowQuestAvailable() {
		return showQuestAvailable;
	}

	public Boolean getShowQuestAvailable(Player parser) {
		return showQuestAvailable.getParsedValue(parser);
	}

	public PPBoolean getShowQuestProgress() {
		return showQuestProgress;
	}

	public Boolean getShowQuestProgress(Player parser) {
		return showQuestProgress.getParsedValue(parser);
	}

	public PPBoolean getShowQuestCooldown() {
		return showQuestCooldown;
	}

	public Boolean getShowQuestCooldown(Player parser) {
		return showQuestCooldown.getParsedValue(parser);
	}

	public PPBoolean getShowQuestCompleted() {
		return showQuestCompleted;
	}

	public Boolean getShowQuestCompleted(Player parser) {
		return showQuestCompleted.getParsedValue(parser);
	}

	public PPBoolean getShowQuestUnavailable() {
		return showQuestUnavailable;
	}

	public Boolean getShowQuestUnavailable(Player parser) {
		return showQuestUnavailable.getParsedValue(parser);
	}

	// clone
	protected QGui() {
	}

	@Override
	public QGui clone() {
		return (QGui) super.clone();
	}

}
