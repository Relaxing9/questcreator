package be.pyrrh4.questcreator.model.object.type.server;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingInteger;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingLocation;
import be.pyrrh4.pyrcore.lib.loadable.setting.complex.MobSetting;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.loadable.setting.complex.LocationSetting;
import be.pyrrh4.questcreator.model.object.AbstractTimerQuestObject;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectServerMobTeleport extends AbstractTimerQuestObject {

	// base
	public ObjectServerMobTeleport(Loadable<?> parent, String id) {
		super(parent, id, QObjectType.SERVER_MOB_TELEPORT, LocationSetting.Need.REQUIRED);
		registerSetting(new MobSetting(this, "mob", true, EditorGUI.ICON_MOB, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_MOBLORE.getLines()));
		registerSetting(new SettingLocation("teleport_to", null, true, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_MOBTELEPORTTOLORE.getLines()));
		registerSetting(new SettingInteger("amount", "1", false, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		LocationSetting loc = getLoadSetting("location");
		if (loc.isValid()) {
			Player leader = quest.getLeader().getPlayer();
			World world = loc.isWorld() ? loc.getWorld(leader) : loc.getBase(leader).getWorld();
			MobSetting mob = getLoadSetting("mob");
			Location teleportTo = getSettingLocation("teleport_to").getParsed(leader);
			Integer amount = getSettingInteger("amount").getParsed(leader);
			if (teleportTo != null) {
				int current = 0;
				for (LivingEntity ent : Utils.asList(world.getLivingEntities())) {
					if (mob.isValid(ent, leader) && loc.isValid(quest.getLeader().getPlayer(), ent.getLocation())) {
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
