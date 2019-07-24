package com.guillaumevdn.questcreator.commands;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.command.CommandArgument;
import com.guillaumevdn.gcore.lib.command.CommandCall;
import com.guillaumevdn.gcore.lib.command.Param;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.QCPerm;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.data.BranchProgression;
import com.guillaumevdn.questcreator.data.Quest;
import com.guillaumevdn.questcreator.module.gui.ActiveQuestSelectorGUI;
import com.guillaumevdn.questcreator.module.model.Branch;
import com.guillaumevdn.questcreator.module.model.Model;
import com.guillaumevdn.questcreator.module.object.QObject;

public class ArgGoto extends CommandArgument {

	private static final Param paramQuest = new Param(Utils.asList("quest", "q"), "id", null, false, false);
	private static final Param paramBranch = new Param(Utils.asList("branch", "b"), "id", null, false, false);
	private static final Param paramObject = new Param(Utils.asList("object", "o"), "id", null, false, false);
	private static final Param paramPlayer = new Param(Utils.asList("player", "p"), "name", QCPerm.QUESTCREATOR_COMMAND_QUEST_GOTO_OTHERS, false, false);
	private static final Param paramStopBranch = new Param(Utils.asList("stopbranch", "sb"), "id", null, false, false);
	private static final Param paramSilent = new Param(Utils.asList("silent", "s"), null, QCPerm.QUESTCREATOR_COMMAND_SILENT, false, false);

	public ArgGoto() {
		super(QuestCreator.inst(), Utils.asList("goto"), "go to a specific object (debug purposes)", QCPerm.QUESTCREATOR_COMMAND_QUEST_GOTO, false, paramQuest, paramBranch, paramObject, paramPlayer, paramStopBranch, paramSilent);
	}

	@Override
	protected void perform(final CommandCall call) {
		final CommandSender sender = call.getSender();
		final Player target = paramPlayer.getPlayer(call, true);
		if (target != null) {
			final boolean self = sender.getName().equalsIgnoreCase(target.getName());
			final boolean silent = paramSilent.has(call);
			// specified model
			if (paramQuest.has(call)) {
				Model model = paramQuest.get(call, QuestCreator.MODEL_PARSER);
				if (model != null) {
					// not active quest
					Quest quest = QuestCreator.inst().getData().getQuests().getElement(new UserInfo(target), model.getId());
					if (quest == null) {
						QCLocale.MSG_QUESTCREATOR_NOTACTIVEQUEST.send(sender, "{player}", target.getName(), "{quest}", model.getName(target));
						return;
					}
					// get branch
					String branchId = paramBranch.getString(call);
					if (branchId != null) {
						// get branch
						Branch branch = model.getBranch(branchId);
						if (branch == null) {
							QCLocale.MSG_QUESTCREATOR_INVALIDBRANCHPARAM.send(sender, "{parameter}", "-" + paramBranch.getAliases().get(0) + ":" + branchId);
							return;
						}
						// get object
						String objectId = paramObject.getString(call);
						if (objectId != null) {
							// invalid object
							QObject object = branch.getObject(objectId);
							if (object == null) {
								QCLocale.MSG_QUESTCREATOR_INVALIDOBJECTPARAM.send(sender, "{parameter}", "-" + paramObject.getAliases().get(0) + ":" + objectId);
								return;
							}
							// stop other branch
							if (paramStopBranch.has(call)) {
								String id = paramStopBranch.getString(call);
								if (id == null) {
									return;
								}
								BranchProgression activeBranch = quest.getCurrentBranch(id);
								if (activeBranch != null) {
									activeBranch.setEnded(true);
								}
							}
							// start branch
							BranchProgression activeBranch = quest.getCurrentBranch(branch.getId());
							if (activeBranch == null) {
								activeBranch = new BranchProgression(quest, branch);
								quest.setCurrentBranch(activeBranch);
							}
							// initialize object
							activeBranch.initializeActiveObject(object.getId());
							activeBranch.setEnded(false);
							// notify
							QCLocale.MSG_QUESTCREATOR_GOTO.send(sender, "{player}", target.getName(), "{quest}", model.getName(target), "{branch}", branch.getName(target), "{object}", object.getName(target) == null ? objectId : object.getName(target));
							if (!self && !silent) QCLocale.MSG_QUESTCREATOR_GOTOBY.send(target, "{player}", sender.getName(), "{quest}", model.getName(target), "{branch}", branch.getName(target), "{object}", object.getName(target) == null ? objectId : object.getName(target));
						}
					}
				}
			}
			// must select a quest in the GUI
			else {
				// no quests
				if (QuestCreator.inst().getData().getQuests().getElements(new UserInfo(target)).isEmpty()) {
					QCLocale.MSG_QUESTCREATOR_NOACTIVEQUEST.send(sender, "{player}", target.getName());
					return;
				}
				// open quest selector
				else {
					// if is console, send param error message
					if (!call.senderIsPlayer()) {
						paramQuest.getString(call);
						return;
					}
					// open GUI
					new ActiveQuestSelectorGUI(target, QCLocale.GUI_QUESTCREATOR_SKIPSELECTNAME.getLine("{player}", target.getName()), QuestCreator.inst().getData().getQuests().getElements(new UserInfo(target))) {
						@Override
						public void onSelect(Quest quest) {
							// get branch
							String branchId = paramBranch.getString(call);
							if (branchId != null) {
								// get branch
								Model model = quest.getModel();
								Branch branch = model.getBranch(branchId);
								if (branch == null) {
									QCLocale.MSG_QUESTCREATOR_INVALIDBRANCHPARAM.send(sender, "{parameter}", "-" + paramBranch.getAliases().get(0) + ":" + branchId);
									return;
								}
								// get object
								String objectId = paramObject.getString(call);
								if (objectId != null) {
									// invalid object
									QObject object = branch.getObject(objectId);
									if (object == null) {
										QCLocale.MSG_QUESTCREATOR_INVALIDOBJECTPARAM.send(sender, "{parameter}", "-" + paramObject.getAliases().get(0) + ":" + objectId);
										return;
									}
									// stop other branch
									if (paramStopBranch.has(call)) {
										String id = paramStopBranch.getString(call);
										if (id == null) {
											return;
										}
										BranchProgression activeBranch = quest.getCurrentBranch(id);
										if (activeBranch != null) {
											activeBranch.setEnded(true);
										}
									}
									// start branch
									BranchProgression activeBranch = quest.getCurrentBranch(branch.getId());
									if (activeBranch == null) {
										activeBranch = new BranchProgression(quest, branch);
										quest.setCurrentBranch(activeBranch);
									}
									activeBranch.setEnded(false);
									// notify
									QCLocale.MSG_QUESTCREATOR_GOTO.send(sender, "{player}", target.getName(), "{quest}", model.getName(target), "{branch}", branch.getName(target), "{object}", object.getName(target) == null ? objectId : object.getName(target));
									if (!self && !silent) QCLocale.MSG_QUESTCREATOR_GOTOBY.send(target, "{player}", sender.getName(), "{quest}", model.getName(target), "{branch}", branch.getName(target), "{object}", object.getName(target) == null ? objectId : object.getName(target));
								}
							}
						}
					}.open(call.getSenderAsPlayer());
				}
			}
		}
	}

}
