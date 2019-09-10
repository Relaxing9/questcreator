package com.guillaumevdn.questcreator.integration.deluxechat;

import java.util.Set;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.quest.Quest;

import me.clip.deluxechat.events.DeluxeChatEvent;
import me.clip.deluxechat.events.DeluxeChatJSONEvent;
import me.clip.deluxechat.events.PrivateMessageEvent;

public class EventsDeluxeChat implements Listener {

	@EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
	public void event(DeluxeChatEvent event) {
		Set<Player> newRecipients = getNewRecipients(event.getRecipients());
		event.setRecipients(newRecipients);
		if (newRecipients.isEmpty()) {
			event.setCancelled(true);
		}
		Bukkit.getLogger().info("[DEBUG-DC] DeluxeChatEvent, original " + event.getRecipients() + ", new " + newRecipients + " (message " + event.getChatMessage() + ")");
	}

	@EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
	public void event(DeluxeChatJSONEvent event) {
		UserInfo user = new UserInfo(event.getPlayer());
		for (Quest quest : QuestCreator.inst().getData().getQuests().getElements(user)) {
			if (quest.mustHideChat(user)) {
				Bukkit.getLogger().info("[DEBUG-DC] DeluxeChatJSONEvent, player " + user + " must be hidden, cancelling (message " + event.getRawChatMessage() + ")");
				event.setCancelled(true);
				return;
			}
		}
	}

	@EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
	public void event(PrivateMessageEvent event) {
		UserInfo user = new UserInfo(event.getRecipient());
		for (Quest quest : QuestCreator.inst().getData().getQuests().getElements(user)) {
			if (quest.mustHideChat(user)) {
				Bukkit.getLogger().info("[DEBUG-DC] PrivateMessageEvent, player " + user + " must be hidden, cancelling (message " + event.getMessage() + ")");
				event.setCancelled(true);
				return;
			}
		}
	}

	private Set<Player> getNewRecipients(Set<Player> original) {
		Set<Player> newRecipients = Utils.asSet(original);
		original.forEach(player -> {
			if (!mustHide(player)) {
				newRecipients.add(player);
			}
		});
		return newRecipients;
	}

	private boolean mustHide(Player player) {
		UserInfo user = new UserInfo(player);
		for (Quest quest : QuestCreator.inst().getData().getQuests().getAll().values()) {
			if (quest.isUser(user) && quest.mustHideChat(user)) {
				return true;
			}
		}
		return false;
	}

}
