package com.guillaumevdn.questcreator.module.object.type.player;

import java.util.List;

import org.bukkit.entity.Player;
import org.bukkit.entity.ThrownPotion;
import org.bukkit.event.entity.PotionSplashEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPPotionEffectType;
import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.data.BranchProgression;
import com.guillaumevdn.questcreator.data.ObjectProgression;
import com.guillaumevdn.questcreator.data.Quest;
import com.guillaumevdn.questcreator.module.CallResult;
import com.guillaumevdn.questcreator.module.object.EventObject;
import com.guillaumevdn.questcreator.module.object.QObject;
import com.guillaumevdn.questcreator.module.object.QObjectType;

public class ObjectPlayerPotionThrow extends EventObject<PotionSplashEvent> {

	// base
	private PPPotionEffectType effect = addComponent(new PPPotionEffectType("effect", this, null, false, QObject.SETTINGS_SLOT_START_36, EditorGUI.ICON_POTION, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_EFFECTTYPELORE.getLines()));
	private PPInteger amount = addComponent(new PPInteger("amount", this, "1", 1, Integer.MAX_VALUE, false, QObject.SETTINGS_SLOT_START_36 + 1, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));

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
		progress.setGoal(getAmount(quest.getLeader().toPlayer()).doubleValue());
	}

	@Override
	public CallResult checkProgress(Quest quest, BranchProgression activeBranch, ObjectProgression progress, PotionSplashEvent event, Player player) {
		ThrownPotion potion = event.getPotion();
		Player leader = quest.getLeader().toPlayer();
		PotionEffectType effect = getEffect(leader);
		if (getLocation().isValid(potion.getLocation(), player, leader)
				&& (effect != null ? hasEffect(potion, effect) : true)
				&& checkAndTakeProgressConditions(quest)) {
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
