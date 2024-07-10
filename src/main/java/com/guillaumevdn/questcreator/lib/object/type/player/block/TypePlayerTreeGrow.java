package com.guillaumevdn.questcreator.lib.object.type.player.block;

import org.bukkit.Location;
import org.bukkit.TreeType;
import org.bukkit.entity.Player;
import org.bukkit.event.world.StructureGrowEvent;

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
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeEventGoalCustom;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallBranchProgress;

/**
 * @author GuillaumeVDN
 */
public class TypePlayerTreeGrow extends QuestObjectTypeEventGoalCustom<StructureGrowEvent> {

	public TypePlayerTreeGrow(String id) {
		super(id, CommonMats.OAK_LOG, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				EventRegistry.inst().STRUCTURE_GROW);
	}

	// ----- elements
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.addTreeType("tree_type", Need.optional(), TextEditorQC.descriptionObjectTypePlayerTreeGrowTreeType);
	}

	// ----- call
	@Override
	protected boolean match(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression, StructureGrowEvent event,
			Player eventPlayer) {
		TreeType treeType = object.directParseOrNull("tree_type", call);
		if (treeType != null && !treeType.equals(event.getSpecies())) {
			WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer, () -> ">>>> expecting tree type " + treeType + " but found " + event.getSpecies());
			return false;
		}
		if (event.getBlocks().stream().anyMatch(b -> b.getType().name().contains("SAPLING"))) { // only a sapling, this means the tree couldn't grow (cancelled
																								// by block or something ; yes, the event does still trigger...)
			WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer, () -> ">>>> found a sapling in event blocks, where's my tree ?");
			return false;
		}
		return true;
	}

	@Override
	protected Location findLocationToMatch(AbstractElementQuestObject object, QuestCallBranchProgress call, StructureGrowEvent event, Player eventPlayer) {
		return event.getLocation();
	}

}
