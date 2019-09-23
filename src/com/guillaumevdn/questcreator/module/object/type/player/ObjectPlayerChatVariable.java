package com.guillaumevdn.questcreator.module.object.type.player;

import java.util.List;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.player.AsyncPlayerChatEvent;

import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPString;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPStringList;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.data.QCUser;
import com.guillaumevdn.questcreator.module.BranchProgressAttemptResult;
import com.guillaumevdn.questcreator.module.object.EventObject;
import com.guillaumevdn.questcreator.module.object.QObjectType;
import com.guillaumevdn.questcreator.module.quest.ActiveBranch;
import com.guillaumevdn.questcreator.module.quest.ObjectProgression;
import com.guillaumevdn.questcreator.module.quest.Quest;

public class ObjectPlayerChatVariable extends EventObject<AsyncPlayerChatEvent> {

	// base
	private PPString variable = addComponent(new PPString("variable", this, null, true, SETTINGS_SLOT_START, EditorGUI.ICON_STRING, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_CHATVARIABLELORE.getLines()));
	private PPInteger minLength = addComponent(new PPInteger("min_length", this, "3", 1, Integer.MAX_VALUE, false, SETTINGS_SLOT_START + 1, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_CHATMINLENGTHLORE.getLines()));
	private PPInteger maxLength = addComponent(new PPInteger("max_length", this, "25", 1, Integer.MAX_VALUE, false, SETTINGS_SLOT_START + 2, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_CHATMAXLENGTHLORE.getLines()));
	private PPStringList disallowedWords = addComponent(new PPStringList("disallowed_words", this, Utils.asList("umbrella", "wesh"), false, SETTINGS_SLOT_START + 3, EditorGUI.ICON_STRING_LIST, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_CHATDISALLOWEDWORDSLORE.getLines()));

	public ObjectPlayerChatVariable(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.PLAYER_CHAT_VARIABLE, AsyncPlayerChatEvent.class, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPString getVariable() {
		return variable;
	}

	public String getVariable(Player parser) {
		return variable.getParsedValue(parser);
	}

	public PPInteger getMinLength() {
		return minLength;
	}

	public Integer getMinLength(Player parser) {
		return minLength.getParsedValue(parser);
	}

	public PPInteger getMaxLength() {
		return maxLength;
	}

	public Integer getMaxLength(Player parser) {
		return maxLength.getParsedValue(parser);
	}

	public PPStringList getDisallowedWords() {
		return disallowedWords;
	}

	public List<String> getDisallowedWords(Player parser) {
		return disallowedWords.getParsedValue(parser);
	}

	// methods
	@Override
	public void initialize(Quest quest, ActiveBranch activeBranch, ObjectProgression progress) {
	}

	@Override
	public BranchProgressAttemptResult progressAttempt(Quest quest, ActiveBranch activeBranch, ObjectProgression progress, AsyncPlayerChatEvent event, Player player) {
		Bukkit.getLogger().info("event " + event.getClass() + ", text " + event.getMessage());
		Player leader = quest.getLeader().toPlayer();
		if (getLocation().isValid(player, leader)) {
			// min length
			int min = getMinLength(leader);
			String value = event.getMessage();
			if (value.length() < min) {
				QCLocale.MSG_QUESTCREATOR_CHATERRORSHORT.send(leader, "{min}", min, "{plural}", Utils.getPlural(min));
				return BranchProgressAttemptResult.NONE;
			}
			// max length
			int max = getMaxLength(leader);
			if (value.length() > max) {
				QCLocale.MSG_QUESTCREATOR_CHATERRORLONG.send(leader, "{max}", max, "{plural}", Utils.getPlural(max));
				return BranchProgressAttemptResult.NONE;
			}
			// disallowed word
			for (String word : getDisallowedWords(leader)) {
				String lower = value.toLowerCase();
				if (lower.contains(word.toLowerCase())) {
					QCLocale.MSG_QUESTCREATOR_CHATDISALLOWEDWORD.send(leader, "{word}", word);
					return BranchProgressAttemptResult.NONE;
				}
			}
			// check progress conditions
			ProgressConditionsCheckResult progressResult = checkAndTakeProgressConditions(quest, activeBranch, progress);
			if (progressResult.equals(ProgressConditionsCheckResult.CANT_PROGRESS)) {
				return BranchProgressAttemptResult.NONE;
			} else if (progressResult.equals(ProgressConditionsCheckResult.CANT_PROGRESS_GOTO)) {
				return BranchProgressAttemptResult.COMPLETE;
			}
			// progress conditions are valid, continue
			// valid
			QCUser.get(leader).setVariable(getVariable(leader), value);
			progress.setCurrent(1D);
			return BranchProgressAttemptResult.COMPLETE;
		}
		return BranchProgressAttemptResult.NONE;
	}

}
