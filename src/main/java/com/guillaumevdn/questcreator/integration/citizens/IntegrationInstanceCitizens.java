package com.guillaumevdn.questcreator.integration.citizens;

import org.bukkit.entity.LivingEntity;

import com.guillaumevdn.gcore.integration.citizens.event.NPCBothClickEvent;
import com.guillaumevdn.gcore.lib.collection.LowerCaseHashMap;
import com.guillaumevdn.gcore.lib.integration.Integration;
import com.guillaumevdn.gcore.lib.object.ObjectUtils;
import com.guillaumevdn.gcore.lib.player.PhysicalClickType;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.integration.IntegrationInstanceQC;
import com.guillaumevdn.questcreator.integration.IntegrationQC;
import com.guillaumevdn.questcreator.integration.citizens.activator.ActivatorTypeCitizensNPCs;
import com.guillaumevdn.questcreator.integration.citizens.object.TypePlayerCitizensNPCDeliverItems;
import com.guillaumevdn.questcreator.integration.citizens.object.TypePlayerCitizensNPCDialog;
import com.guillaumevdn.questcreator.integration.citizens.object.TypePlayerCitizensNPCInteract;
import com.guillaumevdn.questcreator.integration.citizens.object.TypePlayerCitizensNPCKill;
import com.guillaumevdn.questcreator.integration.citizens.object.TypeServerCitizensNPCHide;
import com.guillaumevdn.questcreator.integration.citizens.object.TypeServerCitizensNPCNavigate;
import com.guillaumevdn.questcreator.integration.citizens.object.TypeServerCitizensNPCShow;
import com.guillaumevdn.questcreator.integration.citizens.object.TypeServerCitizensNPCTeleport;
import com.guillaumevdn.questcreator.integration.denizen.IntegrationInstanceDenizen;
import com.guillaumevdn.questcreator.lib.activator.ActivatorTypes;
import com.guillaumevdn.questcreator.lib.activator.element.ElementActivator;
import com.guillaumevdn.questcreator.lib.object.EventRegistry;
import com.guillaumevdn.questcreator.lib.object.QuestObjectEvent;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypes;

import net.citizensnpcs.api.ai.goals.MoveToGoal;
import net.citizensnpcs.api.event.NPCDeathEvent;

/**
 * @author GuillaumeVDN
 */
public class IntegrationInstanceCitizens extends IntegrationInstanceQC {

	public static long lastNpcDeathEvent = 0L;
	public static ActivatorTypeCitizensNPCs ACTIVATOR = null;
	public static QuestObjectEvent<NPCBothClickEvent> EVENT_CLICK = null;

	public IntegrationInstanceCitizens(Integration integration) {
		super(integration);

		// register event first (before registering types)
		EVENT_CLICK = EventRegistry.inst().register(NPCBothClickEvent.class, "getClicker");
		EVENT_CLICK.setPostProcessor((event, player, progressed) -> {
			if (!progressed && clickProgressActivators(event, event.getClick())) {
				event.setCancelled(true);
			}
		}, true /* needs sync to cancel event */);

		// objects
		registerObjectType("PLAYER_CITIZENS_NPC_DELIVER_ITEMS", TypePlayerCitizensNPCDeliverItems.class);
		registerObjectType("PLAYER_CITIZENS_NPC_DIALOG", TypePlayerCitizensNPCDialog.class);
		registerObjectType("PLAYER_CITIZENS_NPC_INTERACT", TypePlayerCitizensNPCInteract.class);
		registerObjectType("PLAYER_CITIZENS_NPC_KILL", TypePlayerCitizensNPCKill.class);
		registerObjectType("SERVER_CITIZENS_NPC_SHOW", TypeServerCitizensNPCShow.class);
		registerObjectType("SERVER_CITIZENS_NPC_HIDE", TypeServerCitizensNPCHide.class);
		registerObjectType("SERVER_CITIZENS_NPC_NAVIGATE", TypeServerCitizensNPCNavigate.class);
		registerObjectType("SERVER_CITIZENS_NPC_TELEPORT", TypeServerCitizensNPCTeleport.class);

		// listeners
		registerEvent(NPCDeathEvent.class, event -> {
			LivingEntity npc = ObjectUtils.castOrNull(event.getNPC().getEntity(), LivingEntity.class);
			if (npc.getKiller() != null) {
				lastNpcDeathEvent = System.currentTimeMillis();
			}
		});
	}

	// ----- event
	private boolean clickProgressActivators(NPCBothClickEvent event, PhysicalClickType clickType) {
		LowerCaseHashMap<ElementActivator> activators = ConfigQC.activatorsByType.get(ACTIVATOR);
		if (activators != null) { // happens sometimes ? most likely when not loaded yet ?
			for (ElementActivator activator : activators.values()) {
				if (!activator.getLoadErrors().isEmpty()) {
					continue;
				}
				ActivatorTypeCitizensNPCs type = (ActivatorTypeCitizensNPCs) activator.getType();
				if (type.match(activator, event.getNPC(), Replacer.justPlayer(event.getClicker()))) {
					if (type.onClick(activator, clickType, event.getClicker())) {
						return true;
					}
				}
			}
		}
		return false;
	}

	// ----- activation
	@Override
	public boolean activate() {
		if (!super.activate()) {
			return false;
		}
		ACTIVATOR = ActivatorTypes.inst().register(new ActivatorTypeCitizensNPCs("CITIZENS_NPCS"));
		if (ConfigQC.activatorsByType != null) {
			ConfigQC.activatorsByType.computeIfAbsent(ACTIVATOR, __ -> new LowerCaseHashMap<>(10, 0.75f));
		}
		// denizen
		QuestCreator.inst().registerAndEnableIntegration(new IntegrationQC<>("Denizen", IntegrationInstanceDenizen.class));
		return true;
	}

	@Override
	public void deactivate() {
		// activator
		ActivatorTypes.inst().unregister(ACTIVATOR);
		if (ConfigQC.activatorsByType != null) {
			ConfigQC.activatorsByType.remove(ACTIVATOR);
		}

		// navigate object
		TypeServerCitizensNPCNavigate typeNavigate = ObjectUtils.castOrNull(QuestObjectTypes.inst().safeValueOf("SERVER_CITIZENS_NPC_NAVIGATE"),
				TypeServerCitizensNPCNavigate.class);
		if (typeNavigate != null) {
			typeNavigate.waitingForCompletion.forEach((progression, active) -> active.stopGoal());
			typeNavigate.waitingForCompletion.clear();
			typeNavigate.notWaiting.forEach((goal, __) -> goal.reset());
			typeNavigate.notWaiting.clear();
		}

		// server actions object
		QuestObjectTypes.inst().SERVER_ACTIONS.citizensNPCsWaitingForCompletion.forEach((progression, active) -> active.stopGoal());
		QuestObjectTypes.inst().SERVER_ACTIONS.citizensNPCsWaitingForCompletion.clear();

		QuestObjectTypes.inst().SERVER_ACTIONS.citizensNPCsNotWaiting.forEach((goal, __) -> ((MoveToGoal) goal).reset());
		QuestObjectTypes.inst().SERVER_ACTIONS.citizensNPCsNotWaiting.clear();

		// deactive events and stuff
		super.deactivate();

		// denizen
		QuestCreator.inst().getIntegration("Denizen").deactivate();
	}

}
