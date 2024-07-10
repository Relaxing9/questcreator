package com.guillaumevdn.questcreator.lib.quest;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.NavigableSet;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.stream.Stream;

import javax.annotation.Nullable;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.ConfigGCore;
import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.collection.SortedHashMap;
import com.guillaumevdn.gcore.lib.concurrency.AtomicRef;
import com.guillaumevdn.gcore.lib.concurrency.RWHashMap;
import com.guillaumevdn.gcore.lib.concurrency.RWHashSet;
import com.guillaumevdn.gcore.lib.concurrency.RWLowerCaseHashMap;
import com.guillaumevdn.gcore.lib.function.TriConsumer;
import com.guillaumevdn.gcore.lib.serialization.data.DataIO;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.gcore.lib.string.placeholder.ReplacerData;
import com.guillaumevdn.gcore.lib.tuple.Pair;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.data.quest.BoardQuests;
import com.guillaumevdn.questcreator.data.user.UserQC;
import com.guillaumevdn.questcreator.lib.branch.Branch;
import com.guillaumevdn.questcreator.lib.branch.BranchTypes;
import com.guillaumevdn.questcreator.lib.branch.element.ElementBranch;
import com.guillaumevdn.questcreator.lib.checkpoint.Checkpoint;
import com.guillaumevdn.questcreator.lib.model.ElementModel;
import com.guillaumevdn.questcreator.lib.object.element.ElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.element.QuestObjectNode;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeDelegate;

/**
 * @author GuillaumeVDN
 */
public final class Quest extends AbstractQuest {

	// ----- each field here is immutable and is either synchronized (list) or atomic

	private final ElementModel model;

	// ----- immutable
	private final QuestStartCause startCause;

	// ----- players and misc (state, times, path)
	private final AtomicRef<List<UUID>> players; // a list, because of the join order ; atomic ref because the list is immutable but might be replaced
	private final AtomicRef<QuestState> state;
	private final AtomicRef<Long> pauseTime;
	private final AtomicRef<Long> lastUpdate;

	// ----- branches and quest state
	private final RWHashMap<UUID, RWLowerCaseHashMap<Branch>> individualBranches;

	// ----- runtime
	private final AtomicRef<Boolean> stopping;
	public final AtomicRef<Boolean> affectedPlayersVisibility;

	// ----- constructor
	Quest(String modelId, UUID leader, List<UUID> coopPlayers, QuestStartCause startCause) {
		this(UUID.randomUUID(), modelId, System.currentTimeMillis(), startCause, CollectionUtils.asListMultiple(UUID.class, leader, coopPlayers),
				QuestState.RUNNING, 0L, System.currentTimeMillis(), new QuestPath(), new RWLowerCaseHashMap<>(5, 1f), new RWHashMap<>(10, 1f),
				new RWLowerCaseHashMap<>(5, 1f), null, false, new RWHashMap<>(10, 1f), new RWHashSet<>(5), false);
	}

	public Quest(UUID uuid, String modelId, long started, QuestStartCause startCause, List<UUID> players, QuestState state, long pauseTime, long lastUpdate,
			QuestPath path, RWLowerCaseHashMap<Branch> currentBranches, RWHashMap<UUID, RWLowerCaseHashMap<Branch>> currentIndividualBranches,
			RWLowerCaseHashMap<String> modelVariables, Checkpoint checkpoint, boolean cameraMode, RWHashMap<UUID, PreCameraModeData> preCameraModeData,
			RWHashSet<UUID> linkedEntities, boolean fromDataLoad) {
		this(false, uuid, modelId, started, startCause, players, state, pauseTime, lastUpdate, path, currentBranches, currentIndividualBranches, modelVariables,
				checkpoint, cameraMode, preCameraModeData, linkedEntities, fromDataLoad);
	}

