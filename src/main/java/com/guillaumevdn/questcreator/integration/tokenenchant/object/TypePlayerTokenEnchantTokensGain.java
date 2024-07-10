package com.guillaumevdn.questcreator.integration.tokenenchant.object;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.integration.tokenenchant.element.ElementTokenEnchantTokenType;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.EventRegistry;
import com.guillaumevdn.questcreator.lib.object.ObjectProgression;
import com.guillaumevdn.questcreator.lib.object.QuestObjectEvent;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeEventGoalCustom;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallBranchProgress;
import com.vk2gpz.tokenenchant.api.TokenHandlerType;
import com.vk2gpz.tokenenchant.event.TETokenChangeEvent;

/**
 * @author GuillaumeVDN
 */
public class TypePlayerTokenEnchantTokensGain extends QuestObjectTypeEventGoalCustom<TETokenChangeEvent> {

	public static final QuestObjectEvent EVENT = EventRegistry.inst().register(TETokenChangeEvent.class, "getOfflinePlayer");

	public TypePlayerTokenEnchantTokensGain(String id) {
		super(id, CommonMats.EXPERIENCE_BOTTLE, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.YES, AllowProgressConditions.YES, EVENT);
	}

	// ----- elements
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.add(new ElementTokenEnchantTokenType(object, "type", Need.optional(), TextEditorQC.descriptionIntegrationTokenEnchantTokenType));
	}

	// ----- call
	@Override
	protected boolean match(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression, TETokenChangeEvent event,
			Player eventPlayer) {
		if (event.getNewTokenValue() <= event.getOldTokenValue()) {
			return false;
		}
		TokenHandlerType type = object.directParseOrNull("type", call);
		if (type != null && !type.equals(event.getType())) {
			WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer, () -> ">>>> expected type " + type + " but found " + event.getType());
			return false;
		}
		return true;
	}

	@Override
	protected void performEffectsAndAlterProgression(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression,
			TETokenChangeEvent event, Player eventPlayer) {
		progression.alterDefault(event.getNewTokenValue() - event.getOldTokenValue());
	}

}
