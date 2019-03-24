package be.pyrrh4.questcreator.module.object.type;

import java.util.List;

import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.parseable.Parseable;
import be.pyrrh4.pyrcore.lib.parseable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPStringList;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.module.CallResult;
import be.pyrrh4.questcreator.module.Goto;
import be.pyrrh4.questcreator.module.condition.type.ConditionQuestWentthroughObject;
import be.pyrrh4.questcreator.module.model.Branch;
import be.pyrrh4.questcreator.module.object.QObjectType;
import be.pyrrh4.questcreator.module.object.TimerObject;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;
import be.pyrrh4.questcreator.util.parseable.primitive.PPGoto;

public class ObjectRandom extends TimerObject {

	// base
	private PPStringList random = addComponent(new PPStringList("random", this, null, true, 18, EditorGUI.ICON_STRING_LIST, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_RANDOMOBJECTSLORE.getLines()));
	private PPGoto allDoneGoto = addComponent(new PPGoto("all_done_goto", this, null, false, 19, EditorGUI.ICON_GOTO, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_RANDOMALLDONEGOTOLORE.getLines()));

	public ObjectRandom(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.RANDOM, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	public PPStringList getRandom() {
		return random;
	}

	public List<String> getRandom(Player parser) {
		return random.getParsedValue(parser);
	}

	public PPGoto getAllDoneGoto() {
		return allDoneGoto;
	}

	public Goto getAllDoneGoto(Player parser) {
		return allDoneGoto.getParsedValue(parser);
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		Player leader = quest.getLeader().getPlayer();
		List<String> setting = getRandom(leader);
		if (setting != null) {
			// get all done goto
			Goto allDoneGoto = getAllDoneGoto(leader);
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
				activeBranch.getActiveObject().setCustomGoto(selectedGoto);
				progress.setCurrent(1D);
				return CallResult.COMPLETE;
			}			
		}
		// none
		return CallResult.NONE;
	}

}
