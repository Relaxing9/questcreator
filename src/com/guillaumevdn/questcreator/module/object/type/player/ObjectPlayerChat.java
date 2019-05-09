package com.guillaumevdn.questcreator.module.object.type.player;

import java.util.List;

import org.bukkit.entity.Player;
import org.bukkit.event.player.AsyncPlayerChatEvent;

import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPString;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.data.BranchProgression;
import com.guillaumevdn.questcreator.data.ObjectProgression;
import com.guillaumevdn.questcreator.data.Quest;
import com.guillaumevdn.questcreator.module.CallResult;
import com.guillaumevdn.questcreator.module.object.EventObject;
import com.guillaumevdn.questcreator.module.object.QObjectType;

public class ObjectPlayerChat extends EventObject<AsyncPlayerChatEvent> {

	// base
	private PPString chatMessage = addComponent(new PPString("chat_message", this, null, false, 18, EditorGUI.ICON_STRING, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_CHATMESSAGELORE.getLines()));
	private PPInteger amount = addComponent(new PPInteger("amount", this, "1", 1, Integer.MAX_VALUE, false, 19, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));

	public ObjectPlayerChat(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.PLAYER_CHAT, AsyncPlayerChatEvent.class, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPString getChatMessage() {
		return chatMessage;
	}

	public String getChatMessage(Player parser) {
		return chatMessage.getParsedValue(parser);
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
	public CallResult checkProgress(Quest quest, BranchProgression activeBranch, ObjectProgression progress, AsyncPlayerChatEvent event, Player player) {
		Player leader = quest.getLeader().toPlayer();
		String chatMessage = getChatMessage(leader);
		//QuestCreator.inst().advancedDebug("PLAYER_CHAT, chatMessage '" + chatMessage + "', message '" + Utils.unformat(event.getMessage().toLowerCase()) + "', contains " + Utils.unformat(event.getMessage().toLowerCase()).contains(chatMessage));
		if (getLocation().isValid(player, leader) && (chatMessage != null ? Utils.unformat(event.getMessage().toLowerCase()).contains(chatMessage) : true)) {
			progress.alterCurrent(1D);
			// do not return "complete", so the quest will be continued next timer call if ended (because we come from an async thread due to the event, it'd just throw errors everywhere)
			return CallResult.PROGRESS;
		}
		return CallResult.NONE;
	}

}
