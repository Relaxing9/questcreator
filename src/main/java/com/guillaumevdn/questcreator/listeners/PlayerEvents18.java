package com.guillaumevdn.questcreator.listeners;

import org.bukkit.entity.EntityType;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;

import com.guillaumevdn.gcore.lib.compatibility.Version;
import com.guillaumevdn.questcreator.data.BoardLocalPlayerBlocksQC;
import com.guillaumevdn.questcreator.lib.object.EventRegistry;

/**
 * Listener for MC 1.8+ player/block events separated from PlayerEvents for MC 1.7 compatibility.
 */
public class PlayerEvents18 implements Listener {
    
    @EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
    public  void event(PlayerInteractAtEntityEvent event) {
        if (event.getRightClicked().getType().equals(EntityType.ARMOR_STAND)) { // armor stands apparently sometimes don't trigger this event
            if (Version.ATLEAST_1_9) {
                EventRegistry.inst().PLAYER_INTERACT_ENTITY.onEvent(new PlayerInteractEntityEvent(event.getPlayer(), event.getRightClicked(), event.getHand()));
            } else {
                EventRegistry.inst().PLAYER_INTERACT_ENTITY.onEvent(new PlayerInteractEntityEvent(event.getPlayer(), event.getRightClicked()));
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void event(BlockExplodeEvent event) {
        BoardLocalPlayerBlocksQC.inst().removePlacedByPlayer(event.getBlock());
        event.blockList().forEach(block -> BoardLocalPlayerBlocksQC.inst().removePlacedByPlayer(block));
    }
}
