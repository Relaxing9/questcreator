package com.guillaumevdn.questcreator.module.object.type.server;

import java.util.List;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.GCore;
import com.guillaumevdn.gcore.data.GUser;
import com.guillaumevdn.gcore.data.GUserNpcData;
import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.npc.Npc;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;
import com.guillaumevdn.gcore.lib.util.GUserOperator;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.data.BranchProgression;
import com.guillaumevdn.questcreator.data.ObjectProgression;
import com.guillaumevdn.questcreator.data.Quest;
import com.guillaumevdn.questcreator.module.CallResult;
import com.guillaumevdn.questcreator.module.object.NpcObject;
import com.guillaumevdn.questcreator.module.object.QObjectType;
import com.guillaumevdn.questcreator.module.object.TimerObject;

public class ObjectServerNpcTeleport extends TimerObject implements NpcObject {

	// base
	private PPInteger npc = addComponent(new PPInteger("npc", this, null, 0, Integer.MAX_VALUE, true, SETTINGS_SLOT_START, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_NPCIDLORE.getLines()));

	public ObjectServerNpcTeleport(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.SERVER_NPC_TELEPORT, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPInteger getNpcId() {
		return npc;
	}

	@Override
	public Integer getNpcId(Player parser) {
		return npc.getParsedValue(parser);
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	public CallResult checkProgress(Quest quest, BranchProgression activeBranch, ObjectProgression progress, List<UserInfo> affectedUsers, List<Player> affected) {
		Player leader = quest.getLeader().toPlayer();
		List<Player> online = UserInfo.getOnlinePlayers(quest.getUsers());
		final Integer npcId = getNpcId(leader);
		// unknown npc
		if (npcId == null || GCore.inst().getNpcManager().getNpcData(npcId) == null) {
			logError("NPC with id " + getNpcId().getValue() + " could not be found (quest " + quest.getModel().getId() + ", object " + getId() + ")");
			return CallResult.COMPLETE;
		}
		// progress conditions
		if (!checkAndTakeProgressConditions(quest)) {
			return CallResult.NONE;
		}
		// progress
		// for users
		final Location location = getLocation().getLocationOrRandom(leader, online, leader);
		for (final UserInfo info : affectedUsers) {
			new GUserOperator(info) {
				@Override
				protected void process(GUser user) {
					// change location
					GUserNpcData userNpc = user.getUserNpcData(npcId);
					userNpc.setShown(true);
					userNpc.setLocation(location);
					user.updateNpc(npcId, userNpc);
					// online, teleport
					Player player = info.toPlayer();
					if (player != null) {
						if (!GCore.inst().getNpcManager().spawnNpc(player, npcId, null)) {
							Npc npc = GCore.inst().getNpcManager().getNpc(player, npcId);
							if (npc != null) {
								npc.teleport(location);
							}
						}
					}
				}
			}.operate();
		}
		// success
		progress.setCurrent(1d);
		return CallResult.COMPLETE;
	}

}
