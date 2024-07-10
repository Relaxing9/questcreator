package com.guillaumevdn.questcreator.integration.parties;

import java.util.stream.Collectors;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import com.alessiodp.parties.api.Parties;
import com.alessiodp.parties.api.interfaces.PartyPlayer;
import com.guillaumevdn.questcreator.lib.coop.Party;
import com.guillaumevdn.questcreator.lib.coop.PartyManager;
import com.guillaumevdn.questcreator.lib.coop.PartyUtils.Type;

/**
 * @author GuillaumeVDN
 */
public class PartiesPartyManager implements PartyManager {

	@Override
	public Type getType() {
		return Type.PARTY;
	}

	@Override
	public Party retrieve(Player player) {
		PartyPlayer pl = Parties.getApi().getPartyPlayer(player.getUniqueId());
		com.alessiodp.parties.api.interfaces.Party party = pl == null || pl.getPartyName() == null ? null : Parties.getApi().getParty(pl.getPartyName());
		Player leader = party == null ? null : Bukkit.getPlayer(party.getLeader());
		return leader == null ? null
				: new Party(leader, party.getMembers().stream().map(uuid -> Bukkit.getPlayer(uuid)).filter(p -> p != null).collect(Collectors.toList()));
	}

}
