package com.guillaumevdn.questcreator.util;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.util.Pair;
import com.guillaumevdn.gcore.libs.com.google.gson.TypeAdapter;
import com.guillaumevdn.gcore.libs.com.google.gson.stream.JsonReader;
import com.guillaumevdn.gcore.libs.com.google.gson.stream.JsonToken;
import com.guillaumevdn.gcore.libs.com.google.gson.stream.JsonWriter;
import com.guillaumevdn.questcreator.module.ForbiddenActionType;
import com.guillaumevdn.questcreator.module.Goto;
import com.guillaumevdn.questcreator.module.QuestState;
import com.guillaumevdn.questcreator.module.QuestUserRole;
import com.guillaumevdn.questcreator.module.StartCause;
import com.guillaumevdn.questcreator.module.StopCause;
import com.guillaumevdn.questcreator.module.quest.ActiveBranch;
import com.guillaumevdn.questcreator.module.quest.ActiveBranchObject;
import com.guillaumevdn.questcreator.module.quest.ActiveBranchObject.Type;
import com.guillaumevdn.questcreator.module.quest.ObjectProgression;
import com.guillaumevdn.questcreator.module.quest.Quest.QuestJsonData;

public class AdapterQuestJsonData extends TypeAdapter<QuestJsonData> {

	@Override
	public QuestJsonData read(JsonReader reader) throws IOException {
		if (reader.peek().equals(JsonToken.NULL)) {
			reader.nextNull();
			return null;
		}
		UUID uuid = null;
		String modelId = null;
		QuestState state = null;
		Long started = null, lastUpdate = null, ended = null, pauseTime = null;
		StartCause startCause = null;
		StopCause stopCause = null;
		Map<UserInfo, QuestUserRole> users = null;
		Map<String, ActiveBranch> currentBranches = null;
		Map<UserInfo, Map<String, ActiveBranch>> currentIndividualBranches = null;
		List<FollowedObjectData> followedPath = null;
		Pair<String, String> lastPlayerObject = null;
		Boolean cameraMode = null;
		List<String> items = null;
		List<UUID> mobs = null;
		// begin
		reader.beginObject();
		// read keys
		while (reader.hasNext()) {
			String name = reader.nextName();
			// basic
			if (name.equalsIgnoreCase("uuid")) {
				uuid = UUID.fromString(reader.nextString());
			} else if (name.equalsIgnoreCase("modelId")) {
				modelId = reader.nextString();
			} else if (name.equalsIgnoreCase("state")) {
				state = QuestState.valueOf(reader.nextString());
			} else if (name.equalsIgnoreCase("started")) {
				started = reader.nextLong();
			} else if (name.equalsIgnoreCase("lastUpdate")) {
				lastUpdate = reader.nextLong();
			} else if (name.equalsIgnoreCase("ended")) {
				ended = reader.nextLong();
			} else if (name.equalsIgnoreCase("pauseTime")) {
				pauseTime = reader.nextLong();
			} else if (name.equalsIgnoreCase("startCause")) {
				startCause = StartCause.valueOf(reader.nextString());
			} else if (name.equalsIgnoreCase("stopCause")) {
				stopCause = StopCause.valueOf(reader.nextString());
			} else if (name.equalsIgnoreCase("cameraMode")) {
				cameraMode = reader.nextBoolean();
			} else if (name.equalsIgnoreCase("lastPlayerObject")) {
				// old
				if (reader.peek().equals(JsonToken.BEGIN_OBJECT)) {
					reader.beginObject();
					// maybe there's nothing here, just an empty object ? issue #339 https://gitlab.com/GuillaumeVDN/questcreator/issues/339
					if (reader.peek().equals(JsonToken.END_OBJECT)) {
						reader.endObject();
					}
					// has an actual value, decode it
					else {
						reader.nextName();
						String a = reader.nextString();
						reader.nextName();
						lastPlayerObject = new Pair<>(a, reader.nextString());
						reader.endObject();
					}
				}
				// new
				else {
					String[] split = reader.nextString().split(",");
					lastPlayerObject = new Pair<>(split[0], split[1]);
				}
			} else if (name.equalsIgnoreCase("followedPath")) {
				followedPath = new ArrayList<>();
				reader.beginArray();
				while (reader.hasNext()) {
					String[] split = reader.nextString().split(",");
					followedPath.add(new FollowedObjectData(split[0].equalsIgnoreCase("null") ? null : split[0], split[1].equalsIgnoreCase("null") ? null : split[1], split[2].equalsIgnoreCase("null") ? null : split[2], Long.valueOf(split[3])));
				}
				reader.endArray();
			} else if (name.equalsIgnoreCase("items")) {
				items = new ArrayList<>();
				reader.beginArray();
				while (reader.hasNext()) {
					items.add(reader.nextString());
				}
				reader.endArray();
			} else if (name.equalsIgnoreCase("mobs")) {
				mobs = new ArrayList<>();
				reader.beginArray();
				while (reader.hasNext()) {
					mobs.add(UUID.fromString(reader.nextString()));
				}
				reader.endArray();
			} else if (name.equalsIgnoreCase("users")) {
				users = new HashMap<>();
				reader.beginObject();
				while (reader.hasNext()) {
					users.put(UserInfo.fromString(reader.nextName()), QuestUserRole.valueOf(reader.nextString()));
				}
				reader.endObject();
			} else if (name.equalsIgnoreCase("currentBranches")) {
				currentBranches = new HashMap<>();
				reader.beginObject();
				while (reader.hasNext()) {
					ActiveBranch branch = readActiveBranch(reader, uuid);
					currentBranches.put(branch.getBranchId(), branch);
				}
				reader.endObject();
			} else if (name.equalsIgnoreCase("currentIndividualBranches")) {
				currentIndividualBranches = new HashMap<>();
				reader.beginObject();
				while (reader.hasNext()) {
					UserInfo user = UserInfo.fromString(reader.nextName());
					Map<String, ActiveBranch> userBranches = new HashMap<>();
					currentIndividualBranches.put(user, userBranches);
					reader.beginObject();
					while (reader.hasNext()) {
						ActiveBranch branch = readActiveBranch(reader, uuid);
						userBranches.put(branch.getBranchId(), branch);
					}
					reader.endObject();
				}
				reader.endObject();
			}
		}
		// end
		reader.endObject();
		// done
		return new QuestJsonData(uuid, modelId, state, started, lastUpdate, ended, pauseTime, startCause, stopCause, users, currentBranches, currentIndividualBranches, followedPath, lastPlayerObject, cameraMode, items, mobs);
	}

