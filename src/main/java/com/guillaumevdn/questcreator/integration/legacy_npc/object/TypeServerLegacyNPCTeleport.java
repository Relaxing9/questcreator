package com.guillaumevdn.questcreator.integration.legacy_npc.object;

import java.util.List;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.data.usernpcs.UserNPC;
import com.guillaumevdn.gcore.data.usernpcs.UserNPCs;
import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.legacy_npc.ElementNPC;
import com.guillaumevdn.gcore.lib.legacy_npc.NPC;
import com.guillaumevdn.gcore.lib.legacy_npc.NPCManager;
import com.guillaumevdn.gcore.lib.location.position.Position;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.gcore.lib.string.TextElement;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.lib.model.AbstractElementModel;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.ProgressionThread;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeTimerAction;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;

/**
 * @author GuillaumeVDN
 */
public class TypeServerLegacyNPCTeleport extends QuestObjectTypeTimerAction {

	public TypeServerLegacyNPCTeleport(String id) {
		super(id, CommonMats.PLAYER_HEAD, PositionNeed.REQUIRED, AllowDynamicProgression.NO, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				ProgressionThread.SYNC);
	}

	// ----- elements
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.addInteger("npc", Need.required(), 1, new TextElement(CollectionUtils.asList("§7The NPC id")));
	}

	// ----- call
	@Override
	public void performInstantEffects(AbstractElementQuestObject object, AbstractElementModel model, AbstractQuest fromQuest, Replacer replacer,
			List<Player> players) {
		object.directParseAndIfPresentDo("position", replacer, (Position position) -> {
			if (position.canFindRandom()) {
				object.directParseAndIfPresentDo("npc", replacer, (Integer npcId) -> {
					Location location = position.findRandom();
					players.forEach(player -> {
						ElementNPC npcConfig = NPCManager.inst().getNpcConfig(npcId);
						if (npcConfig == null) {
							WorkerQC.inst().logSpam(fromQuest, null, null, () -> ">>>> unknown npc " + npcId);
							return;
						}
						// save location
						UserNPCs user = UserNPCs.get(player);
						if (user != null) {
							UserNPC userNpc = user.getNPC(npcId);
							userNpc.saveNonDefault(npcConfig, Replacer.justPlayer(player), null, null, null, null, location, null, null, null, null, null, null,
									null, null);
							user.updateNpc(npcId, userNpc);
						}
						// actually teleport NPC
						NPC npc = NPCManager.inst().getNpc(player, npcId);
						if (npc != null) {
							npc.teleport(location);
						}
					});
				});
			} else {
				WorkerQC.inst().logSpam(fromQuest, null, null, () -> ">>>> couldn't find position");
			}
		});
	}

}
