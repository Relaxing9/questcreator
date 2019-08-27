package com.guillaumevdn.questcreator.data;

import java.util.List;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.scheduler.BukkitRunnable;

import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.data.DataManager;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QuestCreator;

public class QCDataManager extends DataManager {

	// base
	private DiskBoard diskBoard = null;
	private QuestQueue questQueue = null;
	private UserBoard userBoard = null;
	private QuestBoard questBoard = null;

	public QCDataManager(BackEnd backend) {
		super(QuestCreator.inst(), backend);
	}

	// get
	public DiskBoard getBoard() {
		return diskBoard;
	}

	public QuestQueue getQuestQueue() {
		return questQueue;
	}

	public UserBoard getUsers() {
		return userBoard;
	}

	public QuestBoard getQuests() {
		return questBoard;
	}

	// methods
	@Override
	protected void innerEnable() {
		// disk board
		diskBoard = new DiskBoard();
		diskBoard.pullAsync(null);
		// quest queue
		questQueue = new QuestQueue();
		questQueue.initAsync(new Callback() {
			@Override
			public void callback() {
				questQueue.pullAsync();
			}
		});
		// users
		Bukkit.getPluginManager().registerEvents(userBoard = new UserBoard(), getPlugin());
		userBoard.initAsync(new Callback() {
			@Override
			public void callback() {
				userBoard.setInitialized(true);
				if (userBoard.isMustPullOnlineAfterInitialization()) {
					userBoard.setMustPullOnlineAfterInitialization(false);
					userBoard.pullOnline();
				}
			}
		});
		// quests
		questBoard = new QuestBoard();
		questBoard.initAsync(new Callback() {
			@Override
			public void callback() {
				List<UserInfo> online = UserInfo.getUsers(Utils.getOnlinePlayers());
				if (!online.isEmpty()) {
					questBoard.pullAsync(online, new Callback() {
						@Override
						public void callback() {
							// resume quests
							QuestCreator.inst().getQuestManager().resumeQuests();
							// scoreboard
							new BukkitRunnable() {
								@Override
								public void run() {
									for (Player player : Utils.getOnlinePlayers()) {
										QuestCreator.inst().getQuestManager().updateScoreboard(player);
									}
								}
							}.runTask(QuestCreator.inst());
						}
					});
				}
			}
		});
	}

	@Override
	protected void innerSynchronize() {
		diskBoard.pullAsync(null);
		questQueue.pullAsync();
		userBoard.pullOnline();
		questBoard.pullAsync(UserInfo.getUsers(Utils.getOnlinePlayers()), null);
	}

	@Override
	protected void innerReset() {
		diskBoard.deleteAsync();
		questQueue.deleteAsync();
		userBoard.deleteAsync();
		questBoard.deleteAsync();
	}

	@Override
	protected void innerDisable() {
		// disk board
		diskBoard = null;
		// queue queue
		questQueue = null;
		// user board
		HandlerList.unregisterAll(userBoard);
		userBoard = null;
		// quest board
		questBoard = null;
	}

}
