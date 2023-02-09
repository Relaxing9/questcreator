package com.guillaumevdn.questcreator.listeners;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityTargetEvent;
import org.bukkit.event.entity.SpawnerSpawnEvent;

import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.data.BoardLocalQC;
import com.guillaumevdn.questcreator.lib.quest.QuestUtils;

/**
 * @author GuillaumeVDN
 */
public class EntityEvents implements Listener {

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void event(EntityDeathEvent event) {
		QuestCreator.inst().operateSyncLater(() -> {
			BoardLocalQC.inst().removeLinkedQuestEntity(event.getEntity().getUniqueId());
			BoardLocalQC.inst().removeSpawnerSpawnedEntity(event.getEntity().getUniqueId());
		}, 10);
	}

	@EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
	public void event(EntityTargetEvent event) {
		if (event.getTarget() instanceof Player) {
			if (!QuestUtils.canInteractWithPotentiallyLinkedEntity(event.getEntity(), (Player) event.getTarget())) {
				event.setCancelled(true);
			}
		}
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void event(SpawnerSpawnEvent event) {
		BoardLocalQC.inst().setSpawnerSpawnedEntity(event.getEntity().getUniqueId());
	}

}
