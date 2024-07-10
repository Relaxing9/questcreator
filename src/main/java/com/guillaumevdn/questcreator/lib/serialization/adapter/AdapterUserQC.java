package com.guillaumevdn.questcreator.lib.serialization.adapter;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.concurrency.RWArrayList;
import com.guillaumevdn.gcore.lib.concurrency.RWLowerCaseArrayList;
import com.guillaumevdn.gcore.lib.concurrency.RWLowerCaseHashMap;
import com.guillaumevdn.gcore.lib.number.NumberUtils;
import com.guillaumevdn.gcore.lib.serialization.Serializer;
import com.guillaumevdn.gcore.lib.serialization.adapter.DataAdapter;
import com.guillaumevdn.gcore.lib.serialization.data.DataIO;
import com.guillaumevdn.gcore.lib.tuple.Pair;
import com.guillaumevdn.questcreator.data.user.QuestHistory;
import com.guillaumevdn.questcreator.data.user.QuestHistoryElement;
import com.guillaumevdn.questcreator.data.user.QuestPools;
import com.guillaumevdn.questcreator.data.user.QuestPools.PoolData;
import com.guillaumevdn.questcreator.data.user.UserQC;
import com.guillaumevdn.questcreator.lib.quest.QuestEndType;
import com.guillaumevdn.questcreator.lib.quest.QuestPathObject;
import com.guillaumevdn.questcreator.lib.quest.QuestStartCause;
import com.guillaumevdn.questcreator.lib.quest.QuestStopCause;

/**
 * @author GuillaumeVDN
 */
public final class AdapterUserQC extends DataAdapter<UserQC> {

	public static final AdapterUserQC INSTANCE = new AdapterUserQC();

	private AdapterUserQC() {
		super(UserQC.class, 4);
	}

	@Override
	public void write(UserQC user, DataIO writer) throws Throwable {
		user.write(writer);
	}

