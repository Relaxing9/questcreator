package com.guillaumevdn.questcreator.integration.mcrpg;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import com.guillaumevdn.questcreator.QuestCreator;

import us.eunoians.mcrpg.api.events.mcrpg.AbilityActivateEvent;
import us.eunoians.mcrpg.api.events.mcrpg.AbilityUpgradeEvent;
import us.eunoians.mcrpg.api.events.mcrpg.McRPGPlayerExpGainEvent;
import us.eunoians.mcrpg.api.events.mcrpg.McRPGPlayerLevelChangeEvent;

public class EventsMcRPG implements Listener {

	@EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
	public void event(AbilityActivateEvent event) {
		QuestCreator.inst().getQuestManager().progressAttemptPlayerEvent(event, event.getMcRPGPlayer().getPlayer(), null);
	}

	@EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
	public void event(AbilityUpgradeEvent event) {
		QuestCreator.inst().getQuestManager().progressAttemptPlayerEvent(event, event.getMcRPGPlayer().getPlayer(), null);
	}

	@EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
	public void event(McRPGPlayerLevelChangeEvent event) {
		QuestCreator.inst().getQuestManager().progressAttemptPlayerEvent(event, event.getMcRPGPlayer().getPlayer(), null);
	}

	@EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
	public void event(McRPGPlayerExpGainEvent event) {
		QuestCreator.inst().getQuestManager().progressAttemptPlayerEvent(event, event.getMcRPGPlayer().getPlayer(), null);
	}

}
