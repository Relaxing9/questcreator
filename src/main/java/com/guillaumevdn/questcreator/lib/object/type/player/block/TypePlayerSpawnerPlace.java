package com.guillaumevdn.questcreator.lib.object.type.player.block;

import java.util.List;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.CreatureSpawner;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.gcore.lib.object.ObjectUtils;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.lib.event.blockstate.BlockStatePlaceEvent;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.EventRegistry;
import com.guillaumevdn.questcreator.lib.object.ObjectProgression;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeEventGoalCustom;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallBranchProgress;

/**
 * @author GuillaumeVDN
 */
public class TypePlayerSpawnerPlace extends QuestObjectTypeEventGoalCustom<BlockStatePlaceEvent> {

	public TypePlayerSpawnerPlace(String id) {
		super(id, CommonMats.DIRT, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				EventRegistry.inst().BLOCK_PLACE);
	}

	// ----- elements
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.addEntityTypeList("spawn_types", Need.optional(), TextEditorQC.descriptionObjectTypePlayerSpawnerPlaceTypes);
	}

	// ----- call
	@Override
	protected boolean match(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression, BlockStatePlaceEvent event,
			Player eventPlayer) {
		if (!event.getBlock().getType().equals(Material.SPAWNER)) {
			return false;
		}
		CreatureSpawner spawner = ObjectUtils.castOrNull(event.getBlock(), CreatureSpawner.class);
		if (spawner == null) {
			return false;
		}
		List<EntityType> spawnTypes = object.parseElementAsList("spawn_types", EntityType.class, call).orEmptyList();
		if (!spawnTypes.isEmpty() && !spawnTypes.contains(spawner.getSpawnedType())) {
			WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer,
					() -> ">>>> expected one of spawn type " + spawnTypes + ", found " + spawner.getSpawnedType());
			return false;
		}
		return true;
	}

	@Override
	protected Location findLocationToMatch(AbstractElementQuestObject object, QuestCallBranchProgress call, BlockStatePlaceEvent event, Player eventPlayer) {
		return event.getBlock().getLocation();
	}

}
