package com.guillaumevdn.questcreator.integration.mmoitems;

import com.guillaumevdn.gcore.lib.integration.Integration;
import com.guillaumevdn.questcreator.integration.IntegrationInstanceQC;

/**
 * @author GuillaumeVDN
 */
public class IntegrationInstanceMMOItems extends IntegrationInstanceQC {

	public IntegrationInstanceMMOItems(Integration integration) {
		super(integration);

		// there's an event for crafting, but for some damn reason it is NOT triggered, so I have to use this workaround

		/*
		 * registerEvent(InventoryClickEvent.class, EventPriority.LOW, true, event -> { if (!(event instanceof CraftItemEvent)
		 * && event.getInventory() instanceof CraftingInventory && event.getSlotType().equals(SlotType.RESULT)) {
		 * Bukkit.getLogger().info("yo ? clicked " + event.getCurrentItem() + ", inv item " +
		 * event.getInventory().getItem(event.getSlot()) + event.getInventory().getItem(event.getRawSlot()));
		 * CustomEvents.handleCraft(event, 2, true); } });
		 */
	}

}
