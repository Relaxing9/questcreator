package com.guillaumevdn.questcreator.integration.mythicmobs.v4;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import com.guillaumevdn.gcore.lib.integration.Integration;
import com.guillaumevdn.gcore.lib.plugin.PluginUtils;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.integration.IntegrationInstanceQC;
import com.guillaumevdn.questcreator.integration.mythicmobs.v4.event.MythicMobDeathNearPlayerEvent;
import com.guillaumevdn.questcreator.integration.mythicmobs.v4.object.TypePlayerMythicMobsMobsDeathNearby;
import com.guillaumevdn.questcreator.integration.mythicmobs.v4.object.TypePlayerMythicMobsMobsKill;
import com.guillaumevdn.questcreator.integration.mythicmobs.v4.object.TypeServerMythicMobsMobsKill;
import com.guillaumevdn.questcreator.integration.mythicmobs.v4.object.TypeServerMythicMobsMobsKillLinked;
import com.guillaumevdn.questcreator.integration.mythicmobs.v4.object.TypeServerMythicMobsMobsSignal;
import com.guillaumevdn.questcreator.integration.mythicmobs.v4.object.TypeServerMythicMobsMobsSpawn;
import com.guillaumevdn.questcreator.lib.object.EventRegistry;
import com.guillaumevdn.questcreator.lib.object.QuestObjectEvent;

import io.lumine.xikage.mythicmobs.api.bukkit.events.MythicMobDeathEvent;

/**
 * @author GuillaumeVDN
 */
public class IntegrationInstanceMythicMobsV4 extends IntegrationInstanceQC {

	public static final QuestObjectEvent<MythicMobDeathEvent> EVENT_MOB_DEATH = EventRegistry.inst().register(MythicMobDeathEvent.class, "getKiller");
	{
		EVENT_MOB_DEATH.setPreProcessor((event, player) -> {
			// generate "death near" events for players who have that object
			Location loc = event.getEntity().getLocation();
			for (Player pl : loc.getWorld().getPlayers()) {
				if (WorkerQC.inst().hasQuestsToProcess(MythicMobDeathNearPlayerEvent.class, pl.getUniqueId())) {
					double distance = pl.getLocation().distance(loc);
					if (distance < 75d) {
						Bukkit.getPluginManager().callEvent(new MythicMobDeathNearPlayerEvent(event, pl, distance)); // trigger death near player object
					}
				}
			}
			// progress quests automatically only if there's a killer (only object mob kill would progress automatically from this
			// and it's pointless if there's no player)
			return player != null;
		});
	}

	public IntegrationInstanceMythicMobsV4(Integration integration) {
		super(integration);

		// objects
		registerObjectType("PLAYER_MYTHICMOBS_MOBS_KILL", TypePlayerMythicMobsMobsKill.class);
		registerObjectType("PLAYER_MYTHICMOBS_MOBS_DEATH_NEARBY", TypePlayerMythicMobsMobsDeathNearby.class);
		registerObjectType("SERVER_MYTHICMOBS_MOBS_SIGNAL", TypeServerMythicMobsMobsSignal.class);
		registerObjectType("SERVER_MYTHICMOBS_MOBS_KILL", TypeServerMythicMobsMobsKill.class);
		registerObjectType("SERVER_MYTHICMOBS_MOBS_KILL_LINKED", TypeServerMythicMobsMobsKillLinked.class);
		registerObjectType("SERVER_MYTHICMOBS_MOBS_SPAWN", TypeServerMythicMobsMobsSpawn.class);
	}

	public static boolean isVersion5() {
		Plugin plugin = PluginUtils.getPlugin("MythicMobs");
		Integer version = plugin == null ? null : StringUtils.getUniqueVersionNumber(plugin.getDescription().getVersion());
		int expected = StringUtils.getUniqueVersionNumber("5.0.0");
		return version != null && version >= expected;
	}

}
