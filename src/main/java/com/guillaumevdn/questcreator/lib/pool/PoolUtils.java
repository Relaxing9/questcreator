package com.guillaumevdn.questcreator.lib.pool;

import java.time.ZonedDateTime;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.parsing.ParsingError;
import com.guillaumevdn.gcore.lib.number.NumberUtils;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.gcore.lib.time.frame.ElementTimeFrame;
import com.guillaumevdn.gcore.lib.tuple.Pair;
import com.guillaumevdn.gcore.lib.wrapper.WrapperBoolean;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.data.user.UserQC;
import com.guillaumevdn.questcreator.lib.group.ElementGroup;
import com.guillaumevdn.questcreator.lib.logging.LogType;
import com.guillaumevdn.questcreator.lib.logging.LogUtils;
import com.guillaumevdn.questcreator.lib.model.ElementModel;
import com.guillaumevdn.questcreator.lib.quest.Quest;
import com.guillaumevdn.questcreator.lib.quest.QuestEndType;
import com.guillaumevdn.questcreator.lib.quest.QuestStopCause;
import com.guillaumevdn.questcreator.lib.quest.QuestUtilsFlowStop;

/**
 * @author GuillaumeVDN
 */
public final class PoolUtils {

    public static void attemptProcessAll(Player player) {
        Replacer replacer = Replacer.justPlayer(player);
        ConfigQC.pools.values().forEach(pool -> attemptProcess(pool, player, replacer));
    }