	@Override
	public UserQC read(int version, DataIO reader) throws Throwable {
		if (NumberUtils.isInRange(version, 1, 4)) {
			UUID uuid = reader.readSerialized("uuid", UUID.class);
			// quests
			RWLowerCaseHashMap<UUID> activeQuests = reader.readSimpleMap("activeQuests", String.class, new RWLowerCaseHashMap<>(5, 1f),
					(modelId, __, mapReader) -> mapReader.readUUID(modelId));
			RWArrayList<UUID> lastProgressedQuests = reader.readSerializedList("lastProgressedQuests", UUID.class, new RWArrayList<>(5));
			RWLowerCaseHashMap<Integer> awaitingPoolRewards = reader.readSimpleMap("awaitingPoolRewards", String.class, new RWLowerCaseHashMap<>(5, 1f),
					(poolId, __, mapReader) -> mapReader.readInteger(poolId));
			RWLowerCaseArrayList awaitingGroupRewards = reader.readSerializedList("awaitingGroupRewards", String.class, new RWLowerCaseArrayList(0));
			// quest history
			QuestHistory questHistory = reader.readObjectOrElse("questHistory", hr -> {
				RWArrayList<QuestHistoryElement> elements = hr.readSerializedList("elements", new RWArrayList<>(5), raw -> {
					String[] split = raw.split("@");
					String playersRaw = split[1].equalsIgnoreCase("null") ? null : split[1];
					List<UUID> players = playersRaw == null ? CollectionUtils.asList(uuid) : null;
					if (players == null) {
						if (version >= 3) {
							players = Stream.of(playersRaw.split(",")).map(Serializer.UUID::deserialize).collect(Collectors.toList());
						} else { // serialization before version 3 uses - instead of , which is problematic since serialized uuids contains - ; attempt
									// to recover them
							players = new ArrayList<>();
							int start = 0, end = 36;
							while (start < playersRaw.length()) {
								players.add(Serializer.UUID.deserialize(playersRaw.substring(start, end)));
								start = end + 1;
								end = start + 36;
							}
						}
					}
					List<QuestPathObject> followedPath = new ArrayList<>();
					if (!split[8].equalsIgnoreCase("null") && !split[8].isEmpty()) {
						String[] rawPath = split[8].split("-");
						for (String rawElem : rawPath) {
							String[] elem = rawElem.split("/");
							String branchId = elem[0];
							String objectId = elem.length < 2 ? null : elem[1];
							String extra = elem.length < 3 || elem[2] == null || elem[2].equals("null") ? null : elem[2];
							long when = elem.length < 4 ? 0L : NumberUtils.longOrNull(elem[3]);
							if (branchId != null && objectId != null) {
								followedPath.add(new QuestPathObject(branchId, objectId, extra, when));
							}
						}
					}
					return new QuestHistoryElement(split[0], players, followedPath, Long.parseLong(split[2]), Long.parseLong(split[3]),
							Long.parseLong(split[4]), QuestStartCause.valueOf(split[5]), QuestStopCause.valueOf(split[6]), QuestEndType.valueOf(split[7]));
				});
				return elements.isEmpty() ? null : new QuestHistory(elements);
			}, new QuestHistory());
			// awaiting end objects
			RWLowerCaseHashMap<Pair<QuestEndType, Long>> awaitingEndObjects = reader.readSimpleMap("awaitingEndObjects", String.class,
					new RWLowerCaseHashMap<>(5, 1f), (modelId, __, mapReader) -> {
						if (version >= 4) {
							return mapReader.readPair(modelId, str -> QuestEndType.valueOf(str), str -> Long.parseLong(str));
						} else {
							// find matching value in history
							QuestEndType endType = mapReader.readEnum(modelId, QuestEndType.class);
							QuestHistoryElement elem = questHistory.getLatestElement(modelId, CollectionUtils.asList(endType));
							return elem == null ? null : Pair.of(endType, elem.getEnded());
						}
					});
			// quest pools
			QuestPools questPools = reader.readObjectOrElse("questPools", poolsReader -> {
				RWLowerCaseHashMap<PoolData> poolsData = poolsReader.readObjectMap("pools", String.class, new RWLowerCaseHashMap<>(5, 1f),
						(poolId, __, subReader) -> {
							Integer streak = subReader.readInteger("streak");
							String raw = subReader.readString("lastFrames");
							if (raw != null && !raw.isEmpty()) {
								RWLowerCaseHashMap<Long> lastFrames = new RWLowerCaseHashMap<>(5, 1f);
								for (String elem : raw.split("-")) {
									String[] spl = elem.split(",");
									lastFrames.put(spl[0], Long.parseLong(spl[1]));
								}
								return new PoolData(lastFrames, streak == null ? 0 : streak);
							}
							return streak != null && streak != 0 ? new PoolData(new RWLowerCaseHashMap<>(5, 1f), streak) : null;
						});
				String rawTokens = poolsReader.readString("tokens");
				RWLowerCaseHashMap<Integer> tokens = rawTokens == null ? null : new RWLowerCaseHashMap<>(5, 1f);
				if (rawTokens != null && !rawTokens.isEmpty()) {
					for (String elem : rawTokens.split("-")) {
						String[] spl = elem.split(",");
						Integer count = Integer.valueOf(spl[1]);
						if (count > 0) {
							tokens.put(spl[0], count);
						}
					}
				}
				return poolsData != null || tokens != null
						? new QuestPools(poolsData != null ? poolsData : new RWLowerCaseHashMap<>(5, 1f),
								tokens != null ? tokens : new RWLowerCaseHashMap<>(5, 1f))
						: null;
			}, new QuestPools());
			// variables
			RWLowerCaseHashMap<String> variables = reader.readSimpleMap("variables", String.class, new RWLowerCaseHashMap<>(5, 1f),
					(variable, __, mapReader) -> mapReader.readString(variable));
			// functional quests completions
			RWLowerCaseHashMap<Integer> functionalQuestsCompletions = reader.readSimpleMap("functionalQuestsCompletions", String.class,
					new RWLowerCaseHashMap<>(5, 1f), (modelId, __, mapReader) -> mapReader.readInteger(modelId));
			// toggles
			Boolean journalToggle = reader.readBoolean("journalToggle");
			Boolean gpsToggle = reader.readBoolean("gpsToggle");
			Boolean actionbarToggle = reader.readBoolean("actionbarToggle");
			Boolean bossbarToggle = reader.readBoolean("bossbarToggle");
			Boolean scoreboardToggle = reader.readBoolean("scoreboardToggle");
			Boolean titleToggle = reader.readBoolean("titleToggle");
			// done
			return new UserQC(uuid, activeQuests, lastProgressedQuests, awaitingEndObjects, awaitingPoolRewards, awaitingGroupRewards, questHistory, questPools,
					variables, functionalQuestsCompletions, journalToggle != null && journalToggle, gpsToggle != null && gpsToggle,
					actionbarToggle != null && actionbarToggle, bossbarToggle != null && bossbarToggle, scoreboardToggle != null && scoreboardToggle,
					titleToggle != null && titleToggle);
		}
		throw new IllegalArgumentException("unknown adapter version " + version);
	}

}