	public Quest(boolean v6DataMigrationMode, UUID uuid, String modelId, long started, QuestStartCause startCause, List<UUID> players, QuestState state,
			long pauseTime, long lastUpdate, QuestPath path, RWLowerCaseHashMap<Branch> currentBranches,
			RWHashMap<UUID, RWLowerCaseHashMap<Branch>> currentIndividualBranches, RWLowerCaseHashMap<String> modelVariables, Checkpoint checkpoint,
			boolean cameraMode, RWHashMap<UUID, PreCameraModeData> preCameraModeData, RWHashSet<UUID> linkedEntities, boolean fromDataLoad) {
		super(uuid, modelId, started, currentBranches, modelVariables, path, checkpoint, cameraMode, preCameraModeData, linkedEntities, fromDataLoad);
		this.startCause = startCause;
		this.players = AtomicRef.of(Collections.unmodifiableList(players));
		this.state = AtomicRef.of(state);
		this.pauseTime = AtomicRef.of(pauseTime);
		this.lastUpdate = AtomicRef.of(lastUpdate);
		this.individualBranches = currentIndividualBranches;

		refreshPlayersCache(false);
		stopping = AtomicRef.of(false);
		affectedPlayersVisibility = AtomicRef.of(false);

		if (v6DataMigrationMode) {
			this.model = null; // only for v6 data migration, which is a separate migration, so ConfigQC.models don't exist
		} else {
			this.model = ConfigQC.models.getElement(getModelId()).orNull();
			if (this.model == null && !isStopping()) {
				fastFail(QuestStopCause.INVALID_MODEL, "Could not find model " + getModelId() + ", stopped quest");
			}
		}
	}

	// ----- get players

	private AtomicRef<List<UUID>> cachePlayersLeader = AtomicRef.of(null);
	private AtomicRef<List<UUID>> cachePlayersCoop = AtomicRef.of(null);
	private AtomicRef<List<Player>> cachePlayersOnline = AtomicRef.of(null);
	private AtomicRef<List<Player>> cachePlayersOnlineLeader = AtomicRef.of(null);
	private AtomicRef<List<Player>> cachePlayersOnlineCoop = AtomicRef.of(null);

	public void refreshPlayersCache(boolean justOnline) {
		// roles ; only loaded once
		List<UUID> players = this.players.get();
		if (!justOnline) {
			cachePlayersLeader.set(CollectionUtils.asUnmodifiableList(players.get(0)));

			List<UUID> coop = new ArrayList<>(players.size() - 1);
			for (int i = 1; i < players.size(); ++i) {
				coop.add(players.get(i));
			}
			cachePlayersCoop.set(Collections.unmodifiableList(coop));
		}

		// online players
		cachePlayersOnlineLeader.set(CollectionUtils.asUnmodifiableList(Bukkit.getPlayer(players.get(0))));

		List<Player> online = new ArrayList<>(players.size());
		List<Player> coopOnline = new ArrayList<>(players.size() - 1);
		for (int i = 0; i < players.size(); ++i) {
			Player pl = Bukkit.getPlayer(players.get(i));
			if (pl != null) {
				online.add(pl);
				if (i > 0)
					coopOnline.add(pl);
			}
		}
		cachePlayersOnline.set(Collections.unmodifiableList(online));
		cachePlayersOnlineCoop.set(Collections.unmodifiableList(coopOnline));
	}

	@Override
	public UUID getLeader() {
		return players.get().get(0);
	}

	@Override
	public List<UUID> getPlayers(QuestUserRole... roles) {
		if (roles == null || roles.length == 0 || roles.length > 1 || roles[0] == null) {
			return players.get();
		}
		if (roles[0].equals(QuestUserRole.LEADER)) {
			return cachePlayersLeader.get();
		}
		if (roles[0].equals(QuestUserRole.COOP)) {
			return cachePlayersCoop.get();
		}
		return null;
	}

	@Override
	public List<UUID> getPlayers(Set<QuestUserRole> roles) {
		if (roles == null || roles.size() == 0 || roles.size() > 1) {
			return players.get();
		}
		QuestUserRole r = roles.iterator().next();
		if (r.equals(QuestUserRole.LEADER)) {
			return cachePlayersLeader.get();
		}
		if (r.equals(QuestUserRole.COOP)) {
			return cachePlayersCoop.get();
		}
		return null;
	}

	@Override
	public List<Player> getOnlinePlayers(QuestUserRole... roles) {
		if (roles == null || roles.length == 0 || roles.length > 1 || roles[0] == null) {
			return cachePlayersOnline.get();
		}
		if (roles[0].equals(QuestUserRole.LEADER)) {
			return cachePlayersOnlineLeader.get();
		}
		if (roles[0].equals(QuestUserRole.COOP)) {
			return cachePlayersOnlineCoop.get();
		}
		return null;
	}

	@Override
	public List<Player> getOnlinePlayers(Set<QuestUserRole> roles) {
		if (roles == null || roles.size() == 0 || roles.size() > 1) {
			return cachePlayersOnline.get();
		}
		QuestUserRole r = roles.iterator().next();
		if (r.equals(QuestUserRole.LEADER)) {
			return cachePlayersOnlineLeader.get();
		}
		if (r.equals(QuestUserRole.COOP)) {
			return cachePlayersOnlineCoop.get();
		}
		return null;
	}

