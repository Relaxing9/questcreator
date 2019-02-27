package be.pyrrh4.questcreator.model.object.type.player;

import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.entity.ProjectileHitEvent;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingEnum;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingInteger;
import be.pyrrh4.pyrcore.lib.loadable.setting.complex.BlockSetting;
import be.pyrrh4.pyrcore.lib.util.ProjectileType;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.loadable.setting.complex.LocationSetting;
import be.pyrrh4.questcreator.model.object.AbstractEventQuestObject;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectPlayerProjectileShoot extends AbstractEventQuestObject<ProjectileHitEvent> {

	// base
	public ObjectPlayerProjectileShoot(Loadable<?> parent, String id) {
		super(parent, id, QObjectType.PLAYER_PROJECTILE_SHOOT, ProjectileHitEvent.class);
		registerSetting(new BlockSetting(this, "block", false, EditorGUI.ICON_BLOCK, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_BLOCKLORE.getLines()));
		registerSetting(new SettingEnum<ProjectileType>("projectile_type", null, false, ProjectileType.class, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_PROJECTILETYPELORE.getLines()));
		registerSetting(new SettingInteger("amount", "1", false, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		progress.setGoal(getSettingInteger("amount").getParsed(quest.getLeader().getPlayer()).doubleValue());
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress, ProjectileHitEvent event, Player player) {
		Projectile entity = event.getEntity();
		LocationSetting loc = getLoadSetting("location");
		BlockSetting blockSetting = getLoadSetting("block");
		Player leader = quest.getLeader().getPlayer();
		ProjectileType projectileType = getSettingEnum("projectile_type", ProjectileType.class).getParsed(leader);
		if (loc.isValid(player, entity.getLocation()) && blockSetting.isValid(event.getHitBlock(), leader) && (projectileType == null ? true : projectileType.equals(ProjectileType.get(entity)))) {
			progress.alterCurrent(1D);
			return progress.isComplete() ? CallResult.COMPLETE : CallResult.PROGRESS;
		}
		return CallResult.NONE;
	}

}
