package com.guillaumevdn.questcreator.integration.wildstacker;

import org.bukkit.entity.Animals;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Item;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityBreedEvent;
import org.bukkit.event.entity.EntitySpawnEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.EquipmentSlot;

import com.bgsoftware.wildstacker.WildStackerPlugin;
import com.bgsoftware.wildstacker.api.WildStackerAPI;
import com.guillaumevdn.gcore.lib.concurrency.RWArrayList;
import com.guillaumevdn.gcore.lib.concurrency.RWHashMap;
import com.guillaumevdn.gcore.lib.integration.Integration;
import com.guillaumevdn.gcore.lib.object.ObjectUtils;
import com.guillaumevdn.gcore.lib.reflection.ReflectionObject;
import com.guillaumevdn.gcore.lib.tuple.Pair;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.integration.IntegrationInstanceQC;
import com.guillaumevdn.questcreator.lib.object.EventRegistry;

/**
 * @author GuillaumeVDN
 */
public class IntegrationInstanceWildStacker extends IntegrationInstanceQC {

	private RWHashMap<EntityType, RWArrayList<Player>> attemptBreed = new RWHashMap<>(0, 1f);

	public IntegrationInstanceWildStacker(Integration integration) {
		super(integration);

		// WHY IS THERE NO EVENT

		registerEvent(PlayerInteractEntityEvent.class, EventPriority.LOWEST, true, event -> {
			Animals entity = ObjectUtils.castOrNull(event.getRightClicked(), Animals.class);
			if (entity == null || !EquipmentSlot.HAND.equals(event.getHand())) {
				return;
			}
			Player player = event.getPlayer();
			try {
				if (!ReflectionObject.of(WildStackerPlugin.getPlugin()).invokeMethod("getNMSEntities")
						.invokeMethod("isAnimalFood", entity, player.getItemInHand()).get(boolean.class)) {
					return;
				}
			} catch (Throwable ignored) {
				try {
					if (!ReflectionObject.of(WildStackerPlugin.getPlugin()).invokeMethod("getNMSAdapter")
							.invokeMethod("isAnimalFood", entity, player.getItemInHand()).get(boolean.class)) {
						return;
					}
				} catch (Throwable error) {
					QuestCreator.inst().getMainLogger().error("Invalid method for WildStacker", error);
				}
			}
			if (!com.bgsoftware.wildstacker.utils.entity.EntityUtils.canBeBred(entity)) {
				return;
			}
			if (!WildStackerPlugin.getPlugin().getSettings().smartBreedingEnabled) {
				return;
			}
			attemptBreed.computeIfAbsent(entity.getType(), __ -> new RWArrayList<>(5)).add(player);
		});

		registerEvent(EntitySpawnEvent.class, event -> {
			Animals entity = ObjectUtils.castOrNull(event.getEntity(), Animals.class);
			if (entity == null) {
				return;
			}
			RWArrayList<Player> list = attemptBreed.get(event.getEntity().getType());
			Player player = list == null ? null
					: list.streamResult(str -> str.filter(pl -> pl.getWorld().equals(entity.getWorld()))
							.map(pl -> Pair.of(pl, pl.getLocation().distance(entity.getLocation()))).sorted((a, b) -> Double.compare(a.getB(), b.getB()))
							.findFirst().map(pair -> pair.getA()).orElse(null));
			if (player == null) {
				return;
			}
			QuestCreator.inst().operateAsyncLater(() -> {
				if (!entity.isAdult()) {
					list.remove(player);
					EntityBreedEvent ev = new EntityBreedEvent(entity, entity, entity, player, null, 0);
					EventRegistry.inst().ENTITY_BREED.onEvent(ev);
					if (ev.isCancelled()) {
						QuestCreator.inst().operateSync(() -> entity.remove());
					}
				}
			}, 1);
		});
	}

	public int getItemAmount(Item item) {
		try {
			return WildStackerAPI.getStackedItem(item).getStackAmount();
		} catch (Throwable ignored) {
			return item.getItemStack().getAmount();
		}
	}

	public int getEntityAmount(Entity entity) {
		try {
			LivingEntity living = (LivingEntity) entity;
			return WildStackerAPI.getStackedEntity(living).getStackAmount();
		} catch (Throwable ignored) { // the API throws errors itself when pasing some arguments, such as a player. don't care, ignore it
			return 1;
		}
	}

}
