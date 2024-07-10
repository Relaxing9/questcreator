package com.guillaumevdn.questcreator.integration.legacy_npc;

import com.guillaumevdn.gcore.lib.collection.LowerCaseHashMap;
import com.guillaumevdn.gcore.lib.integration.Integration;
import com.guillaumevdn.gcore.lib.legacy_npc.NPCInteraction;
import com.guillaumevdn.gcore.lib.legacy_npc.PlayerInteractedNPCEvent;
import com.guillaumevdn.gcore.lib.legacy_npc.navigation.navigator.NavigatorResult;
import com.guillaumevdn.gcore.lib.object.ObjectUtils;
import com.guillaumevdn.gcore.lib.player.PhysicalClickType;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.integration.IntegrationInstanceQC;
import com.guillaumevdn.questcreator.integration.legacy_npc.activator.ActivatorTypeLegacyNPCs;
import com.guillaumevdn.questcreator.integration.legacy_npc.object.TypePlayerLegacyNPCDeliverItems;
import com.guillaumevdn.questcreator.integration.legacy_npc.object.TypePlayerLegacyNPCDialog;
import com.guillaumevdn.questcreator.integration.legacy_npc.object.TypePlayerLegacyNPCInteract;
import com.guillaumevdn.questcreator.integration.legacy_npc.object.TypeServerLegacyNPCHide;
import com.guillaumevdn.questcreator.integration.legacy_npc.object.TypeServerLegacyNPCNavigate;
import com.guillaumevdn.questcreator.integration.legacy_npc.object.TypeServerLegacyNPCSetEquipment;
import com.guillaumevdn.questcreator.integration.legacy_npc.object.TypeServerLegacyNPCSetName;
import com.guillaumevdn.questcreator.integration.legacy_npc.object.TypeServerLegacyNPCSetSkin;
import com.guillaumevdn.questcreator.integration.legacy_npc.object.TypeServerLegacyNPCSetStatus;
import com.guillaumevdn.questcreator.integration.legacy_npc.object.TypeServerLegacyNPCSetTargetDistance;
import com.guillaumevdn.questcreator.integration.legacy_npc.object.TypeServerLegacyNPCShow;
import com.guillaumevdn.questcreator.integration.legacy_npc.object.TypeServerLegacyNPCTeleport;
import com.guillaumevdn.questcreator.lib.activator.ActivatorTypes;
import com.guillaumevdn.questcreator.lib.activator.element.ElementActivator;
import com.guillaumevdn.questcreator.lib.object.EventRegistry;
import com.guillaumevdn.questcreator.lib.object.QuestObjectEvent;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypes;

/**
 * @author GuillaumeVDN
 */
public class IntegrationInstanceLegacyNPCs extends IntegrationInstanceQC {

	public static long lastNpcDeathEvent = 0L;
	public static ActivatorTypeLegacyNPCs ACTIVATOR = null;
	public static QuestObjectEvent<PlayerInteractedNPCEvent> EVENT_INTERACT = null;

