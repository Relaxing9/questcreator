package be.pyrrh4.questcreator.integration.citizens;

import org.bukkit.Location;
import org.bukkit.entity.Player;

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
import net.citizensnpcs.api.event.DespawnReason;
import net.citizensnpcs.api.npc.NPC;

public class ObjectServerNpcDisplayChange extends AbstractTimerQuestObject {

	// base
	public ObjectServerNpcDisplayChange(Loadable<?> parent, String id) {
		super(parent, id, QuestCreator.inst().getIntegrationCitizens().OBJECT_SERVER_NPC_DISPLAY_CHANGE);
		registerSetting(new SettingInteger("npc", null, true, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_NPCIDLORE.getLines()));
		registerSetting(new SettingEnum<Operation>("operation", "WALK_TO", false, Operation.class, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_OPERATIONLORE.getLines()));
	}

	// methods
	private transient NpcData npc = null;

	@Override
	public void initialize(Quest quest, BranchProgression branch, ObjectProgression progress) {
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		Player leader = quest.getLeader().getPlayer();
		if (this.npc == null) {
			this.npc = QuestCreator.inst().getIntegrationCitizens().getNpc(getSettingInteger("npc").getParsed(leader));
		}
		NPC ent = npc.getNpc();
		// unknown npc
		if (ent == null) {
			logError("NPC with id " + npc.getId() + " could not be found (quest " + quest.getModel().getId() + ", object " + getId() + ")");
			return CallResult.NONE;
		}
		// hide
		Operation operation = getSettingEnum("operation", Operation.class).getParsed(leader);
		if (operation.equals(Operation.HIDE)) {
			if (ent.isSpawned()) {
				ent.despawn(DespawnReason.PLUGIN);
			}
		}
		// show
		else if (operation.equals(Operation.SHOW)) {
			if (!ent.isSpawned()) {
				LocationSetting locSetting = getLoadSetting("location");
				Location loc = npc.getLocation();
				if (loc == null) {
					loc = locSetting.getLocationOrRandom(leader, PCUser.getOnlinePlayers(quest.getUsers()));
				}
				if (loc == null) {
					QuestCreator.inst().error("Could not show npc with id " + npc.getId() + " because he was never spawned and there are no valid location settings for this object (quest " + quest.getModel().getId() + ", object " + getId() + ")");
				} else {
					ent.spawn(loc);
				}
			}
		}
		progress.setCurrent(1D);
		return CallResult.COMPLETE;
	}

	// operation
	public static enum Operation {
		HIDE, SHOW;
	}

}
