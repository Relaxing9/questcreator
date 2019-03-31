package be.pyrrh4.questcreator.module.object.type.server;

import java.util.List;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.data.UserInfo;
import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.parseable.Parseable;
import be.pyrrh4.pyrcore.lib.parseable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPFloat;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.module.CallResult;
import be.pyrrh4.questcreator.module.object.QObjectType;
import be.pyrrh4.questcreator.module.object.TimerObject;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectServerExplosionCreate extends TimerObject {

	// base
	private PPFloat power = addComponent(new PPFloat("power", this, "2", 0f, Float.MAX_VALUE, false, 18, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_EXPLOSIONPOWERLORE.getLines()));

	public ObjectServerExplosionCreate(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.SERVER_EXPLOSION_CREATE, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPFloat getPower() {
		return power;
	}

	public Float getPower(Player parser) {
		return power.getParsedValue(parser);
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		Player leader = quest.getLeader().getPlayer();
		Float power = getPower(leader);
		Location loc = getLocation().getLocationOrRandom(leader, UserInfo.getOnlinePlayers(quest.getUsers()), leader);
		if (loc != null) {
			loc.getWorld().createExplosion(loc, power);
		}
		progress.setCurrent(1D);
		return CallResult.COMPLETE;
	}

}
