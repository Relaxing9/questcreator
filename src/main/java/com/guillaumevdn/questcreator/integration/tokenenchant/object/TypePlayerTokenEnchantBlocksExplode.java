package com.guillaumevdn.questcreator.integration.tokenenchant.object;

import java.util.HashMap;
import java.util.Map;

import org.bukkit.block.Block;
import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.concurrency.RWWeakHashMap;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.lib.element.container.ElementBlockObjective;
import com.guillaumevdn.questcreator.lib.element.list.ElementBlockObjectiveList;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.EventRegistry;
import com.guillaumevdn.questcreator.lib.object.ObjectProgression;
import com.guillaumevdn.questcreator.lib.object.QuestObjectEvent;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeEvent;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallBranchProgress;
import com.vk2gpz.tokenenchant.event.TEBlockExplodeEvent;

/**
 * @author GuillaumeVDN
 */
public class TypePlayerTokenEnchantBlocksExplode extends QuestObjectTypeEvent<TEBlockExplodeEvent> {

	public static final QuestObjectEvent EVENT = EventRegistry.inst().register(TEBlockExplodeEvent.class, "getPlayer");

	public TypePlayerTokenEnchantBlocksExplode(String id) {
		super(id, CommonMats.TNT, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.YES, AllowProgressConditions.YES, EVENT);
	}

	// ----- elements/goals
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		object.add(new ElementBlockObjectiveList(object, "goals", true, true, Need.required(), TextEditorQC.descriptionObjectTypeGenericBlockObjectives));
	}

	@Override
	public ObjectProgression buildGoals(AbstractElementQuestObject object, AbstractQuest quest) {
		ObjectProgression progression = new ObjectProgression(new HashMap<>());
		ElementBlockObjectiveList blocks = object.getElementAs("goals");
		if (blocks.isEmpty()) {
			progression.setDefault(1d, 1d); // skip object if no blocks are configured
		} else {
			blocks.values().forEach(block -> progression.setPart(block.getId(), block.getInitialProgression().parse(quest).orElse(0d),
					block.getGoal().parse(quest).orElse(0d)));
		}
		return progression;
	}

	// ----- call
	private RWWeakHashMap<TEBlockExplodeEvent, Map<ElementBlockObjective, Integer>> matchingBlocks = new RWWeakHashMap<>(1, 1f); // kind of dirty, but this
																																	// avoids the need of
																																	// re-checking which block
																																	// matches when performing
																																	// effects

	@Override
	protected boolean match(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression, TEBlockExplodeEvent event,
			Player eventPlayer) {
		// find matching blocks
		Map<ElementBlockObjective, Integer> matching = new HashMap<>();
		ElementBlockObjectiveList blocks = object.getElementAs("goals");
		for (Block block : event.blockList()) {
			ElementBlockObjective match = blocks.values().stream().filter(b -> b.match(block.getState(), call)).findFirst().orElse(null);
			if (match != null) {
				matching.compute(match, (__, curr) -> curr == null ? 1 : curr + 1);
			}
		}
		if (matching.isEmpty()) {
			WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer, () -> ">>>> no matching blocks found");
			return false;
		}
		// done
		matchingBlocks.put(event, matching);
		return true;
	}

	@Override
	protected void performEffectsAndAlterProgression(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression,
			TEBlockExplodeEvent event, Player eventPlayer) {
		Map<ElementBlockObjective, Integer> matching = matchingBlocks.remove(event);
		if (matching != null) {
			matching.forEach((objective, count) -> progression.alterPart(objective.getId(), count));
		} else {
			QuestCreator.inst().getMainLogger().error("Found null matching blocks for quest " + call.getQuest().getModelId() + " at object "
					+ call.getBranch().getBranchId() + "/" + object.getId(), new Error());
		}
	}

}
