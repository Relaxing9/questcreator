package com.guillaumevdn.questcreator.lib.object.type.player.entity;

import java.util.HashSet;
import java.util.Set;
import java.util.WeakHashMap;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.lib.event.EntityDamagePlayerEvent;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.EventRegistry;
import com.guillaumevdn.questcreator.lib.object.ObjectProgression;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallBranchProgress;

/**
 * @author GuillaumeVDN
 */
public class TypePlayerEntitiesGetDamaged extends AbstractTypePlayerEntities<EntityDamagePlayerEvent> {

	public TypePlayerEntitiesGetDamaged(String id) {
		super(id, CommonMats.DIAMOND_SWORD, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				EventRegistry.inst().ENTITY_DAMAGE_PLAYER_EVENT, "getDamager");
	}

	// ----- elements
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.addBoolean("allow_same_entities", Need.optional(false), TextEditorQC.descriptionObjectTypePlayerEntitiesGetDamagedAllowSameEntities);
		object.addText("allow_same_entities_error_message", Need.optional(),
				TextEditorQC.descriptionObjectTypePlayerEntitiesGetDamagedAllowSameEntitiesErrorMessage);
	}

	// ----- call
	private WeakHashMap<ObjectProgression, Set<Entity>> sameEntities = new WeakHashMap<>(1);

	@Override
	protected boolean match(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression, EntityDamagePlayerEvent event,
			Player eventPlayer) {
		if (!super.match(object, call, progression, event, eventPlayer)) {
			return false;
		}
		if (!object.directParseOrElse("allow_same_entities", call, false)
				&& !sameEntities.computeIfAbsent(progression, __ -> new HashSet<>()).add(event.getDamager())) {
			WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer, () -> ">>>> entity already progressed");
			object.directParseAndIfPresentDo("allow_same_entities_error_message", call, (Text text) -> text.send(eventPlayer));
			return false;
		}
		return true;
	}

	@Override
	protected void performEffectsAndAlterProgression(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression,
			EntityDamagePlayerEvent event, Player eventPlayer) {
		progressMatchingEntity(object, call, progression, event, eventPlayer, event.getEvent().getFinalDamage());
	}

}
