package com.guillaumevdn.questcreator.lib.serialization.adapter;

import java.util.List;
import java.util.UUID;

import org.bukkit.Location;

import com.guillaumevdn.gcore.lib.concurrency.RWArrayList;
import com.guillaumevdn.gcore.lib.concurrency.RWDoublePair;
import com.guillaumevdn.gcore.lib.concurrency.RWHashMap;
import com.guillaumevdn.gcore.lib.concurrency.RWHashSet;
import com.guillaumevdn.gcore.lib.concurrency.RWLowerCaseHashMap;
import com.guillaumevdn.gcore.lib.concurrency.RWLowerCaseLinkedHashMap;
import com.guillaumevdn.gcore.lib.serialization.adapter.DataAdapter;
import com.guillaumevdn.gcore.lib.serialization.data.DataIO;
import com.guillaumevdn.gcore.lib.tuple.Pair;
import com.guillaumevdn.questcreator.lib.branch.Branch;
import com.guillaumevdn.questcreator.lib.checkpoint.Checkpoint;
import com.guillaumevdn.questcreator.lib.object.ObjectProgression;
import com.guillaumevdn.questcreator.lib.object.type.special.diverge.DivergenceState;
import com.guillaumevdn.questcreator.lib.quest.PreCameraModeData;
import com.guillaumevdn.questcreator.lib.quest.Quest;
import com.guillaumevdn.questcreator.lib.quest.QuestPath;
import com.guillaumevdn.questcreator.lib.quest.QuestPathObject;
import com.guillaumevdn.questcreator.lib.quest.QuestStartCause;
import com.guillaumevdn.questcreator.lib.quest.QuestState;

/**
 * @author GuillaumeVDN
 */
public final class AdapterQuest extends DataAdapter<Quest> {

	public static final AdapterQuest INSTANCE = new AdapterQuest();

	private AdapterQuest() {
		super(Quest.class, 1);
	}

	@Override
	public void write(Quest quest, DataIO writer) throws Throwable {
		quest.write(writer);
	}

	@Override
	public Quest read(int version, DataIO reader) throws Throwable {
		if (version == 1) {
			// immutable data
			UUID uuid = reader.readUUID("uuid");
			String modelId = reader.readString("modelId");
			long started = reader.readLong("started");
			QuestStartCause startCause = reader.readEnum("startCause", QuestStartCause.class);

			// players and misc (state, times, path)
			List<UUID> players = reader.readSerializedList("players", UUID.class);
			Long pauseTime = reader.readLong("pauseTime");
			Long lastUpdate = reader.readLong("lastUpdate");
			QuestPath path = reader.readObject("path", d -> {
				Pair<String, String> lastObject = d.readPair("lastObject", a -> a, b -> b);
				RWArrayList<QuestPathObject> followedPath = d.readSerializedList("followedPath", QuestPathObject.class, new RWArrayList<>(5));
				return new QuestPath(lastObject, followedPath);
			});

			// branches and quest state
			RWLowerCaseHashMap<Branch> currentBranches = readBranchesFrom("currentBranches", reader);
			RWHashMap<UUID, RWLowerCaseHashMap<Branch>> currentIndividualBranches = readIndividualBranchesFrom("currentIndividualBranches", reader);
			RWLowerCaseHashMap<String> modelVariables = reader.readSimpleMap("modelVariables", String.class, new RWLowerCaseHashMap<>(5, 1f),
					(variable, __, mapReader) -> mapReader.readString(variable));
			Checkpoint checkpoint = reader.readObject("checkpoint", checkpointReader -> {
				String checkpointBranchId = checkpointReader.readString("checkpointBranchId");
				String checkpointObjectId = checkpointReader.readString("checkpointObjectId");
				RWHashMap<UUID, Location> savedLocations = checkpointReader.readSimpleMap("savedLocations", UUID.class, new RWHashMap<>(10, 1f),
						(key, __, mapReader) -> {
							return mapReader.readSerialized(key, Location.class);
						});
				Location savedSpecificLocation = checkpointReader.readSerialized("savedSpecificLocation", Location.class);
				RWLowerCaseHashMap<Branch> savedBranches = readBranchesFrom("savedBranches", checkpointReader);
				RWLowerCaseHashMap<String> savedModelVariables = checkpointReader.readSimpleMap("savedModelVariables", String.class,
						new RWLowerCaseHashMap<>(5, 1f), (variable, __, mapReader) -> mapReader.readString(variable));
				RWHashMap<UUID, RWLowerCaseHashMap<Branch>> savedIndividualBranches = readIndividualBranchesFrom("savedIndividualBranches", reader);
				RWHashMap<UUID, RWLowerCaseHashMap<String>> savedUserVariables = checkpointReader.readObjectMap("savedUserVariables", UUID.class,
						new RWHashMap<>(10, 1f), (user, __, subReader) -> {
							return checkpointReader.readSimpleMap(user, String.class, new RWLowerCaseHashMap<>(5, 1f),
									(variable, ___, mapReader) -> mapReader.readString(variable));
						});
				return new Checkpoint(checkpointBranchId, checkpointObjectId, savedLocations, savedSpecificLocation, savedBranches, savedIndividualBranches,
						savedModelVariables, savedUserVariables);
			});
			boolean cameraMode = reader.readBoolean("cameraMode");
			RWHashMap<UUID, PreCameraModeData> preCameraModeData = reader.readSimpleMap("preCameraModeData", UUID.class, new RWHashMap<>(10, 1f),
					(user, __, d) -> PreCameraModeData.fromString(d.readString(user)));
			RWHashSet<UUID> linkedEntities = reader.readSerializedList(modelId, UUID.class, new RWHashSet<>(5));

			// return
			return new Quest(uuid, modelId, started, startCause, players, QuestState.PAUSED, pauseTime, lastUpdate, path, currentBranches,
					currentIndividualBranches, modelVariables, checkpoint, cameraMode, preCameraModeData, linkedEntities, true);
		}
		throw new IllegalArgumentException("unknown adapter version " + version);
	}

