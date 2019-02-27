package be.pyrrh4.questcreator.integration.racesofthana;

import org.bukkit.entity.Player;

import com.zthana.racesofthana.Race;
import com.zthana.racesofthana.RacesOfThana;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingString;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.model.condition.Condition;

public class ConditionRacesOfThanaRace extends Condition {

	// base
	public ConditionRacesOfThanaRace(Loadable<?> parent, String id) {
		super(parent, id, QuestCreator.inst().getIntegrationRacesOfThana().CONDITION_RACESOFTHANA_RACE);
		registerSetting(new SettingString("race_name", null, true, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_RACENAMELORE.getLines()));
	}

	// methods
	@Override
	public boolean isValid(Player player, Player parsingPlayer) {
		String raceName = getSettingString("race_name").getParsed(parsingPlayer);
		Race race = ((RacesOfThana) Utils.getPlugin("RacesOfThana")).getRaceHandler().getRace(null);
		return race == null ? false : race.getName().equals(raceName);
	}

	@Override
	public void take(Player player, Player parsingPlayer) {
	}

}
