package be.pyrrh4.questcreator.model.activator;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;

import be.pyrrh4.pyrcore.PCLocale;
import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.parseable.ContainerParseable;
import be.pyrrh4.pyrcore.lib.parseable.ListParseable;
import be.pyrrh4.pyrcore.lib.parseable.Parseable;
import be.pyrrh4.pyrcore.lib.parseable.data.CompactDataLink;
import be.pyrrh4.pyrcore.lib.parseable.data.DataLink;
import be.pyrrh4.pyrcore.lib.parseable.data.RegularDataLink;
import be.pyrrh4.pyrcore.lib.parseable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.parseable.editor.EditorItem;
import be.pyrrh4.pyrcore.lib.parseable.editor.ModifCallback;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.data.QCUser;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.model.Model;
import be.pyrrh4.questcreator.model.registration.GroupRegistration;
import be.pyrrh4.questcreator.model.registration.ModelRegistration;
import be.pyrrh4.questcreator.model.util.StartCause;
import be.pyrrh4.questcreator.quest.QuestManager.CheckResult;

public abstract class Activator extends ContainerParseable {

	// base
	private ActivatorType type;
	private List<StartCause> startCauses;

	public Activator(String id, ActivatorType type, List<StartCause> startCauses, Parseable parent, String typeName, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, parent, "quest activator", mandatory, editorSlot, editorIcon, editorDescription);
		this.type = type;
		this.startCauses = startCauses;
	}

	// get
	public ActivatorType getType() {
		return type;
	}

	public List<StartCause> getStartCauses() {
		return startCauses;
	}

	public PlayerStatus getStatus(Player player, StartCause startCause, boolean forStart) {
		List<Model> available = new ArrayList<Model>();
		List<Quest> progress = new ArrayList<Quest>();
		Map<Model, Long> cooldown = new HashMap<Model, Long>();
		List<Model> completed = new ArrayList<Model>();
		List<Model> unavailable = new ArrayList<Model>();
		QCUser user = QCUser.get(player);
		List<Quest> userQuests = QuestCreator.inst().getData().getQuests().getElements(user.getUser());
		// check all registrations
		for (ModelRegistration reg : QuestCreator.inst().getModelManager().getRegistration().getModels().values()) {
			if (reg.getActivators(player).contains(this.getId())) {
				// get model and group
				Model model = QuestCreator.inst().getModelManager().getModel(reg.getId());
				if (model == null) continue;
				String groupId = reg.getGroup(player);
				GroupRegistration group = null;
				if (groupId != null) {
					group = QuestCreator.inst().getModelManager().getRegistration().getGroup(groupId);
					if (group == null) {
						continue;
					}
				}
				// in progress
				Quest quest = QuestCreator.inst().getData().getQuests().getElement(user.getUser(), model.getId());
				if (quest != null) {
					progress.add(quest);
				} else {
					// completed
					if (user.getQuestHistorySize(model.getId()) > model.getMaxCompletions(player)) {
						completed.add(model);
					}
					// cooldown
					else if (!user.isCooldownOver(model.getId())) {
						cooldown.put(model, user.getRemainingCooldown(model.getId()));
					} else {
						// unavailable (group)
						if (group != null) {
							List<String> groupQuests = group.getQuests(player);
							// max concurrent reached
							int curr = 0;
							for (Quest qu : userQuests) {
								if (groupQuests.contains(qu.getModel().getId())) {
									++curr;
								}
							}
							if (curr > group.getMaxConcurrent(player)) {
								unavailable.add(model);
								continue;
							}
							// previous quest not done
							if (group.getExecutionOrder(player)) {
								int index = groupQuests.indexOf(model.getId());
								if (index == -1 || (index > 0 && user.getQuestHistorySize(groupQuests.get(index - 1)) == 0)) {
									continue;
								}
							}
						}
						// unavailable (preconditions)
						CheckResult result = QuestCreator.inst().getQuestManager().checkPreconditions(model, startCause, player, null, forStart);
						if (!result.isValid()) {
							unavailable.add(model);
						}
						// available
						else {
							available.add(model);
						}
					}
				}
			}
		}
		// return
		return new PlayerStatus(available, progress, cooldown, completed, unavailable);
	}

	// save
	@Override
	public void save(DataLink data) {
		super.save(data);
		if (data instanceof CompactDataLink) {
			CompactDataLink compact = (CompactDataLink) data;
			compact.setRaw(type.getId() + " " + compact.getRaw());
		} else if (data instanceof RegularDataLink) {
			RegularDataLink regular = (RegularDataLink) data;
			regular.getConfig().set(regular.getPath() + ".type", type.getId());
		}
	}

	// editor
	@Override
	public List<String> describe(int depth) {
		List<String> desc = super.describe(depth);
		String spaces = Utils.copyString(" ", depth + 1);
		desc.add(1, spaces + " §6> type : §e" + type.getId());
		return desc;
	}

	@Override
	public void fillEditor(final EditorGUI gui, Player player, final ModifCallback onModif) {
		// add type selector
		gui.setRegularItem(new EditorItem("activator_type", 0, Mat.ENDER_CHEST, "§6type", QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_TYPELORE.getLines()) {
			@Override
			protected void onClick(final Player player, final ClickType clickType, final int pageIndex) {
				// create sub GUI
				String name = Utils.getNewInventoryName(gui.getName(), "type");
				EditorGUI sub = new EditorGUI(getLastData().getPlugin(), gui, name, 9, 7) {
					private EditorGUI subThis = this;
					@Override
					protected void fill() {
						// current
						EditorGUI.fillItemCurrent(subThis, player, "type", Utils.asList(type.getId()), null, "activator type", isMandatory(), getEditorIcon(), 0, onModif);
						// select
						setRegularItem(new EditorItem("control_item_select", 2, Mat.ENDER_CHEST, PCLocale.GUI_GENERIC_EDITORENUMSELECT.getLine(), PCLocale.GUI_GENERIC_EDITORENUMSELECTLORE.getLines()) {
							@Override
							protected void onClick(final Player player, final ClickType clickType, final int pageIndex) {
								// selection gui
								EditorGUI subSelection = new EditorGUI(getLastData().getPlugin(), gui, Utils.getNewInventoryName(gui.getName(), "Select"), 54, 44) {
									@Override
									protected void fill() {
										// add values
										for (final ActivatorType val : ActivatorType.values()) {
											final String valName = val.getId();
											setRegularItem(new EditorItem("value_" + valName, -1, Mat.ENDER_CHEST, "§6" + valName, null) {
												@Override
												protected void onClick(final Player player, final ClickType clickType, final int pageIndex) {
													Activator curr = Activator.this;
													final Activator result = val.createNew(curr.getId(), curr.getParent(), curr.getLastData().clone(), curr.isMandatory(), curr.getEditorSlot(), curr.getEditorIcon(), curr.getEditorDescription());
													// error loading
													if (result == null) {
														player.sendMessage("§cAn unknown error occured, check the console for more details.");
														gui.open(player);
													}
													// success
													else {
														// replace result
														if (Utils.instanceOf(Activator.this.getParent(), ContainerParseable.class)) {
															((ContainerParseable) Activator.this.getParent()).addComponent(result);
														} else if (Utils.instanceOf(Activator.this.getParent(), ListParseable.class)) {
															((ListParseable<Activator>) Activator.this.getParent()).addElement(result);
														}
														onModif.callback(subThis, player);
														// create result GUI
														String name = Utils.getNewInventoryName(gui.getName(), result.getId());
														EditorGUI comp = new EditorGUI(result.getLastData().getPlugin(), gui.getParent(), name, result.getEditorSize(), result.getEditorMaxRegularSlot()) {
															private EditorGUI compThis = this;
															@Override
															protected void fill() {
																result.fillEditor(compThis, player, onModif);
															}
														};
														// back item
														comp.setPersistentItem(new EditorItem("control_item_back", result.getEditorBackSlot(), Mat.ARROW, PCLocale.GUI_GENERIC_EDITORITEMBACK.getLine(), null) {
															@Override
															protected void onClick(final Player player, final ClickType clickType, final int pageIndex) {
																gui.getParent().open(player);
															}
														});
														// open it
														comp.open(player);
													}
												}
											});
										}
										// back item
										setPersistentItem(new EditorItem("control_item_back", 52, Mat.ARROW, PCLocale.GUI_GENERIC_EDITORITEMBACK.getLine(), null) {
											@Override
											protected void onClick(final Player player, final ClickType clickType, final int pageIndex) {
												gui.open(player);
											}
										});
									}
								};
								// open it
								subSelection.open(player);
							}
						});
						// back item
						setPersistentItem(new EditorItem("control_item_back", 8, Mat.ARROW, PCLocale.GUI_GENERIC_EDITORITEMBACK.getLine(), null) {
							@Override
							protected void onClick(final Player player, final ClickType clickType, final int pageIndex) {
								gui.open(player);
							}
						});
					}
				};
				// open it
				sub.open(player);
			}
		});
		// super
		super.fillEditor(gui, player, onModif);
	}

	// static methods
	/**
	 * Load an element from a configuration
	 * @return the loaded activator, or null if couldn't instantiate it for some reason
	 */
	// FIXME v5 : pour les trucs comme ça (qui se loadent de manière spéciale), faire genre une registration quelque part, pour les load en compact correctement (avec cette méthode)
	public static Activator load(String id, Parseable parent, DataLink data, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		// compact
		ActivatorType type = null;
		if (data instanceof CompactDataLink) {
			CompactDataLink compact = (CompactDataLink) data;
			// missing type setting
			if (!compact.getParameters().containsKey("type")) {
				data.log("missing mandatory primitive setting of type activator type");
				return null;
			}
			// invalid type
			type = ActivatorType.valueOf(compact.getParameters().get("type"));
			if (type == null) {
				data.log("invalid primitive setting of type activator type");
				return null;
			}
		} else if (data instanceof RegularDataLink) {
			RegularDataLink regular = (RegularDataLink) data;
			// missing type setting
			if (!regular.getConfig().contains(regular.getPath() + ".type")) {
				data.log("missing mandatory primitive setting of type activator type");
				return null;
			}
			// invalid type
			type = ActivatorType.valueOf(regular.getConfig().getString(regular.getPath() + ".type", ""));
			if (type == null) {
				data.log("invalid primitive setting of type activator type");
				return null;
			}
		} else {
			return null;
		}
		// create
		return type.createNew(id, parent, data, mandatory, editorSlot, editorIcon, editorDescription);
	}

}
