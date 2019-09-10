package com.guillaumevdn.questcreator.module.object.type.server;

import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.GCore;
import com.guillaumevdn.gcore.GLocale;
import com.guillaumevdn.gcore.data.GUser;
import com.guillaumevdn.gcore.data.GUserNpcData;
import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.gui.ItemData;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.npc.Npc;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.container.CPItem;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;
import com.guillaumevdn.gcore.lib.util.GUserOperator;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.module.BranchProgressAttemptResult;
import com.guillaumevdn.questcreator.module.object.NpcObject;
import com.guillaumevdn.questcreator.module.object.QObjectType;
import com.guillaumevdn.questcreator.module.object.TimerObject;
import com.guillaumevdn.questcreator.module.quest.ActiveBranch;
import com.guillaumevdn.questcreator.module.quest.ObjectProgression;
import com.guillaumevdn.questcreator.module.quest.Quest;

public class ObjectServerNpcSetEquipment extends TimerObject implements NpcObject {

	// base
	private PPInteger npc = addComponent(new PPInteger("npc", this, null, 0, Integer.MAX_VALUE, true, SETTINGS_SLOT_START, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_NPCIDLORE.getLines()));
	private CPItem heldItem = addComponent(new CPItem("held_item", this, false, SETTINGS_SLOT_START + 1, EditorGUI.ICON_ITEM, GLocale.GUI_GENERIC_EDITOR_NPC_STUFFLORE.getLines()));
	private CPItem heldItemOff = addComponent(new CPItem("held_item_off", this, false, SETTINGS_SLOT_START + 2, EditorGUI.ICON_ITEM, GLocale.GUI_GENERIC_EDITOR_NPC_STUFFLORE.getLines()));
	private CPItem boots = addComponent(new CPItem("boots", this, false, SETTINGS_SLOT_START + 3, EditorGUI.ICON_ITEM, GLocale.GUI_GENERIC_EDITOR_NPC_STUFFLORE.getLines()));
	private CPItem leggings = addComponent(new CPItem("leggings", this, false, SETTINGS_SLOT_START + 4, EditorGUI.ICON_ITEM, GLocale.GUI_GENERIC_EDITOR_NPC_STUFFLORE.getLines()));
	private CPItem chestplate = addComponent(new CPItem("chestplate", this, false, SETTINGS_SLOT_START + 5, EditorGUI.ICON_ITEM, GLocale.GUI_GENERIC_EDITOR_NPC_STUFFLORE.getLines()));
	private CPItem helmet = addComponent(new CPItem("helmet", this, false, SETTINGS_SLOT_START + 6, EditorGUI.ICON_ITEM, GLocale.GUI_GENERIC_EDITOR_NPC_STUFFLORE.getLines()));

	public ObjectServerNpcSetEquipment(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.SERVER_NPC_SET_EQUIPMENT, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPInteger getNpcId() {
		return npc;
	}

	@Override
	public Integer getNpcId(Player parser) {
		return npc.getParsedValue(parser);
	}

	public CPItem getHeldItem() {
		return heldItem;
	}

	public ItemData getHeldItem(Player parser) {
		return heldItem.getParsedValue(parser);
	}

	public CPItem getHeldItemOff() {
		return heldItemOff;
	}

	public ItemData getHeldItemOff(Player parser) {
		return heldItemOff.getParsedValue(parser);
	}

	public CPItem getBoots() {
		return boots;
	}

	public ItemData getBoots(Player parser) {
		return boots.getParsedValue(parser);
	}

	public CPItem getLeggings() {
		return leggings;
	}

	public ItemData getLeggings(Player parser) {
		return leggings.getParsedValue(parser);
	}

	public CPItem getChestplate() {
		return chestplate;
	}

	public ItemData getChestplate(Player parser) {
		return chestplate.getParsedValue(parser);
	}

	public CPItem getHelmet() {
		return helmet;
	}

	public ItemData getHelmet(Player parser) {
		return helmet.getParsedValue(parser);
	}

	// methods
	@Override
	public void initialize(Quest quest, ActiveBranch branch, ObjectProgression progress) {
	}

	@Override
	public BranchProgressAttemptResult progressAttempt(Quest quest, ActiveBranch activeBranch, ObjectProgression progress, List<UserInfo> affectedUsers, List<Player> affected) {
		// progress
		Player leader = quest.getLeader().toPlayer();
		final Integer npcId = getNpcId(leader);
		// unknown npc
		if (npcId == null || GCore.inst().getNpcManager().getNpcData(npcId) == null) {
			logError("NPC with id " + getNpcId().getValue() + " could not be found (quest " + quest.getModel().getId() + ", object " + getId() + ")");
			return BranchProgressAttemptResult.COMPLETE;
		}
		// check progress conditions
		ProgressConditionsCheckResult progressResult = checkAndTakeProgressConditions(quest, activeBranch, progress);
		if (progressResult.equals(ProgressConditionsCheckResult.CANT_PROGRESS)) {
			return BranchProgressAttemptResult.NONE;
		} else if (progressResult.equals(ProgressConditionsCheckResult.CANT_PROGRESS_GOTO)) {
			return BranchProgressAttemptResult.COMPLETE;
		}
		// progress conditions are valid, continue
		// for all users
		final ItemData heldItem = getHeldItem(leader);
		final ItemData heldItemOff = getHeldItemOff(leader);
		final ItemData boots = getBoots(leader);
		final ItemData leggings = getLeggings(leader);
		final ItemData chestplate = getChestplate(leader);
		final ItemData helmet = getHelmet(leader);
		for (final UserInfo info : affectedUsers) {
			new GUserOperator(info) {
				@Override
				protected void process(GUser user) {
					// change data
					GUserNpcData userNpc = user.getUserNpcData(npcId);
					userNpc.setHeldItem(heldItem);
					userNpc.setHeldItemOff(heldItemOff);
					userNpc.setBoots(boots);
					userNpc.setLeggings(leggings);
					userNpc.setChestplate(chestplate);
					userNpc.setHelmet(helmet);
					user.updateNpc(npcId, userNpc);
					// online, rename
					Player player = info.toPlayer();
					if (player != null) {
						Npc npc = GCore.inst().getNpcManager().getNpc(player, npcId);
						if (npc != null) {
							npc.setItems(new ItemData[] { heldItem, heldItemOff, boots, leggings, chestplate, helmet });
						}
					}
				}
			}.operate();
		}
		// complete
		progress.setCurrent(1D);
		return BranchProgressAttemptResult.COMPLETE;
	}

}