	private ActiveBranch readActiveBranch(JsonReader reader, UUID uuid) throws IOException {
		UUID questUUID = null;
		ActiveBranchObject activeObject = null;
		String latestCheckpointId = null;
		UserInfo individual = null;
		String branchId = reader.nextName();
		// begin
		reader.beginObject();
		// read keys
		while (reader.hasNext()) {
			String branchName = reader.nextName();
			// old
			if (branchName.equalsIgnoreCase("questUUID")) {
				questUUID = UUID.fromString(reader.nextString());
			} else if (branchName.equalsIgnoreCase("branchId")) {
				reader.nextString();// consume and skip
			} else if (branchName.equalsIgnoreCase("forIndividual")) {
				reader.nextString();// consume and skip
			} else if (branchName.equalsIgnoreCase("ended")) {
				reader.nextBoolean();// consume and skip
			}
			// new
			else if (branchName.equalsIgnoreCase("latestCheckpointId")) {
				latestCheckpointId = reader.nextString();
			} else if (branchName.equalsIgnoreCase("individual")) {
				individual = UserInfo.fromString(reader.nextString());
			} else if (branchName.equalsIgnoreCase("activeObject")) {
				String objectId = null;
				Type type = null;
				List<String> objectsIds = null;
				boolean groupExecutionOrder = false;
				int groupRequiredObjects = 1;
				Integer waitingTime = null;
				Integer timeLimit = null;
				Goto customGoto = null;
				Boolean conditionsTaken = false;
				Boolean hideChat = false;
				List<ForbiddenActionType> forbidden = null;
				Map<String, ObjectProgression> objectProgression = null;
				// begin
				reader.beginObject();
				// read keys
				while (reader.hasNext()) {
					String activeName = reader.nextName();
					if (activeName.equalsIgnoreCase("objectId")) {
						objectId = reader.nextString();
					} else if (activeName.equalsIgnoreCase("type")) {
						type = Type.valueOf(reader.nextString());
					} else if (activeName.equalsIgnoreCase("groupExecutionOrder")) {
						groupExecutionOrder = reader.nextBoolean();
					} else if (activeName.equalsIgnoreCase("groupRequiredObjects")) {
						groupRequiredObjects = reader.nextInt();
					} else if (activeName.equalsIgnoreCase("waitingTime")) {
						waitingTime = reader.nextInt();
					} else if (activeName.equalsIgnoreCase("groupExecutionOrder")) {
						groupExecutionOrder = reader.nextBoolean();
					} else if (activeName.equalsIgnoreCase("timeLimit")) {
						timeLimit = reader.nextInt();
					} else if (activeName.equalsIgnoreCase("customGoto")) {
						customGoto = Goto.unserialize(reader.nextString());
					} else if (activeName.equalsIgnoreCase("conditionsTaken")) {
						conditionsTaken = reader.nextBoolean();
					} else if (activeName.equalsIgnoreCase("hideChat")) {
						hideChat = reader.nextBoolean();
					} else if (activeName.equalsIgnoreCase("objectsIds")) {
						objectsIds = new ArrayList<>();
						reader.beginArray();
						while (reader.hasNext()) {
							objectsIds.add(reader.nextString());
						}
						reader.endArray();
					} else if (activeName.equalsIgnoreCase("forbidden")) {
						forbidden = new ArrayList<>();
						reader.beginArray();
						while (reader.hasNext()) {
							forbidden.add(ForbiddenActionType.valueOf(reader.nextString()));
						}
						reader.endArray();
					} else if (activeName.equalsIgnoreCase("objectProgression")) {
						objectProgression = new HashMap<>();
						reader.beginObject();
						while (reader.hasNext()) {
							String objectProgressId = reader.nextName();
							String[] split = reader.nextString().split(",");
							UUID objectUUID = split.length == 3 ? UUID.fromString(split[0]) : null;
							objectProgression.put(objectProgressId, new ObjectProgression(objectUUID != null ? objectUUID : uuid, Double.parseDouble(split.length == 3 ? split[1] : split[0]), Double.parseDouble(split.length == 3 ? split[2] : split[1])));
						}
						reader.endObject();
					}
				}
				// end
				reader.endObject();
				// active 
				activeObject = new ActiveBranchObject(objectId, type, objectsIds, groupExecutionOrder, groupRequiredObjects);
				if (waitingTime != null) activeObject.setWaitingTime(waitingTime);
				if (timeLimit != null) activeObject.setTimeLimit(timeLimit);
				if (customGoto != null) activeObject.setCustomGoto(customGoto);
				if (conditionsTaken != null) activeObject.setConditionsTaken(conditionsTaken);
				if (hideChat != null) activeObject.setHideChat(hideChat);
				if (forbidden != null) activeObject.getForbidden().addAll(forbidden);
				if (objectProgression != null) activeObject.getObjectProgression().putAll(objectProgression);
			}
		}
		// end
		reader.endObject();
		// active branch
		ActiveBranch branch = new ActiveBranch(questUUID != null ? questUUID : uuid, branchId, individual);
		branch.setLatestCheckpointId(latestCheckpointId);
		branch.setActiveObject(activeObject);
		return branch;
	}

