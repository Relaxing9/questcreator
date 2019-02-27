package be.pyrrh4.questcreator.integration.skillapi;

import org.bukkit.entity.Player;

import com.sucy.skill.SkillAPI;
import com.sucy.skill.api.player.PlayerData;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingString;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.model.condition.Condition;

public class ConditionSkillAPIClass extends Condition {

	// base
	public ConditionSkillAPIClass(Loadable<?> parent, String id) {
		super(parent, id, QuestCreator.inst().getIntegrationSkillAPI().CONDITION_SKILLAPI_CLASS);
		registerSetting(new SettingString("class_name", null, true, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_SKILLAPICLASSLORE.getLines()));
	}

	// methods
	@Override
	public boolean isValid(Player player, Player parsingPlayer) {
		String className = getSettingString("class_name").getParsed(parsingPlayer);
		PlayerData data = SkillAPI.getPlayerData(player);
		if (SkillAPI.getClasses().containsKey(className)) {
			return data.hasClass(SkillAPI.getClasses().get(className).getGroup());
		}
		return false;
	}

	@Override
	public void take(Player player, Player parsingPlayer) {
	}

}
