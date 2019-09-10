package com.guillaumevdn.questcreator.module.object.type.server;

import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.GCore;
import com.guillaumevdn.gcore.GLocale;
import com.guillaumevdn.gcore.data.GUser;
import com.guillaumevdn.gcore.data.GUserNpcData;
import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.npc.Npc;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPString;
import com.guillaumevdn.gcore.lib.util.GUserOperator;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.module.BranchProgressAttemptResult;
import com.guillaumevdn.questcreator.module.object.NpcObject;
import com.guillaumevdn.questcreator.module.object.QObjectType;
import com.guillaumevdn.questcreator.module.object.TimerObject;
import com.guillaumevdn.questcreator.module.quest.ActiveBranch;
import com.guillaumevdn.questcreator.module.quest.ObjectProgression;
import com.guillaumevdn.questcreator.module.quest.Quest;

public class ObjectServerNpcSetSkin extends TimerObject implements NpcObject {

	// base
	private PPInteger npc = addComponent(new PPInteger("npc", this, null, 0, Integer.MAX_VALUE, true, SETTINGS_SLOT_START, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_NPCIDLORE.getLines()));
	private PPString skinData = addComponent(new PPString("skin_data", this, null, false, 1, EditorGUI.ICON_TECHNICAL, GLocale.GUI_GENERIC_EDITOR_NPC_SKINDATALORE.getLines()));
	private PPString skinSignature = addComponent(new PPString("skin_signature", this, null, false, 2, EditorGUI.ICON_TECHNICAL, GLocale.GUI_GENERIC_EDITOR_NPC_SKINSIGNATURELORE.getLines()));

	public ObjectServerNpcSetSkin(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.SERVER_NPC_SET_SKIN, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPInteger getNpcId() {
		return npc;
	}

	@Override
	public Integer getNpcId(Player parser) {
		return npc.getParsedValue(parser);
	}

	public PPString getSkinData() {
		return skinData;
	}

	public String getSkinData(Player parser) {
		return skinData.getParsedValue(parser);
	}

	public PPString getSkinSignature() {
		return skinSignature;
	}

	public String getSkinSignature(Player parser) {
		return skinSignature.getParsedValue(parser);
	}

	// methods
	@Override
	public void initialize(Quest quest, ActiveBranch branch, ObjectProgression progress) {
	}

	@Override
	public BranchProgressAttemptResult progressAttempt(Quest quest, ActiveBranch activeBranch, ObjectProgression progress, List<UserInfo> affectedUsers, List<Player> affected) {
		Player leader = quest.getLeader().toPlayer();
		final Integer npcId = getNpcId(leader);
		// unknown npc
		if (npcId == null || GCore.inst().getNpcManager().getNpcData(npcId) == null) {
			logError("NPC with id " + getNpcId().getValue() + " could not be found (quest " + quest.getModel().getId() + ", object " + getId() + ")");
			return BranchProgressAttemptResult.COMPLETE;
		}
		// unknown data
		final String skinData = getSkinData(leader);
		final String skinSignature = getSkinSignature(leader);
		if (skinData == null || skinSignature == null) {
			logError("Unknown skin data or signature (quest " + quest.getModel().getId() + ", object " + getId() + ")");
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
		for (final UserInfo info : affectedUsers) {
			new GUserOperator(info) {
				@Override
				protected void process(GUser user) {
					// change data
					GUserNpcData userNpc = user.getUserNpcData(npcId);
					userNpc.setSkinData(skinData);
					userNpc.setSkinSignature(skinSignature);
					user.updateNpc(npcId, userNpc);
					// online, change skin
					Player player = info.toPlayer();
					if (player != null) {
						Npc npc = GCore.inst().getNpcManager().getNpc(player, npcId);
						if (npc != null) {
							npc.changeSkin(skinData, skinSignature);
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
