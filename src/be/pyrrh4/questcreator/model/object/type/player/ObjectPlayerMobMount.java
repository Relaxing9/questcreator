package be.pyrrh4.questcreator.model.object.type.player;

import org.bukkit.entity.Player;
import org.spigotmc.event.entity.EntityMountEvent;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingInteger;
import be.pyrrh4.pyrcore.lib.loadable.setting.complex.MobSetting;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.loadable.setting.complex.LocationSetting;
import be.pyrrh4.questcreator.model.object.AbstractEventQuestObject;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectPlayerMobMount extends AbstractEventQuestObject<EntityMountEvent> {

	// base
	public ObjectPlayerMobMount(Loadable<?> parent, String id) {
		super(parent, id, QObjectType.PLAYER_MOB_MOUNT, EntityMountEvent.class);
		registerSetting(new MobSetting(this, "mob", false, EditorGUI.ICON_MOB, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_MOBLORE.getLines()));
		registerSetting(new SettingInteger("amount", "1", false, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		progress.setGoal(getSettingInteger("amount").getParsed(quest.getLeader().getPlayer()).doubleValue());
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress, EntityMountEvent event, Player player) {
		LocationSetting loc = getLoadSetting("location");
		MobSetting mob = getLoadSetting("mob");
		if (loc.isValid(player, event.getMount().getLocation()) && mob.isValid(event.getMount(), quest.getLeader().getPlayer())) {
			progress.alterCurrent(1D);
			return progress.isComplete() ? CallResult.COMPLETE : CallResult.PROGRESS;
		}
		return CallResult.NONE;
	}

}
