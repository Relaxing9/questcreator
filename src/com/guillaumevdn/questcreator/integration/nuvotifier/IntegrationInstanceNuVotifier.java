package com.guillaumevdn.questcreator.integration.nuvotifier;

import com.guillaumevdn.gcore.lib.integration.Integration;
import com.guillaumevdn.questcreator.integration.IntegrationInstanceQC;
import com.guillaumevdn.questcreator.integration.nuvotifier.object.TypePlayerNuVotifierVote;

/**
 * @author GuillaumeVDN
 */
public class IntegrationInstanceNuVotifier extends IntegrationInstanceQC {

	public IntegrationInstanceNuVotifier(Integration integration) {
		super(integration);
		// objects
		registerObjectType("PLAYER_NUVOTIFIER_VOTE", TypePlayerNuVotifierVote.class);
	}

}
