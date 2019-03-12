package be.pyrrh4.questcreator.integration.skillapi;

import java.util.List;

import org.bukkit.entity.Player;

import com.sucy.skill.SkillAPI;
import com.sucy.skill.api.player.PlayerData;

import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.parseable.Parseable;
import be.pyrrh4.pyrcore.lib.parseable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPString;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.module.condition.Condition;

public class ConditionSkillAPIClass extends Condition {

	// base
	private PPString className = addComponent(new PPString("class_name", this, null, true, 18, EditorGUI.ICON_STRING, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_SKILLAPICLASSLORE.getLines()));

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
	public boolean isValid(Player player, Player parser) {
		String className = getClassName(parser);
		PlayerData data = SkillAPI.getPlayerData(player);
		if (SkillAPI.getClasses().containsKey(className)) {
			return data.hasClass(SkillAPI.getClasses().get(className).getGroup());
		}
		return false;
	}

	@Override
	public void take(Player player, Player parser) {
	}

}
