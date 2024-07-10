package com.guillaumevdn.questcreator.integration.bungeecord;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.messaging.ChannelNotRegisteredException;
import org.bukkit.plugin.messaging.PluginMessageListener;

import com.google.common.io.ByteArrayDataInput;
import com.google.common.io.ByteArrayDataOutput;
import com.google.common.io.ByteStreams;
import com.guillaumevdn.gcore.lib.bukkit.BukkitThread;
import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.function.ThrowableBiConsumer;
import com.guillaumevdn.gcore.lib.player.PlayerUtils;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.gcore.lib.tuple.Pair;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.data.quest.BoardQuests;
import com.guillaumevdn.questcreator.data.user.QuestHistoryElement;
import com.guillaumevdn.questcreator.data.user.UserQC;
import com.guillaumevdn.questcreator.lib.group.ElementGroup;
import com.guillaumevdn.questcreator.lib.pool.ElementPool;
import com.guillaumevdn.questcreator.lib.quest.QuestEndType;

/**
 * @author GuillaumeVDN
 */
public class BungeeHandler implements PluginMessageListener {

	private static BungeeHandler instance = null;

	public static BungeeHandler inst() {
		return instance;
	}

	public static void ifPresentDo(Consumer<BungeeHandler> consumer) {
		if (instance != null) {
			consumer.accept(instance);
		}
	}

	public BungeeHandler() {
		instance = this;
	}

	// ----- activation
	public void activate() {
		Bukkit.getMessenger().registerOutgoingPluginChannel(QuestCreator.inst(), "BungeeCord");
		Bukkit.getMessenger().registerIncomingPluginChannel(QuestCreator.inst(), "BungeeCord", this);
	}

	public void deactivate() {
		Bukkit.getMessenger().unregisterOutgoingPluginChannel(QuestCreator.inst(), "BungeeCord");
		Bukkit.getMessenger().unregisterIncomingPluginChannel(QuestCreator.inst(), "BungeeCord", this);
	}

	// ----- channels and data
	public final String CHANNEL_LEADER_RECONNECTED = "QCLeaderReconnected";
	public final String CHANNEL_CAN_LOAD_COOP_QUEST = "QCCanLoadCoopQuest";
	public final String CHANNEL_DISALLOW_LOAD_COOP_QUEST = "QCDisallowCoopQuestLoading";
	public final String CHANNEL_PLAYER_CONNECTION = "QCDisallowCoopQuestLoading";

	public final String CHANNEL_UPDATE_CACHED_USER_VARIABLE = "QCUpdateCachedUserVariable";
	public final String CHANNEL_UPDATE_CACHED_USER_LAST_PROGRESSED_QUEST = "QCUpdateCachedUserLastProgressedQuest";
	public final String CHANNEL_UPDATE_CACHED_USER_REMOVE_QUEST = "QCUpdateCachedUserRemoveQuest";
	public final String CHANNEL_UPDATE_CACHED_USER_ADD_AWAITING_END_OBJECT = "QCUpdateCachedUserAddAwaitingEndObject";
	public final String CHANNEL_UPDATE_CACHED_USER_ADD_AWAITING_POOl_REWARD = "QCUpdateCachedUserAddAwaitingPoolReward";
	public final String CHANNEL_UPDATE_CACHED_USER_ADD_AWAITING_GROUP_REWARD = "QCUpdateCachedUserAddAwaitingGroupReward";
	public final String CHANNEL_UPDATE_CACHED_USER_ADD_HISTORY_ELEMENT = "QCUpdateCachedUserAddHistoryElement";
	public final String CHANNEL_UPDATE_CACHED_USER_ADD_POOL_TOKEN = "QCUpdateCachedUserAddPoolToken";
	public final String CHANNEL_UPDATE_CACHED_USER_ADD_POOL_STREAK = "QCUpdateCachedUserAddPoolStreak";
	public final String CHANNEL_UPDATE_CACHED_USER_RESET_POOL_STREAK = "QCUpdateCachedUserResetPoolStreak";

	public Map<UUID, Set<UUID>> mightDisposeQuestsIfLeaderReconnect = new HashMap<>();
	public Set<UUID> leaderReconnectedHere = new HashSet<>();
	public Set<UUID> awaitCoopQuestConfirmation = new HashSet<>();
	public Map<String, Pair<Runnable, Runnable>> makeSureIsOffline = new HashMap<>();