    public static boolean attemptProcess(ElementPool pool, Player player, Replacer replacer) {
        UserQC user = UserQC.cachedOrNull(player);
        if (user == null) {
            return false;
        }

        // no frame, or already processed
        Pair<ElementTimeFrame, Pair<ZonedDateTime, ZonedDateTime>> frame = pool.getActiveTimeFrame(replacer);
        if (frame == null || user.getQuestPools().wasProcessedInFrame(pool, frame)) {
            return false;
        }

        // log invalid elements
        for (ElementPoolQuest poolQuest : pool.getQuests().values()) {
            if (!ConfigQC.models.getElement(poolQuest.getId()).isPresent()) {
                new ParsingError(pool, "found unknown quest " + poolQuest.getId()).print();
            }
        }
        for (ElementPoolQuestGroup poolGroup : pool.getQuestGroups().values()) {
            ElementGroup group = ConfigQC.groups.getElement(poolGroup.getId()).orNull();
            if (group == null) {
                new ParsingError(pool, "found unknown group " + poolGroup.getId()).print();
            }
        }

        // log
        String detailedLog = user.getQuestPools().processedInFrameLog(pool, frame);
        detailedLog += "\n" + logCurrentState("Initial state", pool, user, replacer);

        // find out if there are remaining tokens for this pool ; if yes, reset streak
        boolean hasRemainingTokens = false;
        for (ElementPoolQuest poolQuest : pool.getQuests().values()) {
            if (user.getQuestPools().getActualTokens(poolQuest.getId()) != 0) {
                hasRemainingTokens = true;
                break;
            }
        }
        if (!hasRemainingTokens) {
            main: for (ElementPoolQuestGroup poolGroup : pool.getQuestGroups().values()) {
                ElementGroup group = ConfigQC.groups.getElement(poolGroup.getId()).orNull();
                List<ElementModel> groupModels = group == null ? null : group.getQuests().parse(replacer).orEmptyList();
                if (groupModels != null) {
                    for (ElementModel groupModel : groupModels) {
                        if (user.getQuestPools().getActualTokens(groupModel.getId()) != 0) {
                            hasRemainingTokens = true;
                            break main;
                        }
                    }
                }
            }
        }
        detailedLog += "\n- Has remaining tokens : " + hasRemainingTokens;
        if (hasRemainingTokens) {
            user.getQuestPools().setStreak(user, pool, 0);
        }

        // prereset tokens, prestop and prereset quests (single)
        List<ElementPoolQuest> quests = pool.getQuests().values().stream().filter(q -> q.getProcessConditions().match(player, null, replacer, false).isValid())
                .collect(Collectors.toList());
        quests.forEach(quest -> {
            resetAndStopQuest(user, quest.getId(), quest.getPreResetTokens().parse(replacer).orElse(true), quest.getPreStop().parse(replacer).orElse(true),
                    quest.getPreResetHistory().parse(replacer).orElse(true));
        });

        // prereset tokens, prestop and prereset quests (groups)
        List<Pair<ElementPoolQuestGroup, List<ElementModel>>> groups = pool.getQuestGroups().values().stream()
                .filter(g -> g.getProcessConditions().match(player, null, replacer, false).isValid()).map(group -> {
                    ElementGroup elementGroup = ConfigQC.groups.getElement(group.getId()).orNull();
                    return elementGroup == null ? null
                            : Pair.of(group, CollectionUtils.asList(elementGroup.getQuests().parse(replacer)
                                    .orEmptyList()) /* create a copy, otherwise it'll be removed from iterator below */);
                }).filter(elem -> elem != null).collect(Collectors.toList());
        groups.forEach(group -> {
            boolean resetTokens = group.getA().getPreResetTokens().parse(replacer).orElse(true);
            boolean stop = group.getA().getPreStop().parse(replacer).orElse(true);
            boolean resetHistory = group.getA().getPreResetHistory().parse(replacer).orElse(true);
            if (resetTokens || stop || resetHistory) {
                group.getB().forEach(quest -> {
                    resetAndStopQuest(user, quest.getId(), resetTokens, stop, resetHistory);
                });
            }
        });
        detailedLog += "\n" + logCurrentState("After prestop/prereset", pool, user, replacer);

        // initialize amount
        int remainingAmount = pool.getAmount().parse(replacer).orElse(0);
        // detailedLog += "\n- remainingAmount " + remainingAmount;
        if (pool.getAmountTolerance().parse(replacer).orElse(PoolAmountTolerance.DONT_COUNT_STARTED).equals(PoolAmountTolerance.COUNT_STARTED)) {
            // remove active quests (single)
            for (Iterator<ElementPoolQuest> iterator = quests.iterator(); iterator.hasNext();) {
                if (user.getActiveQuest(iterator.next().getId()) != null) {
                    iterator.remove();
                    --remainingAmount;
                }
            }
            // detailedLog += "\n- remainingAmount after removing active quests (single) " + remainingAmount;
            // remove active quests (group), if X of the quests groups are active ; also remove the quests that are already active
            main: for (Iterator<Pair<ElementPoolQuestGroup, List<ElementModel>>> iterator = groups.iterator(); iterator.hasNext();) {
                Pair<ElementPoolQuestGroup, List<ElementModel>> next = iterator.next();
                int amount = next.getA().getAmount().parse(replacer).orElse(1);
                for (Iterator<ElementModel> modelIterator = next.getB().iterator(); modelIterator.hasNext();) {
                    if (user.getActiveQuest(modelIterator.next().getId()) != null) {
                        modelIterator.remove();
                        --remainingAmount;
                        --amount;
                        if (amount <= 0) {
                            iterator.remove();
                            break main;
                        }
                    }
                }
            }
            // detailedLog += "\n- remainingAmount after removing active quests (groups) " + remainingAmount;
        }

        // give tokens (single)
        detailedLog += "\nGiving tokens (single) :";
        PoolOrder order = pool.getOrder().parse(replacer).orElse(PoolOrder.IN_ORDER);
        // detailedLog += "\n- order " + order;
        // detailedLog += "\n\n>> GIVING TOKENS (single)";
        while (remainingAmount > 0 && !quests.isEmpty()) {
            ElementPoolQuest quest = quests.remove(order.equals(PoolOrder.IN_ORDER) ? 0 : NumberUtils.random(0, quests.size() - 1));
            // detailedLog += "\n-- lap, quest " + quest.getId() + ", remaining " + remainingAmount + ", quests : " +
            // StringUtils.toTextString(", ", quests.stream().map(ElementPoolQuest::getId));
            // reset tokens, stop and reset
            resetAndStopQuest(user, quest.getId(), quest.getSelectedResetTokens().parse(replacer).orElse(false),
                    quest.getSelectedStop().parse(replacer).orElse(false), quest.getSelectedResetHistory().parse(replacer).orElse(false));
            // detailedLog += "\n--- state after stop/reset history + tokens :\n>>>" + logCurrentState(user);
            // give tokens
            int tokens = NumberUtils.random(quest.getMinTokens().parse(replacer).orElse(1), quest.getMaxTokens().parse(replacer).orElse(1));
            detailedLog += "\n- Gave " + tokens + " to " + quest.getId();
            user.getQuestPools().alterActualTokens(user, quest.getId(), tokens);
            --remainingAmount;
        }

        // give tokens (groups)
        detailedLog += "\nGiving tokens (groups) :";
        while (remainingAmount > 0 && !groups.isEmpty()) {
            Pair<ElementPoolQuestGroup, List<ElementModel>> group = groups
                    .remove(order.equals(PoolOrder.IN_ORDER) ? 0 : NumberUtils.random(0, groups.size() - 1));
            // detailedLog += "\n-- lap, group " + group.getA().getId() + ", remaining " + remainingAmount + ", quests : " +
            // StringUtils.toTextString(", ", quests.stream().map(ElementPoolQuest::getId));
            // reset tokens, stop and reset
            boolean resetTokens = group.getA().getSelectedResetTokens().parse(replacer).orElse(false);
            boolean stop = group.getA().getSelectedStop().parse(replacer).orElse(false);
            boolean resetHistory = group.getA().getSelectedResetHistory().parse(replacer).orElse(false);
            if (resetTokens || stop || resetHistory) {
                group.getB().forEach(quest -> {
                    resetAndStopQuest(user, quest.getId(), resetTokens, stop, resetHistory);
                });
            }
            // detailedLog += "\n--- state after stop/reset history + tokens :\n>>>>>>> " + logCurrentState(user);
            // give tokens
            int groupTokens = NumberUtils.random(group.getA().getMinTokens().parse(replacer).orElse(1), group.getA().getMaxTokens().parse(replacer).orElse(1));
            int remainingGroupAmount = group.getA().getAmount().parse(replacer).orElse(1);
            // detailedLog += "\n--- groupTokens " + groupTokens + ", remainingGroupAmount " + remainingGroupAmount;
            boolean oneInGroup = false;
            while (remainingGroupAmount > 0 && !group.getB().isEmpty()) {
                ElementModel quest = group.getB().remove(order.equals(PoolOrder.IN_ORDER) ? 0 : NumberUtils.random(0, group.getB().size() - 1));
                // detailedLog += "\n---- lap quest, quest " + quest.getId() + ", remaining " + remainingGroupAmount + ", quests : " +
                // StringUtils.toTextString(", ", group.getB().stream().map(ElementModel::getId));
                detailedLog += "\n- Gave " + groupTokens + " to " + quest.getId() + " (group " + group.getA().getId() + ")";
                user.getQuestPools().alterActualTokens(user, quest.getId(), groupTokens);
                --remainingGroupAmount;
                oneInGroup = true;
            }
            if (oneInGroup) {
                --remainingAmount;
            }
            // detailedLog += "\n--- oneInGroup " + oneInGroup + ", remainingGroupAmount " + remainingGroupAmount + ",
            // remainingAmount " + remainingAmount + "\n";
        }

        // mark pool frame as processed
        user.getQuestPools().setProcessedFrame(user, pool, frame.getA());
        detailedLog += "\nLast frame is now " + user.getQuestPools().getLastProcessedFrame(pool.getId(), frame.getA().getId());

        // log
        detailedLog += "\n" + logCurrentState("Final state", pool, user, replacer);
        LogUtils.log(LogType.POOL_PROCESSED, player, pool, detailedLog);
        return true;
    }

