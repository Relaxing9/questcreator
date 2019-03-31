package be.pyrrh4.questcreator.module.object.type.npc;

import java.util.List;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.data.UserInfo;
import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.npc.NpcData;
import be.pyrrh4.pyrcore.lib.parseable.Parseable;
import be.pyrrh4.pyrcore.lib.parseable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPInteger;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.module.CallResult;
import be.pyrrh4.questcreator.module.object.QObjectType;
import be.pyrrh4.questcreator.module.object.TimerObject;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.NpcUtils;
import be.pyrrh4.questcreator.quest.ObjectProgression;

// FIXME v5 : lots of objects in 'server_actions_list' (rename to 'SERVER_OBJECTS_LIST'), npc actions and also blocks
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
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		Player leader = quest.getLeader().getPlayer();
		NpcData npcData = QuestCreator.inst().getModuleManager().getNpc(getNpc(leader));
		Integer npcId = Utils.integerOrNull(npcData.getId());
		// unknown npc
		if (npcData == null || npcId == null) {
			logError("NPC with id " + npc.getId() + " could not be found (quest " + quest.getModel().getId() + ", object " + getId() + ")");
			return CallResult.NONE;
		}
		// for all players
		List<Player> online = UserInfo.getOnlinePlayers(quest.getUsers());
		Location forcedLocation = getLocation() != null ? getLocation().getLocationOrRandom(leader, online, leader) : null;
		for (Player player : online) {
			NpcUtils.spawnNpc(player, npcId, true, forcedLocation);
		}
		// complete
		progress.setCurrent(1D);
		return CallResult.COMPLETE;
	}

}