	// ----- receive
	@Override
	public void onPluginMessageReceived(String channel, Player receiver, byte[] message) {
		if (!channel.equals("BungeeCord")) {
			return;
		}
		// read
		String subchannel = null;
		try {
			ByteArrayDataInput input = ByteStreams.newDataInput(message);
			String sub = input.readUTF();
			if (sub.equals("PlayerList")) {
				QuestCreator.inst().getBungeeLogger().info("Received regular/" + sub);
				if (input.readUTF().equals("ALL")) {
					for (String player : input.readUTF().split(", ")) {
						Pair<Runnable, Runnable> pair = makeSureIsOffline.remove(player);
						if (pair != null) {
							pair.getB().run();
						}
						return;
					}
					makeSureIsOffline.values().forEach(pair -> pair.getA().run());
					makeSureIsOffline.clear();
				}
			} else if (sub.equals("Forward")) {
				subchannel = input.readUTF();
				short messageLength = input.readShort();
				byte[] messageBytes = new byte[messageLength];
				input.readFully(messageBytes);
				DataInputStream in = new DataInputStream(new ByteArrayInputStream(messageBytes));
				List<String> receivedLog = new ArrayList<>();
				// leader reconnected : dispose quests here
				if (subchannel.equals(CHANNEL_LEADER_RECONNECTED)) {
					UUID leaderUUID = new UUID(in.readLong(), in.readLong());
					Set<UUID> toDispose = mightDisposeQuestsIfLeaderReconnect.remove(leaderUUID);
					if (toDispose != null) {
						BoardQuests.inst().disposeCacheElements(BukkitThread.ASYNC, toDispose, null); // this will pause quests and save them
					}
					// log received
					receivedLog.add(leaderUUID.toString());
				}
				// want confirmation that there's no other instance of the coop quest
				else if (subchannel.equals(CHANNEL_CAN_LOAD_COOP_QUEST)) {
					UUID questUUID = new UUID(in.readLong(), in.readLong());
					if (BoardQuests.inst().getCachedValue(questUUID) != null) { // there's an instance here (either leader or another coop player)
						sendForward(CHANNEL_DISALLOW_LOAD_COOP_QUEST, (writer, log) -> {
							writer.writeLong(questUUID.getMostSignificantBits());
							writer.writeLong(questUUID.getLeastSignificantBits());
							log.add(questUUID.toString());
						});
					}
					// log received
					receivedLog.add(questUUID.toString());
				}
				// our request to load a coop quest got denied because there's another instance of the quest somewhere (either leader or
				// another coop player)
				else if (subchannel.equals(CHANNEL_DISALLOW_LOAD_COOP_QUEST)) {
					UUID questUUID = new UUID(in.readLong(), in.readLong());
					if (awaitCoopQuestConfirmation.remove(questUUID)) {
						BoardQuests.inst().removeElementsFromCache(CollectionUtils.asSet(questUUID));
					}
					// log received
					receivedLog.add(questUUID.toString());
				}
				// update cached user
				else if (subchannel.equals(CHANNEL_UPDATE_CACHED_USER_VARIABLE)) {
					UUID userUUID = new UUID(in.readLong(), in.readLong());
					String variable = in.readUTF();
					String value = in.readUTF();
					UserQC.forCached(userUUID, user -> {
						user.setVariable(variable, value);
					});
					// log received
					receivedLog.add(userUUID.toString());
					receivedLog.add(variable);
					receivedLog.add(value);
				} else if (subchannel.equals(CHANNEL_UPDATE_CACHED_USER_LAST_PROGRESSED_QUEST)) {
					UUID userUUID = new UUID(in.readLong(), in.readLong());
					UUID questUUID = new UUID(in.readLong(), in.readLong());
					UserQC.forCached(userUUID, user -> {
						user.setLastProgressedQuest(questUUID);
					});
					// log received
					receivedLog.add(userUUID.toString());
					receivedLog.add(questUUID.toString());
				} else if (subchannel.equals(CHANNEL_UPDATE_CACHED_USER_REMOVE_QUEST)) {
					UUID userUUID = new UUID(in.readLong(), in.readLong());
					String modelId = in.readUTF();
					UserQC.forCached(userUUID, user -> {
						user.removeActiveQuest(modelId);
					});
					// log received
					receivedLog.add(userUUID.toString());
					receivedLog.add(modelId);
				} else if (subchannel.equals(CHANNEL_UPDATE_CACHED_USER_ADD_AWAITING_END_OBJECT)) {
					UUID userUUID = new UUID(in.readLong(), in.readLong());
					String modelId = in.readUTF();
					QuestEndType endType = QuestEndType.valueOf(in.readUTF());
					long ended = in.readLong();
					UserQC.forCached(userUUID, user -> {
						user.addAwaitingEndObject(modelId, endType, ended);
					});
					// log received
					receivedLog.add(userUUID.toString());
					receivedLog.add(modelId);
					receivedLog.add(endType.toString());
					receivedLog.add("" + ended);
				} else if (subchannel.equals(CHANNEL_UPDATE_CACHED_USER_ADD_AWAITING_POOl_REWARD)) {
					UUID userUUID = new UUID(in.readLong(), in.readLong());
					ElementPool pool = ConfigQC.pools.getElement(in.readUTF()).orNull();
					int streak = in.readInt();
					if (pool != null) {
						UserQC.forCached(userUUID, user -> {
							user.addAwaitingPoolReward(pool, streak);
						});
					}
					// log received
					receivedLog.add(userUUID.toString());
					receivedLog.add(pool == null ? "null" : pool.getId());
					receivedLog.add("" + streak);
				} else if (subchannel.equals(CHANNEL_UPDATE_CACHED_USER_ADD_AWAITING_GROUP_REWARD)) {
					UUID userUUID = new UUID(in.readLong(), in.readLong());
					ElementGroup group = ConfigQC.groups.getElement(in.readUTF()).orNull();
					if (group != null) {
						UserQC.forCached(userUUID, user -> {
							user.addAwaitingGroupReward(group);
						});
					}
					// log received
					receivedLog.add(userUUID.toString());
					receivedLog.add(group == null ? "null" : group.getId());
				} else if (subchannel.equals(CHANNEL_UPDATE_CACHED_USER_ADD_HISTORY_ELEMENT)) {
					UUID userUUID = new UUID(in.readLong(), in.readLong());
					String elementJson = in.readUTF();
					QuestHistoryElement element = QuestCreator.inst().getGson().fromJson(elementJson, QuestHistoryElement.class);
					UserQC.forCached(userUUID, user -> {
						user.getQuestHistory().addElement(user, element);
					});
					// log received
					receivedLog.add(userUUID.toString());
					receivedLog.add(elementJson);
				} else if (subchannel.equals(CHANNEL_UPDATE_CACHED_USER_ADD_POOL_TOKEN)) {
					UUID userUUID = new UUID(in.readLong(), in.readLong());
					String modelId = in.readUTF();
					UserQC.forCached(userUUID, user -> {
						user.getQuestPools().alterActualTokens(user, modelId, 1);
					});
					// log received
					receivedLog.add(userUUID.toString());
					receivedLog.add(modelId);
				} else if (subchannel.equals(CHANNEL_UPDATE_CACHED_USER_ADD_POOL_STREAK)) {
					UUID userUUID = new UUID(in.readLong(), in.readLong());
					ElementPool pool = ConfigQC.pools.getElement(in.readUTF()).orNull();
					if (pool != null) {
						UserQC.forCached(userUUID, user -> {
							user.getQuestPools().alterStreak(user, pool, 1);
						});
					}
					// log received
					receivedLog.add(userUUID.toString());
					receivedLog.add(pool == null ? "null" : pool.getId());
				} else if (subchannel.equals(CHANNEL_UPDATE_CACHED_USER_RESET_POOL_STREAK)) {
					UUID userUUID = new UUID(in.readLong(), in.readLong());
					ElementPool pool = ConfigQC.pools.getElement(in.readUTF()).orNull();
					if (pool != null) {
						UserQC.forCached(userUUID, user -> {
							user.getQuestPools().setStreak(user, pool, 0);
						});
					}
					// log received
					receivedLog.add(userUUID.toString());
					receivedLog.add(pool == null ? "null" : pool.getId());
				} else {
					QuestCreator.inst().getBungeeLogger().info("Received unknown Forward/" + subchannel);
					return;
				}
				// log
				QuestCreator.inst().getBungeeLogger().info("Received Forward/" + subchannel + ", params " + StringUtils.toTextString(", ", receivedLog));
			}
		} catch (Throwable exception) {
			QuestCreator.inst().getMainLogger().error("Couldn't read bungee message from channel " + subchannel, exception);
		}
	}