    private static void resetAndStopQuest(UserQC user, String modelId, boolean resetTokens, boolean stop, boolean resetHistory) {
        if (stop) {
            Quest quest = user.getCachedActiveQuest(modelId);
            if (quest != null && quest.getLeader().equals(user.getUniqueId())) {
                QuestUtilsFlowStop.stopQuest(quest, QuestStopCause.POOL, QuestEndType.CANCEL, null);
            }
        }
        if (resetHistory) {
            user.getQuestHistory().removeElements(user, modelId);
        }
        if (resetTokens) { // do that AFTER everything else, we never know!
            user.getQuestPools().setActualTokens(user, modelId, 0);
        }
    }

    public static boolean mustRefundOnEndType(ElementModel model, QuestEndType endType, Replacer replacer) {
        return ConfigQC.pools.values().stream().anyMatch(pool -> {
            ElementPoolQuest poolQuest = pool.getQuests().getElement(model.getId()).orNull();
            if (poolQuest != null && poolQuest.getRefundTokensOnEndType().parse(replacer).orEmptyList().contains(endType)) {
                return true;
            }
            for (ElementPoolQuestGroup poolGroup : pool.getQuestGroups().values()) {
                ElementGroup group = ConfigQC.groups.getElement(poolGroup.getId()).orNull();
                if (group != null && group.getQuests().parse(replacer).orEmptyList().contains(model)
                        && poolGroup.getRefundTokensOnEndType().parse(replacer).orEmptyList().contains(endType)) {
                    return true;
                }
            }
            return false;
        });
    }

