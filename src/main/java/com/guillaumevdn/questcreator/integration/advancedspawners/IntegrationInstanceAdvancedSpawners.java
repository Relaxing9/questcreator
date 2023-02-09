package com.guillaumevdn.questcreator.integration.advancedspawners;

import org.bukkit.Bukkit;

import com.guillaumevdn.gcore.lib.integration.Integration;
import com.guillaumevdn.questcreator.integration.IntegrationInstanceQC;

import gcspawners.AdvancedEntityDeathEvent;

/**
 * @author GuillaumeVDN
 */
public class IntegrationInstanceAdvancedSpawners extends IntegrationInstanceQC {

	public IntegrationInstanceAdvancedSpawners(Integration integration) {
		super(integration);
		// events
		registerEvent(AdvancedEntityDeathEvent.class, event -> {
			Bukkit.getLogger().info(event.getEntityType() + " / " + event.getStackAmount());
		});
	}

}
