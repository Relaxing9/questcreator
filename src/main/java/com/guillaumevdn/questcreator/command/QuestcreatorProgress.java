package com.guillaumevdn.questcreator.command;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;

import com.guillaumevdn.gcore.lib.command.CommandCall;
import com.guillaumevdn.gcore.lib.object.NeedType;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.PermissionQC;
import com.guillaumevdn.questcreator.TextQC;
import com.guillaumevdn.questcreator.data.user.UserQC;
import com.guillaumevdn.questcreator.lib.command.ArgumentModel;
import com.guillaumevdn.questcreator.lib.model.ElementModel;
import com.guillaumevdn.questcreator.lib.quest.Quest;
import com.guillaumevdn.questcreator.lib.quest.QuestUserRole;

/**
 * @author GuillaumeVDN
 */
public final class QuestcreatorProgress extends AbstractUserManipulationCommand {

    private ArgumentModel argumentModel = addArgument(new ArgumentModel(NeedType.OPTIONAL, false, null, TextQC.commandParameterUsageModel));

    public QuestcreatorProgress() {
        super(PermissionQC.inst().questcreatorCommandProgress, PermissionQC.inst().questcreatorCommandProgressOthers,
                TextQC.commandDescriptionQuestcreatorProgress, ConfigQC.commandsAliasesProgress, true);
    }

    @Override
    protected void perform(CommandCall call, OfflinePlayer target, UserQC user) {
        ElementModel model = argumentModel.get(call);
        if (user.getActiveQuests().isEmpty()) {
            TextQC.messageCommandQuestcreatorProgressEmpty.send(call);
        } else if (model != null) {
            Quest quest = user.getCachedActiveQuest(model.getId());
            if (quest == null) {
                TextQC.messageCommandQuestcreatorProgressEmpty.send(call);
            } else {
                send(call, quest);
            }
        } else {
            user.forEachCachedActiveQuest(quest -> send(call, quest));
        }
    }

    private static void send(CommandCall call, Quest quest) {
        TextQC.messageCommandQuestcreatorProgressOnlineElement.replace("{id}", () -> quest.getModelId())
                .replace("{name}", () -> quest.getModel().getDisplayName().parse(quest))
                .replace("{leader}", () -> Bukkit.getOfflinePlayer(quest.getLeader()).getName())
                .replace("{coop}",
                        () -> StringUtils.toTextString(", ",
                                quest.getPlayers(QuestUserRole.COOP).stream().map(uuid -> Bukkit.getOfflinePlayer(uuid).getName())
                                        .collect(Collectors.toList())))
                .replace("{start_cause}", () -> quest.getStartCause()).replace("{uptime}", () -> StringUtils.formatDurationMillis(quest.getUptime()))
                .replace("{path}",
                        () -> StringUtils.toTextString(", ",
                                (Iterable) quest.getPath().getFollowedPath().streamResult(s -> s.map(elem -> elem.toString()).collect(Collectors.toList()))))
                .replace("{checkpoint}", () -> quest.getCheckpoint() != null)
                .replace("{branches}", () -> quest.branchesStreamResult(s -> s.map(branch -> TextQC.messageCommandQuestcreatorProgressOnlineElementBranch
                        .replace("{branch}", () -> branch.getBranchId()).replace("{object}", () -> branch.getObjectId()).replace("{progression}", () -> {
                            List<String> prog = new ArrayList<>();
                            branch.getObjectProgression().forEach((objectId, p) -> {
                                p.iterateParts((partId, part) -> {
                                    prog.addAll(TextQC.messageCommandQuestcreatorProgressOnlineElementProgression.replace("{object}", () -> objectId)
                                            .replace("{part}", () -> partId).replace("{progression}", () -> part.getA()).replace("{goal}", () -> part.getB())
                                            .parseLines());
                                });
                            });
                            return prog;
                        }).parseLines()).flatMap(list -> list.stream()).collect(Collectors.toList())))
                .send(call);
    }

}
