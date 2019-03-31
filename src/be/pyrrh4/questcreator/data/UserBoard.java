package be.pyrrh4.questcreator.data;

import java.io.File;
import java.sql.SQLException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.PyrCore;
import be.pyrrh4.pyrcore.data.UserInfo;
import be.pyrrh4.pyrcore.lib.data.DataBoard;
import be.pyrrh4.pyrcore.lib.data.DataManager.Callback;
import be.pyrrh4.pyrcore.lib.data.mysql.Query;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QuestCreator;

public class UserBoard extends DataBoard<QCUser> {

	// fields
	Map<UUID, QCUser> online = new HashMap<UUID, QCUser>();

	// methods
	public Map<UUID, QCUser> getAll() {
		return Collections.unmodifiableMap(online);
	}

	@Override
	public QCUser getElement(Object param) {
		if (param instanceof Player) {
			return online.get(((Player) param).getUniqueId());
		} else if (param instanceof UUID) {
			return online.get((UUID) param);
		} else if (param instanceof UserInfo) {
			UserInfo user = (UserInfo) param;
			return user.isCurrentProfile() && user.getPlayer() != null ? online.get(user.getUniqueId()) : null;// TODO : in some way, allow manipulations on offline players
		}
		throw new IllegalArgumentException("param type " + param.getClass() + " isn't allowed");
	}

	public void pullOnline() {
		for (Player pl : Utils.getOnlinePlayers()) {
			UUID uuid = pl.getUniqueId();
			if (!online.containsKey(uuid)) {
				online.put(uuid, new QCUser(new UserInfo(pl.getUniqueId())));
			}
		}
		pullAsync(online.values(), new Callback() { @Override public void callback() {
			for (Player player : Utils.getOnlinePlayers()) {
				QCUser user = online.get(player.getUniqueId());
				if (user.isJournalToggle()) {
					QuestCreator.inst().getJournalUtils().give(player);
				} else if (QuestCreator.inst().getJournalUtils().has(player)) {
					QuestCreator.inst().getJournalUtils().remove(player);
				}
			}
		}});
	}

	// data
	@Override
	public QCDataManager getDataManager() {
		return QuestCreator.inst().getData();
	}

	@Override
	protected final File getJsonFile(QCUser element) {
		return new File(PyrCore.inst().getUserDataRootFolder() + "/" + element.getDataId() + "/questcreator_user.json");
	}

	@Override
	protected final void jsonPull() {
		throw new UnsupportedOperationException();// can't pull the whole user board
	}

	@Override
	protected final void jsonDelete() {
		File root = PyrCore.inst().getUserDataRootFolder();
		if (root.exists() && root.isDirectory()) {
			for (File userRoot : root.listFiles()) {
				if (userRoot.exists() && userRoot.isDirectory()) {
					File user = new File(userRoot.getPath() + "/questcreator_user.json");
					if (user.exists()) {
						user.delete();
					}
				}
			}
		}
	}

	// MySQL
	@Override
	protected final String getMySQLTable() {
		return "questcreator_users";
	}

	@Override
	protected final Query getMySQLInitQuery() {
		return new Query(
				// create table if not exists
				"CREATE TABLE IF NOT EXISTS `" + getMySQLTable() + "`("
				+ "id VARCHAR(100) NOT NULL,"
				+ "quest_history LONGTEXT NOT NULL,"
				+ "quest_cooldown_end TEXT NOT NULL,"
				+ "variables TEXT NOT NULL,"
				+ "npcs LONGTEXT NOT NULL,"
				+ "journal LONGTEXT NOT NULL,"
				+ "journal_toggle TINYINT(1) NOT NULL,"
				+ "PRIMARY KEY(id)"
				+ ") ENGINE=InnoDB DEFAULT CHARSET=?;"
				// create NPC column if doesn't exist yet (https://stackoverflow.com/a/45548042) TODO : remove this later
				+ "DROP PROCEDURE IF EXISTS `addNpcRow`;" 
				+ "DELIMITER //" 
				+ "CREATE PROCEDURE `addNpcRow`()" 
				+ "BEGIN" 
				+ "  DECLARE CONTINUE HANDLER FOR SQLEXCEPTION BEGIN END;" 
				+ "  ALTER TABLE `" + getMySQLTable() + "` ADD COLUMN `npcs` INTEGER;" 
				+ "END //" 
				+ "DELIMITER ;" 
				+ "CALL `addNpcRow`();" 
				+ "DROP PROCEDURE `addNpcRow`;", "utf8");
	}

	@Override
	protected final void mysqlPull() throws SQLException {
		throw new UnsupportedOperationException();// can't pull the whole user board
	}

	@Override
	protected final void mysqlDelete() {
		getDataManager().performMySQLUpdateQuery(new Query("DELETE FROM `" + getMySQLTable() + "`;"));
	}

}
