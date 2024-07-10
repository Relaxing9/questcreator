package com.guillaumevdn.questcreator.lib.coop;

import java.util.Comparator;
import java.util.TreeSet;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.object.ObjectUtils;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.QuestCreator;

/**
 * @author GuillaumeVDN
 */
public final class PartyUtils {

	public static Party getPartyOrSolo(Player player) {
		Party party = getParty(player);
		// Bukkit.getLogger().info("getting player party - found " + (party == null ? "null, creating one empty" : "leader " +
		// party.getLeader().getName() + ", coop " +
		// party.getCoop().stream().map(Player::getName).collect(Collectors.toList())));
		return party != null ? party : new Party(player);
	}

	public static Party getParty(Player player) {
		try {
			if (ConfigQC.disableAutoParty) {
				return null;
			}
			return managers.stream().map(m -> m.retrieve(player)).filter(p -> p != null)
					.sorted((a, b) -> Boolean.compare(b.isLeader(player), a.isLeader(player))).findFirst().orElse(null);
		} catch (Throwable exception) {
			QuestCreator.inst().getMainLogger().error("An error occured when fetching parties", exception); // if error within one of the managers, don't block
																											// execution ; #1625
			return null;
		}
	}

	// ----- registration
	private static TreeSet<PartyManager> managers = new TreeSet<>(Comparator.comparing(m -> m.getType().ordinal()));

	public static <T extends PartyManager> T registerManager(T manager) {
		managers.add(manager);
		return manager;
	}

	public static void unregisterManager(Class<? extends PartyManager> clazz) {
		managers.removeIf(m -> ObjectUtils.instanceOf(m, clazz));
	}

	// ----- priority
	public static enum Type {
		PARTY, // actual parties
		GUILD // guilds and such
	}

}
