package be.pyrrh4.questcreator.model.object.type;

import java.util.List;

import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingStringList;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.loadable.setting.SettingGoto;
import be.pyrrh4.questcreator.loadable.setting.complex.LocationSetting;
import be.pyrrh4.questcreator.model.Branch;
import be.pyrrh4.questcreator.model.Goto;
import be.pyrrh4.questcreator.model.condition.type.ConditionQuestWentthroughObject;
import be.pyrrh4.questcreator.model.object.AbstractTimerQuestObject;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectRandom extends AbstractTimerQuestObject {

	// base
	public ObjectRandom(Loadable<?> parent, String id) {
		super(parent, id, QObjectType.RANDOM, LocationSetting.Need.USELESS);
		registerSetting(new SettingStringList("random", null, true, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_RANDOMOBJECTSLORE.getLines()));
		registerSetting(new SettingGoto("all_done_goto", null, false, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_RANDOMALLDONEGOTOLORE.getLines()));
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		Player leader = quest.getLeader().getPlayer();
		List<String> setting = getSettingStringList("random").getParsed(leader);
		if (setting != null) {
			// get all done goto
			Goto allDoneGoto = getSettingGoto("all_done_goto").getParsed(leader);
			// select a goto
			setting = Utils.asList(setting);
			Goto selectedGoto = null;
			while (!setting.isEmpty()) {
				int index = Utils.random(setting.size());
				String random = setting.remove(index);
				String[] split = random.split(" ");
				try {
					Goto g = new Goto(Utils.valueOfOrNull(Goto.Type.class, split[0]), split[1]);
					if (g != null) {
						// no all done goto
						if (allDoneGoto == null) {
							selectedGoto = g;
							break;
						}
						// object, already done
						if (g.getType().equals(Goto.Type.OBJECT)) {
							if (ConditionQuestWentthroughObject.has(leader, quest.getModel(), activeBranch.getBranch(), quest.getValidBranchObject(activeBranch.getBranchId(), g.getSetting()), false)) {
								continue;
							}
						}
						// branch, already done
						if (g.getType().equals(Goto.Type.BRANCH)) {
							Branch branch = quest.getValidBranch(g.getSetting());
							if (ConditionQuestWentthroughObject.has(leader, quest.getModel(), branch, quest.getValidBranchObject(branch.getId(), branch.getStartsAt(leader)), false)) {
								continue;
							}
						}
						// this one is good
						selectedGoto = g;
						break;
					}
				} catch (Throwable ignored) {
					QuestCreator.inst().error("Couldn't decode option '" + random + "' of object " + getId() + " in branch " + activeBranch.getBranchId() + " of quest " + quest.getModel().getId() + " (leader " + quest.getLeader().getOfflinePlayer().getName() + ")");
				}
			}
			// no goto, maybe the all_done one if specified ?
			if (selectedGoto == null) {
				selectedGoto = allDoneGoto;
			}
			// found one
			if (selectedGoto != null) {
				activeBranch.getCurrentObjects().setCustomGoto(selectedGoto);
				progress.setCurrent(1D);
				return CallResult.COMPLETE;
			}			
		}
		// none
		return CallResult.NONE;
	}

}
