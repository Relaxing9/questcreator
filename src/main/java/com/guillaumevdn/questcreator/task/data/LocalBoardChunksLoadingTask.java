package com.guillaumevdn.questcreator.task.data;

import com.guillaumevdn.gcore.lib.function.ThrowableRunnable;

/**
 * @author GuillaumeVDN
 */
public class LocalBoardChunksLoadingTask implements ThrowableRunnable {

	// private static final List<Class<? extends Event>> EVENTS_TO_CHECK =
	// CollectionUtils.asList(BlockStateBreakEvent.class, BlockStateInteractEvent.class, BlockStatePlaceEvent.class);

	@Override
	public void run() {
		/*
		 * if (ConfigQC.playerPlacedBlocksCacheRemovalMillis <= 0L) { return; }
		 * 
		 * Set<ChunkPos> shouldBeLoaded = new HashSet<>();
		 * 
		 * Bukkit.getOnlinePlayers().forEach(pl -> { if (EVENTS_TO_CHECK.stream().anyMatch(ev ->
		 * WorkerQC.inst().hasQuestsToProcess(ev, pl.getUniqueId()))) { for (ChunkPos key :
		 * CollectionUtils.asList(ChunkPos.ofBlock(pl.getLocation()), ChunkPos.ofBlock(pl.getTargetBlock(null, 6)))) { // get
		 * target block as well, that's where they will mine shouldBeLoaded.add(key); } } });
		 * 
		 * if (!shouldBeLoaded.isEmpty()) { shouldBeLoaded.forEach(key -> {
		 * BoardLocalPlayerFurnacesQC.inst().fetchValue(BukkitThread.current(), key, f -> { }, () -> new
		 * PlayerPlacedBlocksChunk(), false, true); }); }
		 */
	}

}