    public static List<ElementPool> getPoolsToAddStreakToAfterCompletion(ElementModel model, UserQC user, Replacer replacer) {
        return ConfigQC.pools.values().stream().filter(pool -> {
            boolean inPool = false;
            if (pool.getQuests().getElement(model.getId()).isPresent()) {
                for (ElementPoolQuest poolQuest : pool.getQuests().values()) {
                    if (user.getQuestPools().getActualTokens(poolQuest.getId()) != 0 || user.getActiveQuest(poolQuest.getId()) != null) {
                        return false;
                    }
                }
                inPool = true;
            }
            for (ElementPoolQuestGroup poolGroup : pool.getQuestGroups().values()) {
                ElementGroup group = ConfigQC.groups.getElement(poolGroup.getId()).orNull();
                List<ElementModel> groupModels = group == null ? null : group.getQuests().parse(replacer).orEmptyList();
                if (groupModels != null && groupModels.contains(model)) {
                    inPool = true;
                    for (ElementModel groupModel : groupModels) {
                        if (user.getQuestPools().getActualTokens(groupModel.getId()) != 0 || user.getActiveQuest(groupModel.getId()) != null) {
                            return false;
                        }
                    }
                }
            }
            return inPool;
        }).collect(Collectors.toList());
    }

    private static final String logCurrentState(String header, ElementPool pool, UserQC user, Replacer replacer) {
        StringBuilder log = new StringBuilder(StringUtils.capitalize(header) + " (related to this pool) :\n");
        log.append("\n- Tokens : ");
        WrapperBoolean wroteOneToken = WrapperBoolean.of(false);
        user.getQuestPools().iterateTokens((modelId, count) -> {
            if (pool.containsQuest(modelId, replacer)) {
                if (wroteOneToken.get())
                    log.append(", ");
                else
                    wroteOneToken.set(true);
                log.append(modelId + "=" + count);
            }
        });
        log.append("\n- Quests : " + StringUtils.toTextString(", ", (Iterable) user
                .cachedActiveQuestsStreamResult(str -> str.map(Quest::getModelId).filter(q -> pool.containsQuest(q, replacer)).collect(Collectors.toList()))));
        log.append("\n- History : " + StringUtils.toTextString(", ",
                user.getQuestHistory().getModels().stream().map(Element::getId).filter(q -> pool.containsQuest(q, replacer)).collect(Collectors.toList())));
        return log.toString();
    }

}
