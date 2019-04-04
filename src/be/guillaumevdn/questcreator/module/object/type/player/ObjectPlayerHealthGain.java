package be.guillaumevdn.questcreator.module.object.type.player;

import java.util.List;

import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityRegainHealthEvent;

import be.guillaumevdn.questcreator.QCLocale;
import be.guillaumevdn.questcreator.data.Quest;
import be.guillaumevdn.questcreator.module.CallResult;
import be.guillaumevdn.questcreator.module.object.EventObject;
import be.guillaumevdn.questcreator.module.object.QObjectType;
import be.guillaumevdn.questcreator.quest.BranchProgression;
import be.guillaumevdn.questcreator.quest.ObjectProgression;
import be.guillaumevdn.gcore.lib.material.Mat;
import be.guillaumevdn.gcore.lib.parseable.Parseable;
import be.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import be.guillaumevdn.gcore.lib.parseable.primitive.PPDouble;

public class ObjectPlayerHealthGain extends EventObject<EntityRegainHealthEvent> {

	// base
	private PPDouble endHealth = addComponent(new PPDouble("end_health", this, "20", 0d, Double.MAX_VALUE, false, 18, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_ENDHEALTHLORE.getLines()));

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
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress, EntityRegainHealthEvent event, Player player) {
		Player leader = quest.getLeader().toPlayer();
		if (getLocation().isValid(player, leader)) {
			progress.setCurrent(player.getHealth() + event.getAmount());
			return progress.isComplete() ? CallResult.COMPLETE : CallResult.PROGRESS;
		}
		return CallResult.NONE;
	}

}