	@Override
	public boolean isPlayer(UUID player) {
		return players.get().contains(player);
	}

	public boolean hasRole(UUID player, QuestUserRole role) {
		return role.equals(getRole(player));
	}

	public QuestUserRole getRole(OfflinePlayer player) {
		return getRole(player.getUniqueId());
	}

	public QuestUserRole getRole(UUID player) {
		int index = players.get().indexOf(player);
		return index == -1 ? null : (index == 0 ? QuestUserRole.LEADER : QuestUserRole.COOP);
	}

	public int getJoinOrder(OfflinePlayer player) {
		return getJoinOrder(player.getUniqueId());
	}

	public int getJoinOrder(UUID player) {
		return players.get().indexOf(player);
	}

	public UUID getPlayerAtJoinOrder(int order) {
		List<UUID> players = this.players.get();
		if (order > 0 && order <= players.size()) {
			return players.get(order - 1);
		}
		return null;
	}

	// ----- get

	@Override
	public ElementModel getModel() throws QuestError {
		return model;
	}

	@Override
	public QuestState getState() {
		return state.get();
	}

	public ElementBranch getModelBranch(String branchId) {
		ElementBranch branch = getModel().getBranches().getActualValue(branchId).orNull();
		if (branch == null && !isStopping()) {
			fastFail(QuestStopCause.INVALID_BRANCH, "Could not find branch with id " + branchId + " for quest with model " + getModelId() + ", stopped quest");
		}
		return branch;
	}

	public QuestObjectNode getModelBranchObject(String branchId, String objectId) {
		ElementBranch branch = getModelBranch(branchId);
		QuestObjectNode object = branch.getObjects().getElement(objectId).orNull();
		if (object == null) {
			object = branch.getObjects().getElements().stream().filter(p -> objectId.equalsIgnoreCase(p.getB().getGlobalId())).findFirst().map(Pair::getB)
					.orElse(null); // global objects are stored by their global id, not local id ; this prevents from using them more than once in each
									// branch but I'm too lazy to change this right now
		}
		if (object == null && !isStopping()) {
			fastFail(QuestStopCause.INVALID_OBJECT,
					"Could not find object with id " + objectId + " for branch " + branchId + " for quest with model " + getModelId() + ", stopped quest");
		}
		return object;
	}

	@Override
	public boolean isStopping() {
		return stopping == null /* happens on fast fail in super constructor */ || stopping.get();
	}

	public long getPauseTime() {
		return pauseTime.get();
	}

	public long getUptime() {
		return System.currentTimeMillis() - getStarted() - pauseTime.get();
	}

	public long getLastUpdate() {
		return lastUpdate.get();
	}

	public QuestStartCause getStartCause() {
		return startCause;
	}

	@Override
	public String logspamWorldConfig() {
		return getModel().getWorldRestriction().getWhitelist().parseGeneric().orNull() + "/"
				+ getModel().getWorldRestriction().getBlacklist().parseGeneric().orNull();
	}

	public Set<UUID> copyIndividuals() {
		return individualBranches.copyKeys();
	}

	@Nullable
	public List<Branch> shallowCopyIndividualBranches(UUID individual) {
		RWHashMap<String, Branch> branches = individualBranches.get(individual);
		return branches == null ? null : branches.copyValues();
	}

	@Nullable
	public final Branch getIndividualBranch(UUID individual, String id) {
		RWHashMap<String, Branch> branches = individualBranches.get(individual);
		return branches == null ? null : branches.get(id);
	}

	public int countIndividualBranches() {
		return individualBranches.streamResultValues(s -> s.mapToInt(RWLowerCaseHashMap::size).sum());
	}

	public void iterateIndividualBranches(UUID individual, BiConsumer<String, Branch> consumer) {
		RWHashMap<String, Branch> branches = individualBranches.get(individual);
		if (branches != null) {
			branches.forEach(consumer);
		}
	}

	public void iterateIndividualBranches(TriConsumer<UUID, String, Branch> consumer) {
		individualBranches.forEach((uuid, branches) -> branches.forEach((branchId, branch) -> consumer.accept(uuid, branchId, branch)));
	}

