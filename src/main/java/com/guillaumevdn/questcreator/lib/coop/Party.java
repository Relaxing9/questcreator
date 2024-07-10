package com.guillaumevdn.questcreator.lib.coop;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.object.ObjectUtils;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.gcore.lib.string.placeholder.ReplacerData;

/**
 * The state of a player group - not updated in real time ; contains a leader and eventually coop players
 * 
 * @author GuillaumeVDN
 */
public final class Party implements Replacer {

	private Player leader;
	private ReplacerData replacer;
	private List<Player> coop;
	private List<Player> allPlayers;

	public Party(Player leader) {
		this(leader, null);
	}

	public Party(Player leader, List<Player> coop) {
		this.leader = leader;
		this.replacer = new ReplacerData().with(leader);
		coop = (coop == null ? new ArrayList<>() : CollectionUtils.asList(coop));
		coop.removeIf(pl -> pl.getUniqueId().equals(leader.getUniqueId())); // happens sometimes ? MMOCore party ?
		this.coop = coop;
		this.allPlayers = CollectionUtils.asListMultiple(Player.class, leader, coop);
	}

	// ----- get
	public Player getLeader() {
		return leader;
	}

	@Override
	public ReplacerData getReplacerData() {
		return replacer;
	}

	public boolean isLeader(Player player) {
		return leader.equals(player);
	}

	public boolean isCoop() {
		return !coop.isEmpty();
	}

	public List<Player> getCoop() {
		return coop;
	}

	public List<Player> getAllPlayers() {
		return allPlayers;
	}

	public int size() {
		return allPlayers.size();
	}

	// ----- set
	public boolean addCoopPlayer(Player player) {
		if (!coop.contains(player)) {
			coop.add(player);
			allPlayers.add(player);
			return true;
		}
		return false;
	}

	public boolean removeCoopPlayer(Player player) {
		if (coop.remove(player)) {
			allPlayers.remove(player);
			return true;
		}
		return false;
	}

	// ----- obj
	@Override
	public int hashCode() {
		return Objects.hash(allPlayers);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		Party other = ObjectUtils.castOrNull(obj, Party.class);
		return other != null && leader.equals(other.leader) && CollectionUtils.contentEquals(coop, other.coop, false);
	}

}
