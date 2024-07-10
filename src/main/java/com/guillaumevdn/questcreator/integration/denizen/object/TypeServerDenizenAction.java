package com.guillaumevdn.questcreator.integration.denizen.object;

import java.util.List;

import org.bukkit.entity.Player;

import com.denizenscript.denizen.objects.PlayerTag;
import com.denizenscript.denizen.utilities.DenizenAPI;
import com.guillaumevdn.gcore.integration.citizens.element.ElementCitizensNPC;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.lib.model.AbstractElementModel;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.ProgressionThread;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeTimerAction;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;

import net.citizensnpcs.api.npc.NPC;

/**
 * @author GuillaumeVDN
 */
public class TypeServerDenizenAction extends QuestObjectTypeTimerAction {

	public TypeServerDenizenAction(String id) {
		super(id, CommonMats.PLAYER_HEAD, PositionNeed.FORBIDDEN, AllowDynamicProgression.NO, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				ProgressionThread.SYNC);
	}

	// ----- elements
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.add(new ElementCitizensNPC(object, "npc", Need.required(), TextEditorQC.descriptionIntegrationCitizensNPC));
		object.addString("action", Need.required(), TextEditorQC.descriptionIntegrationDenizenAction);
	}

	// ----- call
	@Override
	public void performInstantEffects(AbstractElementQuestObject object, AbstractElementModel model, AbstractQuest fromQuest, Replacer replacer,
			List<Player> players) {
		object.directParseAndIfPresentDo("npc", replacer, (NPC npc) -> {
			object.directParseAndIfPresentDo("action", replacer, (String action) -> {
				players.forEach(player -> {
					WorkerQC.inst().logSpam(fromQuest, null, player,
							() -> ">>> performing action " + action + " for npc " + npc.getId() + " (" + npc.getName() + ")");
					DenizenAPI.getDenizenNPC(null).action(action, new PlayerTag(player));
				});
			});
		});
	}

}
