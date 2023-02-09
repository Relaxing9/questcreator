package com.guillaumevdn.questcreator.integration.gangsplus;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.questcreator.lib.coop.Party;
import com.guillaumevdn.questcreator.lib.coop.PartyManager;
import com.guillaumevdn.questcreator.lib.coop.PartyUtils.Type;

import net.brcdev.gangs.GangsPlusApi;
import net.brcdev.gangs.gang.Gang;

/**
 * @author GuillaumeVDN
 */
public class GangsPlusPartyManager implements PartyManager {

	@Override
	public Type getType() {
		return Type.GUILD;
	}

	@Override
	public Party retrieve(Player player) {
		Gang gang = GangsPlusApi.getPlayersGang(player);
		Player leader = gang == null ? null : gang.getOwner().getPlayer();
		return leader == null ? null : new Party(leader, CollectionUtils.asList(gang.getOnlineMembers()));
	}

}