	public <R> R individualBranchesStreamResult(UUID individual, Function<Stream<Branch>, R> operator) {
		RWHashMap<String, Branch> branches = individualBranches.get(individual);
		return branches == null ? operator.apply(Stream.empty()) : branches.streamResultValues(operator);
	}

	public NavigableSet<Branch> getBranches(boolean mustHaveNameOrObjectiveDetail, boolean mustHaveGPS) {
		SortedHashMap<Branch, ActiveObjectPriority> branches = SortedHashMap.valueSortedReverse();
		iterateBranches((__, branch) -> {
			int filter = branchFilter(branch, mustHaveNameOrObjectiveDetail, mustHaveGPS);
			if (filter != 0) {
				branches.put(branch, ActiveObjectPriority.of(branch.getLastObjectProgression(), filter == 1 ? 1 : 2));
			}
		});
		return branches.keySet();
	}

	public Branch getFirstBranch(boolean mustHaveNameOrObjectiveDetail, boolean mustHaveGPS) {
		return branchesStreamResult(s -> s.filter(branch -> {
			if (branchFilter(branch, mustHaveNameOrObjectiveDetail, mustHaveGPS) != 0) {
				return true;
			}
			return false;
		}).findFirst().orElse(null));
	}

	public boolean hasActiveBranch(boolean mustHaveNameOrObjectiveDetail, boolean mustHaveGPS) {
		return branchesStreamResult(s -> s.anyMatch(branch -> {
			if (branchFilter(branch, mustHaveNameOrObjectiveDetail, mustHaveGPS) != 0) {
				return true;
			}
			return false;
		}));
	}

	private int branchFilter(Branch branch, boolean mustHaveNameOrObjectiveDetail, boolean mustHaveGPS) { // 0 = not accepted, 1 = has name, 2 = has GPS
		if (getModelBranch(branch.getBranchId()).getType().equals(BranchTypes.inst().SECRET)) {
			return 0;
		}
		ElementQuestObject object = (ElementQuestObject) branch.getObject(this);
		if (mustHaveNameOrObjectiveDetail) {
			if (object.hasName(true) || object.getObjectiveDetail().readContains()) {
				return 1;
			}
			if (object.getType() instanceof QuestObjectTypeDelegate) {
				if (((QuestObjectTypeDelegate) object.getType()).parseDelegates(object).stream()
						.anyMatch(obj -> obj.hasName(true) || obj.getObjectiveDetail().readContains())) {
					return 1;
				}
			}
		}
		if (mustHaveGPS && object.getType().hasGPSCompass(object, this)) {
			return 2;
		}
		return 0;
	}

	public boolean mustHideChat(UUID player) {
		return branchesStreamResult(s -> s.anyMatch(b -> b.mustHideChat())) || individualBranchesStreamResult(player, s -> s.anyMatch(b -> b.mustHideChat()));
	}

	// ----- set
	public void setStopping() {
		this.stopping.set(true);
	}

	public void setPauseTime(long pauseTime) {
		this.pauseTime.set(pauseTime);
		setToSave();
	}

	public void setState(QuestState state) {
		this.state.set(state);
		setToSave();
	}

	@Override
	public void setLastUpdate(long lastUpdate) {
		this.lastUpdate.set(lastUpdate);
		setToSave();
	}

	public void fixPlayerIfEmpty(UUID player) {
		if (players.get().isEmpty()) {
			players.set(CollectionUtils.asUnmodifiableList(player));
			setToSave();
		}
	}

	void removePlayer(UUID player) {
		List<UUID> players = CollectionUtils.asList(this.players.get());
		players.remove(player);
		this.players.set(Collections.unmodifiableList(players));
		setToSave();
	}

	public void replaceIndividualBranches(UUID individual, Map<String, Branch> newBranches) {
		if (newBranches == null || newBranches.isEmpty()) {
			individualBranches.remove(individual);
		} else {
			RWHashMap<String, Branch> branches = individualBranches.computeIfAbsent(individual, __ -> new RWLowerCaseHashMap<>(5, 1f));
			branches.clear();
			branches.putAll(newBranches);
		}
		WorkerQC.inst().refreshQuestToProcess(this);
		setToSave();
	}

	public void setIndividualBranch(Branch branch) {
		if (branch.getIndividual() != null) {
			individualBranches.computeIfAbsent(branch.getIndividual(), __ -> new RWLowerCaseHashMap<>(5, 1f)).put(branch.getBranchId(), branch);
			WorkerQC.inst().refreshQuestToProcess(this);
			setToSave();
		}
	}