	// ----- send
	public void sendRegular(ThrowableBiConsumer<ByteArrayDataOutput, List<String>> writer) {
		PlayerUtils.getOnline().stream().findAny().ifPresent(sender -> {
			try {
				ByteArrayDataOutput output = ByteStreams.newDataOutput();
				List<String> log = new ArrayList<>();
				writer.accept(output, log);
				sender.sendPluginMessage(QuestCreator.inst(), "BungeeCord", output.toByteArray());
				// log
				QuestCreator.inst().getBungeeLogger().info("Sending regular, params " + StringUtils.toTextString(", ", log));
			} catch (Throwable exception) {
				QuestCreator.inst().getMainLogger().error("Couldn't send bungee message", exception);
			}
		});
	}

	public void sendForward(String subchannel, ThrowableBiConsumer<DataOutputStream, List<String>> writer) {
		PlayerUtils.getOnlineStream().findAny().ifPresent(sender -> {
			try {
				ByteArrayDataOutput output = ByteStreams.newDataOutput();
				output.writeUTF("Forward");
				output.writeUTF("ONLINE"); // send it to all online servers
				output.writeUTF(subchannel);
				ByteArrayOutputStream out = new ByteArrayOutputStream();
				List<String> log = new ArrayList<>();
				writer.accept(new DataOutputStream(out), log);
				byte[] messageBytes = out.toByteArray();
				output.writeShort(messageBytes.length);
				output.write(messageBytes);
				byte[] msg = output.toByteArray();
				try {
					sender.sendPluginMessage(QuestCreator.inst(), "BungeeCord", msg);
					QuestCreator.inst().getBungeeLogger().info("Sending Forward/ONLINE/" + subchannel + ", params " + StringUtils.toTextString(", ", log));
				} catch (ChannelNotRegisteredException ignored) {
					// try again once, otherwise rethrow ; seems to happen for some reason, maybe after reload, not sure ? #1248
					deactivate();
					activate();
					sender.sendPluginMessage(QuestCreator.inst(), "BungeeCord", msg);
					QuestCreator.inst().getBungeeLogger().info("Sending Forward/ONLINE/" + subchannel + ", params " + StringUtils.toTextString(", ", log));

				}
			} catch (Throwable exception) {
				QuestCreator.inst().getMainLogger().error("Couldn't send bungee message in channel " + subchannel, exception);
			}
		});
	}

