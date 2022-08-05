package com.guillaumevdn.questcreator.task.data;

import java.util.UUID;

import com.guillaumevdn.gcore.lib.concurrency.RWHashMap;
import com.guillaumevdn.gcore.lib.concurrency.RWWrapper;
import com.guillaumevdn.gcore.lib.function.ThrowableRunnable;
import com.guillaumevdn.questcreator.data.user.UserQC;

/**
 * @author GuillaumeVDN
 */
public class OfflineUserActionsProcessor implements ThrowableRunnable {

	private RWHashMap<UUID, RWWrapper<Boolean>> processingAction = new RWHashMap<>(5, 1f);

	@Override
	public void run() {
		UserQC.offlineActionsQueue.forEach((uuid, actions) -> {
			if (!actions.isEmpty()) {
				RWWrapper<Boolean> processing = processingAction.computeIfAbsent(uuid, __ -> RWWrapper.of(false));
				if (!processing.get()) {
					processing.set(true);
					actions.remove(0).accept(() -> {
						processing.set(false);
					});
				}
			}
		});
	}

}
