package be.guillaumevdn.questcreator.module.object.type.server;

import java.util.List;

import org.bukkit.Location;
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
import be.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import be.guillaumevdn.gcore.lib.parseable.primitive.PPFloat;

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
		Player leader = quest.getLeader().toPlayer();
		Float power = getPower(leader);
		Location loc = getLocation().getLocationOrRandom(leader, UserInfo.getOnlinePlayers(quest.getUsers()), leader);
		if (loc != null) {
			loc.getWorld().createExplosion(loc, power);
		}
		progress.setCurrent(1D);
		return CallResult.COMPLETE;
	}

}
