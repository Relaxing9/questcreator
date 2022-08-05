package com.guillaumevdn.questcreator.listeners;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.EntityBlockFormEvent;

import com.guillaumevdn.questcreator.lib.event.blockstate.EntityBlockStateFormEvent;
import com.guillaumevdn.questcreator.lib.object.EventRegistry;

/**
 * @author GuillaumeVDN
 */
public class CustomEvents19 implements Listener {

	// ----- custom events for quests objects progression (simple "wrappers")

	@EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
	public void eventCustom(EntityBlockFormEvent event) {
		EventRegistry.inst().ENTITY_BLOCK_FORM.onEvent(new EntityBlockStateFormEvent(event));
	}

}
