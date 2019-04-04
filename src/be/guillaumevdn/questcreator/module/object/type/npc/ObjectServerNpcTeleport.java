package be.guillaumevdn.questcreator.module.object.type.npc;

import java.util.List;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import be.guillaumevdn.questcreator.QCLocale;
import be.guillaumevdn.questcreator.QuestCreator;
import be.guillaumevdn.questcreator.data.Quest;
import be.guillaumevdn.questcreator.module.CallResult;
import be.guillaumevdn.questcreator.module.object.QObjectType;
import be.guillaumevdn.questcreator.module.object.TimerObject;
import be.guillaumevdn.questcreator.quest.BranchProgression;
import be.guillaumevdn.questcreator.quest.ObjectProgression;
import be.guillaumevdn.gcore.GCore;
import be.guillaumevdn.gcore.data.ModifiedNpcData;
import be.guillaumevdn.gcore.data.PCUser;
import be.guillaumevdn.gcore.data.UserInfo;
import be.guillaumevdn.gcore.lib.material.Mat;
import be.guillaumevdn.gcore.lib.npc.Npc;
import be.guillaumevdn.gcore.lib.npc.NpcData;
import be.guillaumevdn.gcore.lib.parseable.Parseable;
import be.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import be.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;
import be.guillaumevdn.gcore.lib.util.PCUserOperator;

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
		final Integer npcId = getNpc(leader);
		final NpcData npcData = QuestCreator.inst().getModuleManager().getNpc(npcId);
		// unknown npc
		if (npcData == null || npcId == null) {
			logError("NPC with id " + npc.getId() + " could not be found (quest " + quest.getModel().getId() + ", object " + getId() + ")");
			return CallResult.COMPLETE;
		}
		// for users
		final Location location = getLocation().getLocationOrRandom(leader, online, leader);
		for (final UserInfo info : quest.getUsers()) {
			new PCUserOperator(info) {
				@Override
				protected void process(PCUser user) {
					// change location
					ModifiedNpcData modif = user.getNpc(npcId);
					if (modif == null) modif = new ModifiedNpcData(npcId, true);
					modif.setShown(true);
					modif.setLocation(location);
					user.updateNpc(npcId, modif);
					// online, teleport
					Player player = info.toPlayer();
					if (player != null) {
						if (!GCore.inst().getNpcManager().spawnNpc(player, npcId, npcData, null)) {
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
