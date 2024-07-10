package com.guillaumevdn.questcreator.lib.object.type.player.block;

import java.util.HashMap;
import java.util.stream.Collectors;

import org.bukkit.Location;
import org.bukkit.block.BlockState;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;

import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.concurrency.RWWeakHashMap;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.gcore.lib.reflection.ReflectionObject;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.lib.element.container.ElementBlockObjective;
import com.guillaumevdn.questcreator.lib.element.list.ElementBlockObjectiveList;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.ObjectProgression;
import com.guillaumevdn.questcreator.lib.object.QuestObjectEvent;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeEvent;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallBranchProgress;

/**
 * @author GuillaumeVDN
 */
public abstract class AbstractTypePlayerBlocks<T extends Event> extends QuestObjectTypeEvent<T> {

	private final String getBlockStateMethod;

	public AbstractTypePlayerBlocks(String id, Mat icon, PositionNeed positionNeed, AllowDynamicProgression allowDynamicProgression,
			AllowItemsNeeded allowItemsNeeded, AllowProgressConditions allowProgressConditions, QuestObjectEvent<T> event, String getBlockStateMethod) {
		super(id, icon, positionNeed, allowDynamicProgression, allowItemsNeeded, allowProgressConditions, event);
		this.getBlockStateMethod = getBlockStateMethod;
	}

	private BlockState getBlockState(Event event) {
		try {
			return ReflectionObject.of(event).invokeMethod(getBlockStateMethod).orNull();
		} catch (Throwable ignored) {
			return null;
		}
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
	private RWWeakHashMap<T, ElementBlockObjective> matchingBlocks = new RWWeakHashMap<>(1, 1f); // kind of dirty, but this avoids the need of re-checking which
																									// entity matches when performing effects

	@Override
	protected boolean match(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression, T event, Player eventPlayer) {
		// get block
		BlockState eventBlock = getBlockState(event);
		if (eventBlock == null) {
			return false;
		}

		// find matching block
		ElementBlockObjectiveList blocks = object.getElementAs("goals");
		ElementBlockObjective matchingBlock = blocks.values().stream().filter(b -> !progression.isComplete(b.getId())).filter(b -> b.match(eventBlock, call))
				.findFirst().orElse(null);
		if (matchingBlock == null) {
			WorkerQC.inst()
					.logSpam(call.getQuest(), event, eventPlayer, () -> ">>>> no matching block found for " + Mat.fromBlock(eventBlock).orAir()
							+ ", expected one of "
							+ blocks.values().stream().flatMap(obj -> obj.getTypes().parseGeneric().orEmptyList().stream()).collect(Collectors.toList()));
			return false;
		}

		// done
		matchingBlocks.put(event, matchingBlock);
		return true;
	}

	@Override
	protected Location findLocationToMatch(AbstractElementQuestObject object, QuestCallBranchProgress call, T event, Player eventPlayer) {
		return getBlockState(event).getLocation(); // block won't be null, match() is called before this
	}

	@Override
	protected void performEffectsAndAlterProgression(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression, T event,
			Player eventPlayer) {
		ElementBlockObjective matchingBlock = matchingBlocks.remove(event);
		if (matchingBlock != null) {
			progression.alterPart(matchingBlock.getId(), 1d);
		} else {
			QuestCreator.inst().getMainLogger().error("Found null matching block for quest " + call.getQuest().getModelId() + " at object "
					+ call.getBranch().getBranchId() + "/" + object.getId(), new Error());
		}
	}

}
