package com.guillaumevdn.questcreator.module.object.type;

import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPStringList;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.BranchProgressAttemptResult;
import com.guillaumevdn.questcreator.module.Goto;
import com.guillaumevdn.questcreator.module.condition.type.ConditionQuestWentthroughObject;
import com.guillaumevdn.questcreator.module.model.Branch;
import com.guillaumevdn.questcreator.module.object.QObjectType;
import com.guillaumevdn.questcreator.module.object.TimerObject;
import com.guillaumevdn.questcreator.module.quest.ActiveBranch;
import com.guillaumevdn.questcreator.module.quest.ObjectProgression;
import com.guillaumevdn.questcreator.module.quest.Quest;
import com.guillaumevdn.questcreator.util.parseable.primitive.PPGoto;

public class ObjectRandom extends TimerObject {

	// base
	private PPStringList random = addComponent(new PPStringList("random", this, null, true, SETTINGS_SLOT_START, EditorGUI.ICON_STRING_LIST, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_RANDOMOBJECTSLORE.getLines()));
	private PPGoto allDoneGoto = addComponent(new PPGoto("all_done_goto", this, null, false, SETTINGS_SLOT_START + 1, EditorGUI.ICON_GOTO, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_RANDOMALLDONEGOTOLORE.getLines()));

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
	public void initialize(Quest quest, ActiveBranch activeBranch, ObjectProgression progress) {
	}

	@Override
	public BranchProgressAttemptResult progressAttempt(Quest quest, ActiveBranch activeBranch, ObjectProgression progress, List<UserInfo> affectedUsers, List<Player> affected) {
		Player leader = quest.getLeader().toPlayer();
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
					QuestCreator.inst().error("Couldn't decode option '" + random + "' of object " + getId() + " in branch " + activeBranch.getBranchId() + " of quest " + quest.getModel().getId() + " (leader " + quest.getLeader().toPlayer().getName() + ")");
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
				return BranchProgressAttemptResult.COMPLETE;
			}			
		}
		// none
		return BranchProgressAttemptResult.NONE;
	}

}
