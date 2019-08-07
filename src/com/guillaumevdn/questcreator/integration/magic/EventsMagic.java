package com.guillaumevdn.questcreator.integration.magic;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import com.elmakers.mine.bukkit.api.event.AddSpellEvent;
import com.elmakers.mine.bukkit.api.event.CastEvent;
import com.elmakers.mine.bukkit.api.event.CraftWandEvent;
import com.elmakers.mine.bukkit.api.event.MagicMobDeathEvent;
import com.elmakers.mine.bukkit.api.event.PathUpgradeEvent;
import com.elmakers.mine.bukkit.api.event.SpellUpgradeEvent;
import com.elmakers.mine.bukkit.api.event.WandActivatedEvent;
import com.elmakers.mine.bukkit.api.event.WandDeactivatedEvent;
import com.guillaumevdn.questcreator.QuestCreator;

public class EventsMagic implements Listener {

	@EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
	public void event(MagicMobDeathEvent event) {
		if (event.getPlayer() != null) {
			QuestCreator.inst().getQuestManager().progressAttemptPlayerEvent(event, event.getPlayer(), null);
		}
	}

	@EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
	public void event(AddSpellEvent event) {
		if (event.getMage().getPlayer() != null) {
			QuestCreator.inst().getQuestManager().progressAttemptPlayerEvent(event, event.getMage().getPlayer(), null);
		}
	}

	@EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
	public void event(CastEvent event) {
		if (event.getMage().getPlayer() != null) {
			QuestCreator.inst().getQuestManager().progressAttemptPlayerEvent(event, event.getMage().getPlayer(), null);
		}
	}

	@EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
	public void event(CraftWandEvent event) {
		if (event.getMage().getPlayer() != null) {
			QuestCreator.inst().getQuestManager().progressAttemptPlayerEvent(event, event.getMage().getPlayer(), null);
		}
	}

	@EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
	public void event(PathUpgradeEvent event) {
		if (event.getMage().getPlayer() != null) {
			QuestCreator.inst().getQuestManager().progressAttemptPlayerEvent(event, event.getMage().getPlayer(), null);
		}
	}

	@EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
	public void event(SpellUpgradeEvent event) {
		if (event.getMage().getPlayer() != null) {
			QuestCreator.inst().getQuestManager().progressAttemptPlayerEvent(event, event.getMage().getPlayer(), null);
		}
	}

	@EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
	public void event(WandActivatedEvent event) {
		if (event.getMage().getPlayer() != null) {
			QuestCreator.inst().getQuestManager().progressAttemptPlayerEvent(event, event.getMage().getPlayer(), null);
		}
	}

	@EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
	public void event(WandDeactivatedEvent event) {
		if (event.getMage().getPlayer() != null) {
			QuestCreator.inst().getQuestManager().progressAttemptPlayerEvent(event, event.getMage().getPlayer(), null);
		}
	}

}
