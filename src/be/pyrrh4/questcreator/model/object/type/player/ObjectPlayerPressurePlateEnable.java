package be.pyrrh4.questcreator.model.object.type.player;

import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingInteger;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.loadable.setting.SettingGoto;
import be.pyrrh4.questcreator.loadable.setting.complex.LocationSetting;
import be.pyrrh4.questcreator.model.Goto;
import be.pyrrh4.questcreator.model.object.AbstractEventQuestObject;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectPlayerPressurePlateEnable extends AbstractEventQuestObject<PlayerInteractEvent> {

	// base
	public ObjectPlayerPressurePlateEnable(Loadable<?> parent, String id) {
		super(parent, id, QObjectType.PLAYER_PRESSURE_PLATE_ENABLE, PlayerInteractEvent.class);
		registerSetting(new SettingInteger("amount", "1", false, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));
		registerSetting(new SettingGoto("fail_goto", null, false, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_FAILGOTOPRESSUREPLATELORE.getLines()));
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		progress.setGoal(getSettingInteger("amount").getParsed(quest.getLeader().getPlayer()).doubleValue());
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress, PlayerInteractEvent event, Player player) {
		if (event.getClickedBlock() != null && event.getAction().equals(Action.PHYSICAL) ) {
			Block block = event.getClickedBlock();
			if (block.getType().toString().contains("PLATE")) {
				LocationSetting loc = getLoadSetting("location");
				// correct plate
				if (loc.isValid(player, player.getLocation())) {
					progress.alterCurrent(1D);
					return progress.isComplete() ? CallResult.COMPLETE : CallResult.PROGRESS;
				}
				// fail
				else {
					Goto failGoto = getSettingGoto("fail_goto").getParsed(quest.getLeader().getPlayer());
					if (failGoto != null && !failGoto.getType().equals(Goto.Type.NONE)) {
						activeBranch.getCurrentObjects().setCustomGoto(failGoto);
						progress.setCurrent(progress.getGoal());
						return CallResult.COMPLETE;
					}
				}
			}
		}
		return CallResult.NONE;
	}

}