	public void makeSurePlayerIsOffline(String playerName, Runnable ifOffline, Runnable ifOnline) {
		makeSureIsOffline.put(playerName, Pair.of(ifOffline, ifOnline));
		sendRegular((out, log) -> {
			out.writeUTF("PlayerList");
			out.writeUTF("ALL");
			// log
			log.add("PlayerList");
			log.add("ALL");
		});
	}

	public void sendUpdateCachedUserVariable(UUID userUUID, String variable, String value) {
		sendForward(CHANNEL_UPDATE_CACHED_USER_VARIABLE, (writer, log) -> {
			writer.writeLong(userUUID.getMostSignificantBits());
			writer.writeLong(userUUID.getLeastSignificantBits());
			writer.writeUTF(variable);
			writer.writeUTF(value);
			// log
			log.add(userUUID.toString());
			log.add(variable);
			log.add(value);
		});
	}

	public void sendUpdateCachedUserLastProgressedQuest(UUID userUUID, UUID lastProgressedQuest) {
		sendForward(CHANNEL_UPDATE_CACHED_USER_LAST_PROGRESSED_QUEST, (writer, log) -> {
			writer.writeLong(userUUID.getMostSignificantBits());
			writer.writeLong(userUUID.getLeastSignificantBits());
			writer.writeLong(lastProgressedQuest.getMostSignificantBits());
			writer.writeLong(lastProgressedQuest.getLeastSignificantBits());
			// log
			log.add(userUUID.toString());
			log.add(lastProgressedQuest.toString());
		});
	}

