package com.guillaumevdn.questcreator.integration.phatloots;

import com.guillaumevdn.gcore.lib.integration.Integration;
import com.guillaumevdn.questcreator.integration.IntegrationInstanceQC;
import com.guillaumevdn.questcreator.integration.phatloots.object.TypePlayerPhatLootsDELoot;
import com.guillaumevdn.questcreator.integration.phatloots.object.TypePlayerPhatLootsLoot;
import com.guillaumevdn.questcreator.integration.phatloots.object.TypeServerPhatlootsDELoot;
import com.guillaumevdn.questcreator.integration.phatloots.object.TypeServerPhatlootsLoot;

/**
 * @author GuillaumeVDN
 */
public class IntegrationInstancePhatLoots extends IntegrationInstanceQC {

	public IntegrationInstancePhatLoots(Integration integration) {
		super(integration);
		// objects
		if (useDE()) {
			registerObjectType("PLAYER_PHATLOOTS_LOOT", TypePlayerPhatLootsDELoot.class);
			registerObjectType("SERVER_PHATLOOTS_LOOT", TypeServerPhatlootsDELoot.class);
		} else {
			registerObjectType("PLAYER_PHATLOOTS_LOOT", TypePlayerPhatLootsLoot.class);
			registerObjectType("SERVER_PHATLOOTS_LOOT", TypeServerPhatlootsLoot.class);
		}
	}

	public boolean useDE() {
		try {
			return Class.forName("de.articdive.phatloots.PhatLoots") != null;
		} catch (ClassNotFoundException exception) {
			return false;
		}
	}

}
