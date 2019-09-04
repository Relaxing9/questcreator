package com.guillaumevdn.questcreator.integration.deluxechat;

import java.util.Iterator;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.quest.Quest;

import me.clip.deluxechat.events.DeluxeChatEvent;
import me.clip.deluxechat.events.DeluxeChatJSONEvent;
import me.clip.deluxechat.events.PrivateMessageEvent;

public class EventsDeluxeChat implements Listener {

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void event(DeluxeChatEvent event) {
		Iterator<Player> iterator = event.getRecipients().iterator();
		while (iterator.hasNext()) {
			UserInfo user = new UserInfo(iterator.next());
			for (Quest quest : QuestCreator.inst().getData().getQuests().getAll().values()) {// it's better to just check all the quests here because only one with "hide chat" is needed to remove the recipient
				if (quest.isUser(user) && quest.mustHideChat(user)) {
					iterator.remove();
					break;
				}
			}
		}
		if (event.getRecipients().isEmpty()) {
			event.setCancelled(true);
		}
	}

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void event(DeluxeChatJSONEvent event) {
		UserInfo user = new UserInfo(event.getPlayer());
		for (Quest quest : QuestCreator.inst().getData().getQuests().getElements(user)) {
			if (quest.mustHideChat(user)) {
				event.setCancelled(true);
				return;
			}
		}
	}

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void event(PrivateMessageEvent event) {
		UserInfo user = new UserInfo(event.getRecipient());
		for (Quest quest : QuestCreator.inst().getData().getQuests().getElements(user)) {
			if (quest.mustHideChat(user)) {
				event.setCancelled(true);
				return;
			}
		}
	}

}
