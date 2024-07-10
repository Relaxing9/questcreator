package com.guillaumevdn.questcreator.integration.shopkeepers;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import com.guillaumevdn.gcore.TextGeneric;
import com.guillaumevdn.gcore.WorkerGCore;
import com.guillaumevdn.gcore.lib.chat.PlayerChatEvent;
import com.guillaumevdn.gcore.lib.integration.Integration;
import com.guillaumevdn.gcore.lib.number.NumberUtils;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.gcore.lib.tuple.Pair;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.integration.IntegrationInstanceQC;
import com.guillaumevdn.questcreator.integration.shopkeepers.object.TypePlayerShopkeepersItemsTrade;
import com.nisovin.shopkeepers.api.ShopkeepersAPI;
import com.nisovin.shopkeepers.api.shopkeeper.Shopkeeper;

/**
 * @author GuillaumeVDN
 */
public class IntegrationInstanceShopkeepers extends IntegrationInstanceQC implements Listener {

	public IntegrationInstanceShopkeepers(Integration integration) {
		super(integration);
		registerSerializer(Shopkeeper.class, shopkeeper -> "" + shopkeeper.getId(), string -> {
			Integer nb = NumberUtils.integerOrNull(string);
			return nb == null ? null : ShopkeepersAPI.getShopkeeperRegistry().getShopkeeperById(nb);
		});
		registerObjectType("PLAYER_SHOPKEEPERS_ITEMS_TRADE", TypePlayerShopkeepersItemsTrade.class);
	}

	// ----- activation
	@Override
	public boolean activate() {
		if (!super.activate()) {
			return false;
		}
		Bukkit.getPluginManager().registerEvents(this, QuestCreator.inst());
		return true;
	}

	@Override
	public void deactivate() {
		HandlerList.unregisterAll(this);
		super.deactivate();
	}

	// ----- await npc selection
	private static Set<UUID> awaitingShopkeepersCancelChat = new HashSet<>(1);
	private static Map<UUID, Pair<Consumer<Shopkeeper>, Runnable>> awaitingShopkeepers = new HashMap<>(1);

	public static void awaitShopkeeper(Player player, Text message, Consumer<Shopkeeper> onSelect, Runnable onCancel) {
		// cancel current
		Pair<Consumer<String>, Runnable> currentChat = WorkerGCore.inst().consumeAwaitingChat(player);
		Pair<Consumer<Shopkeeper>, Runnable> currentShopkeeper = awaitingShopkeepers.remove(player.getUniqueId());
		if (currentChat != null && currentChat.getB() != null)
			currentChat.getB().run();
		if (currentShopkeeper != null && currentShopkeeper.getB() != null)
			currentShopkeeper.getB().run();
		// ask
		if (message != null) {
			message.replace("{cancel}", () -> TextGeneric.textCancel.parseLine()).send(player);
		}
		awaitingShopkeepers.put(player.getUniqueId(), Pair.of(onSelect, onCancel));
		awaitingShopkeepersCancelChat.add(player.getUniqueId());
	}

	@EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
	public void event(PlayerChatEvent event) {
		if (event.isCommand()) {
			return;
		}
		Player player = event.getPlayer();
		if (WorkerGCore.inst().hasAwaitingChat(player)) {
			String msg = event.getMessage();
			if (msg == null || StringUtils.unformat(msg).trim().toLowerCase().equals(TextGeneric.textCancel.parseLine())) {
				event.setCancelled(true);
				awaitingShopkeepersCancelChat.remove(player.getUniqueId());
				Pair<Consumer<Shopkeeper>, Runnable> awaitingShopkeeper = awaitingShopkeepers.remove(player.getUniqueId());
				if (awaitingShopkeeper != null) {
					if (awaitingShopkeeper.getB() != null) {
						QuestCreator.inst().operateSync(() -> awaitingShopkeeper.getB().run());
					}
				}
			}
		}
	}

	@EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
	public void event(PlayerInteractEntityEvent event) {
		Player player = event.getPlayer();
		Shopkeeper shopkeeper = ShopkeepersAPI.getShopkeeperRegistry().getShopkeeperByEntity(event.getRightClicked());
		if (shopkeeper != null) {
			Pair<Consumer<Shopkeeper>, Runnable> awaitingItem = awaitingShopkeepers.remove(player.getUniqueId());
			if (awaitingItem != null) {
				awaitingShopkeepersCancelChat.remove(player.getUniqueId());
				event.setCancelled(true);
				awaitingItem.getA().accept(shopkeeper);
			}
		}
	}

	@EventHandler
	public void event(PlayerQuitEvent event) {
		Player player = event.getPlayer();
		awaitingShopkeepers.remove(player.getUniqueId());
		awaitingShopkeepersCancelChat.remove(player.getUniqueId());
	}

}
