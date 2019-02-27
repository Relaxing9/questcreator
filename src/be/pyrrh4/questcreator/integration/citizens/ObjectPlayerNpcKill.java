package be.pyrrh4.questcreator.integration.citizens;

import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingInteger;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.loadable.setting.complex.LocationSetting;
import be.pyrrh4.questcreator.model.object.AbstractEventQuestObject;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;
import net.citizensnpcs.api.event.NPCDeathEvent;
import net.citizensnpcs.api.npc.NPC;

public class ObjectPlayerNpcKill extends AbstractEventQuestObject<NPCDeathEvent> {

	// base
	public ObjectPlayerNpcKill(Loadable<?> parent, String id) {
		super(parent, id, QuestCreator.inst().getIntegrationCitizens().OBJECT_PLAYER_NPC_KILL, NPCDeathEvent.class);
		registerSetting(new SettingInteger("npc", null, true, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_NPCIDLORE.getLines()));
	}

	// methods
	private transient NpcData npc = null;

	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress, NPCDeathEvent event, Player player) {
		Player leader = quest.getLeader().getPlayer();
		if (this.npc == null) {
			this.npc = QuestCreator.inst().getIntegrationCitizens().getNpc(getSettingInteger("npc").getParsed(leader));
		}
		NPC clicked = event.getNPC();
		LocationSetting loc = getLoadSetting("location");
		if (clicked.getId() == npc.getId() && loc.isValid(player, npc.getLocation())) {
			progress.alterCurrent(1D);
			return CallResult.COMPLETE;
		}
		return CallResult.NONE;
	}

}
