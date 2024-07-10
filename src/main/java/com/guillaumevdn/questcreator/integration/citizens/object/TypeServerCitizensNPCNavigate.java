package com.guillaumevdn.questcreator.integration.citizens.object;

import java.util.List;
import java.util.UUID;

import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;

import com.guillaumevdn.gcore.integration.citizens.element.ElementCitizensNPC;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.concurrency.RWWeakHashMap;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.location.position.Position;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.integration.citizens.NavigatingCitizensNPC;
import com.guillaumevdn.questcreator.lib.model.AbstractElementModel;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.ObjectProgression;
import com.guillaumevdn.questcreator.lib.object.ProgressionThread;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeTimerAction;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallBranchProgress;

import net.citizensnpcs.api.ai.goals.MoveToGoal;
import net.citizensnpcs.api.npc.NPC;

/**
 * @author GuillaumeVDN
 */
public class TypeServerCitizensNPCNavigate extends QuestObjectTypeTimerAction {

	public TypeServerCitizensNPCNavigate(String id) {
		super(id, CommonMats.PLAYER_HEAD, PositionNeed.REQUIRED, AllowDynamicProgression.NO, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				ProgressionThread.SYNC, ConfigQC.questTimerSyncTaskTicks);
	}

	// ----- elements
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.add(new ElementCitizensNPC(object, "npc", Need.required(), TextEditorQC.descriptionIntegrationCitizensNPC));
		object.addBoolean("wait_for_completion", Need.optional(true), TextEditorQC.descriptionIntegrationCitizensNavigateWaitForCompletion);
		object.addDouble("wait_for_player_radius", Need.optional(20d), 0d, TextEditorQC.descriptionIntegrationCitizensNavigateWaitForPlayerRadius);
		object.addNotify("wait_for_player_notify", Need.optional(), TextEditorQC.descriptionIntegrationCitizensNavigateWaitForPlayerNotify);
		object.addDuration("wait_for_player_notify_delay", Need.optional(), null, null,
				TextEditorQC.descriptionIntegrationCitizensNavigateWaitForPlayerNotifyDelay);
	}

	// ----- call
	public RWWeakHashMap<ObjectProgression, NavigatingCitizensNPC> waitingForCompletion = new RWWeakHashMap<>(5, 1f);
	public RWWeakHashMap<MoveToGoal, Object> notWaiting = new RWWeakHashMap<>(5, 1f);

	@Override
	protected void performEffectsAndAlterProgression(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression,
			List<UUID> players, List<Player> playersOnline) {
		// is started
		NavigatingCitizensNPC active = waitingForCompletion.get(progression);
		if (active != null) {
			if (active.update(playersOnline, call)) {
				progression.completeDefault();
			}
			return;
		}
		// invalid position or NPC
		Position position = object.directParseOrNull("position", call);
		NPC npc = object.directParseOrNull("npc", call);
		if (!position.canFindRandom() || npc == null) {
			progression.completeDefault();
			WorkerQC.inst().logSpam(call.getQuest(), null, null, () -> ">>>> position " + position.canFindRandom() + ", npc " + npc);
			return;
		}
		// attempt start
		active = new NavigatingCitizensNPC(npc, position, object.directParseOrElse("wait_for_player_radius", call, 0d),
				object.getElementAs("wait_for_player_notify"), object.directParseOrElse("wait_for_player_notify_delay", call, null));
		if (!active.attemptStart(playersOnline, call)) {
			progression.completeDefault();
			WorkerQC.inst().logSpam(call.getQuest(), null, null, () -> ">>>> couldn't start navigation");
			return;
		}
		// maybe wait for completion
		if (object.directParseOrElse("wait_for_completion", call, true)) {
			waitingForCompletion.put(progression, active);
		} else {
			notWaiting.put(active.getCurrentGoal(), new Object());
			progression.completeDefault();
		}
	}

	@Override
	public void performInstantEffects(AbstractElementQuestObject object, AbstractElementModel model, AbstractQuest fromQuest, Replacer replacer,
			List<Player> players) {
		object.directParseAndIfPresentDo("position", replacer, (Position position) -> {
			if (position.canFindRandom()) {
				object.directParseAndIfPresentDo("npc", replacer, (NPC npc) -> {
					// attempt start
					NavigatingCitizensNPC active = new NavigatingCitizensNPC(npc, position, 0d, null, null);
					if (active.attemptStart(players, replacer)) {
						notWaiting.put(active.getCurrentGoal(), new Object());
					} else {
						npc.teleport(position.findRandom(), TeleportCause.PLUGIN); // couldn't start, at least teleport
					}
				});
			}
		});
	}

}
