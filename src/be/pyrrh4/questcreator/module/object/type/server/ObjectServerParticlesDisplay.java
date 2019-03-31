package be.pyrrh4.questcreator.module.object.type.server;

import java.util.List;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.data.UserInfo;
import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.parseable.Parseable;
import be.pyrrh4.pyrcore.lib.parseable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPBoolean;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPEnum;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPInteger;
import be.pyrrh4.pyrcore.lib.versioncompat.particle.ParticleManager;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.module.CallResult;
import be.pyrrh4.questcreator.module.object.QObjectType;
import be.pyrrh4.questcreator.module.object.TimerObject;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectServerParticlesDisplay extends TimerObject {

	// base
	private PPEnum<ParticleManager.Type> particleType = addComponent(new PPEnum<ParticleManager.Type>("particle_type", this, ParticleManager.Type.HEART.name(), ParticleManager.Type.class, "particle type", false, 18, EditorGUI.ICON_ENUM, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_PARTICLETYPELORE.getLines()));
	private PPInteger amount = addComponent(new PPInteger("amount", this, "1", 1, Integer.MAX_VALUE, false, 19, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));
	private PPBoolean questsPlayerOnly = addComponent(new PPBoolean("quest_players_only", this, "true", false, 20, EditorGUI.ICON_BOOLEAN, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_PARTICLEQUESTPLAYERSONLYLORE.getLines()));

	public ObjectServerParticlesDisplay(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.SERVER_PARTICLES_DISPLAY, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPEnum<ParticleManager.Type> getParticleType() {
		return particleType;
	}

	public ParticleManager.Type getParticleType(Player parser) {
		return particleType.getParsedValue(parser);
	}

	public PPInteger getAmount() {
		return amount;
	}

	public Integer getAmount(Player parser) {
		return amount.getParsedValue(parser);
	}

	public PPBoolean getQuestsPlayerOnly() {
		return questsPlayerOnly;
	}

	public Boolean getQuestsPlayerOnly(Player parser) {
		return questsPlayerOnly.getParsedValue(parser);
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		Player leader = quest.getLeader().getPlayer();
		ParticleManager.Type particleType = getParticleType(leader);
		Integer amount = getAmount(leader);
		Boolean questPlayersOnly = getQuestsPlayerOnly(leader);
		if (getLocation().isValid()) {
			for (int i = 0; i < amount; i++) {
				Location locat = getLocation().getLocationOrRandom(leader, UserInfo.getOnlinePlayers(quest.getUsers()), leader);
				ParticleManager.INSTANCE.send(particleType, locat, 1.0F, 1, questPlayersOnly ? UserInfo.getOnlinePlayers(quest.getUsers()) : locat.getWorld().getPlayers());
			}
		}
		progress.setCurrent(1D);
		return CallResult.COMPLETE;
	}

}