	public void sendUpdateCachedUserRemoveQuest(UUID userUUID, String modelId) {
		sendForward(CHANNEL_UPDATE_CACHED_USER_REMOVE_QUEST, (writer, log) -> {
			writer.writeLong(userUUID.getMostSignificantBits());
			writer.writeLong(userUUID.getLeastSignificantBits());
			writer.writeUTF(modelId);
			// log
			log.add(userUUID.toString());
			log.add(modelId);
		});
	}

	public void sendUpdateCachedUserAddAwaitingEndObject(UUID userUUID, String modelId, QuestEndType endType, long ended) {
		sendForward(CHANNEL_UPDATE_CACHED_USER_ADD_AWAITING_END_OBJECT, (writer, log) -> {
			writer.writeLong(userUUID.getMostSignificantBits());
			writer.writeLong(userUUID.getLeastSignificantBits());
			writer.writeUTF(modelId);
			writer.writeUTF(endType.name());
			writer.writeLong(ended);
			// log
			log.add(userUUID.toString());
			log.add(modelId);
			log.add(endType.name());
			log.add("" + ended);
		});
	}

	public void sendUpdateCachedUserAddAwaitingPoolReward(UUID userUUID, String poolId, int streak) {
		sendForward(CHANNEL_UPDATE_CACHED_USER_ADD_AWAITING_POOl_REWARD, (writer, log) -> {
			writer.writeLong(userUUID.getMostSignificantBits());
			writer.writeLong(userUUID.getLeastSignificantBits());
			writer.writeUTF(poolId);
			writer.writeInt(streak);
			// log
			log.add(userUUID.toString());
			log.add(poolId);
			log.add("" + streak);
		});
	}

	public void sendUpdateCachedUserAddAwaitingGroupReward(UUID userUUID, String groupId) {
		sendForward(CHANNEL_UPDATE_CACHED_USER_ADD_AWAITING_GROUP_REWARD, (writer, log) -> {
			writer.writeLong(userUUID.getMostSignificantBits());
			writer.writeLong(userUUID.getLeastSignificantBits());
			writer.writeUTF(groupId);
			// log
			log.add(userUUID.toString());
			log.add(groupId);
		});
	}

	public void sendUpdateCachedUserAddHistoryElement(UUID userUUID, QuestHistoryElement element) {
		sendForward(CHANNEL_UPDATE_CACHED_USER_ADD_HISTORY_ELEMENT, (writer, log) -> {
			writer.writeLong(userUUID.getMostSignificantBits());
			writer.writeLong(userUUID.getLeastSignificantBits());
			writer.writeUTF(QuestCreator.inst().getGson().toJson(element));
			// log
			log.add(userUUID.toString());
			log.add(QuestCreator.inst().getGson().toJson(element));
		});
	}

	public void sendUpdateCachedUserAddPoolToken(UUID userUUID, String modelId) {
		sendForward(CHANNEL_UPDATE_CACHED_USER_ADD_POOL_TOKEN, (writer, log) -> {
			writer.writeLong(userUUID.getMostSignificantBits());
			writer.writeLong(userUUID.getLeastSignificantBits());
			writer.writeUTF(modelId);
			// log
			log.add(userUUID.toString());
			log.add(modelId);
		});
	}

	public void sendUpdateCachedUserAddPoolStreak(UUID userUUID, String poolId) {
		sendForward(CHANNEL_UPDATE_CACHED_USER_ADD_POOL_STREAK, (writer, log) -> {
			writer.writeLong(userUUID.getMostSignificantBits());
			writer.writeLong(userUUID.getLeastSignificantBits());
			writer.writeUTF(poolId);
			// log
			log.add(userUUID.toString());
			log.add(poolId);
		});
	}

	public void sendUpdateCachedUserResetPoolStreak(UUID userUUID, String poolId) {
		sendForward(CHANNEL_UPDATE_CACHED_USER_RESET_POOL_STREAK, (writer, log) -> {
			writer.writeLong(userUUID.getMostSignificantBits());
			writer.writeLong(userUUID.getLeastSignificantBits());
			writer.writeUTF(poolId);
			// log
			log.add(userUUID.toString());
			log.add(poolId);
		});
	}

}
