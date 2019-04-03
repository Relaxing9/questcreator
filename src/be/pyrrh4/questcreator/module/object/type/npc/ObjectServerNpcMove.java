package be.pyrrh4.questcreator.module.object.type.npc;

import java.util.List;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.PyrCore;
import be.pyrrh4.pyrcore.data.UserInfo;
import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.npc.Npc;
import be.pyrrh4.pyrcore.lib.npc.navigation.Pathfinding;
import be.pyrrh4.pyrcore.lib.npc.navigation.Point;
import be.pyrrh4.pyrcore.lib.parseable.Parseable;
import be.pyrrh4.pyrcore.lib.parseable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPInteger;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.data.QCUser;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.module.CallResult;
import be.pyrrh4.questcreator.module.object.QObjectType;
import be.pyrrh4.questcreator.module.object.TimerObject;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.NpcUtils;
import be.pyrrh4.questcreator.quest.ObjectProgression;
import be.pyrrh4.questcreator.util.UserOperator;

public class ObjectServerNpcMove extends TimerObject {

	// base
	private PPInteger npc = addComponent(new PPInteger("npc", this, null, 0, Integer.MAX_VALUE, true, 18, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_NPCIDLORE.getLines()));

	public ObjectServerNpcMove(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.SERVER_NPC_MOVE, parent, mandatory, editorSlot, editorIcon, editorDescription);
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
	protected CallResult progressInner(final Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		Player leader = quest.getLeader().toPlayer();
		List<Player> online = UserInfo.getOnlinePlayers(quest.getUsers());
		final Integer id = getNpc(leader);
		// find path (same for all quest players)
		final Npc leaderNpc = PyrCore.inst().getNpcManager().getNpc(leader, id);
		final Location target = getLocation().getLocationOrRandom(leader, online, leader);
		if (leaderNpc != null) {
			// start pathfinding from leader's NPC location
			new Pathfinding(target.getWorld(), new Point(leaderNpc.getLocation()), new Point(target), 1, 50, 1, 1) {// FIXME v5 : customize these parameters in config
				@Override
				protected void onSuccess(List<Point> path) {
					for (Player player : UserInfo.getOnlinePlayers(quest.getUsers())) {
						// not spawned
						Npc npc = PyrCore.inst().getNpcManager().getNpc(player, id);
						if (npc == null) {
							NpcUtils.teleportOrSpawnNpc(player, id, leaderNpc.getLocation());
						}
						// start navigation
						npc.navigate(getTarget(), path);
					}
				}
				@Override
				protected void onFail() {
					// failed pathfinding, teleport
					teleport(quest, id, target);
				}
			}.start();
		} else {// leader npc is not spawned, teleport
			teleport(quest, id, target);
		}
		// complete
		progress.setCurrent(1d);
		return CallResult.COMPLETE;
	}

	private void teleport(Quest quest, final int id, final Location location) {
		for (final UserInfo info : quest.getUsers()) {
			new UserOperator(info) {
				@Override
				protected void process(QCUser user) {
					Player player = info.toPlayer();
					
					... but we still need to change the data aaarghhh
					eventually, all NpcUtils methods should take UserInfo parameters ?? so it's easier ? two cases for every util method ?
					
					if (player != null) {
						NpcUtils.teleportOrSpawnNpc(player, id, location);
					}
				}
			}.operate();
		}
	}

}
