package com.guillaumevdn.questcreator.integration.magic.object;

import java.util.List;
import java.util.stream.Collectors;

import org.bukkit.entity.Player;

import com.elmakers.mine.bukkit.api.event.CastEvent;
import com.elmakers.mine.bukkit.api.spell.SpellTemplate;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.integration.magic.element.ElementMagicSpell;
import com.guillaumevdn.questcreator.integration.magic.element.ElementMagicSpellList;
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
public class TypePlayerMagicSpellCast extends QuestObjectTypeEventGoalCustom<CastEvent> {

	public static final QuestObjectEvent EVENT = EventRegistry.inst().register(CastEvent.class, "getMage", "getPlayer");

	public TypePlayerMagicSpellCast(String id) {
		super(id, CommonMats.STICK, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.YES, AllowProgressConditions.YES, EVENT);
	}

	// ----- elements
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.add(new ElementMagicSpell(object, "spell", Need.optional(), TextEditorQC.descriptionIntegrationMagicSpell));
		object.add(new ElementMagicSpellList(object, "spells", Need.optional(), TextEditorQC.descriptionIntegrationMagicSpell));
	}

	// ----- call
	@Override
	protected boolean match(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression, CastEvent event,
			Player eventPlayer) {

		final SpellTemplate spell = object.directParseOrNull("spell", call);
		if (spell != null && !spell.getKey().equals(event.getSpell().getKey())) {
			WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer,
					() -> ">>>> expected spell " + spell.getKey() + " but found " + event.getSpell().getKey());
			return false;
		}

		final List<SpellTemplate> spells = object.parseElementAsList("spells", SpellTemplate.class, call).orNull();
		if (spells != null && !spells.stream().anyMatch(s -> s.getKey().equals(event.getSpell().getKey()))) {
			WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer, () -> ">>>> expected one of spells "
					+ spells.stream().map(s -> s.getKey()).collect(Collectors.toList()) + " but found " + event.getSpell().getKey());
			return false;
		}

		return true;
	}

}
