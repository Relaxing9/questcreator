package be.guillaumevdn.questcreator.module.object.type.server;

import java.util.List;

import org.bukkit.entity.Player;

import be.guillaumevdn.questcreator.QCLocale;
import be.guillaumevdn.questcreator.data.Quest;
import be.guillaumevdn.questcreator.module.CallResult;
import be.guillaumevdn.questcreator.module.object.QObjectType;
import be.guillaumevdn.questcreator.module.object.TimerObject;
import be.guillaumevdn.questcreator.quest.BranchProgression;
import be.guillaumevdn.questcreator.quest.ObjectProgression;
import be.guillaumevdn.gcore.data.UserInfo;
import be.guillaumevdn.gcore.lib.material.Mat;
import be.guillaumevdn.gcore.lib.parseable.Parseable;
import be.guillaumevdn.gcore.lib.parseable.container.CPPotionEffect;
import be.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import be.guillaumevdn.gcore.lib.parseable.list.LPPotionEffect;

public class ObjectServerPlayerEffectsRemove extends TimerObject {

	// base
	private LPPotionEffect effects = addComponent(new LPPotionEffect("effects", this, true, 18, EditorGUI.ICON_POTION, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_EFFECTLISTLORE.getLines()));

	public ObjectServerPlayerEffectsRemove(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.SERVER_PLAYER_EFFECTS_REMOVE, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public LPPotionEffect getEffects() {
		return effects;
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		Player leader = quest.getLeader().toPlayer();
		for (Player player : UserInfo.getOnlinePlayers(quest.getUsers())) {
			for (CPPotionEffect effect : effects.getElements().values()) {
				effect.remove(player, leader);
			}
		}
		progress.setCurrent(1D);
		return CallResult.COMPLETE;
	}

}
