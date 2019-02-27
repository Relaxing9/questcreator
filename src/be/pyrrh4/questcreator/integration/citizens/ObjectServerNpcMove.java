package be.pyrrh4.questcreator.integration.citizens;

import java.util.HashMap;
import java.util.Map;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;

import be.pyrrh4.pyrcore.data.PCUser;
import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingEnum;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingInteger;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.loadable.setting.complex.LocationSetting;
import be.pyrrh4.questcreator.model.object.AbstractTimerQuestObject;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;
import net.citizensnpcs.api.npc.NPC;

public class ObjectServerNpcMove extends AbstractTimerQuestObject {

	// base
	public ObjectServerNpcMove(Loadable<?> parent, String id) {
		super(parent, id, QuestCreator.inst().getIntegrationCitizens().OBJECT_SERVER_NPC_MOVE);
		registerSetting(new SettingInteger("npc", null, true, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_NPCIDLORE.getLines()));
		registerSetting(new SettingEnum<Operation>("operation", "WALK_TO", false, Operation.class, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_OPERATIONLORE.getLines()));
	}

	// methods
	private transient NpcData npc = null;
	private transient Map<Quest, NpcCustomMoveToGoal> walkToWaitCompletion = new HashMap<Quest, NpcCustomMoveToGoal>();

	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		Player leader = quest.getLeader().getPlayer();
		if (this.npc == null) {
			this.npc = QuestCreator.inst().getIntegrationCitizens().getNpc(getSettingInteger("npc").getParsed(leader));
		}
		if (walkToWaitCompletion == null) this.walkToWaitCompletion = new HashMap<Quest, NpcCustomMoveToGoal>();
		NPC ent = npc.getNpc();
		// unknown npc
		if (ent == null) {
			logError("NPC with id " + npc.getId() + " could not be found (quest " + quest.getModel().getId() + ", object " + getId() + ")");
			return CallResult.NONE;
		}
		// npc has finished walked
		if (walkToWaitCompletion.containsKey(quest)) {
			if (walkToWaitCompletion.get(quest).isOver()) {
				walkToWaitCompletion.remove(quest);
				progress.setCurrent(1D);
				return CallResult.COMPLETE;
			}
			return CallResult.NONE;
		}
		// try to spawn it first
		LocationSetting locSetting = getLoadSetting("location");
		if (!ent.isSpawned()) {
			Location loc = npc.getLocation();
			// was never spawned, so just teleport him there regardless of the operation
			if (loc == null) {
				ent.spawn(locSetting.getLocationOrRandom(leader, PCUser.getOnlinePlayers(quest.getUsers())));
				progress.setCurrent(1D);
				return CallResult.COMPLETE;
			} else {
				ent.spawn(loc);
			}
		}
		// teleport
		Operation operation = getSettingEnum("operation", Operation.class).getParsed(leader);
		if (operation.equals(Operation.TELEPORT)) {
			ent.teleport(locSetting.getLocationOrRandom(leader, PCUser.getOnlinePlayers(quest.getUsers())), TeleportCause.PLUGIN);
			progress.setCurrent(1D);
			return CallResult.COMPLETE;
		}
		// move
		else if (operation.equals(Operation.WALK_TO) || operation.equals(Operation.WALK_TO_WAIT_COMPLETION)) {
			Location loc = locSetting.getLocationOrRandom(leader, PCUser.getOnlinePlayers(quest.getUsers()));
			// navigator
			ent.getNavigator().setTarget(loc);
			// goal
			NpcCustomMoveToGoal goal = new NpcCustomMoveToGoal(ent, loc);
			ent.getDefaultGoalController().addGoal(goal, 1000);
			npc.addGoal(goal);
			// wait for completion
			if (operation.equals(Operation.WALK_TO_WAIT_COMPLETION)) {
				walkToWaitCompletion.put(quest, goal);
				return CallResult.PROGRESS;
			}
			// return
			progress.setCurrent(1D);
			return CallResult.COMPLETE;
		}
		// unknown
		return CallResult.NONE;
	}

	// operation
	public static enum Operation {
		TELEPORT,
		WALK_TO,
		WALK_TO_WAIT_COMPLETION;
	}

}