	private RWLowerCaseHashMap<Branch> readBranchesFrom(String key, DataIO reader) {
		return reader.readObjectMap(key, String.class, new RWLowerCaseHashMap<>(5, 1f), (branchId, __, branchReader) -> readBranchFrom(branchId, branchReader));
	}

	private RWHashMap<UUID, RWLowerCaseHashMap<Branch>> readIndividualBranchesFrom(String key, DataIO reader) {
		return reader.readObjectMap(key, UUID.class, new RWHashMap<>(10, 1f), (individual, __, subReader) -> {
			return readBranchesFrom(individual, subReader);
		});
	}

	private Branch readBranchFrom(String branchId, DataIO branchData) {
		String objectId = branchData.readString("objectId");
		UUID individual = branchData.readSerialized("individual", UUID.class);
		Boolean hideChat = branchData.readBoolean("hideChat");
		Integer waitTicks = branchData.readInteger("waitTicks");
		Integer timeLimitTicks = branchData.readInteger("timeLimitTicks");
		long lastObjectProgression = branchData.readLong("lastObjectProgression");
		RWLowerCaseLinkedHashMap<DivergenceState> divergeChoices = branchData.readSimpleMap("divergeChoices", String.class,
				new RWLowerCaseLinkedHashMap<>(5, 1f), (key, __, mapReader) -> mapReader.readEnum(key, DivergenceState.class));
		RWLowerCaseHashMap<ObjectProgression> objectProgression = branchData.readSimpleMap("objectProgression", String.class, new RWLowerCaseHashMap<>(5, 1f),
				(partId, __, mapReader) -> {
					String raw = mapReader.readString(partId);
					int atIndex = raw.indexOf('@'); // before v6.10
					ObjectProgression progression = new ObjectProgression(new RWLowerCaseHashMap<RWDoublePair>(1, 1f));
					for (String part : (atIndex == -1 ? raw : raw.substring(atIndex + 1)).split(",")) {
						String[] prog = part.split("/");
						progression.setPart(prog[0], Double.parseDouble(prog[1]), Double.parseDouble(prog[2]));
					}
					return progression;
				});
		RWLowerCaseHashMap<UUID> randomPlayerCache = branchData.readSimpleMap("randomPlayerCache", String.class, new RWLowerCaseHashMap<>(5, 1f),
				(key, __, mapReader) -> mapReader.readSerialized(key, UUID.class));
		return new Branch(branchId, objectId, individual, hideChat != null && hideChat, waitTicks == null ? -1 : waitTicks,
				timeLimitTicks == null ? -1 : timeLimitTicks, lastObjectProgression, divergeChoices, objectProgression, randomPlayerCache);
	}

}
