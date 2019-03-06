package be.pyrrh4.questcreator.model.object.type.player;

import java.util.List;

import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerMoveEvent;

import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.parseable.Parseable;
import be.pyrrh4.pyrcore.lib.parseable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPDouble;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.model.object.EventObject;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.model.util.CallResult;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectPlayerSprintDistance extends EventObject<PlayerMoveEvent> {

	// base
	private PPDouble distance = addComponent(new PPDouble("distance", this, "1", 0d, Double.MAX_VALUE, false, 18, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_WALKDISTANCELORE.getLines()));

	public ObjectPlayerSprintDistance(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.PLAYER_WALK_DISTANCE, PlayerMoveEvent.class, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPDouble getDistance() {
		return distance;
	}

	public Double getDistance(Player parser) {
		return distance.getParsedValue(parser);
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		progress.setGoal(getDistance(quest.getLeader().getPlayer()));
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress, PlayerMoveEvent event, Player player) {
		if (player.isSprinting()) {
			Player leader = quest.getLeader().getPlayer();
			if (getLocation().isValid(event.getFrom(), player, leader)) {
				double distance = Utils.distance(event.getFrom(), event.getTo());
				if (distance > 0D) {
					progress.alterCurrent(distance);
					return progress.isComplete() ? CallResult.COMPLETE : CallResult.PROGRESS;
				}
			}
		}
		return CallResult.NONE;
	}

}
