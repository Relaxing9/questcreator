package be.pyrrh4.questcreator.data;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.scheduler.BukkitRunnable;

import be.pyrrh4.pyrcore.data.UserInfo;
import be.pyrrh4.pyrcore.lib.data.DataManager;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QuestCreator;

public class QCDataManager extends DataManager {

	// base
	private DiskBoard diskBoard = null;
	private QuestQueue questQueue = null;
	private UserBoard userBoard = null;
	private QuestBoard questBoard = null;
	private UserEvents userEvents = null;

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
		this.diskBoard = new DiskBoard();
		diskBoard.pullAsync(null);
		// quest queue
		this.questQueue = new QuestQueue();
		questQueue.initAsync(new Callback() { @Override public void callback() {
			questQueue.pullAsync();
		}});
		// users
		this.userBoard = new UserBoard();
		userBoard.initAsync(new Callback() { @Override public void callback() {
			userBoard.pullOnline();
		}});
		// quests
		this.questBoard = new QuestBoard();
		questBoard.enable();
		questBoard.initAsync(new Callback() { @Override public void callback() {
			questBoard.pullAsync(UserInfo.getUsers(Utils.getOnlinePlayers()), new Callback() {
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
		}});
		// events
		Bukkit.getPluginManager().registerEvents(this.userEvents = new UserEvents(), getPlugin());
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
		this.diskBoard = null;
		// queue queue
		this.questQueue = null;
		// user board
		this.userBoard = null;
		// quest board
		questBoard.disable();
		this.questBoard = null;
		// events
		HandlerList.unregisterAll(userEvents);
		this.userEvents = null;
	}

}
