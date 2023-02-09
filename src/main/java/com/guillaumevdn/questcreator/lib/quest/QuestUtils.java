package com.guillaumevdn.questcreator.lib.quest;

import java.util.UUID;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import com.guillaumevdn.gcore.lib.compatibility.nbt.NBTItem;
import com.guillaumevdn.questcreator.data.BoardLocalQC;
import com.guillaumevdn.questcreator.data.quest.BoardQuests;
import com.guillaumevdn.questcreator.lib.branch.Branch;
import com.guillaumevdn.questcreator.lib.checkpoint.Checkpoint;
import com.guillaumevdn.questcreator.lib.checkpoint.element.ElementCheckpoint;

/**
 * @author GuillaumeVDN
 */
public final class QuestUtils {

	public static final String NBT_TAG_QUEST = "questcreator_quest";  // entities can't retain custom NBT tags, so this is only for items

	// ----- checkpoint
	public static void saveCheckpoint(AbstractQuest quest, Branch branch, ElementCheckpoint checkpointElement) {
		Checkpoint checkpoint = checkpointElement.save(quest, branch);
		if (checkpoint != null) {
			quest.setCheckpoint(checkpoint);
		}
	}

	// ----- link
	public static Quest getLinkedQuest(ItemStack item) {
		if (item == null) {
			return null;
		}
		try {
			NBTItem nbt = new NBTItem(item);
			if (nbt.hasKey(NBT_TAG_QUEST)) {
				UUID uuid = UUID.fromString(nbt.getString(NBT_TAG_QUEST));
				return BoardQuests.inst().getCachedValue(uuid);
			}
		} catch (Throwable exception) {
			exception.printStackTrace();
		}
		return null;
	}

	public static boolean hasLinkedQuest(ItemStack item) {
		if (item == null) {
			return false;
		}
		try {
			NBTItem nbt = new NBTItem(item);
			return nbt.hasKey(NBT_TAG_QUEST);
		} catch (Throwable exception) {
			exception.printStackTrace();
		}
		return false;
	}

	public static boolean canInteractWithPotentiallyLinkedEntity(Entity entity, Player player) {
		if (entity == null || entity instanceof Player) {
			return true;
		}
		UUID questUUID = BoardLocalQC.inst().getLinkedQuestEntities().get(entity.getUniqueId());
		if (questUUID == null) {
			return true;
		}
		Quest quest = BoardQuests.inst().getCachedValue(questUUID);  // potentially null, might not be loaded
		return quest != null && quest.isPlayer(player);
	}

	public static ItemStack linkItemToQuest(AbstractQuest quest, ItemStack item) {
		if (quest == null) {  // might happen
			return item;
		}
		try {
			// set nbt
			NBTItem nbt = new NBTItem(item);
			if (!nbt.hasKey(NBT_TAG_QUEST)) {
				nbt.setString(NBT_TAG_QUEST, quest.getUniqueId().toString());
				item = nbt.getModifiedItem();
			}
		} catch (Throwable exception) {
			exception.printStackTrace();
		}
		return item;
	}

	public static ItemStack removedLinkeQuest(ItemStack item) {
		try {
			// set nbt
			NBTItem nbt = new NBTItem(item);
			if (nbt.hasKey(NBT_TAG_QUEST)) {
				nbt.remove(NBT_TAG_QUEST);
				item = nbt.getModifiedItem();
			}
		} catch (Throwable exception) {
			exception.printStackTrace();
		}
		return item;
	}

	public static void linkMobToQuest(AbstractQuest quest, Entity entity) {
		if (entity == null || entity instanceof Player) {
			return;
		}
		// entities can't retain custom NBT tags, so we store their UUIDs
		quest.setLinkedMob(entity.getUniqueId());
		BoardLocalQC.inst().setLinkedQuestEntity(entity.getUniqueId(), quest.getUniqueId());
	}

}
