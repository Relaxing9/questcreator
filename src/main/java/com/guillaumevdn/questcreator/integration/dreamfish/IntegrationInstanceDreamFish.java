package com.guillaumevdn.questcreator.integration.dreamfish;

import com.guillaumevdn.gcore.lib.integration.Integration;
import com.guillaumevdn.questcreator.integration.IntegrationInstanceQC;
import com.guillaumevdn.questcreator.integration.dreamfish.object.TypePlayerDreamFishFish;

/**
 * @author GuillaumeVDN
 */
public class IntegrationInstanceDreamFish extends IntegrationInstanceQC {

	public IntegrationInstanceDreamFish(Integration integration) {
		super(integration);
		// objects
		registerObjectType("PLAYER_DREAMFISH_FISH", TypePlayerDreamFishFish.class);
	}

}
