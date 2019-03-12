package be.pyrrh4.questcreator.data;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.scheduler.BukkitRunnable;

import be.pyrrh4.pyrcore.data.PCUser;
import be.pyrrh4.pyrcore.lib.data.DataManager.Callback;
import be.pyrrh4.pyrcore.lib.event.UserDataProfileChangedEvent;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QCPerm;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.data.Quest.PauseResult;
import be.pyrrh4.questcreator.quest.QuestAwaiting;

public class UserEvents implements Listener {

	@EventHandler(priority = EventPriority.HIGHEST)
	public void event(PlayerJoinEvent event) {
		final Player player = event.getPlayer();
		// join user
		joinUser(player);
		// notify model loading errors
		if (QCPerm.QUESTCREATOR_COMMAND_EDIT.has(player) || QCPerm.QUESTCREATOR_ADMIN.has(player)) {
			new BukkitRunnable() {
				@Override
				public void run() {
					QuestCreator.inst().getModuleManager().notifyLoadingErrors(player);
				}
			}.runTaskLater(QuestCreator.inst(), 5L);
		}
	}

	@EventHandler(priority = EventPriority.HIGHEST)
	public void event(UserDataProfileChangedEvent event) {
		PCUser user = event.getUser();
		Player player = user.getPlayer();
		if (player != null) {
			// unregister user
			quitUser(player);
			// pause quests if the profile was changed
			if (!user.getProfile().equals(event.getPreviousProfile())) {
				List<Quest> toSave = new ArrayList<Quest>(), toDelete = new ArrayList<Quest>();
				for (Quest quest : QuestCreator.inst().getData().getQuests().getElements(new PCUser(player, event.getPreviousProfile()))) {
					PauseResult result = quest.pauseQuest();
					if (result.equals(PauseResult.MUST_DELETE)) {
						toDelete.add(quest);
					} else if (result.equals(PauseResult.MUST_SAVE)) {
						toSave.add(quest);
					}
					QuestCreator.inst().getData().getQuests().clean(quest);
				}
				QuestCreator.inst().getData().getQuests().pushAsync(toSave);
				QuestCreator.inst().getData().getQuests().deleteAsync(toDelete);
			}
			// register user
			joinUser(player);
		}
	}

	@EventHandler(priority = EventPriority.MONITOR)
	public void event(PlayerQuitEvent event) {
		quitUser(event.getPlayer());
	}

	private void joinUser(final Player player) {
		if (QuestCreator.inst().getData().getUsers().online.containsKey(player.getUniqueId())) {
			return;
		}
		final QCUser user = new QCUser(new PCUser(player));
		QuestCreator.inst().getData().getUsers().online.put(player.getUniqueId(), user);
		user.pullAsync(new Callback() {
			@Override
			public void callback() {
				// pull quests
				QuestCreator.inst().getData().getQuests().pullAsync(Utils.asList(user.getUser()), new Callback() {
					@Override
					public void callback() {
						// resume and auto start quests
						QuestCreator.inst().getQuestManager().resumeQuests(player);
						QuestCreator.inst().getQuestManager().autoStartQuests(player);

						// add journal
						if (QCUser.get(player).isJournalToggle()) {
							QuestCreator.inst().getJournalUtils().give(player);
						}

						// camera mode settings
						for (Quest quest : QuestCreator.inst().getData().getQuests().getElements(new PCUser(player))) {
							if (quest.isCameraMode()) {
								// update fly settings
								player.setAllowFlight(true);
								player.setFlying(true);
								// show and fly speed
								Utils.hideFromAll(player);
								player.setFlySpeed(0.005F);
								break;
							}
						}

						// scoreboard
						QuestCreator.inst().getQuestManager().updateScoreboard(player);
					}
				});
			}
		});
	}

	private void quitUser(final Player player) {
		if (QuestCreator.inst().getData().getUsers().online.containsKey(player.getUniqueId())) {
			QCUser user = QuestCreator.inst().getData().getUsers().online.remove(player.getUniqueId());

			// pause quests
			List<Quest> toSave = new ArrayList<Quest>(), toDelete = new ArrayList<Quest>();
			for (Quest quest : QuestCreator.inst().getData().getQuests().getElements(user.getUser())) {
				PauseResult result = quest.pauseQuest();
				if (result.equals(PauseResult.MUST_DELETE)) {
					toDelete.add(quest);
				} else if (result.equals(PauseResult.MUST_SAVE)) {
					toSave.add(quest);
				}
				QuestCreator.inst().getData().getQuests().clean(quest);
			}
			QuestCreator.inst().getData().getQuests().pushAsync(toSave);
			QuestCreator.inst().getData().getQuests().deleteAsync(toDelete);

			// leave awaiting quests
			QuestAwaiting awaiting = QuestCreator.inst().getQuestManager().getAwaitingQuest(player);
			if (awaiting != null) {
				awaiting.leave(player);
			}

			// remove journal
			QuestCreator.inst().getJournalUtils().remove(player);

			// reset camera mode settings
			for (Quest quest : QuestCreator.inst().getData().getQuests().getElements(user.getUser())) {
				if (quest.isCameraMode()) {
					// update fly settings
					player.setAllowFlight(false);
					player.setFlying(false);
					// show and speed
					Utils.showToAll(player);
					Utils.resetFlySpeed(player);
					Utils.resetWalkSpeed(player);
					break;
				}
			}

			// remove scoreboard
			if (QuestCreator.inst().getQuestManager().getScoreboards().containsKey(player)) {
				QuestCreator.inst().getQuestManager().getScoreboards().remove(player).deactivate();
			}
		}
	}

}
