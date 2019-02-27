package be.pyrrh4.questcreator.model.object.type.player;

import org.bukkit.entity.Player;
import org.bukkit.entity.ThrownPotion;
import org.bukkit.event.entity.PotionSplashEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingInteger;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingPotionEffectType;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.loadable.setting.complex.LocationSetting;
import be.pyrrh4.questcreator.model.object.AbstractEventQuestObject;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectPlayerPotionThrow extends AbstractEventQuestObject<PotionSplashEvent> {

	// base
	public ObjectPlayerPotionThrow(Loadable<?> parent, String id) {
		super(parent, id, QObjectType.PLAYER_POTION_THROW, PotionSplashEvent.class);
		registerSetting(new SettingPotionEffectType("effect", null, false, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_EFFECTTYPELORE.getLines()));
		registerSetting(new SettingInteger("amount", "1", false, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		progress.setGoal(getSettingInteger("amount").getParsed(quest.getLeader().getPlayer()).doubleValue());
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress, PotionSplashEvent event, Player player) {
		ThrownPotion potion = event.getPotion();
		LocationSetting loc = getLoadSetting("location");
		PotionEffectType effect = getSettingPotionEffectType("effect").getParsed(quest.getLeader().getPlayer());
		if (loc.isValid(player, potion.getLocation()) && (effect == null ? true : hasEffect(potion, effect))) {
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
