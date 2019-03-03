package be.pyrrh4.questcreator.model.category.activator.type;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingBoolean;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingDouble;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingEnum;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingInteger;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.pyrcore.lib.versioncompat.particle.ParticleManager;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.integration.citizens.NpcData;
import be.pyrrh4.questcreator.model.category.Category;
import be.pyrrh4.questcreator.model.category.ParticleAssignable;
import be.pyrrh4.questcreator.model.category.PlayerStatus;
import be.pyrrh4.questcreator.model.category.activator.Activator;
import be.pyrrh4.questcreator.model.category.activator.ActivatorType;
import be.pyrrh4.questcreator.model.util.StartCause;
import be.pyrrh4.questcreator.util.ClickType;

public class ActivatorNPC extends Activator implements ParticleAssignable {

	// base
	public ActivatorNPC(Loadable<?> parent, String id) {
		this(parent, id, 0);
	}

	public ActivatorNPC(Loadable<?> parent, String id, int defaultNpcId) {
		super(parent, id, ActivatorType.NPC, Utils.asList(StartCause.NPC_INTERACT, StartCause.COMMAND, StartCause.COMMAND_ADMIN, StartCause.PLUGIN));
		registerSetting(new SettingInteger("id", String.valueOf(defaultNpcId), false, QCLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_NPCIDLORE.getLines()));
		registerSetting(new SettingBoolean("selection_gui_when_one_quest", "false", false, QCLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_SELECTIONGUIWHENONEQUESTLORE.getLines()));
		registerSetting(new SettingBoolean("allow_gui_click_start", "false", false, QCLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_ALLOWGUICLICKSTARTLORE.getLines()));
		registerSetting(new SettingEnum<ClickType>("start_click_type", "RIGHT_CLICK", false, ClickType.class, QCLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_STARTCLICKTYPELORE.getLines()));
		registerSetting(new SettingBoolean("sneak_click_cancel", "false", false, QCLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_SNEAKCLICKCANCELLORE.getLines()));
		registerSetting(new SettingDouble("particle_offy", "2.5", false, QCLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_OFFYLORE.getLines()));
		registerSetting(new SettingEnum<ParticleManager.Type>("particle_available", null, false, ParticleManager.Type.class, QCLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_PARTICLEAVAILABLELORE.getLines()));
		registerSetting(new SettingEnum<ParticleManager.Type>("particle_progress", null, false, ParticleManager.Type.class, QCLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_PARTICLEPROGRESSLORE.getLines()));
		registerSetting(new SettingEnum<ParticleManager.Type>("particle_cooldown", null, false, ParticleManager.Type.class, QCLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_PARTICLECOOLDOWNLORE.getLines()));
		registerSetting(new SettingEnum<ParticleManager.Type>("particle_completed", null, false, ParticleManager.Type.class, QCLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_PARTICLECOMPLETEDLORE.getLines()));
	}

	@Override
	public void displayParticles(Category category, Player player) {
		// citizens isn't hooked
		if (QuestCreator.inst().getIntegrationCitizens() == null) {
			return;
		}

		// location
		Integer npcId = getSettingInteger("id").getParsed(player);
		NpcData npc = QuestCreator.inst().getIntegrationCitizens().getNpc(npcId);
		Location location = null;
		//QuestCreator.inst().debug("[NPC] Particles, for npc " + npcId + ", npc " + npc + ", location " + location);// FIXM delete logs
		if (npc == null || (location = npc.getLocation()) == null || !(player.getWorld().equals(location.getWorld()))) {
			return;
		}

		// offset
		Double offy = getSettingDouble("particle_offy").getParsed(player);
		//QuestCreator.inst().debug("[NPC] Particles, for npc " + npcId + ", offy " + offy);
		if (offy == null) {
			return;
		}

		// search for particle
		PlayerStatus status = category.getStatusFor(player, StartCause.NPC_INTERACT);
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
		//QuestCreator.inst().debug("[NPC] Particles, for npc " + npcId + ", effect " + effect + ", av " + status.getAvailable().size() + ", progr " + status.getInProgress().size() + ", cool " + status.getInCooldown().size() + ", compl " + status.getCompleted().size());
		if (effect != null) {
			ParticleManager.INSTANCE.send(effect, location.clone().add(0D, offy, 0D), 0F, 1, player);
		}
	}

}
