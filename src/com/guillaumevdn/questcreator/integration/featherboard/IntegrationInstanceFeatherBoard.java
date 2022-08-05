package com.guillaumevdn.questcreator.integration.featherboard;

import java.util.HashSet;
import java.util.Set;

import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerQuitEvent;

import com.guillaumevdn.gcore.lib.integration.Integration;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.integration.IntegrationInstanceQC;

import be.maximvdw.featherboard.api.FeatherBoardAPI;

/**
 * @author GuillaumeVDN
 */
public class IntegrationInstanceFeatherBoard extends IntegrationInstanceQC {

	private Set<Player> disabledFB = new HashSet<>();

	public IntegrationInstanceFeatherBoard(Integration integration) {
		super(integration);
		// events
		registerEvent(PlayerQuitEvent.class, event -> restoreFB(event.getPlayer()));
	}

	// ----- set
	public void disableFB(Player player) {
		QuestCreator.inst().operateSync(() -> {
			if (FeatherBoardAPI.isToggled(player)) {
				disabledFB.add(player);
				FeatherBoardAPI.toggle(player, false);
			}
		});
	}

	public void restoreFB(Player player) {
		QuestCreator.inst().operateSync(() -> {
			if (disabledFB.remove(player)) {
				FeatherBoardAPI.toggle(player, true);
			}
		});
	}

}
