package com.guillaumevdn.questcreator.integration.magic.object;

import org.bukkit.entity.Player;

import com.elmakers.mine.bukkit.api.event.WandActivatedEvent;
import com.elmakers.mine.bukkit.api.wand.WandTemplate;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.integration.magic.element.ElementMagicWand;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.EventRegistry;
import com.guillaumevdn.questcreator.lib.object.ObjectProgression;
import com.guillaumevdn.questcreator.lib.object.QuestObjectEvent;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeEventGoalCustom;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallBranchProgress;

/**
 * @author GuillaumeVDN
 */
public class TypePlayerMagicWandActivate extends QuestObjectTypeEventGoalCustom<WandActivatedEvent> {

	public static final QuestObjectEvent EVENT = EventRegistry.inst().register(WandActivatedEvent.class, "getMage", "getPlayer");

	public TypePlayerMagicWandActivate(String id) {
		super(id, CommonMats.STICK, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.YES, AllowProgressConditions.YES, EVENT);
	}

	// ----- elements
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.add(new ElementMagicWand(object, "wand", Need.optional(), TextEditorQC.descriptionIntegrationMagicWand));
	}

	// ----- call
	@Override
	protected boolean match(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression, WandActivatedEvent event,
			Player eventPlayer) {
		WandTemplate wand = object.directParseOrNull("wand", call);
		if (wand != null && !wand.getKey().equals(event.getWand().getTemplate().getKey())) {
			WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer,
					() -> ">>>> expected wand " + wand.getKey() + " but found " + event.getWand().getTemplate().getKey());
			return false;
		}
		return true;
	}

}
