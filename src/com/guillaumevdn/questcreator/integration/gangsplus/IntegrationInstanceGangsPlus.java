package com.guillaumevdn.questcreator.integration.gangsplus;

import com.guillaumevdn.gcore.lib.integration.Integration;
import com.guillaumevdn.questcreator.integration.IntegrationInstanceQC;
import com.guillaumevdn.questcreator.lib.coop.PartyUtils;

/**
 * @author GuillaumeVDN
 */
public class IntegrationInstanceGangsPlus extends IntegrationInstanceQC {

	public IntegrationInstanceGangsPlus(Integration integration) {
		super(integration);
	}

	// ----- activation
	@Override
	public boolean activate() {
		if (!super.activate()) {
			return false;
		}
		PartyUtils.registerManager(new GangsPlusPartyManager());
		return true;
	}

	@Override
	public void deactivate() {
		PartyUtils.unregisterManager(GangsPlusPartyManager.class);
		super.deactivate();
	}

}
