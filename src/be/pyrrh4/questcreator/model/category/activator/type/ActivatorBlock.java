package be.pyrrh4.questcreator.model.category.activator.type;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingBoolean;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingDouble;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingEnum;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingLocation;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.pyrcore.lib.versioncompat.particle.ParticleManager;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.model.category.Category;
import be.pyrrh4.questcreator.model.category.ParticleAssignable;
import be.pyrrh4.questcreator.model.category.PlayerStatus;
import be.pyrrh4.questcreator.model.category.activator.Activator;
import be.pyrrh4.questcreator.model.category.activator.ActivatorType;
import be.pyrrh4.questcreator.model.util.StartCause;
import be.pyrrh4.questcreator.util.ClickType;

public class ActivatorBlock extends Activator implements ParticleAssignable {

	// base
	public ActivatorBlock(Loadable<?> parent, String id) {
		super(parent, id, ActivatorType.BLOCK, Utils.asList(StartCause.BLOCK_INTERACT, StartCause.COMMAND, StartCause.COMMAND_ADMIN, StartCause.PLUGIN));
		registerSetting(new SettingLocation("block", "world,0,0,0", true, QCLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_BLOCKLORE.getLines()));
		registerSetting(new SettingBoolean("selection_gui_when_one_quest", "false", false, QCLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_SELECTIONGUIWHENONEQUESTLORE.getLines()));
		registerSetting(new SettingBoolean("allow_gui_click_start", "false", false, QCLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_ALLOWGUICLICKSTARTLORE.getLines()));
		registerSetting(new SettingEnum<ClickType>("start_click_type", "RIGHT_CLICK", false, ClickType.class, QCLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_STARTCLICKTYPELORE.getLines()));
		registerSetting(new SettingBoolean("sneak_click_cancel", "false", false, QCLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_SNEAKCLICKCANCELLORE.getLines()));
		registerSetting(new SettingDouble("particle_offy", "1.5", false, QCLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_OFFYLORE.getLines()));
		registerSetting(new SettingEnum<ParticleManager.Type>("particle_available", null, false, ParticleManager.Type.class, QCLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_PARTICLEAVAILABLELORE.getLines()));
		registerSetting(new SettingEnum<ParticleManager.Type>("particle_progress", null, false, ParticleManager.Type.class, QCLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_PARTICLEPROGRESSLORE.getLines()));
		registerSetting(new SettingEnum<ParticleManager.Type>("particle_cooldown", null, false, ParticleManager.Type.class, QCLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_PARTICLECOOLDOWNLORE.getLines()));
		registerSetting(new SettingEnum<ParticleManager.Type>("particle_completed", null, false, ParticleManager.Type.class, QCLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_PARTICLECOMPLETEDLORE.getLines()));
	}

	@Override
	public void displayParticles(Category category, Player player) {
		// location
		Location location = getSettingLocation("block").getParsed(player);
		if (location == null) {
			return;
		}

		// location
		if (!(player.getWorld().equals(location.getWorld()))) {
			return;
		}

		// offset
		Double offy = getSettingDouble("particle_offy").getParsed(player);
		if (offy == null) {
			return;
		}

		// search for particle
		PlayerStatus status = category.getStatusFor(player, StartCause.BLOCK_INTERACT);
		ParticleManager.Type effect = null;
		if (!status.getAvailable().isEmpty()) {
			effect = getSettingEnum("particle_available", ParticleManager.Type.class).getParsed(player);
		} else if (!status.getInProgress().isEmpty()) {
			effect = getSettingEnum("particle_progress", ParticleManager.Type.class).getParsed(player);
		} else if (!status.getInCooldown().isEmpty()) {
			effect = getSettingEnum("particle_cooldown", ParticleManager.Type.class).getParsed(player);
		} else if (!status.getCompleted().isEmpty() && status.getUnavailable().isEmpty()){
			effect = getSettingEnum("particle_completed", ParticleManager.Type.class).getParsed(player);
		}

		// play particle
		if (effect != null) {
			ParticleManager.INSTANCE.send(effect, location.clone().add(0.5D, offy, 0.5D), 0F, 1, player);
		}
	}

}
