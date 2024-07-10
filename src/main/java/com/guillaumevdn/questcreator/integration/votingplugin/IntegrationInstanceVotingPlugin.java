package com.guillaumevdn.questcreator.integration.votingplugin;

import com.guillaumevdn.gcore.lib.compatibility.Version;
import com.guillaumevdn.gcore.lib.integration.Integration;
import com.guillaumevdn.questcreator.integration.IntegrationInstanceQC;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectType;

/**
 * @author GuillaumeVDN
 */
public class IntegrationInstanceVotingPlugin extends IntegrationInstanceQC {

	public IntegrationInstanceVotingPlugin(Integration integration) {
		super(integration);

		registerObjectType("PLAYER_VOTINGPLUGIN_VOTE",
				(Class<? extends QuestObjectType>) (Version.ATLEAST_1_9
						? com.guillaumevdn.questcreator.integration.votingplugin.object.TypePlayerVotingPluginVote.class
						: com.guillaumevdn.questcreator.integration.votingplugin.object.TypePlayerVotingPluginVoteLegacy.class));

		/*
		 * registerEvent(PlayerVoteEvent.class, event -> { Bukkit.getLogger().info("vote event : " + event.getPlayer() + ", " +
		 * event.getServiceSite() + ", site " + event.getVoteSite().getKey()); });
		 */
	}

}
