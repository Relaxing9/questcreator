package com.guillaumevdn.questcreator.integration.skillapi;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import com.guillaumevdn.questcreator.QuestCreator;
import com.sucy.skill.api.event.PlayerCastSkillEvent;
import com.sucy.skill.api.event.PlayerExperienceGainEvent;
import com.sucy.skill.api.event.PlayerSkillUpgradeEvent;

public class EventsSkillAPI implements Listener {

	@EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
	public void event(PlayerExperienceGainEvent event) {
		QuestCreator.inst().getQuestManager().progressAttemptPlayerEvent(event, event.getPlayerData().getPlayer(), null);
	}

	@EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
	public void event(PlayerCastSkillEvent event) {
		QuestCreator.inst().getQuestManager().progressAttemptPlayerEvent(event, event.getPlayer(), null);
	}

	@EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
	public void event(PlayerSkillUpgradeEvent event) {
		QuestCreator.inst().getQuestManager().progressAttemptPlayerEvent(event, event.getPlayerData().getPlayer(), null);
	}

}
