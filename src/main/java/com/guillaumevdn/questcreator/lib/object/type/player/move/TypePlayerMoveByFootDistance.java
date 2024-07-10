package com.guillaumevdn.questcreator.lib.object.type.player.move;

import java.util.List;
import java.util.UUID;
import java.util.WeakHashMap;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.compatibility.Version;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.concurrency.RWDoublePair;
import com.guillaumevdn.gcore.lib.concurrency.RWWeakHashMap;
import com.guillaumevdn.gcore.lib.location.position.Position;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.lib.branch.Branch;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.AllowWaitAfterMatchFail;
import com.guillaumevdn.questcreator.lib.object.ObjectProgression;
import com.guillaumevdn.questcreator.lib.object.ProgressionThread;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.element.ElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.type.ObjectTypeDistance;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeTimerGoalCustom;
import com.guillaumevdn.questcreator.lib.quest.Quest;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallBranchProgress;

/**
 * @author GuillaumeVDN
 */
public class TypePlayerMoveByFootDistance extends QuestObjectTypeTimerGoalCustom implements ObjectTypeDistance {

	public TypePlayerMoveByFootDistance(String id) {
		super(id, CommonMats.DIAMOND_BOOTS, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				AllowWaitAfterMatchFail.YES, ProgressionThread.ASYNC, ConfigQC.questTimerAsyncTaskTicks);
	}

	// ----- elements
	@Override
	protected double minValueGenericGoal() {
		return 0.01d;
	}

	@Override
	public double getRemainingDistance(Quest quest, Branch branch, ElementQuestObject object, RWDoublePair progression, List<UUID> players,
			List<Player> playersOnline) {
		return progression.getB() - progression.getA();
	}

	// ----- call
	public RWWeakHashMap<ObjectProgression, WeakHashMap<Player, Location>> lastLocations = new RWWeakHashMap<>(2, 1f);

	@Override
	protected void performEffectsAndAlterProgression(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression,
			List<UUID> players, List<Player> playersOnline) {
		Position position = object.directParseOrNull("position", call);
		WeakHashMap<Player, Location> locs = lastLocations.computeIfAbsent(progression, __ -> new WeakHashMap<>());

		playersOnline.forEach(player -> {
			if (player.getVehicle() == null && !player.isFlying() && isOnGround(player) && (!Version.ATLEAST_1_9 || !player.isGliding())
					&& (position == null || position.match(player))) {
				Location last = locs.get(player);
				if (last != null && last.getWorld().equals(player.getWorld()) && last.getY() - player.getLocation().getY() < 0.4d) {
					progression.alterDefault(last.distance(player.getLocation()));
				}
				locs.put(player, player.getLocation().clone());
			} else {
				locs.remove(player);
			}
		});
	}

	private boolean isOnGround(Player player) {
		if (player.getLocation().getY() < 3)
			return player.isOnGround();
		return player.isOnGround()
				|| !Mat.fromBlock(player.getLocation().getBlock().getRelative(0, -1, 0)).orAir().getData().isTraversable() /* sprint jumping */;
	}

}
