package com.guillaumevdn.questcreator.listeners;

import org.bukkit.event.Listener;

/**
 * @author GuillaumeVDN
 */
public class ChunkEvents implements Listener {

	/*
	 * @EventHandler(priority = EventPriority.MONITOR) public void event(ChunkLoadEvent event) { try {
	 * QuestCreator.inst().operateAsync(() -> { final String chunkId = BoardLocalPlayerFurnacesQC.chunkId(event.getWorld(),
	 * event.getChunk().getX(), event.getChunk().getZ()); BoardLocalPlayerFurnacesQC.inst().fetchValue(chunkId, null, () ->
	 * new PlayerPlacedBlocksChunk(), false, true); }); } catch (Throwable ignored) {} }
	 * 
	 * @EventHandler(priority = EventPriority.MONITOR) public void event(ChunkUnloadEvent event) { try {
	 * QuestCreator.inst().operateAsync(() -> { final String chunkId = BoardLocalPlayerFurnacesQC.chunkId(event.getWorld(),
	 * event.getChunk().getX(), event.getChunk().getZ());
	 * BoardLocalPlayerFurnacesQC.inst().disposeCacheElements(BukkitThread.ASYNC, (chunkId), null); }); } catch (Throwable
	 * ignored) {} }
	 */

}
