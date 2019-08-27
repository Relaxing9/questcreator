package com.guillaumevdn.questcreator.listeners;

import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ExpBottleEvent;
import org.bukkit.event.entity.PotionSplashEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.projectiles.ProjectileSource;

import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QuestCreator;

public class ProjectileEvents implements Listener {

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void event(PotionSplashEvent event) {
		projectileChecks(event, event.getEntity());
	}

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void event(ProjectileHitEvent event) {
		projectileChecks(event, event.getEntity());
	}

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void event(ExpBottleEvent event) {
		projectileChecks(event, event.getEntity());
	}

	private void projectileChecks(Event event, Projectile projectile) {
		ProjectileSource source = ((Projectile) projectile).getShooter();
		if (Utils.instanceOf(source, Player.class)) {
			QuestCreator.inst().getQuestManager().progressAttemptPlayerEvent(event, (Player) source, null);
		}
	}

}
