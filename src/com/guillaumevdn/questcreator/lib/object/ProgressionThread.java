package com.guillaumevdn.questcreator.lib.object;

import com.guillaumevdn.gcore.lib.bukkit.BukkitThread;

/**
 * @author GuillaumeVDN
 */
public enum ProgressionThread {

	SYNC,
	ASYNC;

	public BukkitThread toBukkitThread() {
		return equals(SYNC) ? BukkitThread.SYNC : BukkitThread.ASYNC;
	}

}
