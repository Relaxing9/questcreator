package be.pyrrh4.questcreator.model.object.type.player;

import java.util.List;

import org.bukkit.entity.Player;
import org.bukkit.entity.ThrownPotion;
import org.bukkit.event.entity.PotionSplashEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.parseable.Parseable;
import be.pyrrh4.pyrcore.lib.parseable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPInteger;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPPotionEffectType;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.model.object.EventObject;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.model.util.CallResult;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectPlayerPotionThrow extends EventObject<PotionSplashEvent> {

	// base
	private PPPotionEffectType effect = addComponent(new PPPotionEffectType("effect", this, null, false, 18, EditorGUI.ICON_POTION, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_EFFECTTYPELORE.getLines()));
	private PPInteger amount = addComponent(new PPInteger("amount", this, "1", 1, Integer.MAX_VALUE, false, 19, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));

	public ObjectPlayerPotionThrow(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.PLAYER_POTION_THROW, PotionSplashEvent.class, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPPotionEffectType getEffect() {
		return effect;
	}

	public PotionEffectType getEffect(Player parser) {
		return effect.getParsedValue(parser);
	}

	public PPInteger getAmount() {
		return amount;
	}

	public Integer getAmount(Player parser) {
		return amount.getParsedValue(parser);
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		progress.setGoal(getAmount(quest.getLeader().getPlayer()).doubleValue());
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress, PotionSplashEvent event, Player player) {
		ThrownPotion potion = event.getPotion();
		Player leader = quest.getLeader().getPlayer();
		PotionEffectType effect = getEffect(leader);
		if (getLocation().isValid(potion.getLocation(), player, leader) && (effect != null ? hasEffect(potion, effect) : true)) {
			progress.alterCurrent(1D);
			return progress.isComplete() ? CallResult.COMPLETE : CallResult.PROGRESS;
		}
		return CallResult.NONE;
	}

	private boolean hasEffect(ThrownPotion potion, PotionEffectType effect) {
		if (effect != null) {
			for (PotionEffect eff : potion.getEffects()) {
				if (eff.getType().equals(effect)) {
					return true;
				}
			}
			return false;
		}
		return true;
	}

}
