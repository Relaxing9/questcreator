package com.guillaumevdn.questcreator.command;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.bukkit.OfflinePlayer;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.collection.SortedHashMap;
import com.guillaumevdn.gcore.lib.command.CommandCall;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.PermissionQC;
import com.guillaumevdn.questcreator.TextQC;
import com.guillaumevdn.questcreator.data.user.UserQC;
import com.guillaumevdn.questcreator.lib.model.ElementModel;
import com.guillaumevdn.questcreator.lib.quest.QuestEndType;

/**
 * @author GuillaumeVDN
 */
public final class QuestcreatorUser extends AbstractUserManipulationCommand {

    public QuestcreatorUser() {
        super(PermissionQC.inst().questcreatorCommandUser, null, TextQC.commandDescriptionQuestcreatorUser, ConfigQC.commandsAliasesUser, true);
    }

    @Override
    protected void perform(CommandCall call, OfflinePlayer target, UserQC user) {
        TextQC.messageCommandQuestcreatorUser.replace("{player}", () -> target.getName())
                .replace("{active_quests}",
                        () -> StringUtils.toTextString(", ",
                                (Iterable) user.cachedActiveQuestsStreamResult(str -> str.map(q -> q.getModelId()).collect(Collectors.toList()))))
                .replace("{completed_quests}", () -> {
                    Map<ElementModel, Map<QuestEndType, Integer>> counts = new HashMap<>();
                    user.getQuestHistory().iterateElements(elem -> {
                        ConfigQC.models.getElement(elem.getModelId()).ifPresentDo(model -> {
                            counts.computeIfAbsent(model, __ -> new HashMap<>()).compute(elem.getEndType(), (__, count) -> count == null ? 1 : count + 1);
                        });
                    });
                    return counts.entrySet().stream().map(entry -> TextQC.messageCommandQuestcreatorUserCompletedQuestElement
                            .replace("{quest}", () -> entry.getKey().getId())
                            .replace("{counts}",
                                    () -> StringUtils.toTextString(", ", entry.getValue().entrySet().stream().map(e -> e.getValue() + " " + e.getKey())))
                            .parseLine()).collect(Collectors.toList());
                }).replace("{pool_tokens}", () -> {
                    SortedHashMap<Integer, List<String>> counts = SortedHashMap.keySortedReverse();
                    user.getQuestPools().iterateTokens((modelId, count) -> counts.computeIfAbsent(count, () -> new ArrayList<>()).add(modelId));
                    List<String> result = CollectionUtils.asList("§r");
                    for (Integer count : counts.keySet()) {
                        result.add("- " + StringUtils.pluralizeAmountDesc("token", count) + " : " + StringUtils.toTextString(", ", counts.get(count)));
                    }
                    return result;
                }).send(call);
    }

}
