package be.pyrrh4.questcreator.quest;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.PyrCore;
import be.pyrrh4.pyrcore.data.ModifiedNpcData;
import be.pyrrh4.pyrcore.data.PCUser;
import be.pyrrh4.pyrcore.lib.gui.ItemData;
import be.pyrrh4.pyrcore.lib.npc.Npc;
import be.pyrrh4.pyrcore.lib.npc.NpcData;
import be.pyrrh4.pyrcore.lib.npc.NpcStatus;
import be.pyrrh4.questcreator.QuestCreator;

public class NpcUtils {

	public static void spawnNpc(Player player, int id, boolean forceShowUser, Location forcedLocation) {
		// unknown npc
		NpcData npcData = QuestCreator.inst().getModuleManager().getNpc(id);
		if (npcData == null) {
			return;
		}
		// already spawned
		if (PyrCore.inst().getNpcManager().getNpc(player, id) != null) {
			return;
		}
		// not shown
		PCUser user = PCUser.get(player);
		ModifiedNpcData userNpcData = user.getNpc(id);
		boolean updateUserNpcData = false;
		if ((userNpcData != null && !userNpcData.isShown()) || !npcData.getShown(player)) {
			// force show, so change user data
			if (forceShowUser) {
				userNpcData.setShown(true);
				updateUserNpcData = true;
			}
			// don't show
			else {
				return;
			}
		}
		// update forced location
		if (forcedLocation != null) {
			if (userNpcData == null) userNpcData = new ModifiedNpcData(id, true);
			userNpcData.setLocation(forcedLocation);
			updateUserNpcData = true;
		}	
		// update user npc data
		if (updateUserNpcData) {
			user.updateNpc(id, userNpcData);
		}
		// build npc data
		String name = userNpcData != null && userNpcData.getName() != null ? userNpcData.getName() : npcData.getName(player);
		UUID skin = userNpcData != null && userNpcData.getSkin() != null ? userNpcData.getSkin() : npcData.getSkin(player);
		Location location = forcedLocation != null ? forcedLocation : (userNpcData != null && userNpcData.getLocation() != null ? userNpcData.getLocation() : npcData.getLocation(player));
		Double targetDistance = userNpcData != null && userNpcData.getTargetDistance() != null ? userNpcData.getTargetDistance() : npcData.getTargetDistance(player);
		Set<NpcStatus> status = userNpcData != null && userNpcData.getStatus() != null ? userNpcData.getStatus() : null;
		if (status == null) {
			List<NpcStatus> parsed = npcData.getStatus(player);
			if (parsed != null) status = new HashSet<NpcStatus>(parsed);
		}
		ItemData[] items = new ItemData[6];
		for (int i = 0; i < 6; ++i) {
			if (userNpcData != null && userNpcData.getItems() != null && userNpcData.getItems().length >= i) {// has user data
				items[i] = userNpcData.getItems()[i];
			} else {// default stuff
				if (i == 0) items[i] = npcData.getHeldItem(player);
				else if (i == 1) items[i] = npcData.getHeldItemOff(player);
				else if (i == 2) items[i] = npcData.getBoots(player);
				else if (i == 3) items[i] = npcData.getLeggings(player);
				else if (i == 4) items[i] = npcData.getChestplate(player);
				else if (i == 5) items[i] = npcData.getHelmet(player);
			}
		}
		// create npc
		Npc npc = new Npc(player, id, name, skin, location, targetDistance, status, items);
		PyrCore.inst().getNpcManager().addNpc(player, npc);
	}

	public static void teleportOrSpawnNpc(Player player, int id, Location location) {
		Npc npc = PyrCore.inst().getNpcManager().getNpc(player, id);
		if (npc == null) {// spawn
			spawnNpc(player, id, true, location);
		} else {// teleport
			npc.teleport(location);
		}
	}

}
