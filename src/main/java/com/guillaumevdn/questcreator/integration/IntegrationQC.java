package com.guillaumevdn.questcreator.integration;

import com.guillaumevdn.gcore.lib.integration.Integration;
import com.guillaumevdn.questcreator.QuestCreator;

/**
 * @author GuillaumeVDN
 */
public class IntegrationQC<T extends IntegrationInstanceQC> extends Integration<T> {

	public IntegrationQC(String pluginName, Class<T> instanceClass) {
		super(QuestCreator.inst(), pluginName, instanceClass);
	}

	// ----- activation
	@Override
	public boolean activate() throws Throwable {
		if (QuestCreator.inst().getDisabledIntegrations().contains(getPluginName())) {
			QuestCreator.inst().getMainLogger().info("Integration for " + getPluginName() + " was initialized but is disabled in config");
			return false;
		}
		return super.activate();
	}

}
