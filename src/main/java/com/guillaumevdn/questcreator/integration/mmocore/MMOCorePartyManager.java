package com.guillaumevdn.questcreator.integration.mmocore;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.object.ObjectUtils;
import com.guillaumevdn.questcreator.lib.coop.Party;
import com.guillaumevdn.questcreator.lib.coop.PartyManager;
import com.guillaumevdn.questcreator.lib.coop.PartyUtils.Type;

/**
 * @author GuillaumeVDN
 */
public class MMOCorePartyManager implements PartyManager {

	@Override
	public Type getType() {
		return Type.PARTY;
	}

	@Override
	public Party retrieve(Player player) {
		try {
			net.Indyuce.mmocore.party.provided.Party party = ObjectUtils.castOrNull(net.Indyuce.mmocore.api.player.PlayerData.get(player).getParty(),
					net.Indyuce.mmocore.party.provided.Party.class); // other parties are implementations from other plugins if I understood correctly
			Player leader = party == null ? null : party.getOwner().getPlayer();
			List<Player> members = new ArrayList<>();
			if (party != null) {
				party.getMembers().forEach(data -> members.add(data.getPlayer())); // what do you meaaan I can't collect them directly
			}
			return leader == null ? null : new Party(leader, members.stream().filter(p -> p != null).collect(Collectors.toList()));
		} catch (NullPointerException ignored) { // https://pastebin.com/9dKgr8S5
			return null;
		}
	}

}
