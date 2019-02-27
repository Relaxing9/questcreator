package be.pyrrh4.questcreator.model.object.type.server;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.data.PCUser;
import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingBoolean;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingEnum;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingInteger;
import be.pyrrh4.pyrcore.lib.versioncompat.particle.ParticleManager;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.loadable.setting.complex.LocationSetting;
import be.pyrrh4.questcreator.model.object.AbstractTimerQuestObject;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectServerParticlesDisplay extends AbstractTimerQuestObject {

	// base
	public ObjectServerParticlesDisplay(Loadable<?> parent, String id) {
		super(parent, id, QObjectType.SERVER_PARTICLES_DISPLAY, LocationSetting.Need.REQUIRED);
		registerSetting(new SettingEnum<ParticleManager.Type>("particle_type", ParticleManager.Type.HEART.name(), false, ParticleManager.Type.class, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_PARTICLETYPELORE.getLines()));
		registerSetting(new SettingInteger("amount", "1", false, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));
		registerSetting(new SettingBoolean("quest_players_only", "true", false, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_PARTICLEQUESTPLAYERSONLYLORE.getLines()));
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		LocationSetting loc = getLoadSetting("location");
		Player leader = quest.getLeader().getPlayer();
		ParticleManager.Type particleType = getSettingEnum("particle_type", ParticleManager.Type.class).getParsed(leader);
		Integer amount = getSettingInteger("amount").getParsed(leader);
		Boolean questPlayersOnly = getSettingBoolean("quest_players_only").getParsed(leader);
		if (loc.isValid()) {
			for (int i = 0; i < amount; i++) {
				Location locat = loc.getLocationOrRandom(quest.getLeader().getPlayer(), PCUser.getOnlinePlayers(quest.getUsers()));
				ParticleManager.INSTANCE.send(particleType, locat, 1.0F, 1, questPlayersOnly ? PCUser.getOnlinePlayers(quest.getUsers()) : locat.getWorld().getPlayers());
			}
		}
		progress.setCurrent(1D);
		return CallResult.COMPLETE;
	}

}
