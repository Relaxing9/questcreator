package be.pyrrh4.questcreator.model.object.type.server;

import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.data.PCUser;
import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.loadable.setting.complex.EffectListSetting;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.loadable.setting.complex.LocationSetting;
import be.pyrrh4.questcreator.model.object.AbstractTimerQuestObject;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectServerPlayerEffectsRemove extends AbstractTimerQuestObject {

	// base
	public ObjectServerPlayerEffectsRemove(Loadable<?> parent, String id) {
		super(parent, id, QObjectType.SERVER_PLAYER_EFFECTS_REMOVE, LocationSetting.Need.USELESS);
		registerSetting(new EffectListSetting(this, "effects", true, EditorGUI.ICON_EFFECT, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_EFFECTLISTLORE.getLines()));
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		EffectListSetting effects = getLoadSetting("effects");
		Player leader = quest.getLeader().getPlayer();
		for (Player player : PCUser.getOnlinePlayers(quest.getUsers())) {
			effects.remove(player, leader);
		}
		progress.setCurrent(1D);
		return CallResult.COMPLETE;
	}

}
