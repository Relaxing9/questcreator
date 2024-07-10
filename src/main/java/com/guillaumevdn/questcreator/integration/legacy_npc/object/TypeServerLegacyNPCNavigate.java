package com.guillaumevdn.questcreator.integration.legacy_npc.object;

import java.util.List;
import java.util.UUID;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.concurrency.RWWeakHashMap;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.legacy_npc.ElementNPC;
import com.guillaumevdn.gcore.lib.legacy_npc.NPCManager;
import com.guillaumevdn.gcore.lib.legacy_npc.navigation.navigator.Navigator;
import com.guillaumevdn.gcore.lib.location.position.Position;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.gcore.lib.string.TextElement;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.integration.legacy_npc.NavigatingLegacyNPC;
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

/**
 * @author GuillaumeVDN
 */
public class TypeServerLegacyNPCNavigate extends QuestObjectTypeTimerAction {

	public TypeServerLegacyNPCNavigate(String id) {
		super(id, CommonMats.PLAYER_HEAD, PositionNeed.REQUIRED, AllowDynamicProgression.NO, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				ProgressionThread.SYNC, ConfigQC.questTimerSyncTaskTicks);
	}

	// ----- elements
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.addInteger("npc", Need.required(), 1, new TextElement(CollectionUtils.asList("§7The NPC id")));
		object.addBoolean("wait_for_completion", Need.optional(true), TextEditorQC.descriptionIntegrationCitizensNavigateWaitForCompletion);
		object.addDouble("wait_for_player_radius", Need.optional(20d), 0d, TextEditorQC.descriptionIntegrationCitizensNavigateWaitForPlayerRadius);
		object.addNotify("wait_for_player_notify", Need.optional(), TextEditorQC.descriptionIntegrationCitizensNavigateWaitForPlayerNotify);
		object.addDuration("wait_for_player_notify_delay", Need.optional(), null, null,
				TextEditorQC.descriptionIntegrationCitizensNavigateWaitForPlayerNotifyDelay);
	}

	// ----- call
	public RWWeakHashMap<ObjectProgression, NavigatingLegacyNPC> waitingForCompletion = new RWWeakHashMap<>(5, 1f);
	public RWWeakHashMap<Navigator, Object> notWaiting = new RWWeakHashMap<>(5, 1f);

	@Override
	protected void performEffectsAndAlterProgression(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression,
			List<UUID> players, List<Player> playersOnline) {
		// is started
		NavigatingLegacyNPC active = waitingForCompletion.get(progression);
		if (active != null) {
			if (active.update(playersOnline, call)) {
				progression.completeDefault();
			}
			return;
		}
		// invalid position or NPC
		Position position = object.directParseOrNull("position", call);
		Integer npcId = object.directParseOrNull("npc", call);
		if (!position.canFindRandom() || npcId == null) {
			progression.completeDefault();
			WorkerQC.inst().logSpam(call.getQuest(), null, null, () -> ">>>> position " + position.canFindRandom() + ", npc " + npcId);
			return;
		}
		ElementNPC npcConfig = NPCManager.inst().getNpcConfig(npcId);
		if (npcConfig == null) {
			progression.completeDefault();
			WorkerQC.inst().logSpam(call.getQuest(), null, null, () -> ">>>> unknown npc " + npcId);
			return;
		}
		// start navigation
		active = new NavigatingLegacyNPC(npcId, npcConfig, position.findRandom(), object.directParseOrElse("wait_for_player_radius", call, 0d),
				object.getElementAs("wait_for_player_notify"), object.directParseOrElse("wait_for_player_notify_delay", call, null));
		active.attemptStart(playersOnline, call);
		// maybe wait for completion
		if (object.directParseOrElse("wait_for_completion", call, true)) {
			waitingForCompletion.put(progression, active);
			WorkerQC.inst().logSpam(call.getQuest(), null, null, () -> ">>>> started navigation (waiting for completion)");
		} else {
			notWaiting.put(active.getCurrentGoal(), new Object());
			progression.completeDefault();
			WorkerQC.inst().logSpam(call.getQuest(), null, null, () -> ">>>> started navigation");
		}
	}

	@Override
	public void performInstantEffects(AbstractElementQuestObject object, AbstractElementModel model, AbstractQuest fromQuest, Replacer replacer,
			List<Player> players) {
		object.directParseAndIfPresentDo("position", replacer, (Position position) -> {
			if (position.canFindRandom()) {
				object.directParseAndIfPresentDo("npc", replacer, (Integer npcId) -> {
					ElementNPC npcConfig = NPCManager.inst().getNpcConfig(npcId);
					if (npcConfig != null) {
						// attempt start
						NavigatingLegacyNPC active = new NavigatingLegacyNPC(npcId, npcConfig, position.findRandom(), 0d, null, null);
						active.attemptStart(players, replacer);
						notWaiting.put(active.getCurrentGoal(), new Object());
					} else {
						WorkerQC.inst().logSpam(fromQuest, null, null, () -> ">>>> unknown npc " + npcId);
					}
				});
			}
		});
	}

}
