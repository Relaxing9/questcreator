package com.guillaumevdn.questcreator.integration.pinataparty;

import com.guillaumevdn.gcore.lib.integration.Integration;
import com.guillaumevdn.questcreator.integration.IntegrationInstanceQC;
import com.guillaumevdn.questcreator.integration.pinataparty.object.TypePlayerPinataPartyHitPinata;

/**
 * @author GuillaumeVDN
 */
public class IntegrationInstancePinataParty extends IntegrationInstanceQC {

	public IntegrationInstancePinataParty(Integration integration) {
		super(integration);

		// objects
		registerObjectType("PLAYER_PINATA_PARTY_HIT_PINATA", TypePlayerPinataPartyHitPinata.class);
	}

}
