package com.guillaumevdn.questcreator.integration.votingplugin.object;

import org.bukkit.Bukkit;

import com.Ben12345rocks.VotingPlugin.Events.PlayerVoteEvent;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.EventRegistry;
import com.guillaumevdn.questcreator.lib.object.QuestObjectEvent;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeEventGoalCustom;

/**
 * @author GuillaumeVDN
 */
public  class TypePlayerVotingPluginVoteLegacy extends QuestObjectTypeEventGoalCustom<PlayerVoteEvent> {

	public static final QuestObjectEvent<PlayerVoteEvent> EVENT = EventRegistry.inst().register(PlayerVoteEvent.class);
	static {
		EVENT.setGetPlayerOverride(event -> Bukkit.getPlayer(event.getPlayer()));
	}

	public TypePlayerVotingPluginVoteLegacy(String id) {
		super(id, CommonMats.PAPER, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.YES, AllowProgressConditions.YES, EVENT);
	}

}
