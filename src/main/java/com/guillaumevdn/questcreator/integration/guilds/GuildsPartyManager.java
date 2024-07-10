package com.guillaumevdn.questcreator.integration.guilds;

import java.util.stream.Collectors;

import org.bukkit.entity.Player;

import com.guillaumevdn.questcreator.lib.coop.Party;
import com.guillaumevdn.questcreator.lib.coop.PartyManager;
import com.guillaumevdn.questcreator.lib.coop.PartyUtils.Type;

import me.glaremasters.guilds.Guilds;
import me.glaremasters.guilds.guild.Guild;
import me.glaremasters.guilds.guild.GuildMember;

/**
 * @author GuillaumeVDN
 */
public class GuildsPartyManager implements PartyManager {

	@Override
	public Type getType() {
		return Type.GUILD;
	}

	@Override
	public Party retrieve(Player player) {
		Guild guild = Guilds.getApi().getGuildHandler().getGuild(player);
		Player leader = guild == null || guild.getGuildMaster() == null /* :CommieCat: */ ? null : guild.getGuildMaster().getAsPlayer();
		return leader == null ? null
				: new Party(leader,
						guild.getMembers().stream().map(GuildMember::getAsPlayer).filter(pl -> pl != null && !pl.equals(leader)).collect(Collectors.toList()));
	}

}
