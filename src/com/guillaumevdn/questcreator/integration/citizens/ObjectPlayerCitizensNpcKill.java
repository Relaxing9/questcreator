package com.guillaumevdn.questcreator.integration.citizens;

import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;
import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.data.BranchProgression;
import com.guillaumevdn.questcreator.data.ObjectProgression;
import com.guillaumevdn.questcreator.data.Quest;
import com.guillaumevdn.questcreator.module.CallResult;
import com.guillaumevdn.questcreator.module.object.EventObject;
import com.guillaumevdn.questcreator.module.object.QObject;

import net.citizensnpcs.api.event.NPCDeathEvent;
import net.citizensnpcs.api.npc.NPC;

public class ObjectPlayerCitizensNpcKill extends EventObject<NPCDeathEvent> {

	// base
	private PPInteger npc = addComponent(new PPInteger("npc", this, null, 0, Integer.MAX_VALUE, true, QObject.SETTINGS_SLOT_START_36, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_CITIZENSNPCIDLORE.getLines()));

	public ObjectPlayerCitizensNpcKill(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QuestCreator.inst().getIntegrationCitizens().OBJECT_PLAYER_CITIZENS_NPC_KILL, NPCDeathEvent.class, parent, mandatory, editorSlot, editorIcon, editorDescription);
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
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	public CallResult checkProgress(Quest quest, BranchProgression activeBranch, ObjectProgression progress, NPCDeathEvent event, Player player) {
		Player leader = quest.getLeader().toPlayer();
		NPC clicked = event.getNPC();
		if (clicked.getId() == getNpc(leader)
				&& getLocation().isValid(clicked.getEntity().getLocation(), player, leader)
				&& checkAndTakeProgressConditions(quest)) {
			progress.alterCurrent(1D);
			return CallResult.COMPLETE;
		}
		return CallResult.NONE;
	}

}