	@Override
	public void write(JsonWriter writer, QuestJsonData object) throws IOException {
		if (object == null) {
			writer.nullValue();
			return;
		}
		// begin
		writer.beginObject();
		// fields
		writer.name("uuid").value(object.uuid.toString());
		writer.name("modelId").value(object.modelId);
		writer.name("state").value(object.state.name());
		if (object.started != null && object.started > 0L) writer.name("started").value(object.started);
		if (object.lastUpdate != null && object.lastUpdate > 0L) writer.name("lastUpdate").value(object.lastUpdate);
		if (object.ended != null && object.ended > 0L) writer.name("ended").value(object.ended);
		if (object.pauseTime != null && object.pauseTime > 0L) writer.name("pauseTime").value(object.pauseTime);
		if (object.startCause != null) writer.name("startCause").value(object.startCause.name());
		if (object.stopCause != null) writer.name("stopCause").value(object.stopCause.name());
		if (object.cameraMode) writer.name("cameraMode").value(object.cameraMode);
		if (object.lastPlayerObject != null) writer.name("lastPlayerObject").value(object.lastPlayerObject.getA() + "," + object.lastPlayerObject.getB());
		// followedPath
		if (!object.followedPath.isEmpty()) {
			writer.name("followedPath").beginArray();
			for (FollowedObjectData followed : object.followedPath) {
				writer.value(followed.getBranchId() + "," + followed.getObjectId() + "," + String.valueOf(followed.getAdditionalValue()) + "," + String.valueOf(followed.getWhen()));
			}
			writer.endArray();
		}
		// items
		if (!object.items.isEmpty()) {
			writer.name("items").beginArray();
			for (String string : object.items) {
				writer.value(string);
			}
			writer.endArray();
		}
		// mobs
		if (!object.mobs.isEmpty()) {
			writer.name("mobs").beginArray();
			for (UUID mob : object.mobs) {
				writer.value(mob.toString());
			}
			writer.endArray();
		}
		// users
		writer.name("users").beginObject();
		for (UserInfo user : object.users.keySet()) {
			writer.name(user.toString()).value(object.users.get(user).name());
		}
		writer.endObject();
		// current branches
		if (!object.currentBranches.isEmpty()) {
			writer.name("currentBranches").beginObject();
			for (ActiveBranch branch : object.currentBranches.values()) {
				writeActiveBranch(writer, branch);
			}
			writer.endObject();
		}
		// current individual branches
		if (!object.currentIndividualBranches.isEmpty()) {
			writer.name("currentIndividualBranches").beginObject();
			for (UserInfo user : object.currentIndividualBranches.keySet()) {
				writer.name(user.toString()).beginObject();
				for (ActiveBranch branch : object.currentIndividualBranches.get(user).values()) {
					writeActiveBranch(writer, branch);
				}
				writer.endObject();
			}
			writer.endObject();
		}
		// done
		writer.endObject();
	}

