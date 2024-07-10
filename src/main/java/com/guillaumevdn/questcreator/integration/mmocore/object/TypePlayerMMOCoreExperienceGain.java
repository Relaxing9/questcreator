package com.guillaumevdn.questcreator.integration.mmocore.object;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.integration.mmocore.element.ElementMMOCoreExpSource;
import com.guillaumevdn.questcreator.integration.mmocore.element.ElementMMOCoreProfession;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.EventRegistry;
import com.guillaumevdn.questcreator.lib.object.ObjectProgression;
import com.guillaumevdn.questcreator.lib.object.QuestObjectEvent;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeEventGoalCustom;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallBranchProgress;

import net.Indyuce.mmocore.api.event.PlayerExperienceGainEvent;
import net.Indyuce.mmocore.experience.EXPSource;
import net.Indyuce.mmocore.experience.Profession;

/**
 * @author GuillaumeVDN
 */
public class TypePlayerMMOCoreExperienceGain extends QuestObjectTypeEventGoalCustom<PlayerExperienceGainEvent> {

	public static final QuestObjectEvent EVENT = EventRegistry.inst().register(PlayerExperienceGainEvent.class, "getPlayer");

	public TypePlayerMMOCoreExperienceGain(String id) {
		super(id, CommonMats.STICK, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.YES, AllowProgressConditions.YES, EVENT);
	}

	// ----- elements
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.add(new ElementMMOCoreProfession(object, "profession", Need.optional(), TextEditorQC.descriptionIntegrationMMOCoreProfession));
		object.add(new ElementMMOCoreExpSource(object, "source", Need.optional(), TextEditorQC.descriptionIntegrationMMOCoreExpSource));
	}

	// ----- call
	@Override
	protected boolean match(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression, PlayerExperienceGainEvent event,
			Player eventPlayer) {
		Profession profession = object.directParseOrNull("profession", call);
		if (profession != null && (event.getProfession() == null || !profession.getId().equals(event.getProfession().getId()))) {
			WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer, () -> ">>>> expected profession " + profession.getId() + " but found "
					+ (event.getProfession() == null ? "null" : event.getProfession().getId()));
			return false;
		}
		EXPSource source = object.directParseOrNull("source", call);
		if (source != null && !source.name().equals(event.getSource().name())) {
			WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer,
					() -> ">>>> expected xp source " + source.name() + " but found " + event.getSource().name());
			return false;
		}
		return true;
	}

	@Override
	protected void performEffectsAndAlterProgression(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression,
			PlayerExperienceGainEvent event, Player eventPlayer) {
		progression.alterDefault((double) event.getExperience());
	}

}
