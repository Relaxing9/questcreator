package be.pyrrh4.questcreator.model.category;

import java.util.List;

import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.data.PCUser;
import be.pyrrh4.pyrcore.lib.configuration.YMLConfiguration;
import be.pyrrh4.pyrcore.lib.loadable.LoadResult;
import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.editor.EditorCallback;
import be.pyrrh4.pyrcore.lib.loadable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingBoolean;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingInteger;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingString;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingStringList;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.data.QCUser;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.loadable.QCLoadable;
import be.pyrrh4.questcreator.model.Model;
import be.pyrrh4.questcreator.model.category.activator.Activator;
import be.pyrrh4.questcreator.model.util.StartCause;

public class Category extends QCLoadable<Category> {

	// base
	private String id;
	private Activator activator;

	public Category(String id) {
		super(null, id, true, EditorGUI.ICON_IMPORTANT, Utils.emptyList());
		this.id = id;
		loadResult().setConfigErrorPrefix("categories.yml");
		registerSetting(new SettingInteger("max_concurrent", "100", false, QCLocale.GUI_QUESTCREATOR_EDITOR_CATEGORY_MAXCONCURRENTLORE.getLines()));
		registerSetting(new SettingBoolean("execution_order", "false", false, QCLocale.GUI_QUESTCREATOR_EDITOR_CATEGORY_EXECUTIONORDERLORE.getLines()));
		registerSetting(new SettingBoolean("previous_quest_required", "false", false, QCLocale.GUI_QUESTCREATOR_EDITOR_CATEGORY_PREVIOUSQUESTREQUIREDLORE.getLines()));
		registerSetting(new SettingStringList("quest_list", Utils.emptyList(), true, QCLocale.GUI_QUESTCREATOR_EDITOR_CATEGORY_QUESTLISTLORE.getLines()));
		registerSetting(new SettingString("gui_name", "Category GUI", false, QCLocale.GUI_QUESTCREATOR_EDITOR_CATEGORY_GUINAMELORE.getLines()));
		registerSetting(new SettingBoolean("gui_right_click_start", "true", false, QCLocale.GUI_QUESTCREATOR_EDITOR_CATEGORY_GUIRIGHTCLICKSTARTLORE.getLines()));
		registerSetting(new SettingBoolean("gui_right_click_stop", "true", false, QCLocale.GUI_QUESTCREATOR_EDITOR_CATEGORY_GUIRIGHTCLICKSTOPLORE.getLines()));
		registerSetting(new SettingBoolean("gui_show_unavailable", "true", false, QCLocale.GUI_QUESTCREATOR_EDITOR_CATEGORY_GUISHOWUNAVAILABLE.getLines()));
		registerSetting(new SettingBoolean("gui_show_cooldown", "true", false, QCLocale.GUI_QUESTCREATOR_EDITOR_CATEGORY_GUISHOWCOOLDOWN.getLines()));
		registerSetting(new SettingBoolean("gui_show_completed", "true", false, QCLocale.GUI_QUESTCREATOR_EDITOR_CATEGORY_GUISHOWCOMPLETED.getLines()));
	}

	// get
	public String getId() {
		return id;
	}

	public Integer getMaxConcurrent(Player parsing) {
		return getSettingInteger("max_concurrent").getParsed(parsing);
	}

	public Boolean getExecutionOrder(Player parsing) {
		return getSettingBoolean("execution_order").getParsed(parsing);
	}

	public Boolean getPreviousQuestRequired(Player parsing) {
		return getSettingBoolean("previous_quest_required").getParsed(parsing);
	}

	public List<String> getQuestList(Player parsing) {
		return getSettingStringList("quest_list").getParsed(parsing);
	}

	public String getGuiName(Player parsing) {
		return getSettingString("gui_name").getParsed(parsing);
	}

	public Boolean getGuiRightClickStart(Player parsing) {
		return getSettingBoolean("gui_right_click_start").getParsed(parsing);
	}

	public Boolean getGuiRightClickStop(Player parser) {
		return getSettingBoolean("gui_right_click_stop").getParsed(parser);
	}

	public Boolean getGuiShowUnavailable(Player parsing) {
		return getSettingBoolean("gui_show_unavailable").getParsed(parsing);
	}

	public Boolean getGuiShowCooldown(Player parsing) {
		return getSettingBoolean("gui_show_cooldown").getParsed(parsing);
	}

	public Boolean getGuiShowCompleted(Player parsing) {
		return getSettingBoolean("gui_show_completed").getParsed(parsing);
	}

	public Activator getActivator() {
		return activator;
	}

	public void setActivator(Activator activator) {
		this.activator = activator;
		getLoadSettings().remove("activator");
		registerSetting(activator);
	}

	// methods
	public int countActive(Player player) {
		int count = 0;
		for (Quest quest : QuestCreator.inst().getData().getQuests().getElements(new PCUser(player))) {
			if (Utils.containsIgnoreCase(getSettingStringList("quest_list").getParsed(player), quest.getModel().getId())) {
				++count;
			}
		}
		return count;
	}

	public PlayerStatus getStatusFor(Player player, StartCause startCause) {
		List<String> quests = getSettingStringList("quest_list").getParsed(player);
		PlayerStatus status = new PlayerStatus();

		// in progress
		for (Quest quest : QuestCreator.inst().getData().getQuests().getElements(new PCUser(player))) {
			if (Utils.containsIgnoreCase(quests, quest.getModel().getId())) {
				status.getInProgress().add(quest.getModel());
			}
		}

		// cooldown and available
		QCUser user = QCUser.get(player);
		for (String modelId : quests) {
			// get model
			Model model = QuestCreator.inst().getModelManager().getModel(modelId);
			if (model != null && model.loadResult().getError() == null) {
				// has completed quest
				Integer max = model.getMaxCompletions(player);
				if (max == null || (max <= 0 ? false : user.getQuestHistorySize(modelId) >= max)) {
					status.getCompleted().add(model);
				}
				// quest is in cooldown
				else if (!user.isCooldownOver(model.getId())) {
					status.getInCooldown().put(model, user.getRemainingCooldown(model.getId()));
				}
				// available
				else if (QuestCreator.inst().getQuestManager().checkPreconditions(model, startCause, player, null, false).isValid()) {
					status.getAvailable().add(model);
				}
				// unavailable
				else {
					status.getUnavailable().add(model);
				}
			}
		}

		// return
		return status;
	}

	public void updateTimer() {
		// display particles
		if (activator instanceof ParticleAssignable) {
			ParticleAssignable assignable = (ParticleAssignable) activator;
			for (Player pl : Utils.getOnlinePlayers()) {
				assignable.displayParticles(this, pl);
			}
		}
	}

	// overriden
	@Override
	public void loadSettings(YMLConfiguration config, String configRoot) {
		// load settings
		loadSuper(config, configRoot);
		// load activator
		LoadResult<Activator> activatorResult = Activator.load(this, "activator", config, configRoot + ".activator", "");
		loadResult().setError(activatorResult.getError());
		setActivator(activatorResult.getResult());
	}

	protected void loadSuper(YMLConfiguration config, String configRoot) {
		super.loadSettings(config, configRoot);
	}

	@Override
	public void loadEditorReplace(Loadable<?> child, Player player, EditorGUI gui, EditorGUI parent, String name, EditorCallback onModif) {
		if (child instanceof Activator) {
			setActivator((Activator) child);
			activator.loadEditorInitialize(parent, name, onModif).open(player);
		}
	}

}
