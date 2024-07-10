package com.guillaumevdn.questcreator.integration.mmocore.object;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.gcore.lib.reflection.ReflectionObject;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.integration.mmocore.element.ElementMMOCorePlayerResource;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.EventRegistry;
import com.guillaumevdn.questcreator.lib.object.ObjectProgression;
import com.guillaumevdn.questcreator.lib.object.QuestObjectEvent;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeEventGoalCustom;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallBranchProgress;

import net.Indyuce.mmocore.api.event.PlayerResourceUpdateEvent;
import net.Indyuce.mmocore.api.player.profess.resource.PlayerResource;

/**
 * @author GuillaumeVDN
 */
public class TypePlayerMMOCoreRegenResource extends QuestObjectTypeEventGoalCustom<PlayerResourceUpdateEvent> {

	public static final QuestObjectEvent EVENT = EventRegistry.inst().register(PlayerResourceUpdateEvent.class, "getPlayer");

	public TypePlayerMMOCoreRegenResource(String id) {
		super(id, CommonMats.STICK, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.YES, AllowProgressConditions.YES, EVENT);
	}

	// ----- elements
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.add(new ElementMMOCorePlayerResource(object, "resource", Need.optional(), TextEditorQC.descriptionIntegrationMMOCorePlayerResource));
	}

	// ----- call
	@Override
	protected boolean match(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression, PlayerResourceUpdateEvent event,
			Player eventPlayer) {
		try {
			PlayerResourceUpdateEvent.UpdateReason reason = ReflectionObject.of(event).getField("reason").get(); // COME ON BROOOOO
			if (!reason.equals(PlayerResourceUpdateEvent.UpdateReason.REGENERATION)) {
				return false;
			}
		} catch (Throwable exception) {
			exception.printStackTrace();
		}
		PlayerResource resource = object.directParseOrNull("resource", call);
		if (resource != null && !resource.name().equals(event.getResource().name())) {
			WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer,
					() -> ">>>> expected player resource " + resource.name() + " but found " + event.getResource().name());
			return false;
		}
		return true;
	}

	@Override
	protected void performEffectsAndAlterProgression(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression,
			PlayerResourceUpdateEvent event, Player eventPlayer) {
		progression.alterDefault(event.getAmount());
	}

}
