package com.guillaumevdn.questcreator.integration.autosell;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.integration.Integration;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.integration.IntegrationInstanceQC;
import com.guillaumevdn.questcreator.lib.event.blockstate.BlockStateBreakEvent;
import com.guillaumevdn.questcreator.lib.object.EventRegistry;
import com.guillaumevdn.questcreator.lib.quest.QuestUtilsProgress;

import me.clip.autosell.events.DropsToInventoryEvent;

/**
 * @author GuillaumeVDN
 */
public class IntegrationInstanceAutoSell extends IntegrationInstanceQC {

	public IntegrationInstanceAutoSell(Integration integration) {
		super(integration);
		// events
		registerEvent(DropsToInventoryEvent.class, event -> {
			BlockStateBreakEvent ev = new BlockStateBreakEvent(CollectionUtils.asList(event.getBlock().getState()), event.getPlayer());
			WorkerQC.inst().copyQuestsToProcess(ev, event.getPlayer()).forEach(quest -> {
				QuestUtilsProgress.progressAttemptQuest(quest, EventRegistry.inst().BLOCK_BREAK, ev, ev.getPlayer());
			});
		});
	}

}
