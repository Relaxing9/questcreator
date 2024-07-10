package com.guillaumevdn.questcreator.data.user;

import java.time.Instant;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.stream.Collectors;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.ConfigGCore;
import com.guillaumevdn.gcore.lib.concurrency.RWLowerCaseHashMap;
import com.guillaumevdn.gcore.lib.serialization.data.DataIO;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.gcore.lib.time.frame.ElementTimeFrame;
import com.guillaumevdn.gcore.lib.tuple.Pair;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.lib.group.ElementGroup;
import com.guillaumevdn.questcreator.lib.logging.LogType;
import com.guillaumevdn.questcreator.lib.logging.LogUtils;
import com.guillaumevdn.questcreator.lib.model.ElementModel;
import com.guillaumevdn.questcreator.lib.pool.ElementPool;

/**
 * @author GuillaumeVDN
 */
public final class QuestPools {

	// ----- pools data
	public static final class PoolData {

		private RWLowerCaseHashMap<Long> lastFrames;
		private int streak;

		public PoolData() {
			this(new RWLowerCaseHashMap<>(5, 1f), 0);
		}

		public PoolData(RWLowerCaseHashMap<Long> lastFrames, int streak) {
			this.lastFrames = lastFrames;
			this.streak = streak;
		}

		public int getStreak() {
			return streak;
		}

	}

	// ----- -----

	private RWLowerCaseHashMap<PoolData> pools;
	private RWLowerCaseHashMap<Integer> tokens;

	public QuestPools() {
		this(new RWLowerCaseHashMap<>(5, 1f), new RWLowerCaseHashMap<>(5, 1f));
	}

	public QuestPools(RWLowerCaseHashMap<PoolData> pools, RWLowerCaseHashMap<Integer> tokens) {
		this.pools = pools;
		this.tokens = tokens;
	}

	// ----- get
	public List<ElementPool> getPools() {
		return pools.copyKeys().stream().map(poolId -> ConfigQC.pools.getElement(poolId).orNull()).filter(elem -> elem != null).collect(Collectors.toList());
	}

	public Long getLastProcessedFrame(String poolId, String frameId) {
		PoolData pool = pools.get(poolId);
		return pool == null ? null : pool.lastFrames.get(frameId);
	}

	public void iterateTokens(BiConsumer<String, Integer> consumer) {
		tokens.forEach(consumer);
	}

	public boolean hasTokens() {
		return !tokens.isEmpty();
	}

	public int getTokens(ElementModel model, Player player) {
		// present in a pool
		for (ElementPool pool : ConfigQC.pools.values()) {
			if (pool.getQuests().getElement(model.getId()).isPresent()) {
				return getActualTokens(model.getId());
			}
		}
		// present in pool by group
		Set<ElementGroup> groups = WorkerQC.inst().getModelsGroupsCache(player).get(model);
		if (groups != null) {
			for (ElementPool pool : ConfigQC.pools.values()) {
				if (groups.stream().anyMatch(group -> pool.getQuestGroups().getElement(group.getId()).isPresent())) {
					return getActualTokens(model.getId());
				}
			}
		}
		return 1;
	}

	public int getActualTokens(String modelId) {
		int result = tokens.getOrDefault(modelId, 0);
		return result < 0 ? 0 : result;
	}

	public String actualTokensToString() {
		return tokens.toTextString(",", "=");
	}

	public boolean wasProcessedInFrame(ElementPool poolElement, Pair<ElementTimeFrame, Pair<ZonedDateTime, ZonedDateTime>> frame) {
		PoolData pool = pools.computeIfAbsent(poolElement.getId(), __ -> new PoolData());
		Long last = pool.lastFrames.getOrDefault(frame.getA().getId(), null);
		if (last == null) {
			return false;
		}
		ZonedDateTime lastTime = ZonedDateTime.ofInstant(Instant.ofEpochMilli(last + 10L /* tolerance since we use millis to save */), ConfigGCore.timeZone());
		return lastTime != null && lastTime.isAfter(frame.getB().getA()) && lastTime.isBefore(frame.getB().getB());
	}

