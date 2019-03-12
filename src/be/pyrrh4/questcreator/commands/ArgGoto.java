package be.pyrrh4.questcreator.commands;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.data.PCUser;
import be.pyrrh4.pyrcore.lib.command.CommandArgument;
import be.pyrrh4.pyrcore.lib.command.CommandCall;
import be.pyrrh4.pyrcore.lib.command.Param;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QCPerm;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.module.gui.ActiveQuestSelectorGUI;
import be.pyrrh4.questcreator.module.model.Branch;
import be.pyrrh4.questcreator.module.model.Model;
import be.pyrrh4.questcreator.module.object.QObject;
import be.pyrrh4.questcreator.quest.BranchProgression;

public class ArgGoto extends CommandArgument {

	private static final Param paramQuest = new Param(Utils.asList("quest", "q"), "id", null, false, false);
	private static final Param paramBranch = new Param(Utils.asList("branch", "b"), "id", null, false, false);
	private static final Param paramObject = new Param(Utils.asList("object", "o"), "id", null, false, false);
	private static final Param paramPlayer = new Param(Utils.asList("player", "p"), "name", QCPerm.QUESTCREATOR_COMMAND_QUEST_GOTO_OTHERS, false, false);
	private static final Param paramStopBranch = new Param(Utils.asList("stopbranch", "sb"), "id", null, false, false);

	public ArgGoto() {
		super(QuestCreator.inst(), Utils.asList("goto"), "go to a specific object (debug purposes)", QCPerm.QUESTCREATOR_COMMAND_QUEST_GOTO, false, paramQuest, paramBranch, paramObject, paramPlayer, paramStopBranch);
	}

	@Override
	protected void perform(final CommandCall call) {
		final CommandSender sender = call.getSender();
		final Player target = paramPlayer.getPlayer(call, true);
		if (target != null) {
			final boolean self = sender.getName().equalsIgnoreCase(target.getName());
			// specified model
			if (paramQuest.has(call)) {
				Model model = paramQuest.get(call, QuestCreator.MODEL_PARSER);
				if (model != null) {
					// not active quest
					Quest quest = QuestCreator.inst().getData().getQuests().getElement(new PCUser(target), model.getId());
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
									activeBranch.end();
								}
							}
							// start branch
							BranchProgression activeBranch = quest.getCurrentBranch(branch.getId());
							if (activeBranch == null) {
								activeBranch = new BranchProgression(quest, branch);
								quest.setCurrentBranch(activeBranch);
							}
							// start object
							activeBranch.setCurrentObjectId(object.getId());
							activeBranch.initializeCurrentGroup(false);
							// notify
							QCLocale.MSG_QUESTCREATOR_GOTO.send(sender, "{player}", target.getName(), "{quest}", model.getName(target), "{branch}", branch.getName(target), "{object}", object.getName(target) == null ? objectId : object.getName(target));
							if (!self) QCLocale.MSG_QUESTCREATOR_GOTOBY.send(target, "{player}", sender.getName(), "{quest}", model.getName(target), "{branch}", branch.getName(target), "{object}", object.getName(target) == null ? objectId : object.getName(target));
						}
					}
				}
			}
			// must select a quest in the GUI
			else {
				// no quests
				if (QuestCreator.inst().getData().getQuests().getElements(new PCUser(target)).isEmpty()) {
					QCLocale.MSG_QUESTCREATOR_NOACTIVEQUEST.send(call.getSenderAsPlayer(), "{player}", target.getName());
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
					new ActiveQuestSelectorGUI(target, QCLocale.GUI_QUESTCREATOR_SKIPSELECTNAME.getLine("{player}", target.getName())) {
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
											activeBranch.end();
										}
									}
									// start branch
									BranchProgression activeBranch = quest.getCurrentBranch(branch.getId());
									if (activeBranch == null) {
										activeBranch = new BranchProgression(quest, branch);
										quest.setCurrentBranch(activeBranch);
									}
									activeBranch.setCurrentObjectId(object.getId());
									activeBranch.initializeCurrentGroup(false);
									// notify
									QCLocale.MSG_QUESTCREATOR_GOTO.send(sender, "{player}", target.getName(), "{quest}", model.getName(target), "{branch}", branch.getName(target), "{object}", object.getName(target) == null ? objectId : object.getName(target));
									if (!self) QCLocale.MSG_QUESTCREATOR_GOTOBY.send(target, "{player}", sender.getName(), "{quest}", model.getName(target), "{branch}", branch.getName(target), "{object}", object.getName(target) == null ? objectId : object.getName(target));
								}
							}
						}
					}.open(call.getSenderAsPlayer());
				}
			}
		}
	}

}
