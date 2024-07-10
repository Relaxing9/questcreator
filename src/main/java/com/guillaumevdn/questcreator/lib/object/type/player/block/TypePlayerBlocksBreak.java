package com.guillaumevdn.questcreator.lib.object.type.player.block;

import java.util.HashMap;
import java.util.Map;

import org.bukkit.Location;
import org.bukkit.block.BlockState;
import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.concurrency.RWWeakHashMap;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.data.BoardLocalPlayerBlocksQC;
import com.guillaumevdn.questcreator.lib.element.container.ElementBlockObjective;
import com.guillaumevdn.questcreator.lib.element.list.ElementBlockObjectiveList;
import com.guillaumevdn.questcreator.lib.event.blockstate.BlockStateBreakEvent;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.EventRegistry;
import com.guillaumevdn.questcreator.lib.object.ObjectProgression;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeEvent;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallBranchProgress;

/**
 * @author GuillaumeVDN
 */
public class TypePlayerBlocksBreak extends QuestObjectTypeEvent<BlockStateBreakEvent> {

	public TypePlayerBlocksBreak(String id) {
		super(id, CommonMats.DIRT, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				EventRegistry.inst().BLOCK_BREAK);
	}

	// ----- elements
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		object.add(new ElementBlockObjectiveList(object, "goals", true, true, Need.required(), TextEditorQC.descriptionObjectTypeGenericBlockObjectives));
		object.addBoolean("allow_player_blocks", Need.optional(true), TextEditorQC.descriptionObjectTypePlayerBlocksBreakAllowPlayerBlocks);
		object.addText("allow_player_blocks_error_message", Need.optional(), TextEditorQC.descriptionObjectTypePlayerBlocksBreakAllowPlayerBlocksErrorMessage);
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
	private RWWeakHashMap<BlockStateBreakEvent, Map<ElementBlockObjective, Integer>> matchingBlocks = new RWWeakHashMap<>(1, 1f); // kind of dirty, but this
																																	// avoids the need of
																																	// re-checking which entity
																																	// matches when performing
																																	// effects

	@Override
	protected boolean match(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression, BlockStateBreakEvent event,
			Player eventPlayer) {

		Map<ElementBlockObjective, Integer> matching = new HashMap<>();
		boolean hadPlayerBlocks = false;
		boolean allowPlayerBlocks = object.directParseOrElse("allow_player_blocks", call, false);

		// find matching blocks
		ElementBlockObjectiveList blocks = object.getElementAs("goals");

		for (BlockState eventBlock : event.getBlocks()) {
			ElementBlockObjective matchingBlock = blocks.values().stream().filter(b -> !progression.isComplete(b.getId()))
					.filter(b -> b.match(eventBlock, call)).findFirst().orElse(null);
			if (matchingBlock == null) {
				continue; // no matching block
			}
			if (!allowPlayerBlocks && BoardLocalPlayerBlocksQC.inst().wasPlacedByPlayer(eventBlock)) {
				hadPlayerBlocks = true;
				continue; // disallow player blocks
			}
			matching.compute(matchingBlock, (__, existing) -> existing == null ? 1 : existing + 1);
		}

		// notify player blocks that can't be progressed
		if (hadPlayerBlocks) {
			WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer, () -> ">>>> block was placed by player");
			object.directParseAndIfPresentDo("allow_player_blocks_error_message", call, (Text text) -> text.send(eventPlayer));
		}

		// no matching blocks
		if (matching.isEmpty()) {
			if (!hadPlayerBlocks) {
				WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer, () -> ">>>> no matching block found for "
						+ StringUtils.toTextString(", ", event.getBlocks().stream().map(state -> Mat.fromBlock(state).orAir())));
			}
			return false;
		}

		// done
		matchingBlocks.put(event, matching);
		return true;
	}

	@Override
	protected Location findLocationToMatch(AbstractElementQuestObject object, QuestCallBranchProgress call, BlockStateBreakEvent event, Player eventPlayer) {
		return event.getBlocks().stream().findFirst().map(block -> block.getLocation()).orElse(null);
	}

	@Override
	protected void performEffectsAndAlterProgression(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression,
			BlockStateBreakEvent event, Player eventPlayer) {
		Map<ElementBlockObjective, Integer> matching = matchingBlocks.remove(event);
		if (matching != null) {
			matching.forEach((goal, amount) -> progression.alterPart(goal.getId(), amount.doubleValue()));
		} else {
			QuestCreator.inst().getMainLogger().error("Found null matching block for quest " + call.getQuest().getModelId() + " at object "
					+ call.getBranch().getBranchId() + "/" + object.getId(), new Error());
		}
	}

}