	public String processedInFrameLog(ElementPool poolElement, Pair<ElementTimeFrame, Pair<ZonedDateTime, ZonedDateTime>> frame) {
		PoolData pool = pools.computeIfAbsent(poolElement.getId(), __ -> new PoolData());
		Long last = pool.lastFrames.getOrDefault(frame.getA().getId(), null);

		String log = "Time frame information :";
		log += "\n- " + ConfigGCore.formatDate(frame.getB().getA()) + " = " + (frame.getB().getA().toEpochSecond() * 1000L) + " = start";
		log += "\n- " + ConfigGCore.formatDate(ConfigGCore.timeNow()) + " = " + (ConfigGCore.timeNow().toEpochSecond() * 1000L) + " = now";
		log += "\n- " + ConfigGCore.formatDate(frame.getB().getB()) + " = " + (frame.getB().getB().toEpochSecond() * 1000L) + " = end";

		if (last == null) {
			log += "\n- null = last";
		} else {
			ZonedDateTime lastTime = ZonedDateTime.ofInstant(Instant.ofEpochMilli(last + 10L /* tolerance since we use millis to save */),
					ConfigGCore.timeZone());
			log += "\n- " + ConfigGCore.formatDate(lastTime) + " = " + (lastTime.toEpochSecond() * 1000L) + " = last | after start "
					+ lastTime.isAfter(frame.getB().getA()) + " | before end " + lastTime.isBefore(frame.getB().getB());
		}

		log += "\n- Last pool frames = " + StringUtils.toTextString(", ", ":", pool.lastFrames.copy());
		return log;
	}

	public int getStreak(ElementPool poolElement) {
		return pools.computeIfAbsent(poolElement.getId(), __ -> new PoolData()).getStreak();
	}

	// ----- set
	public void setProcessedFrame(UserQC user, ElementPool poolElement, ElementTimeFrame frame) {
		PoolData pool = pools.computeIfAbsent(poolElement.getId(), __ -> new PoolData());
		pool.lastFrames.put(frame.getId(), ConfigGCore.timeNow().toEpochSecond() * 1000L);
		user.setToSave();
	}

	public void setActualTokens(UserQC user, String modelId, int amount) {
		if (amount <= 0) {
			tokens.remove(modelId);
		} else {
			tokens.put(modelId, amount);
		}
		user.setToSave();
	}

	public void alterActualTokens(UserQC user, String modelId, int delta) {
		setActualTokens(user, modelId, getActualTokens(modelId) + delta);
	}

	public boolean removeElement(UserQC user, ElementPool pool) {
		if (pools.remove(pool.getId()) != null) {
			pool.getQuests().values().forEach(quest -> tokens.remove(quest.getId()));
			user.setToSave();
			return true;
		}
		return false;
	}

	public void alterStreak(UserQC user, ElementPool poolElement, int delta) {
		PoolData pool = pools.computeIfAbsent(poolElement.getId(), __ -> new PoolData());
		pool.streak += delta;
		user.setToSave();
		LogUtils.log(LogType.POOL_STREAK, user.getUniqueId(), user, poolElement, pool.streak);
	}

	public void setStreak(UserQC user, ElementPool poolElement, int amount) {
		PoolData pool = pools.computeIfAbsent(poolElement.getId(), __ -> new PoolData());
		pool.streak = amount;
		user.setToSave();
		LogUtils.log(LogType.POOL_STREAK, user.getUniqueId(), user, poolElement, pool.streak);
	}

	public void clear(UserQC user) {
		if (!pools.isEmpty()) {
			pools.clear();
			tokens.clear();
			user.setToSave();
			LogUtils.log(LogType.POOLS_CLEAR, user.getUniqueId());
		}
	}

	// ----- write
	public void write(DataIO writer) {
		writer.writeObject("pools", pw -> {
			pools.forEach((poolId, pool) -> pw.writeObject(poolId, w -> {
				w.write("lastFrames", pool.lastFrames.toTextString("-", ","));
				if (pool.getStreak() != 0)
					w.write("streak", pool.getStreak());
			}));
		});
		writer.write("tokens", tokens.toTextString("-", ","));
	}

}
