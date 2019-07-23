package com.guillaumevdn.questcreator.module.object.type.server;

import java.util.List;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;

import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.container.CPMob;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPLocation;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.data.BranchProgression;
import com.guillaumevdn.questcreator.data.ObjectProgression;
import com.guillaumevdn.questcreator.data.Quest;
import com.guillaumevdn.questcreator.module.CallResult;
import com.guillaumevdn.questcreator.module.object.QObject;
import com.guillaumevdn.questcreator.module.object.QObjectType;
import com.guillaumevdn.questcreator.module.object.TimerObject;

public class ObjectServerMobTeleport extends TimerObject {

	// base
	private CPMob mob = addComponent(new CPMob("mob", this, false, QObject.SETTINGS_SLOT_START_36, EditorGUI.ICON_MOB, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_MOBLORE.getLines()));
	private PPInteger amount = addComponent(new PPInteger("amount", this, "1", 1, Integer.MAX_VALUE, false, QObject.SETTINGS_SLOT_START_36 + 1, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));
	private PPLocation teleportTo = addComponent(new PPLocation("teleport_to", this, null, true, QObject.SETTINGS_SLOT_START_36 + 2, EditorGUI.ICON_LOCATION, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_MOBTELEPORTTOLORE.getLines()));

	public ObjectServerMobTeleport(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.SERVER_MOB_TELEPORT, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public CPMob getMob() {
		return mob;
	}

	public PPInteger getAmount() {
		return amount;
	}

	public Integer getAmount(Player parser) {
		return amount.getParsedValue(parser);
	}

	public PPLocation getTeleportTo() {
		return teleportTo;
	}

	public Location getTeleportTo(Player parser) {
		return teleportTo.getParsedValue(parser);
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	public CallResult checkProgress(Quest quest, BranchProgression activeBranch, ObjectProgression progress, List<UserInfo> affectedUsers, List<Player> affected) {
		if (getLocation().isValid() && checkAndTakeProgressConditions(quest)) {
			Player leader = quest.getLeader().toPlayer();
			World world = getLocation().isWorld() ? getLocation().getWorld(leader) : getLocation().getBase(leader).getWorld();
			Location teleportTo = getTeleportTo(leader);
			Integer amount = getAmount(leader);
			if (teleportTo != null) {
				int current = 0;
				for (LivingEntity ent : Utils.asList(world.getLivingEntities())) {
					if (mob.isValid(ent, leader) && getLocation().isValid(ent.getLocation(), leader, leader)) {
						ent.teleport(teleportTo, TeleportCause.PLUGIN);
						current++;
					}
					if (current >= amount) {
						break;
					}
				}
			}
		}
		progress.setCurrent(1D);
		return CallResult.COMPLETE;
	}

}
