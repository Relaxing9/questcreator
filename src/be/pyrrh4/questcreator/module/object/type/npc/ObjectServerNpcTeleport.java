package be.pyrrh4.questcreator.module.object.type.npc;

import java.util.List;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.data.UserInfo;
import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.parseable.Parseable;
import be.pyrrh4.pyrcore.lib.parseable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPInteger;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.module.CallResult;
import be.pyrrh4.questcreator.module.object.QObjectType;
import be.pyrrh4.questcreator.module.object.TimerObject;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.NpcUtils;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectServerNpcTeleport extends TimerObject {

	// base
	private PPInteger npc = addComponent(new PPInteger("npc", this, null, 0, Integer.MAX_VALUE, true, 18, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_NPCIDLORE.getLines()));

	public ObjectServerNpcTeleport(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.SERVER_NPC_TELEPORT, parent, mandatory, editorSlot, editorIcon, editorDescription);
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
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		Player leader = quest.getLeader().toPlayer();
		List<Player> online = UserInfo.getOnlinePlayers(quest.getUsers());
		Integer id = getNpc(leader);
		Location location = getLocation().getLocationOrRandom(leader, online, leader);
		for (Player player : online) {
			NpcUtils.teleportOrSpawnNpc(player, id, location);
		}
		progress.setCurrent(1d);
		return CallResult.COMPLETE;
	}

}
