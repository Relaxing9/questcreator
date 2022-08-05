package com.guillaumevdn.questcreator.migration.v6_0.data;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.bukkit.inventory.ItemStack;

/**
 * @author GuillaumeVDN
 */
public class V6LocalBoard {

	public Map<UUID, List<ItemStack>> respawnGive = new HashMap<>();

}