	private void writeActiveBranch(JsonWriter writer, ActiveBranch branch) throws IOException {
		// begin branch
		writer.name(branch.getBranchId()).beginObject();
		if (branch.getLatestCheckpointId() != null) writer.name("latestCheckpointId").value(branch.getLatestCheckpointId());
		if (branch.getIndividual() != null) writer.name("individual").name(branch.getIndividual().toString());
		// active object
		writer.name("activeObject").beginObject();
		writer.name("objectId").value(branch.getActiveObject().getObjectId());
		writer.name("type").value(branch.getActiveObject().getType().name());
		if (branch.getActiveObject().isGroupExecutionOrder()) writer.name("groupExecutionOrder").value(branch.getActiveObject().isGroupExecutionOrder());
		if (branch.getActiveObject().getGroupRequiredObjects() != 1) writer.name("groupRequiredObjects").value(branch.getActiveObject().getGroupRequiredObjects());
		if (branch.getActiveObject().getWaitingTime() != -1) writer.name("waitingTime").value(branch.getActiveObject().getWaitingTime());
		if (branch.getActiveObject().getTimeLimit() != -1) writer.name("timeLimit").value(branch.getActiveObject().getTimeLimit());
		if (branch.getActiveObject().getCustomGoto() != null) writer.name("customGoto").value(branch.getActiveObject().getCustomGoto().serialize());
		if (branch.getActiveObject().isConditionsTaken()) writer.name("conditionsTaken").value(branch.getActiveObject().isConditionsTaken());
		if (branch.getActiveObject().isHideChat()) writer.name("hideChat").value(branch.getActiveObject().isHideChat());
		// objects ids
		writer.name("objectsIds").beginArray();
		for (String objectId : branch.getActiveObject().getObjectsIds()) {
			writer.value(objectId);
		}
		writer.endArray();
		// forbidden
		if (!branch.getActiveObject().getForbidden().isEmpty()) {
			writer.name("forbidden").beginArray();
			for (ForbiddenActionType forbidden : branch.getActiveObject().getForbidden()) {
				writer.value(forbidden.name());
			}
			writer.endArray();
		}
		// object progression
		writer.name("objectProgression").beginObject();
		for (String objectId : branch.getActiveObject().getObjectProgression().keySet()) {
			ObjectProgression progress = branch.getActiveObject().getObjectProgression().get(objectId);
			writer.name(objectId).value(progress.getCurrent() + "," + progress.getGoal());
		}
		writer.endObject();
		// done with active object
		writer.endObject();
		// done with branch
		writer.endObject();
	}

}
