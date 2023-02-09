package com.guillaumevdn.questcreator.integration.parties;

import com.guillaumevdn.gcore.lib.integration.Integration;
import com.guillaumevdn.questcreator.integration.IntegrationInstanceQC;
import com.guillaumevdn.questcreator.lib.coop.PartyUtils;

/**
 * @author GuillaumeVDN
 */
public class IntegrationInstanceParties extends IntegrationInstanceQC {

	public IntegrationInstanceParties(Integration integration) {
		super(integration);
	}

	// ----- activation
	@Override
	public boolean activate() {
		if (!super.activate()) {
			return false;
		}
		PartyUtils.registerManager(new PartiesPartyManager());
		return true;
	}

	@Override
	public void deactivate() {
		PartyUtils.unregisterManager(PartiesPartyManager.class);
		super.deactivate();
	}

}
