package com.guillaumevdn.questcreator.integration.placeholderapi;

import com.guillaumevdn.gcore.lib.integration.Integration;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.integration.IntegrationInstanceQC;

import me.clip.placeholderapi.PlaceholderAPIPlugin;

/**
 * @author GuillaumeVDN
 */
public class IntegrationInstancePlaceholderAPI extends IntegrationInstanceQC {

	public IntegrationInstancePlaceholderAPI(Integration integration) {
		super(integration);
	}

	private PlaceholderExpansionQC expansion;

	// ----- activation
	@Override
	public boolean activate() {
		if (!super.activate()) {
			return false;
		}
		QuestCreator.inst().operateSync(() -> {
			expansion = new PlaceholderExpansionQC();
			expansion.register();
		});
		return true;
	}

	@Override
	public void deactivate() {
		QuestCreator.inst().operateSync(() -> {
			if (expansion != null) {
				try {
					try {
						expansion.unregister();
					} catch (Throwable ignored) {
						PlaceholderAPIPlugin.getInstance().getLocalExpansionManager().unregister(expansion); // it seems to bug sometimes for some reason if we
																												// use expansion.unregister() directly
					}
				} catch (Throwable ignored) {
				} // come on man
				expansion = null;
			}
		});
		super.deactivate();
	}

}
