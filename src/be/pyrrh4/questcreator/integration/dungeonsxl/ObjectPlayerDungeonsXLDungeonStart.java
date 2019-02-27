package be.pyrrh4.questcreator.integration.dungeonsxl;

import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingInteger;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingString;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.model.object.AbstractEventQuestObject;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;
import de.erethon.dungeonsxl.event.dgroup.DGroupStartFloorEvent;

public class ObjectPlayerDungeonsXLDungeonStart extends AbstractEventQuestObject<DGroupStartFloorEvent> {

	// base
	public ObjectPlayerDungeonsXLDungeonStart(Loadable<?> parent, String id) {
		super(parent, id, QuestCreator.inst().getIntegrationDungeonsXL().OBJECT_PLAYER_DUNGEONSXL_DUNGEON_START, DGroupStartFloorEvent.class);
		registerSetting(new SettingString("dungeon_name", null, false, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_DUNGEONSXLDUNGEONNAMELORE.getLines()));
		registerSetting(new SettingInteger("amount", "1", false, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		progress.setGoal(getSettingInteger("amount").getParsed(quest.getLeader().getPlayer()).doubleValue());
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress, DGroupStartFloorEvent event, Player player) {
		String dungeonName = getSettingString("dungeon_name").getParsed(quest.getLeader().getPlayer());
		if ((dungeonName != null ? dungeonName.equals(event.getGameWorld().getDungeon().getName()) : true) && event.getGameWorld().getGame().getFloorCount() == 0) {// TODO : check, 0 or 1 ?
			progress.alterCurrent(1d);
			return progress.isComplete() ? CallResult.COMPLETE : CallResult.PROGRESS;
		}
		return CallResult.NONE;
	}

}
