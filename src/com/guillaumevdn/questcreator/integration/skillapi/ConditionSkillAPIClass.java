package com.guillaumevdn.questcreator.integration.skillapi;

import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPString;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.condition.Condition;
import com.guillaumevdn.questcreator.module.quest.Quest;
import com.sucy.skill.SkillAPI;
import com.sucy.skill.api.player.PlayerData;

public class ConditionSkillAPIClass extends Condition {

	// base
	private PPString className = addComponent(new PPString("class_name", this, null, true, 18, EditorGUI.ICON_STRING, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_SKILLAPICLASSLORE.getLines()));

	public ConditionSkillAPIClass(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QuestCreator.inst().getIntegrationSkillAPI().CONDITION_SKILLAPI_CLASS, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPString getClassName() {
		return className;
	}

	public String getClassName(Player parser) {
		return className.getParsedValue(parser);
	}

	// methods
	@Override
	public boolean isValid(Player player, Player parser, Quest quest) {
		String className = getClassName(parser);
		PlayerData data = SkillAPI.getPlayerData(player);
		if (SkillAPI.getClasses().containsKey(className)) {
			return data.hasClass(SkillAPI.getClasses().get(className).getGroup());
		}
		return false;
	}

	@Override
	public void take(Player player, Player parser, Quest quest) {
	}

}
