package com.guillaumevdn.questcreator.lib.coop;

import org.bukkit.entity.Player;

import com.guillaumevdn.questcreator.lib.coop.PartyUtils.Type;

/**
 * @author GuillaumeVDN
 */
public interface PartyManager {

	Type getType();

	Party retrieve(Player player);

}
