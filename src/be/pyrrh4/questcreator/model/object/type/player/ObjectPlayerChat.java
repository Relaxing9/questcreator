package be.pyrrh4.questcreator.model.object.type.player;

import org.bukkit.entity.Player;
import org.bukkit.event.player.AsyncPlayerChatEvent;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingInteger;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingString;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.loadable.setting.complex.LocationSetting;
import be.pyrrh4.questcreator.model.object.AbstractEventQuestObject;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectPlayerChat extends AbstractEventQuestObject<AsyncPlayerChatEvent> {

	// base
	public ObjectPlayerChat(Loadable<?> parent, String id) {
		super(parent, id, QObjectType.PLAYER_CHAT, AsyncPlayerChatEvent.class);
		registerSetting(new SettingString("chat_message", null, false, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_CHATMESSAGELORE.getLines()));
		registerSetting(new SettingInteger("amount", "1", false, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		progress.setGoal(getSettingInteger("amount").getParsed(quest.getLeader().getPlayer()).doubleValue());
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress, AsyncPlayerChatEvent event, Player player) {
		String text = getSettingString("chat_message").getParsed(quest.getLeader().getPlayer());
		LocationSetting loc = getLoadSetting("location");
		QuestCreator.inst().advancedDebug("PLAYER_CHAT, text '" + text + "', message '" + Utils.unformat(event.getMessage().toLowerCase()) + "', contains " + Utils.unformat(event.getMessage().toLowerCase()).contains(text));
		if (loc.isValid(player, player.getEyeLocation()) && (text == null ? true : Utils.unformat(event.getMessage().toLowerCase()).contains(text))) {
			progress.alterCurrent(1D);
			return progress.isComplete() ? CallResult.COMPLETE : CallResult.PROGRESS;
		}
		return CallResult.NONE;
	}

}
