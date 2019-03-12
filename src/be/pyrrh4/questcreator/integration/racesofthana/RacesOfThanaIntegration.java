package be.pyrrh4.questcreator.integration.racesofthana;

import be.pyrrh4.pyrcore.lib.integration.PluginIntegration;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.module.condition.ConditionType;

public class RacesOfThanaIntegration extends PluginIntegration {

	// base
	public ConditionType CONDITION_RACESOFTHANA_RACE = null;

	public RacesOfThanaIntegration(String pluginName) {
		super(pluginName);
	}

	// methods
	@Override
	public void enable() {
		// condition types
		this.CONDITION_RACESOFTHANA_RACE = ConditionType.registerType("RACESOFTHANA_RACE", ConditionRacesOfThanaRace.class, false, "RacesOfThana");
		// register
		QuestCreator.inst().setIntegrationRacesOfThana(this);
	}

	@Override
	public void disable() {
		// condition types
		this.CONDITION_RACESOFTHANA_RACE = CONDITION_RACESOFTHANA_RACE.unregister();
		// unregister
		QuestCreator.inst().setIntegrationRacesOfThana(null);
	}

}
