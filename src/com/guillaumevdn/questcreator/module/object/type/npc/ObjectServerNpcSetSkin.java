package com.guillaumevdn.questcreator.module.object.type.npc;

import java.util.List;
import java.util.UUID;

import org.bukkit.entity.Player;

import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.data.Quest;
import com.guillaumevdn.questcreator.module.CallResult;
import com.guillaumevdn.questcreator.module.object.QObjectType;
import com.guillaumevdn.questcreator.module.object.TimerObject;
import com.guillaumevdn.questcreator.quest.BranchProgression;
import com.guillaumevdn.questcreator.quest.ObjectProgression;

import com.guillaumevdn.gcore.GCore;
import com.guillaumevdn.gcore.GLocale;
import com.guillaumevdn.gcore.data.ModifiedNpcData;
import com.guillaumevdn.gcore.data.PCUser;
import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.npc.Npc;
import com.guillaumevdn.gcore.lib.npc.NpcData;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPUUID;
import com.guillaumevdn.gcore.lib.util.PCUserOperator;
import com.guillaumevdn.gcore.lib.util.Utils;

public class ObjectServerNpcSetSkin extends TimerObject {

	// base
	private PPInteger npc = addComponent(new PPInteger("npc", this, null, 0, Integer.MAX_VALUE, true, 18, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_NPCIDLORE.getLines()));
	private PPUUID skin = addComponent(new PPUUID("skin", this, "6833a1c9-95a5-4c79-bc1f-45341ec0ff40", false, 19, EditorGUI.ICON_TECHNICAL, GLocale.GUI_GENERIC_EDITOR_NPC_SKINLORE.getLines()));

	public ObjectServerNpcSetSkin(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.SERVER_NPC_SET_SKIN, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPInteger getNpc() {
		return npc;
	}

	public Integer getNpc(Player parser) {
		return npc.getParsedValue(parser);
	}

	public PPUUID getSkin() {
		return skin;
	}

	public UUID getSkin(Player parser) {
		return skin.getParsedValue(parser);
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression branch, ObjectProgression progress) {
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		Player leader = quest.getLeader().toPlayer();
		final NpcData npcData = QuestCreator.inst().getModuleManager().getNpc(getNpc(leader));
		final Integer npcId = Utils.integerOrNull(npcData.getId());
		// unknown npc
		if (npcData == null || npcId == null) {
			logError("NPC with id " + npc.getId() + " could not be found (quest " + quest.getModel().getId() + ", object " + getId() + ")");
			return CallResult.COMPLETE;
		}
		// for all users
		final UUID skin = getSkin(leader);
		final Boolean shown = npcData.getShown(leader);
		for (final UserInfo info : quest.getUsers()) {
			new PCUserOperator(info) {
				@Override
				protected void process(PCUser user) {
					// change data
					ModifiedNpcData modif = user.getNpc(npcId);
					if (modif == null) modif = new ModifiedNpcData(npcId, shown);
					modif.setSkin(skin);
					user.updateNpc(npcId, modif);
					// online, change skin
					Player player = info.toPlayer();
					if (player != null) {
						Npc npc = GCore.inst().getNpcManager().getNpc(player, npcId);
						if (npc != null) {
							npc.changeSkin(skin);
						}
					}
				}
			}.operate();
		}
		// complete
		progress.setCurrent(1D);
		return CallResult.COMPLETE;
	}

}
