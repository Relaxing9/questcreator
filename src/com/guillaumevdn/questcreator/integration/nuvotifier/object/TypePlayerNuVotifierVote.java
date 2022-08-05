package com.guillaumevdn.questcreator.integration.nuvotifier.object;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.EventRegistry;
import com.guillaumevdn.questcreator.lib.object.QuestObjectEvent;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeEventGoalCustom;
import com.guillaumevdn.questcreator.lib.quest.QuestUtilsProgress;
import com.vexsoftware.votifier.model.VotifierEvent;

/**
 * @author GuillaumeVDN
 */
public class TypePlayerNuVotifierVote extends QuestObjectTypeEventGoalCustom<VotifierEvent> {

	public static final QuestObjectEvent<VotifierEvent> EVENT = EventRegistry.inst().register(VotifierEvent.class);

	static {
		EVENT.setPreProcessor((event, __) -> {
			Player player = Bukkit.getPlayer(event.getVote().getUsername());
			if (player != null) {
				WorkerQC.inst().copyQuestsToProcess(event, player).forEach(quest -> {
					QuestUtilsProgress.progressAttemptQuest(quest, EVENT, event, player);
				});
			}
			return false; // don't progress quests automatically
		});
	}

	public TypePlayerNuVotifierVote(String id) {
		super(id, CommonMats.PAPER, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.YES, AllowProgressConditions.YES, EVENT);
	}

}
