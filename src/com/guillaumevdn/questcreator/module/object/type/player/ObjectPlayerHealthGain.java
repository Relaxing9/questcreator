package com.guillaumevdn.questcreator.module.object.type.player;

import java.util.List;

import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityRegainHealthEvent;

import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPDouble;
import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.data.BranchProgression;
import com.guillaumevdn.questcreator.data.ObjectProgression;
import com.guillaumevdn.questcreator.data.Quest;
import com.guillaumevdn.questcreator.module.CallResult;
import com.guillaumevdn.questcreator.module.object.EventObject;
import com.guillaumevdn.questcreator.module.object.QObject;
import com.guillaumevdn.questcreator.module.object.QObjectType;

public class ObjectPlayerHealthGain extends EventObject<EntityRegainHealthEvent> {

	// base
	private PPDouble endHealth = addComponent(new PPDouble("end_health", this, "20", 0d, Double.MAX_VALUE, false, QObject.SETTINGS_SLOT_START_36, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_ENDHEALTHLORE.getLines()));

	public ObjectPlayerHealthGain(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.PLAYER_HEALTH_GAIN, EntityRegainHealthEvent.class, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPDouble getEndHealth() {
		return endHealth;
	}

	public Double getEndHealth(Player parser) {
		return endHealth.getParsedValue(parser);
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		progress.setGoal(getEndHealth(quest.getLeader().toPlayer()));
	}

	@Override
	public CallResult checkProgress(Quest quest, BranchProgression activeBranch, ObjectProgression progress, EntityRegainHealthEvent event, Player player) {
		Player leader = quest.getLeader().toPlayer();
		if (getLocation().isValid(player, leader)
				&& checkAndTakeProgressConditions(quest)) {
			progress.setCurrent(player.getHealth() + event.getAmount());
			return progress.isComplete() ? CallResult.COMPLETE : CallResult.PROGRESS;
		}
		return CallResult.NONE;
	}

}
