package com.guillaumevdn.questcreator.integration.legacy_npc.object;

import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.data.usernpcs.UserNPC;
import com.guillaumevdn.gcore.data.usernpcs.UserNPCs;
import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.legacy_npc.ElementNPC;
import com.guillaumevdn.gcore.lib.legacy_npc.NPC;
import com.guillaumevdn.gcore.lib.legacy_npc.NPCManager;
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
public class TypeServerLegacyNPCSetSkin extends QuestObjectTypeTimerAction {

	public TypeServerLegacyNPCSetSkin(String id) {
		super(id, CommonMats.PLAYER_HEAD, PositionNeed.FORBIDDEN, AllowDynamicProgression.NO, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				ProgressionThread.SYNC);
	}

	// ----- elements
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.addInteger("npc", Need.required(), 1, new TextElement(CollectionUtils.asList("§7The NPC id")));
		object.addString("skin_data", Need.required(), new TextElement(CollectionUtils.asList("§7The new NPC skin data")));
		object.addString("skin_signature", Need.required(), new TextElement(CollectionUtils.asList("§7The new NPC skin signature")));
	}

	// ----- call
	@Override
	public void performInstantEffects(AbstractElementQuestObject object, AbstractElementModel model, AbstractQuest fromQuest, Replacer replacer,
			List<Player> players) {
		object.directParseAndIfPresentDo("npc", replacer, (Integer npcId) -> {
			ElementNPC config = NPCManager.inst().getNpcConfig(npcId);
			if (config == null) {
				WorkerQC.inst().logSpam(fromQuest, null, null, () -> ">>>> npc " + npcId + " doesn't exist");
				return;
			}
			object.directParseAndIfPresentDo("skin_data", replacer, (String skinData) -> {
				object.directParseAndIfPresentDo("skin_signature", replacer, (String skinSignature) -> {
					players.forEach(player -> {
						UserNPCs user = UserNPCs.get(player);
						if (user != null) {
							UserNPC npc = user.getNPC(npcId);
							npc.saveNonDefault(config, replacer, null, null, skinData, skinSignature, null, null, null, null, null, null, null, null, null);
							user.updateNpc(npcId, npc);
							// update active
							NPC spawned = NPCManager.inst().getNpc(player, npcId);
							if (spawned != null) {
								spawned.changeSkin(skinData, skinSignature);
							}
						}
					});
				});
			});
		});
	}

}
