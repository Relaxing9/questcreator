package com.guillaumevdn.questcreator.migration.v6_0.config;

import org.bukkit.inventory.ItemStack;

import net.Indyuce.mmoitems.MMOItems;
import net.Indyuce.mmoitems.api.Type;

/**
 * @author GuillaumeVDN
 */
public class MMOItemsUtils {

	public static ItemStack buildItem(String itemType, String itemId) throws Throwable {
		return MMOItems.plugin.getItem(Type.get(itemType.toUpperCase()), itemId);
	}

}
