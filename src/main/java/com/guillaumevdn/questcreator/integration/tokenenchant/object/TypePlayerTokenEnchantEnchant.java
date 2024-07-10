package com.guillaumevdn.questcreator.integration.tokenenchant.object;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.EventRegistry;
import com.guillaumevdn.questcreator.lib.object.ObjectProgression;
import com.guillaumevdn.questcreator.lib.object.QuestObjectEvent;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeEventGoalCustom;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallBranchProgress;
import com.vk2gpz.tokenenchant.event.TEEnchantEvent;

/**
 * @author GuillaumeVDN
 */
public class TypePlayerTokenEnchantEnchant extends QuestObjectTypeEventGoalCustom<TEEnchantEvent> {

	public static final QuestObjectEvent EVENT = EventRegistry.inst().register(TEEnchantEvent.class, "getPlayer");

	public TypePlayerTokenEnchantEnchant(String id) {
		super(id, CommonMats.ENCHANTING_TABLE, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.YES, AllowProgressConditions.YES, EVENT);
	}

	// ----- elements
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.addString("enchant", Need.optional(), TextEditorQC.descriptionIntegrationTokenEnchantEnchant);
		object.addInteger("level", Need.optional(), 1, TextEditorQC.descriptionIntegrationTokenEnchantEnchantLevel);
	}

	// ----- call
	@Override
	protected boolean match(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression, TEEnchantEvent event,
			Player eventPlayer) {
		if (event.getNewLevel() <= event.getOldLevel()) {
			return false;
		}
		String enchant = object.directParseOrNull("enchant", call);
		if (enchant != null && !enchant.equals(event.getCEHandler().getName())) {
			WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer,
					() -> ">>>> expected enchant " + enchant + " but found " + event.getCEHandler().getName());
			return false;
		}
		Integer level = object.directParseOrNull("level", call);
		if (level != null && event.getNewLevel() < level) {
			WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer, () -> ">>>> expected at least level " + level + " but found " + event.getNewLevel());
			return false;
		}
		return true;
	}

}
