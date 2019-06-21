package com.guillaumevdn.questcreator.module.object.type.server;

import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.GCore;
import com.guillaumevdn.gcore.data.GUser;
import com.guillaumevdn.gcore.data.ModifiedNpcData;
import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.npc.NpcData;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;
import com.guillaumevdn.gcore.lib.util.GUserOperator;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.data.BranchProgression;
import com.guillaumevdn.questcreator.data.ObjectProgression;
import com.guillaumevdn.questcreator.data.Quest;
import com.guillaumevdn.questcreator.module.CallResult;
import com.guillaumevdn.questcreator.module.object.QObjectType;
import com.guillaumevdn.questcreator.module.object.TimerObject;

// TODO : lots of objects in 'server_actions_list' (rename to 'SERVER_OBJECTS_LIST'), npc actions and also blocks
public class ObjectServerNpcShow extends TimerObject {

	// base
	private PPInteger npc = addComponent(new PPInteger("npc", this, null, 0, Integer.MAX_VALUE, true, 18, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_NPCIDLORE.getLines()));

	public ObjectServerNpcShow(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.SERVER_NPC_SHOW, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPInteger getNpc() {
		return npc;
	}

	public Integer getNpc(Player parser) {
		return npc.getParsedValue(parser);
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression branch, ObjectProgression progress) {
	}

	@Override
	public CallResult checkProgress(Quest quest, BranchProgression activeBranch, ObjectProgression progress, List<UserInfo> affectedUsers, List<Player> affected) {
		Player leader = quest.getLeader().toPlayer();
		final NpcData npcData = QuestCreator.inst().getModuleManager().getNpc(getNpc(leader));
		final Integer npcId = Utils.integerOrNull(npcData.getId());
		// unknown npc
		if (npcData == null || npcId == null) {
			logError("NPC with id " + npc.getId() + " could not be found (quest " + quest.getModel().getId() + ", object " + getId() + ")");
			return CallResult.COMPLETE;
		}
		// for all users
		for (final UserInfo info : affectedUsers) {
			new GUserOperator(info) {
				@Override
				protected void process(GUser user) {
					// change data
					ModifiedNpcData modif = user.getNpc(npcId);
					if (modif == null) modif = new ModifiedNpcData(npcId, true);
					modif.setShown(true);
					user.updateNpc(npcId, modif);
					// online, spawn
					Player player = info.toPlayer();
					if (player != null) {
						GCore.inst().getNpcManager().spawnNpc(player, npcId, npcData, null);
					}
				}
			}.operate();
		}
		// complete
		progress.setCurrent(1D);
		return CallResult.COMPLETE;
	}

}
