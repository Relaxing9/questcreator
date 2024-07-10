package com.guillaumevdn.questcreator.lib.object.type.player;

import java.util.List;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.chat.PlayerChatEvent;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.data.user.UserQC;
import com.guillaumevdn.questcreator.integration.bungeecord.BungeeHandler;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.EventRegistry;
import com.guillaumevdn.questcreator.lib.object.ObjectProgression;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeEventGoalCustom;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallBranchProgress;

/**
 * @author GuillaumeVDN
 */
public class TypePlayerChat extends QuestObjectTypeEventGoalCustom<PlayerChatEvent> {

	public TypePlayerChat(String id) {
		super(id, CommonMats.RED_BED, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				EventRegistry.inst().PLAYER_CHAT);
	}

	// ----- elements
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.addStringList("whitelist", Need.optional(), TextEditorQC.descriptionObjectTypePlayerChatWhitelist);
		object.addStringList("blacklist", Need.optional(), TextEditorQC.descriptionObjectTypePlayerChatBlacklist);
		object.addString("regex", Need.optional(), TextEditorQC.descriptionObjectTypePlayerChatRegex);
		object.addInteger("min_length", Need.optional(), 0, TextEditorQC.descriptionObjectTypePlayerChatMinLength);
		object.addInteger("max_length", Need.optional(), 0, TextEditorQC.descriptionObjectTypePlayerChatMaxLength);
		object.addText("error_message", Need.optional(), TextEditorQC.descriptionObjectTypePlayerChatErrorMessage);
		object.addString("store_in_variable", Need.optional(), TextEditorQC.descriptionObjectTypePlayerChatStoreInVariable);
	}

	// ----- call
	@Override
	protected boolean match(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression, PlayerChatEvent event,
			Player eventPlayer) {
		// whitelist
		List<String> whitelist = object.parseElementAsList("whitelist", String.class, call).orEmptyList();
		if (!whitelist.isEmpty() && !whitelist.stream().anyMatch(message -> matchExact(event, message))) {
			WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer,
					() -> ">>>> expected one of whitelisted " + whitelist + " but found '" + event.getMessage() + "'");
			return error(object, call, eventPlayer);
		}

		// blacklist
		List<String> blacklist = object.parseElementAsList("blacklist", String.class, call).orEmptyList();
		String msg = StringUtils.unformat(event.getMessage().toLowerCase().trim());
		for (String string : blacklist) {
			if (msg.contains(StringUtils.unformat(StringUtils.format(string).toLowerCase().trim()))) {
				WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer, () -> ">>>> found blacklisted '" + string + "' in '" + msg + "'");
				return error(object, call, eventPlayer);
			}
		}

		// min/max length
		int minLength = object.directParseOrElse("min_length", call, 0);
		int maxLength = object.directParseOrElse("max_length", call, 0);
		if ((minLength > 0 && msg.length() < minLength) || (maxLength > 0 && msg.length() > maxLength)) { // use the length of "msg" here so we don't count
																											// format codes in the length
			WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer,
					() -> ">>>> expected length between " + minLength + " and " + maxLength + " but found " + msg.length());
			return error(object, call, eventPlayer);
		}

		// regex
		String regex = object.directParseOrNull("regex", call);
		if (regex != null) {
			try {
				if (!Pattern.compile(regex).matcher(event.getMessage()).find()) {
					WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer,
							() -> ">>>> message '" + event.getMessage() + "' doesn't match regex '" + regex + "'");
					return false;
				}
			} catch (PatternSyntaxException exception) {
				WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer, () -> ">>>> couldn't compile regex '" + regex + "' : " + exception.getMessage());
			}
		}

		// done
		return true;
	}

	private boolean error(AbstractElementQuestObject object, QuestCallBranchProgress call, Player eventPlayer) {
		object.directParseAndIfPresentDo("error_message", call, (Text text) -> text.send(eventPlayer));
		return false;
	}

	private boolean matchExact(PlayerChatEvent event, String message) {
		if (message == null) {
			return !event.isCommand();
		}
		message = StringUtils.unformat(StringUtils.format(message).toLowerCase());
		String eventMessage = StringUtils.unformat(StringUtils.format(event.getMessage()).toLowerCase());
		// expecting a command
		if (message.startsWith("/")) {
			if (!eventMessage.startsWith("/")) {
				eventMessage = "/" + eventMessage;
			}
			return event.isCommand() && eventMessage.equals(message);
		}
		// not expecting a command
		return !event.isCommand() && eventMessage.equals(message);
	}

	@Override
	protected void performEffectsAndAlterProgression(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression,
			PlayerChatEvent event, Player eventPlayer) {
		// store result in variable
		object.directParseAndIfPresentDo("store_in_variable", call, (String variable) -> {
			String value = event.getMessage();
			object.getMatchingActors(call.getQuest(), call.getBranch()).forEach(pl -> {
				UserQC.process(pl, user -> user.setVariable(variable, value));
				// bungee ; update instances that might be cached on another server
				BungeeHandler.ifPresentDo(bungee -> bungee.sendUpdateCachedUserVariable(pl, variable, value));
			});
		});
		// progress
		super.performEffectsAndAlterProgression(object, call, progression, event, eventPlayer);
	}

}
