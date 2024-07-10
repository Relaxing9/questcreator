package com.guillaumevdn.questcreator.task.event;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.function.Consumer;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import com.guillaumevdn.gcore.lib.function.ThrowableRunnable;
import com.guillaumevdn.gcore.lib.gui.PlayerInventoryState;
import com.guillaumevdn.gcore.lib.object.ObjectUtils;
import com.guillaumevdn.gcore.lib.tuple.Pair;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.lib.branch.Branch;
import com.guillaumevdn.questcreator.lib.object.EventRegistry;
import com.guillaumevdn.questcreator.lib.object.ObjectProgression;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeEvent;
import com.guillaumevdn.questcreator.lib.object.type.player.item.PlayerInventoryChangedQuestEvent;
import com.guillaumevdn.questcreator.lib.quest.Quest;

/**
 * @author GuillaumeVDN
 */
public class InventoryChangedTask implements ThrowableRunnable {

	private static final PlayerInventoryState EMPTY_STATE = new PlayerInventoryState();
	private WeakHashMap<Player, PlayerInventoryState> previous = new WeakHashMap<>();
	private Set<ObjectProgression> checkedAtLeastOnce = Collections.newSetFromMap(new WeakHashMap<>());

	@Override
	public void run() {
		WorkerQC.inst().copyQuestsToProcess(PlayerInventoryChangedQuestEvent.class).forEach(quest -> {
			// check progression, to maybe force the check at least once for the whole inventory
			List<ObjectProgression> progressions = new ArrayList<>();
			Consumer<Branch> addBranchProgressions = branch -> {
				for (AbstractElementQuestObject object : branch.getObjects(quest)) {
					ObjectUtils.ifCanBeCasted(object.getType(), QuestObjectTypeEvent.class,
							__ -> progressions.add(branch.getObjectProgression(object.getId())));
				}
			};
			quest.iterateBranches((__, branch) -> addBranchProgressions.accept(branch));
			ObjectUtils.ifCanBeCasted(quest, Quest.class, q -> {
				q.iterateIndividualBranches((__, ___, branch) -> addBranchProgressions.accept(branch));
			});
			// mark as checked
			boolean forceQuest = false;
			for (ObjectProgression prog : progressions) {
				if (checkedAtLeastOnce.add(prog)) {
					forceQuest = true; // if not yet checked, force
				}
			}

			// process players
			for (Player player : quest.getOnlinePlayers()) {
				PlayerInventoryState prev = forceQuest ? EMPTY_STATE : previous.getOrDefault(player, EMPTY_STATE);
				PlayerInventoryState curr = new PlayerInventoryState(player);
				Pair<Map<Integer, ItemStack>, Map<Integer, ItemStack>> changes = prev.findChanges(curr);

				Map<Integer, ItemStack> removed = changes.getA();
				Map<Integer, ItemStack> added = changes.getB();
				if (!(removed.isEmpty() && added.isEmpty())) {
					EventRegistry.inst().PLAYER_INVENTORY_CHANGED.onEvent(new PlayerInventoryChangedQuestEvent(player, removed, added));
				}
				previous.put(player, curr);
			}
		});
	}

}
