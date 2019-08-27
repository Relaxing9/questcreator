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

public class ConditionSkillAPIGroup extends Condition {

	// base
	private PPString groupName = addComponent(new PPString("group_name", this, null, true, 18, EditorGUI.ICON_GROUP, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_SKILLAPIGROUPLORE.getLines()));

	public ConditionSkillAPIGroup(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QuestCreator.inst().getIntegrationSkillAPI().CONDITION_SKILLAPI_GROUP, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPString getGroupName() {
		return groupName;
	}

	public String getGroupName(Player parser) {
		return groupName.getParsedValue(parser);
	}

	// methods
	@Override
	public boolean isValid(Player player, Player parser, Quest quest) {
		return SkillAPI.getPlayerData(player).hasClass(getGroupName(parser));
	}

	@Override
	public void take(Player player, Player parser, Quest quest) {
	}

}
