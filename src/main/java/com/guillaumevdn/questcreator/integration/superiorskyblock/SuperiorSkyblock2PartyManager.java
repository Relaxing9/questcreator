package com.guillaumevdn.questcreator.integration.superiorskyblock;

import java.util.stream.Collectors;

import org.bukkit.entity.Player;

import com.bgsoftware.superiorskyblock.api.SuperiorSkyblockAPI;
import com.bgsoftware.superiorskyblock.api.island.Island;
import com.guillaumevdn.questcreator.lib.coop.Party;
import com.guillaumevdn.questcreator.lib.coop.PartyManager;
import com.guillaumevdn.questcreator.lib.coop.PartyUtils.Type;

/**
 * @author GuillaumeVDN
 */
public class SuperiorSkyblock2PartyManager implements PartyManager {

	@Override
	public Type getType() {
		return Type.GUILD;
	}

	@Override
	public Party retrieve(Player player) {
		Island island = SuperiorSkyblockAPI.getPlayer(player).getIsland();
		Player leader = island == null ? null : island.getOwner().asPlayer();
		return leader == null ? null
				: new Party(leader,
						island.getIslandMembers(false).stream().map(member -> member.asPlayer()).filter(p -> p != null).collect(Collectors.toList()));
	}

}
