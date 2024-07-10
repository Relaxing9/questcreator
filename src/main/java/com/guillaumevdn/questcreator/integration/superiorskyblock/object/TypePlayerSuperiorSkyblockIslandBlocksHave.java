package com.guillaumevdn.questcreator.integration.superiorskyblock.object;

import java.math.BigInteger;
import java.util.List;
import java.util.UUID;

import org.bukkit.entity.Player;

import com.bgsoftware.superiorskyblock.api.SuperiorSkyblockAPI;
import com.bgsoftware.superiorskyblock.api.island.Island;
import com.bgsoftware.superiorskyblock.api.key.Key;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.lib.element.container.ElementBlockObjective;
import com.guillaumevdn.questcreator.lib.element.list.ElementBlockObjectiveList;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.AllowWaitAfterMatchFail;
import com.guillaumevdn.questcreator.lib.object.ObjectProgression;
import com.guillaumevdn.questcreator.lib.object.ProgressionThread;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeTimer;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallBranchProgress;

/**
 * @author GuillaumeVDN
 */
public class TypePlayerSuperiorSkyblockIslandBlocksHave extends QuestObjectTypeTimer {

	public TypePlayerSuperiorSkyblockIslandBlocksHave(String id) {
		super(id, CommonMats.DIRT, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				AllowWaitAfterMatchFail.YES, ProgressionThread.ASYNC, ConfigQC.questTimerAsyncTaskTicks);
	}

	// ----- elements/goals
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.add(new ElementBlockObjectiveList(object, "goals", false, true, Need.required(), TextEditorQC.descriptionObjectTypeGenericBlockObjectives));
	}

	@Override
	public ObjectProgression buildGoals(AbstractElementQuestObject object, AbstractQuest quest) {
		return new ObjectProgression(1d);
	}

	// ----- call
	@Override
	protected boolean match(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression, List<UUID> players,
			List<Player> playersOnline) {
		// not everybody's here
		if (players.size() != playersOnline.size()) {
			return false;
		}
		// check players' islands
		for (Player player : playersOnline) {
			Island island = SuperiorSkyblockAPI.getPlayer(player).getIsland();
			if (island == null) {
				WorkerQC.inst().logSpam(call.getQuest(), null, null, () -> ">>>> player " + player + " has no island");
				return false;
			}
			boolean good = true; // use that to dynamically update goal when checking, so display is nice on scoreboard
			int achieved = 0, expected = 0;
			playerObjectives: for (ElementBlockObjective objective : object.getElementAs("goals", ElementBlockObjectiveList.class).values()) {
				int goal = objective.getGoal().parse(call).orElse(1d).intValue();
				expected += goal;
				List<Mat> types = objective.getTypes().parse(call).orEmptyList();
				// global block count
				if (types.isEmpty()) {
					BigInteger count = island.getBlockCountsAsBigInteger().values().stream().reduce(BigInteger.valueOf(0), (c, acc) -> acc.add(c));
					achieved += count.intValue();
					if (count.compareTo(BigInteger.valueOf(goal)) >= 0) {
						continue playerObjectives;
					}
					WorkerQC.inst().logSpam(call.getQuest(), null, null,
							() -> ">>>> player " + player + ", expected " + goal + " blocks for objective " + objective.getId() + " but found " + count);
					good = false;
				}
				// specific block count
				else {
					BigInteger highest = BigInteger.valueOf(0);
					for (Mat type : types) {
						BigInteger count = island
								.getBlockCountAsBigInteger(Key.of(type.getData().getDataInstance(), (short) type.getData().getLegacyDataOrZero()));
						if (count.compareTo(BigInteger.valueOf(goal)) >= 0) {
							achieved += count.intValue();
							continue playerObjectives;
						} else if (count.compareTo(highest) > 0) {
							highest = count;
						}
					}
					achieved += highest.intValue();
					final BigInteger highestF = highest;
					WorkerQC.inst().logSpam(call.getQuest(), null, null, () -> ">>>> player " + player + ", expected " + goal + " blocks for objective "
							+ objective.getId() + " but found " + highestF.toString());
					good = false;
				}
			}
			progression.setDefault(achieved, expected);
			if (!good)
				return false;
		}
		return true;
	}

	@Override
	protected void performEffectsAndAlterProgression(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression,
			List<UUID> players, List<Player> playersOnline) {
		progression.completeDefault();
	}

}
