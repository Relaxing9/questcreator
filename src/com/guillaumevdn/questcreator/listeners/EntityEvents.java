package com.guillaumevdn.questcreator.listeners;

import org.bukkit.entity.AnimalTamer;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.EntityBlockFormEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityPortalEnterEvent;
import org.bukkit.event.entity.EntityPortalExitEvent;
import org.bukkit.event.entity.EntityTameEvent;
import org.bukkit.event.entity.EntityTargetEvent;
import org.bukkit.event.entity.HorseJumpEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.spigotmc.event.entity.EntityDismountEvent;
import org.spigotmc.event.entity.EntityMountEvent;

import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.event.PlayerTradedVillagerEvent;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.quest.Quest;

public class EntityEvents implements Listener {

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void event(EntityDeathEvent event) {
		if (event instanceof PlayerDeathEvent) return;
		if (Utils.instanceOf(event.getEntity().getKiller(), Player.class)) {
			QuestCreator.inst().getQuestManager().progressAttemptPlayerEvent(event, (Player) event.getEntity().getKiller(), null);
		}
	}

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void event(EntityMountEvent event) {
		Entity passenger = event.getEntity().getPassenger();
		if (Utils.instanceOf(passenger, Player.class)) {
			QuestCreator.inst().getQuestManager().progressAttemptPlayerEvent(event, (Player) passenger, null);
		}
	}

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void event(EntityDismountEvent event) {
		Entity passenger = event.getEntity().getPassenger();
		if (Utils.instanceOf(passenger, Player.class)) {
			QuestCreator.inst().getQuestManager().progressAttemptPlayerEvent(event, (Player) passenger, null);
		}
	}

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void event(EntityTameEvent event) {
		AnimalTamer owner = event.getOwner();
		if (Utils.instanceOf(owner, Player.class)) {
			QuestCreator.inst().getQuestManager().progressAttemptPlayerEvent(event, (Player) owner, null);
		}
	}

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void event(EntityBlockFormEvent event) {
		Entity entity = event.getEntity();
		if (Utils.instanceOf(entity, Player.class)) {
			QuestCreator.inst().getQuestManager().progressAttemptPlayerEvent(event, (Player) entity, null);
		}
	}

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void event(EntityPortalEnterEvent event) {
		Entity entity = event.getEntity();
		if (Utils.instanceOf(entity, Player.class)) {
			QuestCreator.inst().getQuestManager().progressAttemptPlayerEvent(event, (Player) entity, null);
		}
	}

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void event(EntityPortalExitEvent event) {
		Entity entity = event.getEntity();
		if (Utils.instanceOf(entity, Player.class)) {
			QuestCreator.inst().getQuestManager().progressAttemptPlayerEvent(event, (Player) entity, null);
		}
	}

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void event(EntityDamageByEntityEvent event) {
		if (event.getDamager() instanceof Player) {
			Player player = (Player) event.getDamager();
			Entity mob = event.getEntity();
			for (Quest quest : Utils.asList(QuestCreator.inst().getData().getQuests().getAll().values())) {
				if (quest.isMobLinked(mob)) {
					if (quest.isUser(new UserInfo(player))) {
						return;
					} else {
						event.setCancelled(true);
						QCLocale.MSG_QUESTCREATOR_CANTDAMAGEMOB.send(player);
					}
				}
			}
			// TODO : PLAYER_MOB_DAMAGE object
		} else if (event.getEntity() instanceof Player) {
			Player player = (Player) event.getEntity();
			Entity mob = event.getDamager();
			for (Quest quest : Utils.asList(QuestCreator.inst().getData().getQuests().getAll().values())) {
				if (quest.isMobLinked(mob)) {
					if (quest.isUser(new UserInfo(player))) {
						return;
					} else {
						event.setCancelled(true);
					}
				}
			}
			// TODO : PLAYER_MOB_DAMAGED object
		}
	}

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void event(EntityTargetEvent event) {
		if (event.getTarget() instanceof Player) {
			Player player = (Player) event.getTarget();
			Entity mob = event.getEntity();
			for (Quest quest : Utils.asList(QuestCreator.inst().getData().getQuests().getAll().values())) {
				if (quest.isMobLinked(mob)) {
					event.setCancelled(!quest.isUser(new UserInfo(player)));
					return;
				}
			}
		}
	}

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void event(HorseJumpEvent event) {
		try {
			Object horse = event.getClass().getMethod("getEntity").invoke(event);
			Object passenger = horse != null ? horse.getClass().getMethod("getPassenger").invoke(horse) : null;
			if (Utils.instanceOf(passenger, Player.class)) {
				QuestCreator.inst().getQuestManager().progressAttemptPlayerEvent(event, (Player) passenger, null);
			}
		} catch (Throwable exception) {
			exception.printStackTrace();
		}
	}

	@EventHandler(priority = EventPriority.HIGHEST)
	public void event(PlayerTradedVillagerEvent event) {
		QuestCreator.inst().getQuestManager().progressAttemptPlayerEvent(event, event.getPlayer(), null);
	}

}