	public IntegrationInstanceLegacyNPCs(Integration integration) {
		super(integration);
		// register event first (before registering types)
		ACTIVATOR = ActivatorTypes.inst().register(new ActivatorTypeLegacyNPCs("GCORE_NPCS"));
		if (ConfigQC.activatorsByType != null) {
			ConfigQC.activatorsByType.computeIfAbsent(ACTIVATOR, __ -> new LowerCaseHashMap<>(10, 0.75f));
		}
		EVENT_INTERACT = EventRegistry.inst().register(PlayerInteractedNPCEvent.class, "getPlayer");
		EVENT_INTERACT.setPostProcessor((event, player, progressed) -> {
			if (!progressed) {
				PhysicalClickType click = event.getInteraction().equals(NPCInteraction.ATTACK)
						? (player.isSneaking() ? PhysicalClickType.LEFT_CLICK_SNEAK : PhysicalClickType.LEFT_CLICK)
						: (player.isSneaking() ? PhysicalClickType.RIGHT_CLICK_SNEAK : PhysicalClickType.RIGHT_CLICK);
				clickProgressActivators(event, click);
			}
		}, false);

		// objects
		registerObjectType("PLAYER_GCORE_NPC_DELIVER_ITEMS", TypePlayerLegacyNPCDeliverItems.class);
		registerObjectType("PLAYER_GCORE_NPC_DIALOG", TypePlayerLegacyNPCDialog.class);
		registerObjectType("PLAYER_GCORE_NPC_INTERACT", TypePlayerLegacyNPCInteract.class);
		registerObjectType("SERVER_GCORE_NPC_NAVIGATE", TypeServerLegacyNPCNavigate.class);
		registerObjectType("SERVER_GCORE_NPC_TELEPORT", TypeServerLegacyNPCTeleport.class);
		registerObjectType("SERVER_GCORE_NPC_SHOW", TypeServerLegacyNPCShow.class);
		registerObjectType("SERVER_GCORE_NPC_HIDE", TypeServerLegacyNPCHide.class);
		registerObjectType("SERVER_GCORE_NPC_SET_EQUIPMENT", TypeServerLegacyNPCSetEquipment.class);
		registerObjectType("SERVER_GCORE_NPC_SET_NAME", TypeServerLegacyNPCSetName.class);
		registerObjectType("SERVER_GCORE_NPC_SET_SKIN", TypeServerLegacyNPCSetSkin.class);
		registerObjectType("SERVER_GCORE_NPC_SET_STATUS", TypeServerLegacyNPCSetStatus.class);
		registerObjectType("SERVER_GCORE_NPC_SET_TARGET_DISTANCE", TypeServerLegacyNPCSetTargetDistance.class);
	}

	// ----- event
	private boolean clickProgressActivators(PlayerInteractedNPCEvent event, PhysicalClickType clickType) {
		LowerCaseHashMap<ElementActivator> activators = ConfigQC.activatorsByType.get(ACTIVATOR);
		if (activators == null) {
			return false; // not loaded yet
		}
		for (ElementActivator activator : activators.values()) {
			if (!activator.getLoadErrors().isEmpty()) {
				continue;
			}
			ActivatorTypeLegacyNPCs type = (ActivatorTypeLegacyNPCs) activator.getType();
			if (type.match(activator, event.getNPC(), Replacer.justPlayer(event.getPlayer()))) {
				if (type.onClick(activator, clickType, event.getPlayer())) {
					return true;
				}
			}
		}
		return false;
	}

	// ----- activation
	@Override
	public void deactivate() {
		// activator
		ActivatorTypes.inst().unregister(ACTIVATOR);
		if (ConfigQC.activatorsByType != null) {
			ConfigQC.activatorsByType.remove(ACTIVATOR);
		}

		// navigate object
		TypeServerLegacyNPCNavigate typeNavigate = ObjectUtils.castOrNull(QuestObjectTypes.inst().safeValueOf("SERVER_GCORE_NPC_NAVIGATE"),
				TypeServerLegacyNPCNavigate.class);
		if (typeNavigate != null) {
			typeNavigate.waitingForCompletion.forEach((progression, active) -> active.stopNavigator());
			typeNavigate.waitingForCompletion.clear();
			typeNavigate.notWaiting.forEach((goal, __) -> goal.end(NavigatorResult.CANCEL));
			typeNavigate.notWaiting.clear();
		}

		// server actions object
		QuestObjectTypes.inst().SERVER_ACTIONS.legacyNPCsWaitingForCompletion.forEach((progression, active) -> active.stopNavigator());
		QuestObjectTypes.inst().SERVER_ACTIONS.legacyNPCsWaitingForCompletion.clear();

		QuestObjectTypes.inst().SERVER_ACTIONS.legacyNPCsNotWaiting.forEach((navigator, __) -> navigator.end(NavigatorResult.CANCEL));
		QuestObjectTypes.inst().SERVER_ACTIONS.legacyNPCsNotWaiting.clear();

		// deactive events and stuff
		super.deactivate();
	}

}