	public final void removeIndividualBranches(UUID individual) {
		if (individualBranches.remove(individual) != null) {
			WorkerQC.inst().refreshQuestToProcess(this);
			setToSave();
		}
	}

	public final void removeIndividualBranch(Branch branch) {
		if (branch.getIndividual() != null) {
			RWHashMap<String, Branch> branches = individualBranches.get(branch.getIndividual());
			if (branches != null && branches.remove(branch.getBranchId()) != null) {
				WorkerQC.inst().refreshQuestToProcess(this);
				setToSave();
			}
		}
	}

	// ----- abstract quest
	@Override
	public void fastFail(QuestStopCause stopCause, String error) {
		QuestUtilsFlowStop.stopQuest(this, stopCause, QuestEndType.CANCEL, null, false);
		throw new QuestError(getModelId() + ", " + stopCause.name() + " : " + error);
	}

	@Override
	public void setToSave() {
		if (QuestCreator.inst().getBungeeHandler() == null || !QuestCreator.inst().getBungeeHandler().awaitCoopQuestConfirmation.contains(getUniqueId())) { // don't
																																							// set
																																							// awaiting
																																							// coop
																																							// quests
																																							// to
																																							// save
																																							// ;
																																							// if
																																							// it's
																																							// validated,
																																							// then
																																							// it'll
																																							// be
																																							// set
																																							// to
																																							// save
																																							// at
																																							// some
																																							// point
																																							// (maybe
																																							// just
																																							// when
																																							// set
																																							// paused
																																							// in
																																							// the
																																							// worst
																																							// case)
			BoardQuests.inst().addCachedToSave(getUniqueId());
		}
	}

	// ----- replacer
	@Override
	public final Player getParser() {
		Player pl = getOnlineLeader();
		return pl != null || (model != null
				/* called sometimes on fastFail, for instance when the player is offline #1841 */ && !model.getOnlyLeaderParsing().parseGeneric().orElse(false))
						? pl
						: getOnlinePlayers().stream().findAny().orElse(null);
	}

	private final ReplacerData replacer = new ReplacerData().withPlayer(() -> getParser())
			.with("{quest}", () -> getModel().getDisplayName().parse(this).orElse(ConfigGCore.unknownPlaceholderResult))
			.with("{name}", () -> getModel().getDisplayName().parse(this).orElse(ConfigGCore.unknownPlaceholderResult))
			.with("{description}", () -> getModel().getDescription().parse(this).orEmptyText().parseLines()).with("{leader}", () -> {
				OfflinePlayer pl = Bukkit.getOfflinePlayer(getLeader());
				return pl == null ? "?" : pl.getName(); // #1841 ?
			}).with("{remaining_time}", () -> {
				Long timeLimitMillis = !getModel().getTimeLimit().readContains() ? null : getModel().getTimeLimit().getDuration().parse(this).orNull();
				if (timeLimitMillis != null) {
					return StringUtils.formatDurationMillis(timeLimitMillis - getUptime());
				}
				return ConfigGCore.unknownPlaceholderResult;
			}).with("{remaining_time_branch}", () -> {
				Branch branch = branchesStreamResult(stream -> stream.filter(br -> br.getTimeLimitTicks() > 0)
						.sorted(Comparator.comparing((Branch br) -> br.getTimeLimitTicks())).findFirst().orElse(null));
				if (branch != null) {
					return StringUtils.formatDurationTicks(branch.getTimeLimitTicks());
				}
				return ConfigGCore.unknownPlaceholderResult;
			}).with("quest " + getModelId(), placeholder -> {
				// variables
				if (placeholder.toLowerCase().startsWith("{variable:")) {
					UserQC leaderUser = UserQC.cachedOrNull(getLeader());
					if (leaderUser != null) {
						return leaderUser.getVariable(placeholder.substring("{variable:".length(), placeholder.length() - 1));
					}
				}
				if (placeholder.toLowerCase().startsWith("{mvariable:")) {
					return getModelVariable(placeholder.substring("{mvariable:".length(), placeholder.length() - 1));
				}
				// maybe objectives
				return QuestUtilsText.parseObjectivePlaceholders(DetailedProgressionMode.PLACEHOLDER, placeholder.substring(1, placeholder.length() - 1), this,
						false);
			});

	@Override
	public ReplacerData getReplacerData() {
		return replacer;
	}

