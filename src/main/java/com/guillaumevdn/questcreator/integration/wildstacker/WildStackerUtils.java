package com.guillaumevdn.questcreator.integration.wildstacker;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;

import com.guillaumevdn.questcreator.QuestCreator;

/**
 * @author GuillaumeVDN
 */
public final class WildStackerUtils {

	public static int getItemAmount(Item item) {
		IntegrationInstanceWildStacker instance = (IntegrationInstanceWildStacker) QuestCreator.inst().getIntegration("WildStacker").getInstance();
		return instance != null ? instance.getItemAmount(item) : item.getItemStack().getAmount();
	}

	public static int getEntityAmount(Entity entity) {
		IntegrationInstanceWildStacker instance = (IntegrationInstanceWildStacker) QuestCreator.inst().getIntegration("WildStacker").getInstance();
		return instance != null ? instance.getEntityAmount(entity) : 1;
	}

}
