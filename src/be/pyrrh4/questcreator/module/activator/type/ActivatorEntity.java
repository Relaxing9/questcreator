package be.pyrrh4.questcreator.module.activator.type;

import java.util.List;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.lib.loadable.setting.SettingString;
import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.parseable.Parseable;
import be.pyrrh4.pyrcore.lib.parseable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPBoolean;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPDouble;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPEnum;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPInteger;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPString;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.pyrcore.lib.versioncompat.particle.ParticleManager;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.module.StartCause;
import be.pyrrh4.questcreator.module.activator.Activator;
import be.pyrrh4.questcreator.module.activator.ActivatorType;
import be.pyrrh4.questcreator.module.activator.ParticleAssignable;
import be.pyrrh4.questcreator.module.model.category.PlayerStatus;
import be.pyrrh4.questcreator.module.object.QObjectType.Category;
import be.pyrrh4.questcreator.util.ClickType;

public class ActivatorEntity extends Activator implements ParticleAssignable {

	// base
	private PPString name = addComponent(new PPString("name", this, null, true, 1, EditorGUI.ICON_STRING, QCLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_ENTITYNAMELORE.getLines()));
	private PPInteger minQuestsForGui = addComponent(new PPInteger("min_quest_for_gui", this, "1", 0, Integer.MAX_VALUE, false, 2, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_MINQUESTSFORGUILORE.getLines()));
	private PPEnum<ClickType> interactionClick = addComponent(new PPEnum<ClickType>("interaction_click", this, "false", ClickType.class, "click type", false, 3, EditorGUI.ICON_BOOLEAN, QCLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_INTERACTIONCLICKTYPELORE.getLines()));
	private PPBoolean sneakClickCancel = addComponent(new PPBoolean("sneak_click_cancel", this, "false", false, 3, EditorGUI.ICON_BOOLEAN, QCLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_SNEAKCLICKCANCELLORE.getLines()));
	private PPDouble offy = addComponent(new PPDouble("particle_offy", this, "2", Double.MIN_VALUE, Double.MAX_VALUE, false, 4, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_OFFYLORE.getLines()));
	private PPEnum<ParticleManager.Type> particleAvailable = addComponent(new PPEnum<ParticleManager.Type>("particle_available", this, null, ParticleManager.Type.class, "particle type", false, 5, EditorGUI.ICON_TECHNICAL, QCLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_PARTICLEAVAILABLELORE.getLines()));
	private PPEnum<ParticleManager.Type> particleProgress = addComponent(new PPEnum<ParticleManager.Type>("particle_progress", this, null, ParticleManager.Type.class, "particle type", false, 6, EditorGUI.ICON_TECHNICAL, QCLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_PARTICLEPROGRESSLORE.getLines()));
	private PPEnum<ParticleManager.Type> particleCooldown = addComponent(new PPEnum<ParticleManager.Type>("particle_cooldown", this, null, ParticleManager.Type.class, "particle type", false, 7, EditorGUI.ICON_TECHNICAL, QCLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_PARTICLECOOLDOWNLORE.getLines()));
	private PPEnum<ParticleManager.Type> particleCompleted = addComponent(new PPEnum<ParticleManager.Type>("particle_completed", this, null, ParticleManager.Type.class, "particle type", false, 8, EditorGUI.ICON_TECHNICAL, QCLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_PARTICLECOMPLETEDLORE.getLines()));

	public ActivatorEntity(String id, Parseable parent, String typeName, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, ActivatorType.ENTITY, Utils.asList(StartCause.ENTITY_INTERACT, StartCause.COMMAND, StartCause.COMMAND_ADMIN, StartCause.PLUGIN), parent, typeName, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPString getName() {
		return name;
	}

	public String getName(Player parser) {
		return name.getParsedValue(parser);
	}

	public PPInteger getMinQuestsForGui() {
		return minQuestsForGui;
	}

	public Integer getMinQuestsForGui(Player parser) {
		return minQuestsForGui.getParsedValue(parser);
	}

	public PPEnum<ClickType> getInteractionClick() {
		return interactionClick;
	}
	
	public ClickType getInteractionClick(Player parser) {
		return interactionClick.getParsedValue(parser);
	}

	public PPBoolean getSneakClickCancel() {
		return sneakClickCancel;
	}

	public Boolean getSneakClickCancel(Player parser) {
		return sneakClickCancel.getParsedValue(parser);
	}

	public PPDouble getOffY() {
		return offy;
	}

	public Double getOffY(Player parser) {
		return offy.getParsedValue(parser);
	}

	public PPEnum<ParticleManager.Type> getParticleAvailable() {
		return particleAvailable;
	}

	public ParticleManager.Type getParticleAvailable(Player parser) {
		return particleAvailable.getParsedValue(parser);
	}

	public PPEnum<ParticleManager.Type> getParticleProgress() {
		return particleProgress;
	}

	public ParticleManager.Type getParticleProgress(Player parser) {
		return particleProgress.getParsedValue(parser);
	}

	public PPEnum<ParticleManager.Type> getParticleCooldown() {
		return particleCooldown;
	}

	public ParticleManager.Type getParticleCooldown(Player parser) {
		return particleCooldown.getParsedValue(parser);
	}

	public PPEnum<ParticleManager.Type> getParticleCompleted() {
		return particleCompleted;
	}

	public ParticleManager.Type getParticleCompleted(Player parser) {
		return particleCompleted.getParsedValue(parser);
	}

	// methods
	@Override
	public void displayParticles(Category category, Player player) {
		// entity name
		String name = getSetting("name", SettingString.class).getParsed(player);
		if (name == null) {
			return;
		}

		// offset
		Double offy = getSettingDouble("particle_offy").getParsed(player);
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

		// play particles
		if (effect != null) {
			for (Entity entity : Utils.getEntitiesInBox(player.getLocation(), 32D, 32D, 32D)) {
				if (name.equals(entity.getCustomName())) {
					ParticleManager.INSTANCE.send(effect, entity.getLocation().clone().add(0D, offy, 0D), 0F, 1, player);
				}
			}
		}
	}

}
