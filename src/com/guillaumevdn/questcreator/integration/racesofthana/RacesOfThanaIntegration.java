package com.guillaumevdn.questcreator.integration.racesofthana;

import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.condition.ConditionType;

import com.guillaumevdn.gcore.lib.integration.PluginIntegration;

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
