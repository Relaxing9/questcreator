package com.guillaumevdn.questcreator.integration.guilds;

import com.guillaumevdn.gcore.lib.integration.Integration;
import com.guillaumevdn.questcreator.integration.IntegrationInstanceQC;
import com.guillaumevdn.questcreator.lib.coop.PartyUtils;

/**
 * @author GuillaumeVDN
 */
public class IntegrationInstanceGuilds extends IntegrationInstanceQC {

	public IntegrationInstanceGuilds(Integration integration) {
		super(integration);
	}

	@Override
	public boolean activate() {
		if (!super.activate()) {
			return false;
		}
		PartyUtils.registerManager(new GuildsPartyManager());
		return true;
	}

	@Override
	public void deactivate() {
		PartyUtils.unregisterManager(GuildsPartyManager.class);
		super.deactivate();
	}

}
