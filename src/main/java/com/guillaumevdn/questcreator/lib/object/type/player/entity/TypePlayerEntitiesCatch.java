package com.guillaumevdn.questcreator.lib.object.type.player.entity;

import java.util.HashSet;
import java.util.Set;
import java.util.WeakHashMap;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.event.player.PlayerFishEvent.State;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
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
public class TypePlayerEntitiesCatch extends AbstractTypePlayerEntities<PlayerFishEvent> {

	public TypePlayerEntitiesCatch(String id) {
		super(id, CommonMats.FISHING_ROD, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				EventRegistry.inst().PLAYER_CATCH_ENTITY, "getCaught");
	}

	// ----- elements
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.addBoolean("allow_same_entities", Need.optional(false), TextEditorQC.descriptionObjectTypePlayerEntitiesCatchAllowSameEntities);
		object.addText("allow_same_entities_error_message", Need.optional(),
				TextEditorQC.descriptionObjectTypePlayerEntitiesCatchAllowSameEntitiesErrorMessage);
	}

	// ----- call
	private WeakHashMap<ObjectProgression, Set<Entity>> sameEntities = new WeakHashMap<>(1);

	@Override
	protected boolean match(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression, PlayerFishEvent event,
			Player eventPlayer) {
		if (!event.getState().equals(State.CAUGHT_ENTITY)) {
			return false;
		}
		if (!super.match(object, call, progression, event, eventPlayer)) {
			return false;
		}
		if (!object.directParseOrElse("allow_same_entities", call, false)
				&& !sameEntities.computeIfAbsent(progression, __ -> new HashSet<>()).add(event.getCaught())) {
			WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer, () -> ">>>> entity already progressed");
			object.directParseAndIfPresentDo("allow_same_entities_error_message", call, (Text text) -> text.send(eventPlayer));
			return false;
		}
		return true;
	}

}
