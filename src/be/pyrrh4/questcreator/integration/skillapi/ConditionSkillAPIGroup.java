package be.pyrrh4.questcreator.integration.skillapi;

import org.bukkit.entity.Player;

import com.sucy.skill.SkillAPI;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingString;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.model.condition.Condition;

public class ConditionSkillAPIGroup extends Condition {

	// base
	public ConditionSkillAPIGroup(Loadable<?> parent, String id) {
		super(parent, id, QuestCreator.inst().getIntegrationSkillAPI().CONDITION_SKILLAPI_GROUP);
		registerSetting(new SettingString("group_name", null, true, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_SKILLAPIGROUPLORE.getLines()));
	}

	// methods
	@Override
	public boolean isValid(Player player, Player parsingPlayer) {
		return SkillAPI.getPlayerData(player).hasClass(getSettingString("group_name").getParsed(parsingPlayer));
	}

	@Override
	public void take(Player player, Player parsingPlayer) {
	}

}