	// ----- write
	public void write(DataIO writer) throws Throwable {
		// immutable data and misc (state, times, path)
		writer.write("uuid", getUniqueId());
		writer.write("modelId", getModelId());
		writer.write("startCause", startCause);
		writer.write("started", getStarted());
		writer.write("pauseTime", getPauseTime());
		writer.write("lastUpdate", getLastUpdate());
		// players
		writer.writeSerializedList("players", getPlayers());
		// branches and quest state
		writer.writeObject("currentBranches", subw -> {
			iterateBranches((__, branch) -> writeBranchWithId(branch, subw));
		});
		writer.writeObject("currentIndividualBranches", subw -> {
			copyIndividuals().forEach(individual -> {
				subw.writeObject(individual.toString(), individualWriter -> {
					iterateIndividualBranches(individual, (__, branch) -> writeBranchWithId(branch, individualWriter));
				});
			});
		});
		writer.writeObject("modelVariables", subw -> {
			iterateModelVariables((variable, value) -> subw.write(variable, value));
		});
		writer.write("cameraMode", isCameraMode());
		writer.writeObject("preCameraModeData", subw -> {
			getPreCameraModeData().forEach((uuid, data) -> subw.write(uuid.toString(), data.toString()));
		});
		writer.writeDirectList("linkedEntities", getLinkedMobsUUIDs().copyToList());
		writer.writeObject("path", d -> {
			d.write("lastObject", getPath().getLastObject());
			d.writeSerializedList("followedPath", getPath().getFollowedPath());
		});
		Checkpoint checkpoint = getCheckpoint();
		if (checkpoint != null) {
			writer.writeObject("checkpoint", d -> {
				d.write("checkpointBranchId", checkpoint.getCheckpointBranchId());
				d.write("checkpointObjectId", checkpoint.getCheckpointObjectId());
				if (checkpoint.getSavedLocations() != null) {
					d.writeObject("savedLocations", dl -> {
						checkpoint.getSavedLocations().forEach((player, location) -> dl.write(player.toString(), location));
					});
				}
				if (checkpoint.getSavedSpecificLocation() != null) {
					d.write("savedSpecificLocation", checkpoint.getSavedSpecificLocation());
				}
				if (checkpoint.getSavedBranches() != null) {
					d.writeObject("savedBranches", db -> {
						checkpoint.getSavedBranches().forEach((__, branch) -> writeBranchWithId(branch, db));
					});
				}
				if (checkpoint.getSavedIndividualBranches() != null) {
					d.writeObject("savedIndividualBranches", di -> {
						checkpoint.getSavedIndividualBranches().forEach((individual, branches) -> {
							di.writeObject(individual.toString(), db -> {
								branches.forEach((__, branch) -> writeBranchWithId(branch, db));
							});
						});
					});
				}
				if (checkpoint.getSavedModelVariables() != null) {
					d.writeObject("savedModelVariables", dv -> {
						checkpoint.getSavedModelVariables().forEach((var, value) -> {
							dv.write(var, value);
						});
					});
				}
				if (checkpoint.getSavedUserVariables() != null) {
					d.writeObject("savedUserVariables", di -> {
						checkpoint.getSavedUserVariables().forEach((individual, vars) -> {
							di.writeObject(individual.toString(), dv -> {
								vars.forEach((var, value) -> {
									dv.write(var, value);
								});
							});
						});
					});
				}
			});
		}
	}

	private void writeBranchWithId(Branch branch, DataIO d) {
		d.writeObject(branch.getBranchId(), db -> {
			db.write("objectId", branch.getObjectId());
			db.write("individual", branch.getIndividual());
			if (branch.mustHideChat()) {
				db.write("hideChat", branch.mustHideChat());
			}
			if (branch.getWaitTicks() > 0) {
				db.write("waitTicks", branch.getWaitTicks());
			}
			if (branch.getTimeLimitTicks() > 0) {
				db.write("timeLimitTicks", branch.getTimeLimitTicks());
			}
			db.write("lastObjectProgression", branch.getLastObjectProgression());
			db.writeObject("divergeChoices", dc -> branch.getDivergeChoices().forEach((choiceId, state) -> dc.write(choiceId, state)));
			db.writeObject("objectProgression", dp -> {
				branch.getObjectProgression().forEach((object, prog) -> dp.write(object, prog.serializeParts()));
			});
			db.writeObject("randomPlayerCache", dc -> branch.getRandomPlayerCache().forEach((object, player) -> dc.write(object, player)));
		});
	}

}
