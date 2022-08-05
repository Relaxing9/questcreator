package com.guillaumevdn.questcreator.integration.racesofthana;

import com.guillaumevdn.gcore.lib.integration.Integration;
import com.guillaumevdn.gcore.lib.plugin.PluginUtils;
import com.guillaumevdn.questcreator.integration.IntegrationInstanceQC;
import com.guillaumevdn.questcreator.integration.racesofthana.condition.ConditionTypeRacesOfThanaRace;
import com.zthana.racesofthana.RacesOfThana;
import com.zthana.racesofthana.handlers.RaceManager;
import com.zthana.racesofthana.objects.Race;

/**
 * @author GuillaumeVDN
 */
public class IntegrationInstanceRacesOfThana extends IntegrationInstanceQC {

	public static RaceManager raceManager = null;

	public IntegrationInstanceRacesOfThana(Integration integration) {
		super(integration);
		// serializer
		registerSerializer(Race.class, Race::getName, string -> IntegrationInstanceRacesOfThana.raceManager.getRaces().get(string));
		// conditions
		registerConditionType("RACESOFTHANA_RACE", ConditionTypeRacesOfThanaRace.class);
	}

	// ----- activation
	@Override
	public boolean activate() {
		if (!super.activate()) {
			return false;
		}
		raceManager = ((RacesOfThana) PluginUtils.getPlugin("RacesOfThana")).getRaceManager();
		return true;
	}

}
