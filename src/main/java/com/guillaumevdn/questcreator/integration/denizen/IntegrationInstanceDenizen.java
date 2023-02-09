package com.guillaumevdn.questcreator.integration.denizen;

import com.guillaumevdn.gcore.lib.integration.Integration;
import com.guillaumevdn.questcreator.integration.IntegrationInstanceQC;
import com.guillaumevdn.questcreator.integration.denizen.object.TypeServerDenizenAction;

/**
 * @author GuillaumeVDN
 */
public class IntegrationInstanceDenizen extends IntegrationInstanceQC {

	public IntegrationInstanceDenizen(Integration integration) {
		super(integration);
		// objects
		registerObjectType("SERVER_DENIZEN_ACTION", TypeServerDenizenAction.class);
	}

}
