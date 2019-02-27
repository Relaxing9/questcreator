package be.pyrrh4.questcreator.model.object.type.player;

import java.util.List;

import org.bukkit.entity.Player;
import org.bukkit.event.player.AsyncPlayerChatEvent;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingInteger;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingString;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingStringList;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.data.QCUser;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.loadable.setting.complex.LocationSetting;
import be.pyrrh4.questcreator.model.object.AbstractEventQuestObject;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectPlayerChatVariable extends AbstractEventQuestObject<AsyncPlayerChatEvent> {

	// base
	public ObjectPlayerChatVariable(Loadable<?> parent, String id) {
		super(parent, id, QObjectType.PLAYER_CHAT_VARIABLE, AsyncPlayerChatEvent.class);
		registerSetting(new SettingString("variable", null, true, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_CHATVARIABLELORE.getLines()));
		registerSetting(new SettingInteger("min_length", "3", false, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_CHATMINLENGTHLORE.getLines()));
		registerSetting(new SettingInteger("max_length", "25", false, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_CHATMAXLENGTHLORE.getLines()));
		registerSetting(new SettingStringList("disallowed_words", Utils.asList("umbrella", "wesh"), false, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_CHATDISALLOWEDWORDSLORE.getLines()));
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress, AsyncPlayerChatEvent event, Player player) {
		LocationSetting loc = getLoadSetting("location");
		if (loc.isValid(player, player.getEyeLocation())) {
			Player leader = quest.getLeader().getPlayer();
			// min length
			String value = event.getMessage();
			int min = getSettingInteger("min_length").getParsed(leader);
			if (value.length() < min) {
				QCLocale.MSG_QUESTCREATOR_CHATERRORSHORT.send(leader, "{min}", min, "{plural}", Utils.getPlural(min));
				return CallResult.NONE;
			}
			// max length
			int max = getSettingInteger("max_length").getParsed(leader);
			if (value.length() > max) {
				QCLocale.MSG_QUESTCREATOR_CHATERRORLONG.send(leader, "{max}", max, "{plural}", Utils.getPlural(max));
				return CallResult.NONE;
			}
			// disallowed word
			List<String> disallowed = getSettingStringList("disallowed_words").getParsed(leader);
			for (String word : disallowed) {
				String lower = value.toLowerCase();
				if (lower.contains(word.toLowerCase())) {
					QCLocale.MSG_QUESTCREATOR_CHATDISALLOWEDWORD.send(leader, "{word}", word);
					return CallResult.NONE;
				}
			}
			// valid
			QCUser.get(leader).setVariable(getSettingString("variable").getParsed(leader), value);
			progress.setCurrent(1D);
			return CallResult.COMPLETE;
		}
		return CallResult.NONE;
	}

}
