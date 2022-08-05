package com.guillaumevdn.questcreator.task.data;

import java.util.HashSet;
import java.util.Set;

import org.bukkit.Bukkit;
import org.bukkit.World;

import com.guillaumevdn.gcore.lib.bukkit.BukkitThread;
import com.guillaumevdn.gcore.lib.function.ThrowableRunnable;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.data.BoardLocalPlayerBlocksQC;
import com.guillaumevdn.questcreator.data.ChunkPos;

/**
 * @author GuillaumeVDN
 */
public class LocalBoardChunksUnloadingTask implements ThrowableRunnable {

	@Override
	public void run() {
		if (ConfigQC.playerPlacedBlocksCacheRemovalMillis <= 0L) {
			return;
		}

		Set<ChunkPos> mustDispose = new HashSet<>();

		BoardLocalPlayerBlocksQC.inst().iterateCache((key, value) -> {
			World world = Bukkit.getWorld(key.getWorld());
			if (world == null || !world.isChunkLoaded(key.getX(), key.getZ())) {
				mustDispose.add(key);
			}
		});

		if (!mustDispose.isEmpty()) {
			BoardLocalPlayerBlocksQC.inst().disposeCacheElements(BukkitThread.ASYNC, mustDispose, null);
		}
	}

}
