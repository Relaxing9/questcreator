package com.guillaumevdn.questcreator;

import java.io.File;

import com.guillaumevdn.gcore.lib.messenger.Text;
import com.guillaumevdn.gcore.lib.util.Utils;

public class QCLocale {

	// ----------------------------------------------------------------------
	// Fields
	// ----------------------------------------------------------------------

	public static final File file = new File(QuestCreator.inst().getDataFolder() + "/texts.yml");

	// ----------------------------------------------------------------------
	// Messages
	// ----------------------------------------------------------------------

	public static final Text MSG_QUESTCREATOR_INVALIDMODELPARAM = new Text(
			"MSG_QUESTCREATOR_INVALIDMODELPARAM", file,
			"en_US", "&6QuestCreator >> &7Parameter &c{parameter} &7should be an existing quest model.",
			"fr_FR", "&6QuestCreator >> &7Le paramètre &c{parameter} &7devrait être un modèle de quête existant.",
			"it_IT", Utils.asList("&6QuestCreator >> &7Il paramentro &c{parameter} &7dovrebbe essere un modello di quest esistente."),
			"pt_BR", Utils.asList("&6QuestCreator >> &7Parametro &c{parameter} &7deve ser um modelo de missão existente."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7参数 &c{parameter} &7必须是已存在的任务模型。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7El parámetro &c{parameter} &7 debería ser un modelo"),
			"lt_LT", Utils.asList("&6QuestCreator >> &7Parametras &c{parameter} &7turėtų būti esamas ieškojimo"),
			"zh_TW", Utils.asList("&6QuestCreator>> &7你輸入的參數 &c{parameter} &7必須是已存在的任務模型。"),
			"pl_PL", Utils.asList("&6QuestCreator >> &7Parameter &c{parameter} &7powinien być istniejącym modelem zadnia.")
			);

	public static final Text MSG_QUESTCREATOR_INVALIDBRANCHPARAM = new Text(
			"MSG_QUESTCREATOR_INVALIDBRANCHPARAM", file,
			"en_US", "&6QuestCreator >> &7Parameter &c{parameter} &7should be an existing quest branch.",
			"fr_FR", "&6QuestCreator >> &7Le paramètre &c{parameter} &7devrait être une branche de quête existante.",
			"it_IT", Utils.asList("&6QuestCreator >> &7Il paramentro &c{parameter} &7dovrebbe essere un branco di quest esistenti."),
			"pt_BR", Utils.asList("&6QuestCreator >> &7Parametro &c{parameter} &7deve ser um ramo de missão existente."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7参数 &c{parameter} &7必须是已存在的任务分支。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7El parámetro c{parameter} &7debería ser una rama de"),
			"lt_LT", Utils.asList("&6QuestCreator >> &7Parametras &c{parameter} &7turėtų būti esanti ieškojimo"),
			"zh_TW", Utils.asList("&6QuestCreator>> &7你輸入的參數 &c{parameter} &7必須是已存在的任務分支。"),
			"pl_PL", Utils.asList("&6QuestCreator >> &7Parameter &c{parameter} &7powinien byc istniejącym węzłem zadania.")
			);

	public static final Text MSG_QUESTCREATOR_INVALIDOBJECTPARAM = new Text(
			"MSG_QUESTCREATOR_INVALIDOBJECTPARAM", file,
			"en_US", "&6QuestCreator >> &7Parameter &c{parameter} &7should be an existing quest object.",
			"fr_FR", "&6QuestCreator >> &7Le paramètre &c{parameter} &7devrait être un objet de quête existant.",
			"it_IT", Utils.asList("&6QuestCreator >> &7Il paramentro &c{parameter} &7dovrebbe essere un oggetto di quest esistenti."),
			"pt_BR", Utils.asList("&6QuestCreator >> &7Parametro &c{parameter} &7deve ser um objeto de busca existente."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7参数 &c{parameter} &7必须是已存在的任务目标。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7El parámetro &c{parameter} &7debería ser un objeto de"),
			"lt_LT", Utils.asList("&7Parameter &c{parameter} &7turėtų būti esamas ieškojimo objektas."),
			"zh_TW", Utils.asList("&6QuestCreator>> &7你輸入的參數 &c{parameter} &7必須是已存在的任務目標."),
			"pl_PL", Utils.asList("&6QuestCreator >> &7Parameter &c{parameter} &7powinien byc istniejącym obiektem zadania.")
			);

	public static final Text MSG_QUESTCREATOR_INVALIDPOOLPARAM = new Text(
			"MSG_QUESTCREATOR_INVALIDPOOLPARAM", file,
			"en_US", "&6QuestCreator >> &7Parameter &c{parameter} &7should be an existing quest pool.",
			"fr_FR", "&6QuestCreator >> &7Le paramètre &c{parameter} &7devrait être un pool de quêtes existant.",
			"pt_BR", Utils.asList("&6QuestCreator >> &7Parametro &c{parameter} &7deve ser um pool de busca existente."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7参数 &c{parameter} &7必须是已存在的任务池。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7El parámetro &c{parameter} &7 debería ser un grupo de"),
			"lt_LT", Utils.asList("&6QuestCreator >> &7Parametras &c{parameter} &7turėtų būti esamas paieškos"),
			"zh_TW", Utils.asList("&6QuestCreator>> &7你輸入的參數 &c{parameter} &7必须是已存在的任務池。"),
			"pl_PL", Utils.asList("&6QuestCreator >> &7Parameter &c{parameter} &7powinien być istniejącą pulą zadania.")
			);

	public static final Text MSG_QUESTCREATOR_INVALIDMODEL = new Text(
			"MSG_QUESTCREATOR_INVALIDMODEL", file,
			"en_US", "&6QuestCreator >> &cUnknown quest model.",
			"fr_FR", "&6QuestCreator >> &cModèle de quête invalide.",
			"pt_BR", Utils.asList("&6QuestCreator >> &cModelo de missão desconhecida."),
			"zh_CN", Utils.asList("&6QuestCreator >> &c未知的任务模型。"),
			"es_ES", Utils.asList("&6QuestCreator >> &cModelo de misión desconocido."),
			"lt_LT", Utils.asList("&6QuestCreator >> &cNežinomas misijos modėlis."),
			"zh_TW", Utils.asList("&6QuestCreator>> &c未知的任務模型。"),
			"pl_PL", Utils.asList("&6QuestCreator >> &cNieznany model zadania.")
			);

	public static final Text MSG_QUESTCREATOR_INVALIDMODELACTIVATOR = new Text(
			"MSG_QUESTCREATOR_INVALIDMODELACTIVATOR", file,
			"en_US", "&6QuestCreator >> &cThis quest model has no activator.",
			"fr_FR", "&6QuestCreator >> &cCe modèle de quête n'a pas d'activateur.",
			"pt_BR", Utils.asList("&6QuestCreator >> &cEste modelo de missão não tem ativador."),
			"zh_CN", Utils.asList("&6QuestCreator >> &c这个任务没有激活器(activator)。"),
			"es_ES", Utils.asList("&6QuestCreator >> &cEste modelo de misión no tiene activador."),
			"lt_LT", Utils.asList("&6QuestCreator >> &cŠis misijos modelis neturi aktyvatoriaus."),
			"zh_TW", Utils.asList("&6QuestCreator >> &c這個任務沒有開始方式(activator)。"),
			"pl_PL", Utils.asList("&6QuestCreator >> &cTen model zadania nie ma aktywatora.")
			);

	public static final Text MSG_QUESTCREATOR_DISALLOWEDSTARTCONTEXT = new Text(
			"MSG_QUESTCREATOR_DISALLOWEDSTARTCONTEXT", file,
			"en_US", "&6QuestCreator >> &cYou can't start this quest this way.",
			"fr_FR", "&6QuestCreator >> &cVous ne pouvez pas démarrer cette quête de la sorte.",
			"pt_BR", Utils.asList("&6QuestCreator >> &cVocê não pode começar essa busca dessa maneira."),
			"zh_CN", Utils.asList("&6QuestCreator >> &c你不能这样开始这个任务。"),
			"es_ES", Utils.asList("&6QuestCreator >> &cNo puedes comensar la misión de esta manera."),
			"lt_LT", Utils.asList("&6QuestCreator >> &cJūs negalite pradėti misijos tokiu būdu."),
			"zh_TW", Utils.asList("&6QuestCreator >> &c你不能這樣開始這個任務。"),
			"pl_PL", Utils.asList("&6QuestCreator >> &cNie możesz rozpocząć tego zadania w ten sposób.")
			);

	public static final Text MSG_QUESTCREATOR_NOACTIVEQUEST = new Text(
			"MSG_QUESTCREATOR_NOACTIVEQUEST", file,
			"en_US", "&6QuestCreator >> &c{player} &7isn't following any quest.",
			"fr_FR", "&6QuestCreator >> &c{player} &7ne suis aucune quête.",
			"it_IT", Utils.asList("&6QuestCreator >> &c{player} &7non sta facendo nessuna quest."),
			"pt_BR", Utils.asList("&6QuestCreator >> &c{player} &7não está seguindo nenhuma missão."),
			"zh_CN", Utils.asList("&6QuestCreator >> &c{player} &7没有进行任何任务。"),
			"es_ES", Utils.asList("&6QuestCreator >> &c{player} &7no está realizando ninguna misión"),
			"lt_LT", Utils.asList("&6QuestCreator >> &c{player} &7šiuo metu neturi jokių pradėtų misijų."),
			"zh_TW", Utils.asList("&6QuestCreator >> &c{player} &7沒有正在進行的任務。"),
			"pl_PL", Utils.asList("&6QuestCreator >> &c{player} &7nie śledzi żadnych zadań.")
			);

	public static final Text MSG_QUESTCREATOR_NOTACTIVEQUEST = new Text(
			"MSG_QUESTCREATOR_NOTACTIVEQUEST", file,
			"en_US", "&6QuestCreator >> &c{player} &7isn't following quest &c{quest}&7.",
			"fr_FR", "&6QuestCreator >> &c{player} &7ne suit pas la quête &c{quest}&7.",
			"it_IT", Utils.asList("&6QuestCreator >> &c{player} &7non sta seguendo la quest &c{quest}&7."),
			"pt_BR", Utils.asList("&6QuestCreator >> &c{player} &7não está seguindo a missão &c{quest}&7."),
			"zh_CN", Utils.asList("&6QuestCreator >> &c{player} &7未进行任务 &c{quest}&7。"),
			"es_ES", Utils.asList("&6QuestCreator >> &c{player} &7no está realizando la misión &c{quest}&7"),
			"lt_LT", Utils.asList("&6QuestCreator >> &c{player} &7nėra pradėjas šios misijos &c{quest}&7."),
			"zh_TW", Utils.asList("&6QuestCreator>> &c{player} &7未進行任務 &c{quest}&7。"),
			"pl_PL", Utils.asList("&6QuestCreator >> &c{player} &7nie śledzi zadania &c{quest}&7.")
			);

	public static final Text MSG_QUESTCREATOR_NOTCOMPLETEDQUEST = new Text(
			"MSG_QUESTCREATOR_NOTCOMPLETEDQUEST", file,
			"en_US", "&6QuestCreator >> &c{player} &7hasn't completed any quest.",
			"fr_FR", "&6QuestCreator >> &c{player} &7n'a complété aucune quête.",
			"it_IT", Utils.asList("&6QuestCreator >> &c{player} &7non ha completato nessuna questa."),
			"pt_BR", Utils.asList("&6QuestCreator >> &c{player} &7não completou nenhuma missão."),
			"zh_CN", Utils.asList("&6QuestCreator >> &c{player} &7还未完成任何任务。"),
			"es_ES", Utils.asList("&6QuestCreator >> &c{player} &7no ha completado ninguna misión"),
			"lt_LT", Utils.asList("&6QuestCreator >> &c{player} &7nėra užbaigęs jokių misijų."),
			"zh_TW", Utils.asList("&6QuestCreator >> &c{player} &7沒有已完成的任務。"),
			"pl_PL", Utils.asList("&6QuestCreator >> &c{player} &7nie ukończył żadnego zadania.")
			);

	public static final Text MSG_QUESTCREATOR_NOPOOLHISTORY = new Text(
			"MSG_QUESTCREATOR_NOPOOLHISTORY", file,
			"en_US", "&6QuestCreator >> &c{player} &7has no quest pool history.",
			"fr_FR", "&6QuestCreator >> &c{player} &7n'a aucun historique de pool de quête",
			"pt_BR", Utils.asList("&6QuestCreator >> &c{player} &7não tem histórico de pool de missões."),
			"zh_CN", Utils.asList("&6QuestCreator >> &c{player} &7没有任务池记录。"),
			"es_ES", Utils.asList("&6QuestCreator >> &c{player} &7no tiene historial de grupos de misiones."),
			"lt_LT", Utils.asList("&6QuestCreator >> &c{player} &7neturi misijų [POOL-Baseinų] istorijos."),
			"zh_TW", Utils.asList("&6QuestCreator >> &c{player} &7沒有任務池紀錄。"),
			"pl_PL", Utils.asList("&6QuestCreator >> &c{player} &7nie ma historii puli zadań.")
			);

	public static final Text MSG_QUESTCREATOR_NOCOOP = new Text(
			"MSG_QUESTCREATOR_NOCOOP", file,
			"en_US", "&6QuestCreator >> &7You didn't start any coop quest.",
			"fr_FR", "&6QuestCreator >> &7Vous n'avez commencé aucune quête en coopération.",
			"it_IT", Utils.asList("&6QuestCreator >> &7Non hai iniziato nessuna questa in cooperativa."),
			"pt_BR", Utils.asList("&6QuestCreator >> &7Você não iniciou nenhuma missão de cooperação."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7你没有接受任何组队任务。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7No has comenzado ninguna misión cooperativa"),
			"lt_LT", Utils.asList("&6QuestCreator >> &7Jūs nepradėjote jokių grupinių misijų."),
			"zh_TW", Utils.asList("&6QuestCreator >> &7你沒有開始任何組隊任務。"),
			"pl_PL", Utils.asList("&6QuestCreator >> &7Nie rozpocząłeś żadnej misji kooperacyjnej.")
			);

	public static final Text MSG_QUESTCREATOR_ONLYLEADERSTART = new Text(
			"MSG_QUESTCREATOR_ONLYLEADERSTART", file,
			"en_US", "&6Quest {quest} >> &7Only the quest leader can start it.",
			"fr_FR", "&6Quest {quest} >> &7Seul le meneur de la quête peut la commencer.",
			"it_IT", Utils.asList("&6Quest {quest} >> &7Solo i capo delle quest può iniziarle."),
			"pt_BR", Utils.asList("&6Quest {quest} >> &7Apenas o líder da missão pode iniciá-lo."),
			"zh_CN", Utils.asList("&6Quest {quest} >> &7只有队长可以开始任务。"),
			"es_ES", Utils.asList("&6Quest {quest} >> &7Solo el líder de la misión la puede comenzar."),
			"lt_LT", Utils.asList("&6Quest {quest} >> &7Tik misijos lyderis gali pradėti misiją."),
			"zh_TW", Utils.asList("&6QuestCreator >> &a{quest} &7只有隊長可以開始任務。"),
			"pl_PL", Utils.asList("&6Zadanie {quest} >> &7Tylko lider zadania może je rozpocząć.")
			);

	public static final Text MSG_QUESTCREATOR_ONLYLEADERDIVERGE = new Text(
			"MSG_QUESTCREATOR_ONLYLEADERDIVERGE", file,
			"en_US", "&6Quest {quest} >> &7Only the quest leader can make choices.",
			"fr_FR", "&6Quest {quest} >> &7Seul le meneur de la quête peut faire des choix.",
			"it_IT", Utils.asList("&6Quest {quest} >> &7Solo il capo delle quest può fare le scelte."),
			"pt_BR", Utils.asList("&6Quest {quest} >> &7Apenas o líder da missão pode fazer escolhas."),
			"zh_CN", Utils.asList("&6Quest {quest} >> &7只有队长可以做出决定。"),
			"es_ES", Utils.asList("&6Quest {quest} >> &7Solo el líder de la misión puede tomar decisiones"),
			"lt_LT", Utils.asList("&6Quest {quest} >> &7Tik misijos lyderis gali atlikti pasirinkimą."),
			"zh_TW", Utils.asList("&6QuestCreator >> {quest} &7只有隊長可以做出決定。"),
			"pl_PL", Utils.asList("&6Zadanie {quest} >> &7Tylko lider zadania może dokonywać wyborów.")
			);

	public static final Text MSG_QUESTCREATOR_NOTENOUGHCOOP = new Text(
			"MSG_QUESTCREATOR_NOTENOUGHCOOP", file,
			"en_US", "&6Quest {quest} >> &7There aren't enough players.",
			"fr_FR", "&6Quest {quest} >> &7Il n'y a pas assez de joueurs.",
			"it_IT", Utils.asList("&6Quest {quest} >> &7Non ci sono abbastanza giocatori."),
			"pt_BR", Utils.asList("&6Quest {quest} >> &7Não há jogadores suficientes."),
			"zh_CN", Utils.asList("&6Quest {quest} >> &7玩家数不足。"),
			"es_ES", Utils.asList("&6Quest {quest} >> &7No hay suficientes jugadores."),
			"lt_LT", Utils.asList("&6Quest {quest} >> &7Nėra pakankamai žaidėjų."),
			"zh_TW", Utils.asList("&6QuestCreator >> &7玩家人數不足，無法開始任務 &a{quest} 。"),
			"pl_PL", Utils.asList("&6Zadanie {quest} >> &7Nie ma wystaczającej liczby graczy.")
			);

	public static final Text MSG_QUESTCREATOR_COOPQUESTALREADY = new Text(
			"MSG_QUESTCREATOR_COOPQUESTALREADY", file,
			"en_US", "&6Quest {quest} >> &7This player is already in your coop quest.",
			"fr_FR", "&6Quest {quest} >> &7Ce joueur est déjà dans votre quête en coopération.",
			"it_IT", Utils.asList("&6Quest {quest} >> &7Questo giocatore è già in coop con te."),
			"pt_BR", Utils.asList("&6Quest {quest} >> &7Este jogador já está em sua missão."),
			"zh_CN", Utils.asList("&6Quest {quest} >> &7这名玩家已加入你的任务队伍中。"),
			"es_ES", Utils.asList("&6Quest {quest} >> &7Este jugador ya está en tu misión cooperativa."),
			"lt_LT", Utils.asList("&6Quest {quest} >> &7Šis žaidėjas jau yra jūsų grupėje."),
			"zh_TW", Utils.asList("&6QuestCreator >> &a{quest} &7這位玩家已加入你的任務隊伍中。"),
			"pl_PL", Utils.asList("&6Zadanie {quest} >> &7Ten gracz jest już w twojej misji kooperacyjnej.")
			);

	public static final Text MSG_QUESTCREATOR_COOPQUESTALREADYSELF = new Text(
			"MSG_QUESTCREATOR_COOPQUESTALREADYSELF", file,
			"en_US", "&6Quest {quest} >> &7You already are in this quest.",
			"fr_FR", "&6Quest {quest} >> &7Vous êtes déjà dans cette quête.",
			"it_IT", Utils.asList("&6Quest {quest} >> &7Sei già in questa quest."),
			"pt_BR", Utils.asList("&6Quest {quest} >> &7Você já está nessa missão."),
			"zh_CN", Utils.asList("&6Quest {quest} >> &7你已经接受了这个任务。"),
			"es_ES", Utils.asList("&6Quest {quest} >> &7Ya estás realizando esta misión"),
			"lt_LT", Utils.asList("&6Quest {quest} >> &7Jūs jau pradėjote šią misiją."),
			"zh_TW", Utils.asList("&6QuestCreator>> &a{quest} &7你已經加入這個小隊了。"),
			"pl_PL", Utils.asList("&6Zadanie {quest} >> &7Jesteś już w tym zadaniu.")
			);

	public static final Text MSG_QUESTCREATOR_COOPQUESTFULL = new Text(
			"MSG_QUESTCREATOR_COOPQUESTFULL", file,
			"en_US", "&6Quest {quest} >> &7This quest is full.",
			"fr_FR", "&6Quest {quest} >> &7Cette quête est pleine.",
			"it_IT", Utils.asList("&6Quest {quest} >> &7Questa quest è piena."),
			"pt_BR", Utils.asList("&6Quest {quest} >> &7Essa missão está cheia."),
			"zh_CN", Utils.asList("&6Quest {quest} >> &7任务已满。"),
			"es_ES", Utils.asList("&6Quest {quest} >> &7La misión esta llena"),
			"lt_LT", Utils.asList("&6Quest {quest} >> &7Ši misija pilna."),
			"zh_TW", Utils.asList("&6QuestCreator >> &a{quest} &7已達隊伍最大人數上限。"),
			"pl_PL", Utils.asList("&6Zadanie {quest} >> &7To zadanie jest pełne.")
			);

	public static final Text MSG_QUESTCREATOR_CANTDAMAGEMOB = new Text(
			"MSG_QUESTCREATOR_CANTDAMAGEMOB", file,
			"en_US", "&6QuestCreator >> &7You can't damage this quest mob.",
			"fr_FR", "&6QuestCreator >> &7Vous ne pouvez pas faire de dégâts à ce mob de quête.",
			"it_IT", Utils.asList("&6QuestCreator >> &7Non puoi far danno a questo quest mob."),
			"pt_BR", Utils.asList("&6QuestCreator >> &7Você não pode danificar esta turma de busca."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7你不能伤害这个任务怪物。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7No puedes dañar a este mob de misión"),
			"lt_LT", Utils.asList("&6QuestCreator >> &7Jūs negalite pakenkti šios misijos miniai."),
			"zh_TW", Utils.asList("&6QuestCreator >> &7你不能傷害這個任務怪物。"),
			"pl_PL", Utils.asList("&6QuestCreator >> &7Nie możesz uszkodzić tego stworzenia misji.")
			);

	public static final Text MSG_QUESTCREATOR_CANTABANDONITEM = new Text(
			"MSG_QUESTCREATOR_CANTABANDONITEM", file,
			"en_US", "&6QuestCreator >> &7You can't abandon this quest item.",
			"fr_FR", "&6QuestCreator >> &7Vous ne pouvez pas abandonner cet item de quête.",
			"it_IT", Utils.asList("&6QuestCreator >> &7Non puoi abbandonare questi item delle quest."),
			"pt_BR", Utils.asList("&6QuestCreator >> &7Você não pode abandonar este item da missão."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7你不能丢弃这个任务物品。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7No puedes abandonar este item de misión"),
			"lt_LT", Utils.asList("&6QuestCreator >> &7Jūs negalite išmesti šios misijos daikto."),
			"zh_TW", Utils.asList("&6QuestCreator >> &7你不能丟棄這個任務物品。"),
			"pl_PL", Utils.asList("&6QuestCreator >> &7Nie możesz porzucić tego przedmiotu zadania.")
			);

	public static final Text MSG_QUESTCREATOR_CANTMODIFYITEM = new Text(
			"MSG_QUESTCREATOR_CANTMODIFYITEM", file,
			"en_US", "&6QuestCreator >> &7You can't modify this quest item.",
			"fr_FR", "&6QuestCreator >> &7Vous ne pouvez pas modifier cet item de quête.",
			"es_ES", Utils.asList("&6QuestCreator >> &7No puedes modificar este item de la misión."),
			"zh_TW", Utils.asList("&6QuestCreator >> &7你不能修改這個任務物品。"),
			"pl_PL", Utils.asList("&6QuestCreator >> &7Nie możesz modyfikować tego przedmiotu zadania.")
			);

	public static final Text MSG_QUESTCREATOR_NOPOOLTOKEN = new Text(
			"MSG_QUESTCREATOR_NOPOOLTOKEN", file,
			"en_US", "&6QuestCreator >> &7You already completed this quest for the current time period.",
			"fr_FR", "&6QuestCreator >> &7Vous avez déjà complété cette quête pour la période de temps actuelle.",
			"pt_BR", Utils.asList("&6QuestCreator >> &7Você já concluiu esta missão para o período de tempo atual."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7你已经在当前周期内完成了该任务。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7Ya has completado esta misión para este período de tiempo"),
			"lt_LT", Utils.asList("&6QuestCreator >> &7Jūs jau baigėte šią misiją ."),
			"zh_TW", Utils.asList("&6QuestCreator >> &7你已經在當前的週期內完成了這個任務。"),
			"pl_PL", Utils.asList("&6QuestCreator >> &7Ukończyłeś już to zadanie w aktualnym czasie.")
			);

	public static final Text MSG_QUESTCREATOR_NOPOOLTOKENCOOP = new Text(
			"MSG_QUESTCREATOR_NOPOOLTOKENCOOP", file,
			"en_US", "&6QuestCreator >> &c{player} &7already completed this quest for the current time period.",
			"fr_FR", "&6QuestCreator >> &c{player} &7a déjà complété cette quête pour la période de temps actuelle.",
			"pt_BR", Utils.asList("&6QuestCreator >> &c{player} &7já completou essa busca pelo período de tempo atual."),
			"zh_CN", Utils.asList("&6QuestCreator >> &c{player} &7已经在当前周期内完成了该任务。"),
			"es_ES", Utils.asList("&6QuestCreator >> &c{player} &7ya ha completado esta misión para este período"),
			"lt_LT", Utils.asList("&6QuestCreator >> &c{player} &7jau baigė šią misiją."),
			"zh_TW", Utils.asList("&6QuestCreator >> &c{player} &7已經在當前的週期內完成了這個任務。"),
			"pl_PL", Utils.asList("&6QuestCreator >> &c{player} &7ukończył już to zadanie w aktualnym czasie.")
			);

	public static final Text MSG_QUESTCREATOR_QUESTALREADY = new Text(
			"MSG_QUESTCREATOR_QUESTALREADY", file,
			"en_US", "&6QuestCreator >> &7You're already following this quest.",
			"fr_FR", "&6QuestCreator >> &7Vous êtes déjà en train de suivre cette quête.",
			"it_IT", Utils.asList("&6QuestCreator >> &7Stai già seguendo questa quest."),
			"pt_BR", Utils.asList("&6QuestCreator >> &7Você já está seguindo essa missão."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7你已经在进行这个任务了。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7Ya estas realizando esta misión"),
			"lt_LT", Utils.asList("&6QuestCreator >> &7Jūs jau pradėjote šią misiją."),
			"zh_TW", Utils.asList("&6QuestCreator >> &7你已經在進行這個任務了。"),
			"pl_PL", Utils.asList("&6QuestCreator >> &7Śledzisz już to zadanie.")
			);

	public static final Text MSG_QUESTCREATOR_QUESTALREADYCOOP = new Text(
			"MSG_QUESTCREATOR_QUESTALREADYCOOP", file,
			"en_US", "&6QuestCreator >> &c{player} &7is already following this quest.",
			"fr_FR", "&6QuestCreator >> &c{player} &7est déjà en train de suivre cette quête.",
			"pt_BR", Utils.asList("&6QuestCreator >> &c{player} &7já está seguindo essa missão."),
			"zh_CN", Utils.asList("&6QuestCreator >> &c{player} &7已经在进行这个任务了。"),
			"es_ES", Utils.asList("&6QuestCreator >> &c{player} &7esta realizando esta misión."),
			"lt_LT", Utils.asList("&6QuestCreator >> &c{player} &7jau pradėjo šią misiją."),
			"zh_TW", Utils.asList("&6QuestCreator >> &c{player} &7已經在進行這個任務了。"),
			"pl_PL", Utils.asList("&6QuestCreator >> &c{player} &7już śledzi to zadanie.")
			);

	public static final Text MSG_QUESTCREATOR_QUESTMAX = new Text(
			"MSG_QUESTCREATOR_QUESTMAX", file,
			"en_US", "&6QuestCreator >> &7You have too many active quests.",
			"fr_FR", "&6QuestCreator >> &7Vous avez déjà trop de quêtes actives.",
			"pt_BR", Utils.asList("&6QuestCreator >> &7Você tem muitas missões ativas."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7你已有过多的进行中任务。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7No puedes empezar más que &c{max} &7misiones{plural}."),
			"lt_LT", Utils.asList("&6QuestCreator >> &7Jūs turite perdaug aktyvių misijų."),
			"zh_TW", Utils.asList("&6QuestCreator >> &7你已經有太多個執行中任務。"),
			"pl_PL", Utils.asList("&6QuestCreator >> &7Masz za dużo rozpoczętych zadań.")
			);

	public static final Text MSG_QUESTCREATOR_QUESTMAXCOOP = new Text(
			"MSG_QUESTCREATOR_QUESTMAXCOOP", file,
			"en_US", "&6QuestCreator >> &c{player} &7already has too many actuve quests.",
			"fr_FR", "&6QuestCreator >> &c{player} &7a déjà trop de quêtes active..",
			"pt_BR", Utils.asList("&6QuestCreator >> &c{player} &7já tem muitas missões ativas."),
			"zh_CN", Utils.asList("&6QuestCreator >> &c{player} &7已有过多的进行中任务。"),
			"es_ES", Utils.asList("&6QuestCreator >> &c{player} &7ya posee demasiadas misiones activas"),
			"lt_LT", Utils.asList("&6QuestCreator >> &c{player} &7turi perdaug aktyvių misijų."),
			"zh_TW", Utils.asList("&6QuestCreator >> &c{player} &7已經有太多個執行中任務。"),
			"pl_PL", Utils.asList("&6QuestCreator >> &c{player} &7ma za dużo rozpoczętych zadań.")
			);

	public static final Text MSG_QUESTCREATOR_QUESTMAXGROUP = new Text(
			"MSG_QUESTCREATOR_QUESTMAXGROUP", file,
			"en_US", "&6QuestCreator >> &7You have too many quests from the same group.",
			"fr_FR", "&6QuestCreator >> &7Vous avez trop de quêtes du même groupe.",
			"pt_BR", Utils.asList("&6QuestCreator >> &7Você tem muitas missões do mesmo grupo."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7你已在相同任务组内接取了过多的任务。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7Ya estás realizando demasiadas misiones del mismo grupo"),
			"lt_LT", Utils.asList("&6QuestCreator >> &7Jūs turite per daug misijų iš tos pačios grupės."),
			"zh_TW", Utils.asList("&6QuestCreator >> &7你有太多個相同任務組別的任務。"),
			"pl_PL", Utils.asList("&6QuestCreator >> &7Masz za dużo rozpoczętych zadań z tej samej grupy.")
			);

	public static final Text MSG_QUESTCREATOR_QUESTMAXGROUPCOOP = new Text(
			"MSG_QUESTCREATOR_QUESTMAXGROUPCOOP", file,
			"en_US", "&6QuestCreator >> &c{player} &7has too many quests from the same group.",
			"fr_FR", "&6QuestCreator >> &c{player} &7a trop de quêtes du même groupe.",
			"pt_BR", Utils.asList("&6QuestCreator >> &c{player} &7tem muitas missões do mesmo grupo."),
			"zh_CN", Utils.asList("&6QuestCreator >> &c{player} &7已在相同任务组内接取了过多的任务。"),
			"es_ES", Utils.asList("&6QuestCreator >> &c{player} &7ya está realizando demasiadas misiones del"),
			"lt_LT", Utils.asList("&6QuestCreator >> &c{player} &7turi per daug misijų iš tos pačios grupės."),
			"zh_TW", Utils.asList("&6QuestCreator >> &c{player} &7有太多個相同組別的任務。"),
			"pl_PL", Utils.asList("&6QuestCreator >> &c{player} &7masz za dużo rozpoczętych zadań z tej samej grupy.")
			);

	public static final Text MSG_QUESTCREATOR_QUESTPREVIOUSGROUP = new Text(
			"MSG_QUESTCREATOR_QUESTPREVIOUSGROUP", file,
			"en_US", "&6QuestCreator >> &7You need to complete the previous group quest first.",
			"fr_FR", "&6QuestCreator >> &7Vous devez d'abord compléter la quête précédente du groupe.",
			"pt_BR", Utils.asList("&6QuestCreator >> &7Você precisa completar a missão do grupo anterior primeiro."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7你需要先完成前置任务组中的任务。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7Debes completar la misión de grupo anterior primero."),
			"lt_LT", Utils.asList("&6QuestCreator >> &7Pirmiausia turite atlikti ankstesnę grupės misiją."),
			"zh_TW", Utils.asList("&6QuestCreator >> &7你必須要先完成在這任務組別之前的任務。"),
			"pl_PL", Utils.asList("&6QuestCreator >> &7Najpierw musisz ukończyć poprzednie zadanie kooperacyjne.")
			);

	public static final Text MSG_QUESTCREATOR_QUESTPREVIOUSGROUPCOOP = new Text(
			"MSG_QUESTCREATOR_QUESTPREVIOUSGROUPCOOP", file,
			"en_US", "&6QuestCreator >> &c{player} &7needs to complete the previous group quest first.",
			"fr_FR", "&6QuestCreator >> &c{player} &7doit d'abord compléter la quête précédente du groupe.",
			"pt_BR", Utils.asList("&6QuestCreator >> &c{player} &7precisa completar a missão do grupo anterior primeiro."),
			"zh_CN", Utils.asList("&6QuestCreator >> &c{player} &7需要先完成前置任务组中的任务。"),
			"es_ES", Utils.asList("&6QuestCreator >> &c{player} &7debe completar la misión de grupo anterior"),
			"lt_LT", Utils.asList("&6QuestCreator >> &c{player} &7neturi užbaigęs ankstesnės grupių misijos."),
			"zh_TW", Utils.asList("&6QuestCreator >> &c{player} &7必須要先完成在這任務組別之前的任務。"),
			"pl_PL", Utils.asList("&6QuestCreator >> &c{player} &7najpierw musi ukończyć poprzednie zadanie kooperacyjne.")
			);

	public static final Text MSG_QUESTCREATOR_QUESTALREADYCOMPLETED = new Text(
			"MSG_QUESTCREATOR_QUESTALREADYCOMPLETED", file,
			"en_US", "&6QuestCreator >> &7You already completed this quest.",
			"fr_FR", "&6QuestCreator >> &7Vous avez déjà complété cette quête.",
			"pt_BR", Utils.asList("&6QuestCreator >> &7Você já completou essa missão."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7你已经完成了该任务。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7Ya has completado esta misión"),
			"lt_LT", Utils.asList("&6QuestCreator >> &7Jūs jau užbaigėte šią misiją."),
			"zh_TW", Utils.asList("&6QuestCreator >> &7你已經完成了任務&c {quest} &7。"),
			"pl_PL", Utils.asList("&6QuestCreator >> &7Ukończyłeś już to zadanie.")
			);

	public static final Text MSG_QUESTCREATOR_QUESTALREADYCOMPLETEDCOOP = new Text(
			"MSG_QUESTCREATOR_QUESTALREADYCOMPLETEDCOOP", file,
			"en_US", "&6QuestCreator >> &c{player} &7already completed this quest.",
			"fr_FR", "&6QuestCreator >> &c{player} &7a déjà complété cette quête.",
			"pt_BR", Utils.asList("&6QuestCreator >> &c{player} &7já completou essa quest."),
			"zh_CN", Utils.asList("&6QuestCreator >> &c{player} &7已经完成了该任务。"),
			"es_ES", Utils.asList("&6QuestCreator >> &c{player} &7ya ha completado esta misión"),
			"lt_LT", Utils.asList("&6QuestCreator >> &c{player} &7jau turi užbaigęs šią misiją."),
			"zh_TW", Utils.asList("&6QuestCreator >> &c{player} &7已经完成了這個任务。"),
			"pl_PL", Utils.asList("&6QuestCreator >> &c{player} &7ukończył już to zadanie.")
			);

	public static final Text MSG_QUESTCREATOR_QUESTMAXINSTANCES = new Text(
			"MSG_QUESTCREATOR_QUESTMAXINSTANCES", file,
			"en_US", "&6QuestCreator >> &7Too many players are following this quest.",
			"fr_FR", "&6QuestCreator >> &7Trop de joueurs suivent cette quête.",
			"it_IT", Utils.asList("&6QuestCreator >> &7Troppi giocatori stanno seguendo questa quest."),
			"pt_BR", Utils.asList("&6QuestCreator >> &7Muitos jogadores estão seguindo essa missão."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7接受这个任务的玩家太多了。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7Demasiados jugadores están realizando esta misión"),
			"lt_LT", Utils.asList("&6QuestCreator >> &7Perdaug žaidėjų šiuo metu dirba ties šia misija."),
			"zh_TW", Utils.asList("&6QuestCreator >> &7同時進行這個任務的玩家太多了。"),
			"pl_PL", Utils.asList("&6QuestCreator >> &7Zbyt wielu graczy śledzi to zadanie.")
			);

	public static final Text MSG_QUESTCREATOR_NOPERMISSIONCOOP = new Text(
			"MSG_QUESTCREATOR_NOPERMISSIONCOOP", file,
			"en_US", "&6QuestCreator >> &c{player} &7doesn't has the permission to start this quest.",
			"fr_FR", "&6QuestCreator >> &c{player} &7n'a pas la permission de démarrer cette quête.",
			"pt_BR", Utils.asList("&6QuestCreator >> &c{player} &7não tem permissão para começar esta missão."),
			"zh_CN", Utils.asList("&6QuestCreator >> &c{player} &7没有权限开始这个任务。"),
			"es_ES", Utils.asList("&6QuestCreator >> &c{player} &7no posee permiso para comenzar esta misión"),
			"lt_LT", Utils.asList("&6QuestCreator >> &c{player} &7neturi leidimo pradėti šios misijos."),
			"zh_TW", Utils.asList("&6QuestCreator >> &c{player} &7沒有權限開始這個任務。"),
			"pl_PL", Utils.asList("&6QuestCreator >> &c{player} &7nie ma wystarczających uprawnień, aby rozpocząć to zadanie.")
			);

	public static final Text MSG_QUESTCREATOR_DISALLOWEDWORLD = new Text(
			"MSG_QUESTCREATOR_DISALLOWEDWORLD", file,
			"en_US", "&6QuestCreator >> &7You're in a disallowed world for this quest.",
			"fr_FR", "&6QuestCreator >> &7Vous êtes dans un monde interdit pour cette quête.",
			"pt_BR", Utils.asList("&6QuestCreator >> &7Você está em um mundo proibido para essa missão."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7你所在的世界不能进行该任务。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7Te encuentras en un mundo no permitido para esta misión"),
			"lt_LT", Utils.asList("&6QuestCreator >> &7Jūs esate neleistame pasaulyje su šia misija."),
			"zh_TW", Utils.asList("&6QuestCreator >> &7你所在的世界不能進行這個任務。"),
			"pl_PL", Utils.asList("&6QuestCreator >> &7Jesteś w niedozwolonym świecie dla tego zadania.")
			);

	public static final Text MSG_QUESTCREATOR_DISALLOWEDWORLDCOOP = new Text(
			"MSG_QUESTCREATOR_DISALLOWEDWORLDCOOP", file,
			"en_US", "&6QuestCreator >> &c{player} &7is in a disallowed world for this quest.",
			"fr_FR", "&6QuestCreator >> &c{player} &7est dans un monde interdit pour cette quête.",
			"pt_BR", Utils.asList("&6QuestCreator >> &c{player} &7está em um mundo proibido para esta busca."),
			"zh_CN", Utils.asList("&6QuestCreator >> &c{player} &7所在的世界不能进行该任务。"),
			"es_ES", Utils.asList("&6QuestCreator >> &c{player} &7se encuentra en un mundo no permitido para"),
			"lt_LT", Utils.asList("&6QuestCreator >> &c{player} &7yra neleistame pasaulyje su šia misija."),
			"zh_TW", Utils.asList("&6QuestCreator >> &c{player} &7所在的世界不能進行這個任務。"),
			"pl_PL", Utils.asList("&6QuestCreator >> &c{player} &7jest w niedozwolonym świecie dla tego zadania.")
			);

	public static final Text MSG_QUESTCREATOR_COOPOFFLINE = new Text(
			"MSG_QUESTCREATOR_COOPOFFLINE", file,
			"en_US", "&6Quest {quest} >> &7Player &c{player} &7is offline, so couldn't add him to the current coop quest.",
			"fr_FR", "&6Quest {quest} >> &7Le joueur &c{player} &7est hors-ligne, impossible de l'ajouter à la quête en coopération actuelle.",
			"it_IT", Utils.asList("&6Quest {quest} >> &7il giocatore &c{player} &7è offline, per quest non puoi aggiungerlo nelle quest di coop."),
			"pt_BR", Utils.asList("&6Quest {quest} >> &7Jogador &c{player} &7está offline, então não poderia adicioná-lo à missão atual do coop."),
			"zh_CN", Utils.asList("&6Quest {quest} >> &7玩家 &c{player} &7不在线, 因此无法邀请他到任务队伍中。"),
			"es_ES", Utils.asList("&6Quest {quest} >> &7Player &c{player} &7está desconectado, entonces no"),
			"lt_LT", Utils.asList("&6Quest {quest} >> &7Žaidėjas &c{player} &7yra atsijungęs, todėl negalite"),
			"zh_TW", Utils.asList("&6QuestCreator >> &a{quest} &7玩家 &c{player} &7不在線上, 所以無法邀請他到任務隊伍中."),
			"pl_PL", Utils.asList("&6Zadanie {quest} >> &7Gracz &c{player} &7jest niedostępny, więc nie można go dodać do zadania kooperacyjnego.")
			);

	public static final Text MSG_QUESTCREATOR_PREVIOUSNOTCOMPLETED = new Text(
			"MSG_QUESTCREATOR_PREVIOUSNOTCOMPLETED", file,
			"en_US", "&cPlease complete the previous quest first !",
			"fr_FR", "&cComplétez d'abord la quête précédente !",
			"it_IT", Utils.asList("&cPrima completa la quest precedente!"),
			"pt_BR", Utils.asList("&cPor favor complete a missão anterior primeiro!"),
			"zh_CN", Utils.asList("&c请先完成上一个任务!"),
			"es_ES", Utils.asList("&cPor favor, complete la misión anterior primero."),
			"lt_LT", Utils.asList("&cPrašome pirmiau užbaigti ankstesnę misiją !"),
			"zh_TW", Utils.asList("&c請先完成前一個任務!"),
			"pl_PL", Utils.asList("&cNajpierw ukończ poprzednie zadanie!")
			);

	public static final Text MSG_QUESTCREATOR_CANTSTOPQUEST = new Text(
			"MSG_QUESTCREATOR_CANTSTOPQUEST", file,
			"en_US", "&6QuestCreator >> &7You can't stop quest &c{quest}&7.",
			"fr_FR", "&6QuestCreator >> &7Vous ne pouvez pas arrêter la quête &c{quest}&7.",
			"pt_BR", Utils.asList("&6QuestCreator >> &7Você não pode parar a missao &c{quest}&7."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7你不能终止任务 &c{quest}&7。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7No puedes interrumpir la misión &c{quest}&7."),
			"lt_LT", Utils.asList("&6QuestCreator >> &7Jūs negalite nutraukti šios misijos &c{quest}&7."),
			"zh_TW", Utils.asList("&6QuestCreator >> &7你不能停止任務 &c{quest}&7."),
			"pl_PL", Utils.asList("&6QuestCreator >> &7Nie możesz zatrzymać zadania &c{quest}&7.")
			);

	public static final Text MSG_QUESTCREATOR_CANTLEAVECOOPQUEST = new Text(
			"MSG_QUESTCREATOR_CANTLEAVECOOPQUEST", file,
			"en_US", "&6QuestCreator >> &7You can't leave coop quest &c{quest}&7, otherwise it wouldn't have enough players. Ask the quest leader to stop it.",
			"fr_FR", "&6QuestCreator >> &7Vous ne pouvez pas quitter la quête en coopération &c{quest}&7, sinon elle n'aurait pas assez de joueurs. Demandez au leader de la quête de l'arrêter.",
			"es_ES", Utils.asList("&6QuestCreator >> &7No puedes salir de la misión &c{quest}&7, de lo contrario"),
			"zh_TW", Utils.asList("&6QuestCreator >> &7你不能退出 &c{quest} &7的組隊任務,更糟糕的是你會害其他人無法順利完成任務。 如果必要可以請隊長取消任務。"),
			"pl_PL", Utils.asList("&6QuestCreator >> &7Nie możesz opuścić zadania kooperacyjnego &c{quest}&7, ponieważ nie byłoby wystarczającej liczby graczy. Poproś lidera zadania, aby je zatrzymał.")
			);

	public static final Text MSG_QUESTCREATOR_STOPQUEST = new Text(
			"MSG_QUESTCREATOR_STOPQUEST", file,
			"en_US", "&6QuestCreator >> &7You stopped quest &c{quest} &7for &c{player}&7.",
			"fr_FR", "&6QuestCreator >> &7Vous avez arrêté la quête &c{quest} &7pour &c{player}&7.",
			"it_IT", Utils.asList("&6QuestCreator >> &7Hai fermato la quest &c{quest} &7per &c{player}&7."),
			"pt_BR", Utils.asList("&6QuestCreator >> &7Você parou a missao &c{quest} &7para &c{player}&7."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7你终止了&c{player}的 &c{quest} &7任务。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7Has interrumpido la misión &c{quest} &7para &c{player}&7."),
			"lt_LT", Utils.asList("&6QuestCreator >> &7Jūs sustabdėte misija pavadinimu &c{quest} &7žaidėjui"),
			"zh_TW", Utils.asList("&6QuestCreator >> &7你停止了&c{player}&7的 &c{quest} &7任務。"),
			"pl_PL", Utils.asList("&6QuestCreator >> &7Zatrzymałeś zadanie &c{quest} &7dla &c{player}&7.")
			);

	public static final Text MSG_QUESTCREATOR_STOPQUESTBY = new Text(
			"MSG_QUESTCREATOR_STOPQUESTBY", file,
			"en_US", "&6QuestCreator >> &c{player} &7stopped your quest &c{quest}&7.",
			"fr_FR", "&6QuestCreator >> &c{player} &7a arrêté votre quête &c{quest}&7.",
			"it_IT", Utils.asList("&6QuestCreator >> &c{player} &7ha fermato la tua quest &c{quest}&7."),
			"pt_BR", Utils.asList("&6QuestCreator >> &c{player} &7parou sua busca &c{quest}&7."),
			"zh_CN", Utils.asList("&6QuestCreator >> &c{player} &7终止了你的任务 &c{quest}&7。"),
			"es_ES", Utils.asList("&6QuestCreator >> &c{player} &7ha interrumpido tu misión &c{quest}&7."),
			"lt_LT", Utils.asList("&6QuestCreator >> &c{player} &7buvo nutraukta jūsų misija &c{quest}&7."),
			"zh_TW", Utils.asList("&6QuestCreator >> &c{player} &7停止了你的任務 &c{quest}&7。"),
			"pl_PL", Utils.asList("&6QuestCreator >> &c{player} &7zatrzymał twoje zdanie &c{quest}&7.")
			);

	public static final Text MSG_QUESTCREATOR_RESETQUEST = new Text(
			"MSG_QUESTCREATOR_RESETQUEST", file,
			"en_US", "&6QuestCreator >> &7You reinitialized quest history &c{quest} &7for &c{player}&7.",
			"fr_FR", "&6QuestCreator >> &7Vous avez réinitialisé l'historique de la quête &c{quest} &7pour &c{player}&7.",
			"it_IT", Utils.asList("&6QuestCreator >> &7Hai resettato le quest &c{quest} &7per &c{player}&7."),
			"pt_BR", Utils.asList("&6QuestCreator >> &7Você reinicializou o histórico de missões &c{quest} &7para &c{player}&7."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7你重置了&c{player}&7的任务纪录 &c{quest}。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7Has reanudado la historia de misión &c{quest} &7de &c{player}&7."),
			"lt_LT", Utils.asList("&6QuestCreator >> &7Jūs iš naujo inicijavote misijos istoriją &c{quest}"),
			"zh_TW", Utils.asList("&6QuestCreator >> &7你重置了&c{player}&7的 &c{quest} &7任務紀錄。"),
			"pl_PL", Utils.asList("&6QuestCreator >> &7Zainicjowałeś historię zadania &c{quest} &7dla &c{player}&7.")
			);

	public static final Text MSG_QUESTCREATOR_RESETQUESTBY = new Text(
			"MSG_QUESTCREATOR_RESETQUESTBY", file,
			"en_US", "&6QuestCreator >> &c{player} &7reinitialized your quest history for &c{quest}&7.",
			"fr_FR", "&6QuestCreator >> &c{player} &7a réinitialisé votre historique pour la quête &c{quest}&7.",
			"it_IT", Utils.asList("&6QuestCreator >> &c{player} &7ha resettato le tue quest per &c{quest}&7."),
			"pt_BR", Utils.asList("&6QuestCreator >> &c{player} &7reinicializou seu histórico de missões para &c{quest}&7."),
			"zh_CN", Utils.asList("&6QuestCreator >> &c{player} &7重置了你的任务纪录 &c{quest}&7。"),
			"es_ES", Utils.asList("&6QuestCreator >> &c{player} &7Ha reiniciado su historial de la misión para"),
			"lt_LT", Utils.asList("&6QuestCreator >> &c{player} &7iš naujo inicijuota jūsų misijos &c{quest}"),
			"zh_TW", Utils.asList("&6QuestCreator >> &c{player} &7重置了你的 &c{quest} &7任務紀錄。"),
			"pl_PL", Utils.asList("&6QuestCreator >> &c{player} &7zainicjował twoją historię zadania &c{quest}&7.")
			);

	public static final Text MSG_QUESTCREATOR_RESETQUESTNPCS = new Text(
			"MSG_QUESTCREATOR_RESETQUESTNPCS", file,
			"en_US", "&6QuestCreator >> &7You reinitialized quest NPCs &c{quest} &7for &c{player}&7.",
			"fr_FR", "&6QuestCreator >> &7Vous avez réinitialisé les NPCs de la quête &c{quest} &7pour &c{player}&7.",
			"es_ES", Utils.asList("&6QuestCreator >> &7Has re inicializado la misión por NPCs &c{quest} &7para &c{player}&7."),
			"zh_TW", Utils.asList("&6QuestCreator >> &7你幫 &c{player} &7重置了 &c{quest} &7的任務NPC。"),
			"pl_PL", Utils.asList("&6QuestCreator >> &7Zainicjowałeś zadanie NPC &c{quest} &7dla &c{player}&7.")
			);

	public static final Text MSG_QUESTCREATOR_RESETQUESTNPCSBY = new Text(
			"MSG_QUESTCREATOR_RESETQUESTNPCSBY", file,
			"en_US", "&6QuestCreator >> &c{player} &7reinitialized your quest NPCs for &c{quest}&7.",
			"fr_FR", "&6QuestCreator >> &c{player} &7a réinitialisé votre NPCs pour la quête &c{quest}&7.",
			"es_ES", Utils.asList("&6QuestCreator >> &c{player} &7ha re inicializado tu misión por NPCs &c{quest}&7."),
			"zh_TW", Utils.asList("&6QuestCreator >> &c{player} &7重置了你的 &c{quest} &7的任務NPC。"),
			"pl_PL", Utils.asList("&6QuestCreator >> &c{player} &7zainicjował twoje zadanie NPC &c{quest}&7.")
			);

	public static final Text MSG_QUESTCREATOR_RESETPOOL = new Text(
			"MSG_QUESTCREATOR_RESETPOOL", file,
			"en_US", "&6QuestCreator >> &7You reinitialized quest pool history &c{pool} &7for &c{player}&7.",
			"fr_FR", "&6QuestCreator >> &7Vous avez réinitialisé l'historique du pool de quêtes &c{pool} &7pour &c{player}&7.",
			"pt_BR", Utils.asList("&6QuestCreator >> &7Você reinicializou o histórico do pool de missões &c{pool} &7para"),
			"zh_CN", Utils.asList("&6QuestCreator >> &7你重置了玩家&c{player}&7的 &c{pool}&7 任务池的记录。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7Has reanudado el grupo de historias de misión &c{pool}"),
			"lt_LT", Utils.asList("&6QuestCreator >> &7Jūs išnaujo atstatėte misijos [ POOL-Baseinų ] istoriją"),
			"zh_TW", Utils.asList("&6QuestCreator >> &7你幫 &c{player} &7重置了 &c{pool} &7任務池紀錄。"),
			"pl_PL", Utils.asList("&6QuestCreator >> &7Zainicjowałeś histroię puli zadań na &c{pool} &7dla")
			);

	public static final Text MSG_QUESTCREATOR_RESETPOOLBY = new Text(
			"MSG_QUESTCREATOR_RESETPOOLBY", file,
			"en_US", "&6QuestCreator >> &c{player} &7reinitialized your quest pool history for &c{pool}&7.",
			"fr_FR", "&6QuestCreator >> &c{player} &7a réinitialisé votre historique pour le pool de quêtes &c{pool}&7.",
			"pt_BR", Utils.asList("&6QuestCreator >> &c{player} &7reinicializou seu histórico do pool de missões para"),
			"zh_CN", Utils.asList("&6QuestCreator >> &7玩家&c{player}&7重置了你的 &c{pool}&7 任务池的记录。"),
			"es_ES", Utils.asList("&6QuestCreator >> &c{player} &7ha reanudado tu grupo de historias de misión"),
			"lt_LT", Utils.asList("&6QuestCreator >> &c{player} &7Buvo iš naujo nustatyta misijos [ POOL-Baseinų"),
			"zh_TW", Utils.asList("&6QuestCreator >> &c{player} &7重置了你的 &c{pool}&7 任務池紀錄。"),
			"pl_PL", Utils.asList("&6QuestCreator >> &c{player} &7zainicjował twoją histroię puli zadań na")
			);

	public static final Text MSG_QUESTCREATOR_SETCOMPLETEDQUEST = new Text(
			"MSG_QUESTCREATOR_SETCOMPLETEDQUEST", file,
			"en_US", "&6QuestCreator >> &7You set quest history of quest &a{quest} &7to &a{amount} &7completion{plural} for &a{player}&7.",
			"fr_FR", "&6QuestCreator >> &7Vous avez défini l'historique de la quête &a{quest} &7à &a{amount} &7complétion{plural} pour &a{player}&7.",
			"pt_BR", Utils.asList("&6QuestCreator >> &7Você definiu a história da missão &a{quest} &7para &a{amount}"),
			"zh_CN", Utils.asList("&6QuestCreator >> &7你将&a {player} &7的 &a{quest} &7 任务记录设置为:&a{amount}&7完成{plural}。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7Has colocado la historia de la misión &a{quest} &7en"),
			"lt_LT", Utils.asList("&6QuestCreator >> &7Jūs nustatėte misiją &a{quest} &7į &a{amount} &7kaip"),
			"zh_TW", Utils.asList("&6QuestCreato r>> &7你將 &a{player} &7的 &a{quest} &7任務紀錄設置為: &a{amount} &a完成{plural}。"),
			"pl_PL", Utils.asList("&6QuestCreator >> &7Ustawiłeś historię zadania &a{quest} &7na &a{amount}")
			);

	public static final Text MSG_QUESTCREATOR_SETCOMPLETEDQUESTBY = new Text(
			"MSG_QUESTCREATOR_SETCOMPLETEDQUESTBY", file,
			"en_US", "&6QuestCreator >> &c{player} &7set your history of quest &a{quest} &7to &a{amount} &7completion{plural}.",
			"fr_FR", "&6QuestCreator >> &c{player} &7a défini votre historique de la quête &a{quest} &7à &a{amount} &7complétion{plural}.",
			"pt_BR", Utils.asList("&6QuestCreator >> &c{player} &7definiu seu histórico de missão &a{quest} &7para"),
			"zh_CN", Utils.asList("&6QuestCreator >> &c{player} &7将你的 &a{quest} &7 任务记录设置为:&a{amount}&7完成{plural}。"),
			"es_ES", Utils.asList("&6QuestCreator >> &c{player} &7ha colocado la historia de la misión &a{quest}"),
			"lt_LT", Utils.asList("&6QuestCreator >> &c{player} &7nustatyta jūsų istorija misijos &a{quest}"),
			"zh_TW", Utils.asList("&6QuestCreator >> &c{player} &7將你的 &a{quest} &7任務記錄設置為: &a{amount} &a完成{plural}。"),
			"pl_PL", Utils.asList("&6QuestCreator >> &c{player} &7ustawił twoją historię zadania &a{quest} &7na")
			);

	public static final Text MSG_QUESTCREATOR_RESETALL = new Text(
			"MSG_QUESTCREATOR_RESETALL", file,
			"en_US", "&6QuestCreator >> &7You reinitialized quest history for &c{player}&7.",
			"fr_FR", "&6QuestCreator >> &7Vous avez réinitializé l'historique de quêtes &7pour &c{player}&7.",
			"it_IT", Utils.asList("&6QuestCreator >> &7Hai resettato le quest per &c{player}&7."),
			"pt_BR", Utils.asList("&6QuestCreator >> &7Você reinicializou o histórico de missões para &c{player}&7."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7你重置了&c{player}&7的任务纪录。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7Has reanudado el historial de misión para el jugador"),
			"lt_LT", Utils.asList("&6QuestCreator >> &7Jūs iš naujo nustatėte visų misijų istoriją žaidėjui"),
			"zh_TW", Utils.asList("&6QuestCreator>> &7你重置了 &c{player} &7的任務紀錄。"),
			"pl_PL", Utils.asList("&6QuestCreator >> &7Zainicjowałeś historię zadań dla &c{player}&7.")
			);

	public static final Text MSG_QUESTCREATOR_RESETALLBY = new Text(
			"MSG_QUESTCREATOR_RESETALLBY", file,
			"en_US", "&6QuestCreator >> &c{player} &7reinitialized your quest history.",
			"fr_FR", "&6QuestCreator >> &c{player} &7a réinitialisé votre historique de quêtes.",
			"it_IT", Utils.asList("&6QuestCreator >> &c{player} &7ha resettato le tue quest."),
			"pt_BR", Utils.asList("&6QuestCreator >> &c{player} &7reinicializou seu histórico de missões."),
			"zh_CN", Utils.asList("&6QuestCreator >> &c{player} &7重置了你的任务纪录。"),
			"es_ES", Utils.asList("&6QuestCreator >> &c{player} &7ha reanudado tu historial de misión"),
			"lt_LT", Utils.asList("&6QuestCreator >> &c{player} &7atstatytos iš naujo jūsų misijų istorijos."),
			"zh_TW", Utils.asList("&6QuestCreator>> &c{player} &7重置了你的任務紀錄。"),
			"pl_PL", Utils.asList("&6QuestCreator >> &c{player} &7zainicjował twoją historię zadań.")
			);

	public static final Text MSG_QUESTCREATOR_RESETALLNPCS = new Text(
			"MSG_QUESTCREATOR_RESETALLNPCS", file,
			"en_US", "&6QuestCreator >> &7You reinitialized quest NPCs for &c{player}&7.",
			"fr_FR", "&6QuestCreator >> &7Vous avez réinitializé les NPCs de quêtes &7pour &c{player}&7.",
			"es_ES", Utils.asList("&6QuestCreator >> &7Has re inicializado las misiones por NPCs para &c{player}&7."),
			"zh_TW", Utils.asList("&6QuestCreator>> &7你重置了 &c{player} &7的任務NPC。"),
			"pl_PL", Utils.asList("'&6QuestCreator >> &7Zainicjowałeś zadania NPC dla &c{player}&7.")
			);

	public static final Text MSG_QUESTCREATOR_RESETALLNPCSBY = new Text(
			"MSG_QUESTCREATOR_RESETALLNPCSBY", file,
			"en_US", "&6QuestCreator >> &c{player} &7reinitialized your quest history.",
			"fr_FR", "&6QuestCreator >> &c{player} &7a réinitialisé votre historique de quêtes.",
			"es_ES", Utils.asList("&6QuestCreator >> &c{player} &7reinicío tu historial de misiones."),
			"zh_TW", Utils.asList("&6QuestCreator >> &c{player} &7重置了你的任務紀錄。"),
			"pl_PL", Utils.asList("&6QuestCreator >> &c{player} &7zainicjował historię twoich zadań.")
			);

	public static final Text MSG_QUESTCREATOR_RESETPOOLALL = new Text(
			"MSG_QUESTCREATOR_RESETPOOLALL", file,
			"en_US", "&6QuestCreator >> &7You reinitialized quest pool history for &c{player}&7.",
			"fr_FR", "&6QuestCreator >> &7Vous avez réinitializé l'historique de pools de quêtes &7pour &c{player}&7.",
			"pt_BR", Utils.asList("&6QuestCreator >> &7Você reinicializou o histórico do pool de missões para &c{player}&7."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7你重置了&c{player}&7的任务池记录。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7Has reanudado el historial de grupo de misiones para"),
			"lt_LT", Utils.asList("&6QuestCreator >> &7Jūs išnaujo nustatėte misijų [ POOL-BASEINŲ ] istoriją"),
			"zh_TW", Utils.asList("&6QuestCreator>> &7你重置了 &c{player} &7的任務池紀錄。"),
			"pl_PL", Utils.asList("&6QuestCreator >> &7Zainicjowałeś historię zadań dla &c{player}&7.")
			);

	public static final Text MSG_QUESTCREATOR_RESETPOOLALLBY = new Text(
			"MSG_QUESTCREATOR_RESETPOOLALLBY", file,
			"en_US", "&6QuestCreator >> &c{player} &7reinitialized your quest pool history.",
			"fr_FR", "&6QuestCreator >> &c{player} &7a réinitialisé votre historique de pools de quêtes.",
			"pt_BR", Utils.asList("&6QuestCreator >> &c{player} &7reinicializou seu histórico do pool de missões."),
			"zh_CN", Utils.asList("&6QuestCreator >> &c{player}&7重置了你的任务池记录。"),
			"es_ES", Utils.asList("&6QuestCreator >> &c{player} &7ha reanudado tu historial de grupos de misiones"),
			"lt_LT", Utils.asList("&6QuestCreator >> &c{player} &7buvo išnaujo nustatyta misijų [ POOL-BASEINŲ"),
			"zh_TW", Utils.asList("&6QuestCreator >> &c{player} &7重置了你的任務池紀錄。"),
			"pl_PL", Utils.asList("&6QuestCreator >> &c{player} &7zainicjował historię twojej puli zadań.")
			);

	public static final Text MSG_QUESTCREATOR_SKIPOBJECT = new Text(
			"MSG_QUESTCREATOR_SKIPOBJECT", file,
			"en_US", "&6QuestCreator >> &7You skipped active objects of quest &c{quest} &7for &c{player}&7.",
			"fr_FR", "&6QuestCreator >> &7Vous avez passé les objects actifs de la quête &c{quest} &7pour &c{player}&7.",
			"it_IT", Utils.asList("&6QuestCreator >> &7Hai passato gli obbiettivi attivi della quest &c{quest} &7per"),
			"pt_BR", Utils.asList("&6QuestCreator >> &7Você pulou objetos ativos de missão &c{quest} &7para"),
			"zh_CN", Utils.asList("&6QuestCreator >> &7你跳过了玩家&c{player}&7的&c{quest}的任务目标。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7Has salteado objetos activos de misión &c{quest} &7para"),
			"lt_LT", Utils.asList("&6QuestCreator >> &7Jūs praleidote aktyvius objektus misijoje &c{quest}"),
			"zh_TW", Utils.asList("&6QuestCreator >> &7你跳過了 &c{player} &7在  &c{quest} 當前的任務目標。"),
			"pl_PL", Utils.asList("&6QuestCreator >> &7Pominąłeś aktywne obiekty zadania &c{quest} &7dla")
			);

	public static final Text MSG_QUESTCREATOR_SKIPOBJECTBY = new Text(
			"MSG_QUESTCREATOR_SKIPOBJECTBY", file,
			"en_US", "&6QuestCreator >> &c{player} &7skipped active objects of your quest &c{quest}&7.",
			"fr_FR", "&6QuestCreator >> &c{player} &7a passé les objects active de votre quête &c{quest}&7.",
			"it_IT", Utils.asList("&6QuestCreator >> &c{player} &7ha passato gli obbiettivi attivi della tua quest &c{quest}&7."),
			"pt_BR", Utils.asList("&6QuestCreator >> &c{player} &7o jogador pulou objetos ativos da sua missão &c{quest}&7."),
			"zh_CN", Utils.asList("&6QuestCreator >> &c{player} &7跳过了你&c{quest}&7任务的目标。"),
			"es_ES", Utils.asList("&6QuestCreator >> &c{player} &7ha salteado objetos activos de tu misión"),
			"lt_LT", Utils.asList("&6QuestCreator >> &c{player} &7buvo praleisti katyvūs objektai jūsų misijoje"),
			"zh_TW", Utils.asList("&6QuestCreator >> &c{player} &7跳過了你當前在 &c{quest} &7的任務目標."),
			"pl_PL", Utils.asList("&6QuestCreator >> &c{player} &7pominął aktywne obiekty w twoim zadaniu &c{quest}&7.")
			);

	public static final Text MSG_QUESTCREATOR_GOTO = new Text(
			"MSG_QUESTCREATOR_GOTO", file,
			"en_US", "&6QuestCreator >> &7You went to to object &a{branch}.{object} &7of quest &a{quest} &7for &a{player}&7.",
			"fr_FR", "&6QuestCreator >> &7You êtes allé à l'objet &a{branch}.{object} &7de la quête &a{quest} &7pour &a{player}&7.",
			"it_IT", Utils.asList("&6QuestCreator >> &7Sei andato a concludere l'obbiettivo &a{branch}.{object} &7della quest &a{quest} &7per &a{player}&7."),
			"pt_BR", Utils.asList("&6QuestCreator >> &7Você foi para se opor &a{branch}.{object} &7da missão"),
			"zh_CN", Utils.asList("&6QuestCreator >> &7你到达了目标&a{branch}.&a{quest}任务的{object} ,&7玩家: &a{player}&7。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7Has cambiado el objeto &a{branch}.{object} &7de la misión"),
			"lt_LT", Utils.asList("&6QuestCreator >> &7Jūsų eitas objektas prieš tai &a{branch}.{object} &7misijoje"),
			"zh_TW", Utils.asList("&6QuestCreator >> &7你達到了目標&a{branch} &a{quest} &7任務的 &a{object} &7，玩家: &a{player}&7。"),
			"pl_PL", Utils.asList("&6QuestCreator >> &7Przeskoczyłeś do obiektu &a{branch}.{object} &7w zadaniu")
			);

	public static final Text MSG_QUESTCREATOR_GOTOBY = new Text(
			"MSG_QUESTCREATOR_GOTOBY", file,
			"en_US", "&6QuestCreator >> &a{player} &7went to object &a{branch}.{object} &7of quest &a{quest} &7for you.",
			"fr_FR", "&6QuestCreator >> &a{player} &7est allé à l'objet &a{branch}.{object} &7de la quête &a{quest} &7pour vous.",
			"it_IT", Utils.asList("&6QuestCreator >> &a{player} &7è all'obbiettivo &a{branch}.{object} &7della quest &a{quest} &7per voi."),
			"pt_BR", Utils.asList("&6QuestCreator >> &a{player} &7foi para o objeto &a{branch}.{object} &7da missão"),
			"zh_CN", Utils.asList("&6QuestCreator >> &a{player} &7到达了目标&a{branch}.&a{quest}任务的{object}。"),
			"es_ES", Utils.asList("&6QuestCreator >> &a{player} &7te ha cambiado el objeto de misión a &a{branch}.{object}"),
			"lt_LT", Utils.asList("&6QuestCreator >> &a{player} &7jūs pakeitėte misijos objektą į &a{branch}.{object}"),
			"zh_TW", Utils.asList("&6QuestCreator >> &a{player} &7達到了目標 &a{branch} &a{quest} &7任務的 &a{object}。"),
			"pl_PL", Utils.asList("&6QuestCreator >> &a{player} &7przeskoczyłeś do obiektu &a{branch}.{object} &7w twoim zadaniu")
			);

	public static final Text MSG_QUESTCREATOR_QUESTQUEUEPLACE = new Text(
			"MSG_QUESTCREATOR_QUESTQUEUEPLACE", file,
			"en_US", "&6Quest {quest} >> &7Your place in queue : &a{queue_place}&7/&a{queue_size}",
			"fr_FR", "&6Quête {quest} >> &7Votre place dans la file d'attente : &a{queue_place}&7/&a{queue_size}",
			"it_IT", Utils.asList("&6Quest {quest} >> &7Il tuo posto nella fila d'attesa : &a{queue_place}&7/&a{queue_size}"),
			"pt_BR", Utils.asList("&6Quest {quest} >> &7Seu lugar na fila : &a{queue_place}&7/&a{queue_size}"),
			"zh_CN", Utils.asList("&6Quest {quest} >> &7排队中: &a{queue_place}&7/&a{queue_size}"),
			"es_ES", Utils.asList("&6Quest {quest} >> &7Tu lugar en la cola : &a{queue_place}&7/&a{queue_size}"),
			"lt_LT", Utils.asList("&6Quest {quest} >> &7Tavo vieta eilėje : &a{queue_place}&7/&a{queue_size}"),
			"zh_TW", Utils.asList("&6Quest {quest} >> &7排隊中: &a{queue_place}&7/&a{queue_size}"),
			"pl_PL", Utils.asList("&6Zadanie {quest} >> &7Twoje miejsce w kolejce : &a{queue_place}&7/&a{queue_size}")
			);

	public static final Text MSG_QUESTCREATOR_JOURNALRESET = new Text(
			"MSG_QUESTCREATOR_JOURNALRESET", file,
			"en_US", "&6QuestCreator >> &7You reset quest journal of &c{player}&7.",
			"fr_FR", "&6QuestCreator >> &7Vous avez réinitialisé le journal de quêtes de &c{player}&7.",
			"it_IT", Utils.asList("&6QuestCreator >> &7Hai resettato il giornale delle quest di &c{player}&7."),
			"pt_BR", Utils.asList("&6QuestCreator >> &7Você redefine o diário de missões de &c{player}&7."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7你重置了玩家&c{player}&7的任务日志。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7Has reiniciado el diario de misiones para &c{player}&7."),
			"lt_LT", Utils.asList("&6QuestCreator >> &7Iš naujo nustatėte misijų žurnalą žaidėjui &c{player}&7."),
			"zh_TW", Utils.asList("&6QuestCreator >> &7你重置了玩家 &c{player} &7的任務日誌。"),
			"pl_PL", Utils.asList("&6QuestCreator >> &7Zresetowałeś dziennik zadań &c{player}&7.")
			);

	public static final Text MSG_QUESTCREATOR_JOURNALRESETBY = new Text(
			"MSG_QUESTCREATOR_JOURNALRESETBY", file,
			"en_US", "&6QuestCreator >> &c{player} &7reset your quest journal.",
			"fr_FR", "&6QuestCreator >> &c{player} &7a réinitialisé votre journal de quêtes.",
			"it_IT", Utils.asList("&6QuestCreator >> &c{player} &7ha resettato il tuo giornale delle quest."),
			"pt_BR", Utils.asList("&6QuestCreator >> &c{player} &7 redefiniu seu diário de missões."),
			"zh_CN", Utils.asList("&6QuestCreator >> &c{player} &7重置了你的任务日志。"),
			"es_ES", Utils.asList("&6QuestCreator >> &c{player} &7ha reiniciado tu diario de misiones"),
			"lt_LT", Utils.asList("&6QuestCreator >> &c{player} &7nustatė iš naujo jūsų misijų žurnalą."),
			"zh_TW", Utils.asList("&6QuestCreator >> &c{player} &7重置了你的任務日誌。"),
			"pl_PL", Utils.asList("&6QuestCreator >> &c{player} &7zresetował twój dziennik zadań.")
			);

	public static final Text MSG_QUESTCREATOR_JOURNALTOGGLEON = new Text(
			"MSG_QUESTCREATOR_JOURNALTOGGLEON", file,
			"en_US", "&6QuestCreator >> &7Your quest journal is now &ain your inventory&7.",
			"fr_FR", "&6QuestCreator >> &7Votre journal de quêtes est maintenant &adans votre inventaire&7.",
			"it_IT", Utils.asList("&6QuestCreator >> &7Il tuo giornale delle quest è &anel tuo inventario&7."),
			"pt_BR", Utils.asList("&6QuestCreator >> &7Seu diário de missões está agora &ano seu inventário&7."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7任务日志已&a放到你的背包内&7。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7Ahora posees el diario de misiones &aen tu inventorio"),
			"lt_LT", Utils.asList("&6QuestCreator >> &7Užduočių žurnalas buvo įdėtas &aį jūsų inventorių&7."),
			"zh_TW", Utils.asList("&6QuestCreator >> &7任務日誌已&a放到你的背包中&7。"),
			"pl_PL", Utils.asList("&6QuestCreator >> &7Twój dziennik zadań &ajest ponownie w twoim ekwipunku&7.")
			);

	public static final Text MSG_QUESTCREATOR_JOURNALTOGGLEOFF = new Text(
			"MSG_QUESTCREATOR_JOURNALTOGGLEOFF", file,
			"en_US", "&6QuestCreator >> &7Your quest journal was &cremoved from your inventory&7.",
			"fr_FR", "&6QuestCreator >> &7Votre journal de quêtes a été &cretiré de votre inventaire&7.",
			"it_IT", Utils.asList("&6QuestCreator >> &7Il giornale delle quest è stato rimosso dal tuo inventario."),
			"pt_BR", Utils.asList("&6QuestCreator >> &7Seu diário de missões foi removido do seu inventário."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7任务日志已从你的背包内移除。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7El diario de misiones ha sido &cremovido de tu inventario&7."),
			"lt_LT", Utils.asList("&6QuestCreator >> &7Iš jūsų inventoriaus buvo pašalintas užduočių žurnalas."),
			"zh_TW", Utils.asList("&6QuestCreator >> &7任務日誌已從你的背包內移除。"),
			"pl_PL", Utils.asList("&6QuestCreator >> &7Twój dziennik zadań został &cusunięty z twojego ekwipunku&7.")
			);

	public static final Text MSG_QUESTCREATOR_JOURNALTOGGLEONSENDER = new Text(
			"MSG_QUESTCREATOR_JOURNALTOGGLEONSENDER", file,
			"en_US", "&6QuestCreator >> &7The quest journal of &a{player} &7is now &ain his inventory&7.",
			"fr_FR", "&6QuestCreator >> &7Le journal de quêtes de &a{player} &7est maintenant &adans son inventaire&7.",
			"es_ES", Utils.asList("&6QuestCreator >> &7El diario de misiones de &a{player} &7está ahora &aen"),
			"lt_LT", Utils.asList("&6QuestCreator >> &7Misijų žurnalas žaidėjo &a{player} &7Dabar yra jo inventorius&7."),
			"zh_TW", Utils.asList("&6QuestCreator >> &a{player} &7的任務日誌現在已經放入他的包包了。"),
			"pl_PL", Utils.asList("&6QuestCreator >> &7Dziennik zadań &a{player} &7jest ponownie &aw jego ekwipunku&7.")
			);

	public static final Text MSG_QUESTCREATOR_JOURNALTOGGLEOFFSENDER = new Text(
			"MSG_QUESTCREATOR_JOURNALTOGGLEOFFSENDER", file,
			"en_US", "&6QuestCreator >> &7The quest journal of &c{player} &7was &cremoved from his inventory&7.",
			"fr_FR", "&6QuestCreator >> &7Le journal de quêtes de &c{player} &7a été &cretiré de son inventaire&7.",
			"es_ES", Utils.asList("&6QuestCreator >> &7El diario de misiones de &c{player} &7ha sido &cremovido"),
			"lt_LT", Utils.asList("&6QuestCreator >> &7Misijų žurnalas žaidėjo &c{player} &7yra &cpanaikintas"),
			"zh_TW", Utils.asList("&6QuestCreator>> &a{player} &7的任務日誌現在已經從他的包包內移除。"),
			"pl_PL", Utils.asList("&6QuestCreator >> &7Dziennik zadań &c{player} &7został &cusunięty z ekwipunku&7.")
			);

	public static final Text MSG_QUESTCREATOR_SCOREBOARDTOGGLEOFF = new Text(
			"MSG_QUESTCREATOR_SCOREBOARDTOGGLEOFF", file,
			"en_US", "&6QuestCreator >> &7Your quest scoreboard is no longer shown.",
			"fr_FR", "&6QuestCreator >> &7Votre scoreboard de quête n'est désormais plus affiché.",
			"it_IT", Utils.asList("&6QuestCreator >> &7La scoreboard delle quest non è più attiva."),
			"pt_BR", Utils.asList("&6QuestCreator >> &7Sua scoreboard de missões não é mais mostrado."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7已隐藏你的任务计分版。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7Tu lista de puntajes de misiones ya no está siendo mostrada"),
			"lt_LT", Utils.asList("&6QuestCreator >> &7Jūsų misijos rezultatas yra paslėptas."),
			"zh_TW", Utils.asList("&6QuestCreator >> &7已隱藏你的任務計分版。"),
			"pl_PL", Utils.asList("&6QuestCreator >> &7Twoja tablica wyników zadania nie jest już wyświetlana.")
			);

	public static final Text MSG_QUESTCREATOR_SCOREBOARDTOGGLEON = new Text(
			"MSG_QUESTCREATOR_SCOREBOARDTOGGLEON", file,
			"en_US", "&6QuestCreator >> &7Your quest scoreboard is now enabled.",
			"fr_FR", "&6QuestCreator >> &7Votre scoreboard de quête est maintenant activé.",
			"it_IT", Utils.asList("&6QuestCreator >> &7La scoreboard delle quest è attiva."),
			"pt_BR", Utils.asList("&6QuestCreator >> &7Sua scoreboard de missões está ativado."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7已显示你的任务计分版。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7Tu lista de puntajes de misiones ahora está activado"),
			"lt_LT", Utils.asList("&6QuestCreator >> &7Jūsų užduočių rezultatų suvestinė buvo parodyta."),
			"zh_TW", Utils.asList("&6QuestCreator >> &7已顯示你的任務計分版。"),
			"pl_PL", Utils.asList("&6QuestCreator >> &7Twoja tablica wyników zadnia została włączona.")
			);

	public static final Text MSG_QUESTCREATOR_SCOREBOARDTOGGLEONSENDER = new Text(
			"MSG_QUESTCREATOR_SCOREBOARDTOGGLEONSENDER", file,
			"en_US", "&6QuestCreator >> &7The quest scoreboard of &a{player} &7is now &aenabled&7.",
			"fr_FR", "&6QuestCreator >> &7Le scoreboard de quêtes de &a{player} &7est maintenant &aactivé&7."
			);

	public static final Text MSG_QUESTCREATOR_SCOREBOARDTOGGLEOFFSENDER = new Text(
			"MSG_QUESTCREATOR_SCOREBOARDTOGGLEOFFSENDER", file,
			"en_US", "&6QuestCreator >> &7The quest scoreboard of &c{player} &7was &cdisabled&7.",
			"fr_FR", "&6QuestCreator >> &7Le scoreboard de quêtes &c{player} &7a été &cdésactivé&7.",
			"pl_PL", Utils.asList("&6QuestCreator >> &7Tablica wyników zadania został &cwyłączony &7dla &c{player}&7.")
			);

	public static final Text MSG_QUESTCREATOR_ACTIONBARTOGGLEOFF = new Text(
			"MSG_QUESTCREATOR_ACTIONBARTOGGLEOFF", file,
			"en_US", "&6QuestCreator >> &7Your quest actionbar is no longer shown.",
			"fr_FR", "&6QuestCreator >> &7Votre actionbar de quête n'est désormais plus affiché.",
			"it_IT", Utils.asList("&6QuestCreator >> &7La actionbar delle quest non è più attiva."),
			"pt_BR", Utils.asList("&6QuestCreator >> &7Sua actionbar de missões não é mais mostrado."),
			"pl_PL", Utils.asList("&6QuestCreator >> &7Twój pasek akcji zadania nie jest już wyświetlany.")
			);

	public static final Text MSG_QUESTCREATOR_ACTIONBARTOGGLEON = new Text(
			"MSG_QUESTCREATOR_ACTIONBARTOGGLEON", file,
			"en_US", "&6QuestCreator >> &7Your quest actionbar is now enabled.",
			"fr_FR", "&6QuestCreator >> &7Votre actionbar de quête est maintenant activé.",
			"it_IT", Utils.asList("&6QuestCreator >> &7La actionbar delle quest è attiva."),
			"pt_BR", Utils.asList("&6QuestCreator >> &7Sua actionbar de missões está ativado."),
			"pl_PL", Utils.asList("&6QuestCreator >> &7Twój pasek akcji zadania został włączony.")
			);

	public static final Text MSG_QUESTCREATOR_ACTIONBARTOGGLEONSENDER = new Text(
			"MSG_QUESTCREATOR_ACTIONBARTOGGLEONSENDER", file,
			"en_US", "&6QuestCreator >> &7The quest actionbar of &a{player} &7is now &aenabled&7.",
			"fr_FR", "&6QuestCreator >> &7Le actionbar de quêtes de &a{player} &7est maintenant &aactivé&7.",
			"pl_PL", Utils.asList("&6QuestCreator >> &7Pasek akcji zadania został &cwłączony &7dla &c{player}&7.")
			);

	public static final Text MSG_QUESTCREATOR_ACTIONBARTOGGLEOFFSENDER = new Text(
			"MSG_QUESTCREATOR_ACTIONBARTOGGLEOFFSENDER", file,
			"en_US", "&6QuestCreator >> &7The quest actionbar of &c{player} &7was &cdisabled&7.",
			"fr_FR", "&6QuestCreator >> &7Le actionbar de quêtes &c{player} &7a été &cdésactivé&7.",
			"pl_PL", Utils.asList("&6QuestCreator >> &7Pasek akcji zadania został &cwyłączony &7dla &c{player}&7.")
			);

	public static final Text MSG_QUESTCREATOR_BOSSBARTOGGLEOFF = new Text(
			"MSG_QUESTCREATOR_BOSSBARTOGGLEOFF", file,
			"en_US", "&6QuestCreator >> &7Your quest bossbar is no longer shown.",
			"fr_FR", "&6QuestCreator >> &7Votre bossbar de quête n'est désormais plus affiché.",
			"it_IT", Utils.asList("&6QuestCreator >> &7La bossbar delle quest non è più attiva."),
			"pt_BR", Utils.asList("&6QuestCreator >> &7Sua bossbar de missões não é mais mostrado."),
			"pl_PL", Utils.asList("&6QuestCreator >> &7Twój bossbar zadania nie jest już wyświetlany.")
			);

	public static final Text MSG_QUESTCREATOR_BOSSBARTOGGLEON = new Text(
			"MSG_QUESTCREATOR_BOSSBARTOGGLEON", file,
			"en_US", "&6QuestCreator >> &7Your quest bossbar is now enabled.",
			"fr_FR", "&6QuestCreator >> &7Votre bossbar de quête est maintenant activé.",
			"it_IT", Utils.asList("&6QuestCreator >> &7La bossbar delle quest è attiva."),
			"pt_BR", Utils.asList("&6QuestCreator >> &7Sua bossbar de missões está ativado."),
			"pl_PL", Utils.asList("&6QuestCreator >> &7Twój bossbar zadania został włączony.")
			);

	public static final Text MSG_QUESTCREATOR_BOSSBARTOGGLEONSENDER = new Text(
			"MSG_QUESTCREATOR_BOSSBARTOGGLEONSENDER", file,
			"en_US", "&6QuestCreator >> &7The quest bossbar of &a{player} &7is now &aenabled&7.",
			"fr_FR", "&6QuestCreator >> &7Le bossbar de quêtes de &a{player} &7est maintenant &aactivé&7.",
			"pl_PL", Utils.asList("&6QuestCreator >> &7Bossbar zadania został &awłączony &7dla &c{player}&7.")
			);

	public static final Text MSG_QUESTCREATOR_BOSSBARTOGGLEOFFSENDER = new Text(
			"MSG_QUESTCREATOR_BOSSBARTOGGLEOFFSENDER", file,
			"en_US", "&6QuestCreator >> &7The quest bossbar of &c{player} &7was &cdisabled&7.",
			"fr_FR", "&6QuestCreator >> &7Le bossbar de quêtes &c{player} &7a été &cdésactivé&7.",
			"pl_PL", Utils.asList("&6QuestCreator >> &7Bossbar zadania został &cwyłączony &7dla &c{player}&7.")
			);

	public static final Text MSG_QUESTCREATOR_STATS = new Text(
			"MSG_QUESTCREATOR_STATS", file,
			"en_US", Utils.asList("&2QuestCreator >> Statistics ({player}) :", "&aActive quests : &7{active_quests}", "&aCompleted quests : &7{completed_quests}"),
			"fr_FR", Utils.asList("&2QuestCreator >> Statistiques ({player}) :", "&aQuêtes actives : &7{active_quests}", "&aQuêtes complétées : &7{completed_quests}"),
			"it_IT", Utils.asList("&2QuestCreator >> Statistiche ({player}) :", "&aQuest attive: &7{active_quests}", "&aQuest completate: &7{completed_quests}"),
			"pt_BR", Utils.asList("&2Missões >> Estatísticas ({player}) :", "&aMissões ativadas : &7{active_quests}", "&aMissões completas : &7{completed_quests}"),
			"zh_CN", Utils.asList("&2QuestCreator >> 统计 ({player}) :", "&a进行中的任务 : &7{active_quests}", "&a完成的任务 : &7{completed_quests}"),
			"es_ES", Utils.asList("&2QuestCreator >> Estadísticas ({player}) :", "&aMisiones activas : &7{active_quests}", "&aMisiones completadas: &7{completed_quests}"),
			"lt_LT", Utils.asList("&2QuestCreator >> Statistika ({player}) :", "&aAktyvios misijos : &7{active_quests}", "&aUžbaigtos misijos : &7{completed_quests}"),
			"zh_TW", Utils.asList("&6QuestCreator>> &f統計 ({player}) :", "&c進行中的任務 : &7{active_quests}", "&a完成的任務 : &7{completed_quests}"),
			"pl_PL", Utils.asList("&2QuestCreator >> Statystyki ({player}) :", "&aAktywne zadania : &7{active_quests}", "&aUkończone zadania : &7{completed_quests}")
			);

	public static final Text MSG_QUESTCREATOR_COOPREQUEST = new Text(
			"MSG_QUESTCREATOR_COOPREQUEST", file,
			"en_US", Utils.asList("&6Quest {quest} >> &a{player} &7invited you to join his coop quest.", "&6Quest {quest} >> &aClick here to accept !"),
			"fr_FR", Utils.asList("&6Quest {quest} >> &a{player} &7vous a invité dans sa quête en coopération.", "&6Quest {quest} >> &aCliquez ici pour accepter !"),
			"it_IT", Utils.asList("&6Quest {quest} >> &a{player} &7ti ha invitato a fare una quest in cooperativa.", "&6Quest {quest} >> &aClicca per accettare!"),
			"pt_BR", Utils.asList("&6Missão {quest} >> &a{player} &7O jogador convidou você para participar da missão.", "&6Missão {quest} >> &aClique para aceitar o convite!"),
			"zh_CN", Utils.asList("&6Quest {quest} >> &a{player} &7邀请你加入到任务队伍中.", "&6Quest {quest} >> &a点击接受!"),
			"es_ES", Utils.asList("&6Misión {quest} >> &a{player} &7te ha invitado a su misión cooperativa.", "&6Misión {quest} >> &aClick para aceptar!"),
			"lt_LT", Utils.asList("&6Quest {quest} >> &a{player} &7pakvietė jūs prisijungti į grupinę misiją.", "&6Quest {quest} >> &aSpustelkite norint priimti !"),
			"zh_TW", Utils.asList("&6QuestCreator>> &a{player} &7邀請你加入 {quest} 隊伍中", "&6QuestCreator>> &a{quest} &a點擊加入"),
			"pl_PL", Utils.asList("&6Zadanie {quest} >> &a{player} &7zaprosił Cię do misji kooperacyjnej.", "&6Zadanie {quest} >> &aKliknij tutaj, aby akceptować!")
			);

	public static final Text MSG_QUESTCREATOR_COOPREQUESTSELF = new Text(
			"MSG_QUESTCREATOR_COOPREQUESTSELF", file,
			"en_US", "&6Quest {quest} >> &7A join request has been sent.",
			"fr_FR", "&6Quest {quest} >> &7Une demande a été envoyée.",
			"it_IT", Utils.asList("&6Quest {quest} >> &7La richiesta di join è stata inviata."),
			"pt_BR", Utils.asList("&6Quest {quest} >> &7Uma solicitação para entrar foi enviada."),
			"zh_CN", Utils.asList("&6Quest {quest} >> &7已发送组队邀请。"),
			"es_ES", Utils.asList("&6Quest {quest} >> &7Se ha enviado la invitación"),
			"lt_LT", Utils.asList("&6Quest {quest} >> &7Prisijungimo užklausa buvo išsiųsta."),
			"zh_TW", Utils.asList("&6QuestCreator >> &a{quest} &7已發送組隊邀請。"),
			"pl_PL", Utils.asList("&6Zadanie {quest} >> &7Prośba o dołączenie została wysłana.")
			);

	public static final Text MSG_QUESTCREATOR_CREATEMODEL = new Text(
			"MSG_QUESTCREATOR_CREATEMODEL", file,
			"en_US", "&6QuestCreator >> &7Created quest model with id &a{id}&7.",
			"fr_FR", "&6QuestCreator >> &7Le modèle de quête à l'id &a{id} &7a été créé.",
			"it_IT", Utils.asList("&6QuestCreator >> &7Il modello della questa ha l'id &a{id}&7."),
			"pt_BR", Utils.asList("&6QuestCreator >> &7Modelo de busca criado com id &a{id}&7."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7创建id为&a{id}&7的任务模型。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7Se ha creado un modelo de misión con id &a{id}&7."),
			"lt_LT", Utils.asList("&6QuestCreator >> &7Sukurtas misijos modelis kurio ID &a{id}&7."),
			"zh_TW", Utils.asList("&6QuestCreator >> &7創建ID為 &a{id} &7的任務模型。"),
			"pl_PL", Utils.asList("&6QuestCreator >> &7Utworzono model zadania o id &a{id}&7.")
			);

	public static final Text MSG_QUESTCREATOR_CREATEBRANCH = new Text(
			"MSG_QUESTCREATOR_CREATEBRANCH", file,
			"en_US", "&6QuestCreator >> &7Created branch with id &a{id} &7for model &a{model}&7.",
			"fr_FR", "&6QuestCreator >> &7La branche à l'id &a{id} &7a été créée pour le modèle de quête &a{model}&7.",
			"it_IT", Utils.asList("&6QuestCreator >> &7Il ramo con l'id &a{id} &7per il modello &a{model}&7."),
			"pt_BR", Utils.asList("&6QuestCreator >> &7Filial criada com id &a{id} &7para o modelo &a{model}&7."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7创建id为&a{id}的&a{model}&7任务模型的分支。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7Se ha creado una rama de misión con id&a{id} &7para"),
			"lt_LT", Utils.asList("&6QuestCreator >> &7Sukurta šaka kurio ID &a{id} &7modėliui &a{model}&7"),
			"zh_TW", Utils.asList("&6QuestCreator >> &7創建ID為 &a{id} &7的 &a{model} &7任務模型的分支。"),
			"pl_PL", Utils.asList("&6QuestCreator >> &7Utworzono węzeł o id &a{id} &7dla modelu &a{model}&7.")
			);

	public static final Text MSG_QUESTCREATOR_CREATEOBJECT = new Text(
			"MSG_QUESTCREATOR_CREATEOBJECT", file,
			"en_US", "&6QuestCreator >> &7Created object with id &a{id} &7for branch &a{branch}&7.",
			"fr_FR", "&6QuestCreator >> &7L'objet à l'id &a{id} &7a été créé pour la branche &a{branch}&7.",
			"it_IT", Utils.asList("&6QuestCreator >> &7Creato l'oggetto con l'id &a{id} &7per il ramo &a{branch}&7."),
			"pt_BR", Utils.asList("&6QuestCreator >> &7Objeto criado com id &a{id} &7para filial &a{branch}&7."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7为分支&a{branch}&7创建id为&a{id}的任务目标。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7Se ha creado un objeto con id &a{id} &7para la rama"),
			"lt_LT", Utils.asList("&6QuestCreator >> &7Sukurtas objektas kurio ID yra &a{id} &7atšakai &a{branch}&7."),
			"zh_TW", Utils.asList("&6QuestCreator >> &7為分支 &a{branch} &7創建ID為&a{id}的任務目標。"),
			"pl_PL", Utils.asList("&6QuestCreator >> &7Utworzono obiekt o id &a{id} &7dla węzła &a{branch}&7.")
			);

	public static final Text MSG_QUESTCREATOR_CREATEOBJECTEND = new Text(
			"MSG_QUESTCREATOR_CREATEOBJECTEND", file,
			"en_US", "&6QuestCreator >> &7Created object with id &a{id} &7.",
			"fr_FR", "&6QuestCreator >> &7L'objet à l'id &a{id} &7a été créé&7.",
			"it_IT", Utils.asList("&6QuestCreator >> &7Creato l'oggetto con l'id &a{id} &7."),
			"pt_BR", Utils.asList("&6QuestCreator >> &7Objeto criado com id &a{id} &7."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7创建id为&a{id}的任务目标 &7。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7Se ha creado un objeto con id &a{id} &7."),
			"lt_LT", Utils.asList("&6QuestCreator >> &7Sukurtas objektas kurio ID yra &a{id} &7."),
			"zh_TW", Utils.asList("&6QuestCreator >> &7創建ID為 &a{id} &7的任務目標。"),
			"pl_PL", Utils.asList("&6QuestCreator >> &7Utworzono obiekt o id &a{id} &7.")
			);

	public static final Text MSG_QUESTCREATOR_DISALLOWEDOBJECTTYPE = new Text(
			"MSG_QUESTCREATOR_DISALLOWEDOBJECTTYPE", file,
			"en_US", "&6QuestCreator >> &7This object type isn't allowed here.",
			"fr_FR", "&6QuestCreator >> &7Ce type d'objet n'est pas autorisé ici.",
			"it_IT", Utils.asList("&6QuestCreator >> &7Questo tipo di oggetto non è accettato qui."),
			"pt_BR", Utils.asList("&6QuestCreator >> &7Este tipo de objeto não é permitido aqui."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7你不能在这里使用这种任务类型。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7Este objeto no está permitido aquí"),
			"lt_LT", Utils.asList("&6QuestCreator >> &7Šis objekto tipas čia neleidžiamas."),
			"zh_TW", Utils.asList("&6QuestCreator >> &7你不能在這裡使用這種任務類型。"),
			"pl_PL", Utils.asList("&6QuestCreator >> &7Ten typ obiektu jest tutaj niedozwolony.")
			);

	public static final Text MSG_QUESTCREATOR_QUESTINFO = new Text(
			"MSG_QUESTCREATOR_QUESTINFO", file,
			"en_US", "&a{name} &f- &a{description}",
			"fr_FR", "&a{name} &f- &a{description}",
			"it_IT", Utils.asList("&a{name} &f- &a{description}"),
			"pt_BR", Utils.asList("&a{name} &f- &a{description}"),
			"zh_CN", Utils.asList("&a{name} &f- &a{description}"),
			"es_ES", Utils.asList("&a{name} &f- &a{description}"),
			"lt_LT", Utils.asList("&a{name} &f- &a{description}"),
			"zh_TW", Utils.asList("&a{name} &f- &a{description}"),
			"pl_PL", Utils.asList("&a{name} &f- &a{description}")
			);

	public static final Text MSG_QUESTCREATOR_OBJECTCOMPLETE = new Text(
			"MSG_QUESTCREATOR_OBJECTCOMPLETE", file,
			"en_US", "&6Quest {quest} >> &7You just completed objective &a{objective}&7.",
			"fr_FR", "&6Quest {quest} >> &7Vous avez complété l'objectif &a{objective}&7.",
			"it_IT", Utils.asList("&6Quest {quest} >> &7Hai completato l'obbiettivo &a{objective}&7."),
			"pt_BR", Utils.asList("&6Quest {quest} >> &7Você acabou de completar o objetivo &a{objective}&7."),
			"zh_CN", Utils.asList("&6Quest {quest} >> &7你完成了任务目标 &a{objective}&7。"),
			"es_ES", Utils.asList("&6Quest {quest} >> &7Has completado el objetivo &a{objective}&7."),
			"lt_LT", Utils.asList("&6Quest {quest} >> &7Jūs įvykdėte misijos tikslą &a{objective}&7。"),
			"zh_TW", Utils.asList("&6QuestCreator >> &a{quest} &7你完成了任務目標 &a{objective}&7。"),
			"pl_PL", Utils.asList("&6Zadanie {quest} >> &7Ukończono cel zadania &a{objective}&7.")
			);

	public static final Text MSG_QUESTCREATOR_QUESTEND = new Text(
			"MSG_QUESTCREATOR_QUESTEND", file,
			"en_US", "&6Quest {quest} >> &7The quest has been ended.",
			"fr_FR", "&6Quest {quest} >> &7La quête a été arrêtée.",
			"it_IT", Utils.asList("&6Quest {quest} >> &7La quest è finita."),
			"pt_BR", Utils.asList("&6Quest {quest} >> &7A missão terminou."),
			"zh_CN", Utils.asList("&6Quest {quest} >> &7任务结束。"),
			"es_ES", Utils.asList("&6Quest {quest} >> &7La misión ha finalizado"),
			"lt_LT", Utils.asList("&6Quest {quest} >> &7Misija baigta."),
			"zh_TW", Utils.asList("&6QuestCreator >> &a{quest} &7任務結束。"),
			"pl_PL", Utils.asList("&6Quest {quest} >> &7Zadanie zostało zakończone.")
			);

	public static final Text MSG_QUESTCREATOR_QUESTENDSUCCESS = new Text(
			"MSG_QUESTCREATOR_QUESTENDSUCCESS", file,
			"en_US", "&6Quest {quest} >> &7The quest is over !",
			"fr_FR", "&6Quest {quest} >> &7La quête est terminée !",
			"it_IT", Utils.asList("&6Quest {quest} >> &7La quest è terminata!"),
			"pt_BR", Utils.asList("&6Quest {quest} >> &7A missão acabou !"),
			"zh_CN", Utils.asList("&6Quest {quest} >> &7任务完成！"),
			"es_ES", Utils.asList("&6Quest {quest} >> &7La misión ha acabado!"),
			"lt_LT", Utils.asList("&6Quest {quest} >> &7Misija baigta!"),
			"zh_TW", Utils.asList("&6QuestCreator >> &a{quest} &7任務完成。"),
			"pl_PL", Utils.asList("&6Zadanie {quest} >> &7Zadanie zakończyło się!")
			);

	public static final Text MSG_QUESTCREATOR_QUESTENDMAXTIME = new Text(
			"MSG_QUESTCREATOR_QUESTENDMAXTIME", file,
			"en_US", "&6Quest {quest} >> &7Your didn't manage to finish the quest in less than &c{time} &7so it was ended.",
			"fr_FR", "&6Quest {quest} >> &7Vous n'avez pas réussi à terminer la quête en moins de &c{time} &7et a été arrêtée.",
			"it_IT", Utils.asList("&6Quest {quest} >> &7Non sei riuscito a finire la missione in meno di &c{time} &7quindi è finita."),
			"pt_BR", Utils.asList("&6Quest {quest} >> &7Você não conseguiu concluir a missão em menos de &c{time} &7então acabou."),
			"zh_CN", Utils.asList("&6Quest {quest} >> &7你未在&c{time} 内完成任务&7，任务结束。"),
			"es_ES", Utils.asList("&6Quest {quest} >> &7No conseguiste terminar la misión en menos de &c{time}"),
			"lt_LT", Utils.asList("&6Quest {quest} >> &7Jums nepavyko baigti užduoties mažiau nei per &c{time}"),
			"zh_TW", Utils.asList("&6QuestCreator >> &7由於你未在 &c{time} 內完成 &a{quest} &7所以任務結束了。"),
			"pl_PL", Utils.asList("&6Zadanie {quest} >> &7Nie udało się ukończyć zadania w mniej niż &c{time} &7więc zakończyło się.")
			);

	public static final Text MSG_QUESTCREATOR_QUESTENDINACTIVE = new Text(
			"MSG_QUESTCREATOR_QUESTENDINACTIVE", file,
			"en_US", "&6Quest {quest} >> &7Quest was inactive for &c{time} &7so it was ended.",
			"fr_FR", "&6Quest {quest} >> &7La quête a été inactive pendant &c{time} &7et a été arrêtée.",
			"it_IT", Utils.asList("&6Quest {quest} >> &7La quest è stata inattiva per &c{time} &7per questo è finita."),
			"pt_BR", Utils.asList("&6Quest {quest} >> &7A missão ficou inativa por {time}, então acabou."),
			"zh_CN", Utils.asList("&6Quest {quest} >> &7任务持续&c{time}都没有进展&7，任务结束。"),
			"es_ES", Utils.asList("&6Quest {quest} >> &7La misión ha estado inactiva por &c{time} &7asi que"),
			"lt_LT", Utils.asList("&6Quest {quest} >> &7Misija buvo neaktyvi &c{time} &7dėl šios priežasties"),
			"zh_TW", Utils.asList("&6QuestCreator >> &7由於 &a{quest} &7持續 &c{time} &7都沒有進展，所以任務結束了。"),
			"pl_PL", Utils.asList("&6Zadanie {quest} >> &7Zadanie było nieaktwne przez &c{time} &7dlatego zakończyło się.")
			);

	public static final Text MSG_QUESTCREATOR_COOPCANSTART = new Text(
			"MSG_QUESTCREATOR_COOPCANSTART", file,
			"en_US", "&6Quest {quest} >> &7There are enough players. You can start the quest if you wish, with &a/quest start&7.",
			"fr_FR", "&6Quest {quest} >> &7Il y a assez de joueurs. Vous pouvez commencer la quête si vous le voulez, avec &a/quest start&7.",
			"it_IT", Utils.asList("&6Quest {quest} >> &7Ci sono abbastanza giocatori. Puoi iniziare la quest se vuoi, con &a/quest start&7."),
			"pt_BR", Utils.asList("&6Quest {quest} >> &7Existem jogadores suficientes. Você pode começar a missão se quiser, com &a/missão iniciar&7."),
			"zh_CN", Utils.asList("&6Quest {quest} >> &7玩家充足。你可以输入&a/quest start&7开始任务。"),
			"es_ES", Utils.asList("&6Quest {quest} >> &7Hay suficientes jugadores, puedes empezar la misión"),
			"lt_LT", Utils.asList("&6Quest {quest} >> &7Žaidėjų yra pakankamai. jūs galite pradėti misiją parašius"),
			"zh_TW", Utils.asList("&6QuestCreator >> &7以達到 &a{quest} &7所需最低玩家數，你可以輸入&a/quest start&7開始任務."),
			"pl_PL", Utils.asList("&6Zadanie {quest} >> &7Jest wystarczająco dużo graczy. Możesz rozpocząć zadanie za pomocą &a/quest start&7.")
			);

	public static final Text MSG_QUESTCREATOR_COOPNEW = new Text(
			"MSG_QUESTCREATOR_COOPNEW", file,
			"en_US", "&6Quest {quest} >> &7Invite players in your coop quest with &a/quest invite&7.",
			"fr_FR", "&6Quest {quest} >> &7Invitez des joueurs dans votre quête en coopération avec &a/quest invite&7.",
			"it_IT", Utils.asList("&6Quest {quest} >> &7Invita giocatori nella tua cooperativa con &a/quest invite&7."),
			"pt_BR", Utils.asList("&6Quest {quest} >> &7Convide jogadores em sua missão de cooperação com &a/missão convidar&7."),
			"zh_CN", Utils.asList("&6Quest {quest} >> &7输入&a/quest invite&7邀请玩家到你的队伍中。"),
			"es_ES", Utils.asList("&6Quest {quest} >> &7Invite jugadores a su grupo cooperativo utilizando"),
			"lt_LT", Utils.asList("&6Quest {quest} >> &7Pakvieskite žaidėjų į grupinę misiją &a/quest invite&7."),
			"zh_TW", Utils.asList("&6QuestCreator >> &a{quest} &7輸入 &a/quest invite -p:&c玩家ID &7邀請玩家到你的隊伍中。"),
			"pl_PL", Utils.asList("&6Zadanie {quest} >> &7Zaproś graczy do misji kooperacyjnej za pomocą &a/quest invite&7.")
			);

	public static final Text MSG_QUESTCREATOR_COOPSTART = new Text(
			"MSG_QUESTCREATOR_COOPSTART", file,
			"en_US", "&6Quest {quest} >> &7The quest was started.",
			"fr_FR", "&6Quest {quest} >> &7La quêt a été démarrée.",
			"it_IT", Utils.asList("&6Quest {quest} >> &7La quest è iniziata."),
			"pt_BR", Utils.asList("&6Quest {quest} >> &7A missão foi iniciada."),
			"zh_CN", Utils.asList("&6Quest {quest} >> &7任务已开始。"),
			"es_ES", Utils.asList("&6Quest {quest} >> &7La misión cooperativa a comenzado"),
			"lt_LT", Utils.asList("&6Quest {quest} >> &7Misija buvo pradėta."),
			"zh_TW", Utils.asList("&6QuestCreator >> &a{quest} &7任務已開始。"),
			"pl_PL", Utils.asList("&6Zadanie {quest} >> &7Zadanie rozpoczęło się.")
			);

	public static final Text MSG_QUESTCREATOR_COOPJOIN = new Text(
			"MSG_QUESTCREATOR_COOPJOIN", file,
			"en_US", "&6Quest {quest} >> &a{player} &7joined the quest.",
			"fr_FR", "&6Quest {quest} >> &a{player} &7a rejoint la quête.",
			"it_IT", Utils.asList("&6Quest {quest} >> &a{player} &7è entrato nella coop."),
			"pt_BR", Utils.asList("&6Quest {quest} >> &a{player} &7se juntou a missão."),
			"zh_CN", Utils.asList("&6Quest {quest} >> &a{player} &7加入了任务队伍。"),
			"es_ES", Utils.asList("&6Quest {quest} >> &a{player} &7se ha unido a la misión"),
			"lt_LT", Utils.asList("&6Quest {quest} >> &a{player} &7prisijungė prie misijos."),
			"zh_TW", Utils.asList("&6QuestCreator >> &a{quest} &a{player} &7加入了任務隊伍。"),
			"pl_PL", Utils.asList("&6Zadanie {quest} >> &a{player} &7dołączył do zadania.")
			);

	public static final Text MSG_QUESTCREATOR_COOPQUIT = new Text(
			"MSG_QUESTCREATOR_COOPQUIT", file,
			"en_US", "&6Quest {quest} >> &c{player} &7left the quest.",
			"fr_FR", "&6Quest {quest} >> &c{player} &7a quitté la quête.",
			"it_IT", Utils.asList("&6Quest {quest} >> &c{player} &7è uscito dalla coop."),
			"pt_BR", Utils.asList("&6Quest {quest} >> &c{player} &7saiu da missão."),
			"zh_CN", Utils.asList("&6Quest {quest} >> &c{player} &7离开了任务队伍。"),
			"es_ES", Utils.asList("&6Quest {quest} >> &c{player} &7se ha ido de la misión"),
			"lt_LT", Utils.asList("&6Quest {quest} >> &c{player} &7pasitraukė iš misijos."),
			"zh_TW", Utils.asList("&6QuestCreator >> &a{quest} &c{player} &7離開了隊伍。"),
			"pl_PL", Utils.asList("&6Zadanie {quest} >> &c{player} &7opuścił zadanie.")
			);

	public static final Text MSG_QUESTCREATOR_QUESTCOOLDOWN = new Text(
			"MSG_QUESTCREATOR_QUESTCOOLDOWN", file,
			"en_US", "&6QuestCreator >> &7You have to wait &c{time} &7to follow this quest again.",
			"fr_FR", "&6QuestCreator >> &7Vous devez attendre &c{time} &7pour suivre cette quête à nouveau.",
			"pt_BR", Utils.asList("&6QuestCreator >> &7Você tem que esperar &c{time} &7para seguir essa missão novamente."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7你需要等待&c{time} &7才能再次接取这个任务。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7Debes esperar &c{time} &7para volver a realizar esta"),
			"lt_LT", Utils.asList("&6QuestCreator >> &7Jums reikia palaukti &c{time} &7norint pradėti misiją"),
			"zh_TW", Utils.asList("&6QuestCreator >> &7你必須等待 &c{time} &7才能再次進行這個任務。"),
			"pl_PL", Utils.asList("&6QuestCreator >> &7Musisz poczekać &c{time} &7aby śledzić to zadanie ponownie.")
			);

	public static final Text MSG_QUESTCREATOR_QUESTCOOLDOWNCOOP = new Text(
			"MSG_QUESTCREATOR_QUESTCOOLDOWNCOOP", file,
			"en_US", "&6QuestCreator >> &c{player} &7has to wait &c{time} &7to follow this quest again.",
			"fr_FR", "&6QuestCreator >> &c{player} &7doit attendre &c{time} &7pour suivre cette quête à nouveau.",
			"pt_BR", Utils.asList("&6QuestCreator >> &c{player} &7tem que esperar &c{time} &7para seguir essa missão novamente."),
			"zh_CN", Utils.asList("&6QuestCreator >> &c{player} &7需要等待&c{time} &7才能再次接取这个任务。"),
			"es_ES", Utils.asList("&6QuestCreator >> &c{player} &7debe esperar &c{time} &7antes de volver a"),
			"lt_LT", Utils.asList("&6QuestCreator >> &c{player} &7žaidėjui reikia palaukti &c{time} &7kol jis"),
			"zh_TW", Utils.asList("&6QuestCreator >> &c{player} &7需要等待& c{time} &7才能再次進行這個任務。"),
			"pl_PL", Utils.asList("&6QuestCreator >> &c{player} &7musi poczekać &c{time} &7aby śledzić to zadanie ponownie.")
			);

	public static final Text MSG_QUESTCREATOR_JOURNALEMPTY = new Text(
			"MSG_QUESTCREATOR_JOURNALEMPTY", file,
			"en_US", "&6QuestCreator >> &7&oYour Quest Journal is empty.",
			"fr_FR", "&6QuestCreator >> &7&oVotre Journal de Quêtes est vide.",
			"it_IT", Utils.asList("&6QuestCreator >> &7&oIl tuo giornale delle quest è vuoto."),
			"pt_BR", Utils.asList("&6QuestCreator >> &7&oSeu diário de missões está vazio."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7&o你的任务日志是空的。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7&oTu diario de misiones se encuentra vacío."),
			"lt_LT", Utils.asList("&6QuestCreator >> &7&oJūsų misijų žurnalas tusčias."),
			"zh_TW", Utils.asList("&6QuestCreator >> &7&o你的任務日誌是空的。"),
			"pl_PL", Utils.asList("&6QuestCreator >> &7&oTwój dziennik zadań jest pusty.")
			);

	public static final Text MSG_QUESTCREATOR_OUTSIDERANGE = new Text(
			"MSG_QUESTCREATOR_OUTSIDERANGE", file,
			"en_US", "&6QuestCreator >> &7This value should be between &c{min} &7and &c{max}&7.",
			"fr_FR", "&6QuestCreator >> &7Cette valeur doit être entre &c{min} &7et &c{max}&7.",
			"it_IT", Utils.asList("&6QuestCreator >> &7Questo valore deve essere tra &c{min} &7e &c{max}&7."),
			"pt_BR", Utils.asList("&6QuestCreator >> &7Este valor deve estar entre &c{min} &7e &c{max}&7."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7这个数值应该介于 &c{min} &7和 &c{max}&7之间。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7El valor debe estar entre &c{min} &7y &c{max}&7."),
			"lt_LT", Utils.asList("&6QuestCreator >> &7Ši vertė turėtų būti tarp &c{min} &7ir &c{max}&7."),
			"zh_TW", Utils.asList("&6QuestCreator >> &7這個數值應該介於 &c{min} &7和 &c{max} &7之間。"),
			"pl_PL", Utils.asList("&6QuestCreator >> &7Ta wartość powinna być pomiędzy &c{min} &7i &c{max}&7.")
			);

	public static final Text MSG_QUESTCREATOR_ALLENCHANTS = new Text(
			"MSG_QUESTCREATOR_ALLENCHANTS", file,
			"en_US", "&6QuestCreator >> &7All enchantments types are already on this item.",
			"fr_FR", "&6QuestCreator >> &7Tous les types d'enchantements sont déjà sur cet item.",
			"it_IT", Utils.asList("&6QuestCreator >> &7Tutti i tipi di incantesimi sono già in questo oggetto."),
			"pt_BR", Utils.asList("&6QuestCreator >> &7Todos os tipos de encantamentos já estão neste item."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7这个物品已拥有所有类型的附魔。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7Todos los tipos de encantamiento ya se encuentran en"),
			"lt_LT", Utils.asList("&6QuestCreator >> &7Visi užkerėjimų tipai jau yra ant šio daikto."),
			"zh_TW", Utils.asList("&6QuestCreator >> &7這個物品已擁有所有類型的附魔。"),
			"pl_PL", Utils.asList("&6QuestCreator >> &7Wszystkie typy zaklęć są już na tym przedmiocie.")
			);

	public static final Text MSG_QUESTCREATOR_DIVERGECHOICEPREFIX = new Text(
			"MSG_QUESTCREATOR_DIVERGECHOICEPREFIX", file,
			"en_US", "&7 > &r",
			"fr_FR", "&7 > &r",
			"it_IT", Utils.asList("&7 > &r"),
			"pt_BR", Utils.asList("&7 > &r"),
			"zh_CN", Utils.asList("&7 > &r"),
			"es_ES", Utils.asList("&7 > &r"),
			"lt_LT", Utils.asList("&7 ⋗ &r"),
			"zh_TW", Utils.asList("&7 &9> &r"),
			"pl_PL", Utils.asList("&7 > &r")
			);

	public static final Text MSG_QUESTCREATOR_CHATERRORSHORT = new Text(
			"MSG_QUESTCREATOR_CHATERRORSHORT", file,
			"en_US", Utils.asList("&6QuestCreator >> &7This value is too short (minimum &c{min} &7character{plural})."),
			"fr_FR", Utils.asList("&6QuestCreator >> &7Cette valeur est trop courte (minimum &c{min} &7caractère{plural})."),
			"it_IT", Utils.asList("&6QuestCreator >> &7Questo valore è troppo corto (minimo &c{min} &7caratteri{plural})."),
			"pt_BR", Utils.asList("&6QuestCreator >> &7Este valor é muito curto (minimum &c{min} &7character{plural})."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7这个数值太短了 (最少为 &c{min} &7字符{plural})。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7El valor es demasiado corto (&c{min} &7character{plural})."),
			"lt_LT", Utils.asList("&6QuestCreator >> &7Ši vertė per maža (mažiausiai &c{min} &7Veikėjas{plural})."),
			"zh_TW", Utils.asList("&6QuestCreator >> &7這個數值太短了 (最小為 &c{min} &7字元{plural})。"),
			"pl_PL", Utils.asList("&6QuestCreator >> &7Ta wartość jest za krótka (minimalnie &c{min} &7znak{plural}).")
			);

	public static final Text MSG_QUESTCREATOR_CHATERRORLONG = new Text(
			"MSG_QUESTCREATOR_CHATERRORLONG", file,
			"en_US", Utils.asList("&6QuestCreator >> &7This value is too long (maximum &c{max} &7character{plural})."),
			"fr_FR", Utils.asList("&6QuestCreator >> &7Cette valeur est trop longue (maximum &c{max} &7caractères{plural})."),
			"it_IT", Utils.asList("&6QuestCreator >> &7Questo valore è troppo grande (Massimo &c{max} &7caratteri{plural})."),
			"pt_BR", Utils.asList("&6QuestCreator >> &7Este valor é muito longo (maximum &c{max} &7character{plural})."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7这个数值太长了 (最多为 &c{max} &7字符{plural})。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7El valor es demasiado largo (máximo &c{max} &7character{plural})."),
			"lt_LT", Utils.asList("&6QuestCreator >> &7Ši vertė per didelė (didžiausia &c{max} &7Veikėjas{plural})."),
			"zh_TW", Utils.asList("&6QuestCreator >> &7這個數值太長了 (最大為 &c{max} &7字元{plural})。"),
			"pl_PL", Utils.asList("&6QuestCreator >> &7Ta wartość jest za długa (masymalnie &c{max} &7zank{plural}).")
			);

	public static final Text MSG_QUESTCREATOR_CHATDISALLOWEDWORD = new Text(
			"MSG_QUESTCREATOR_CHATDISALLOWEDWORD", file,
			"en_US", Utils.asList("&6QuestCreator >> &7Word &c{word} &7isn't tolerated."),
			"fr_FR", Utils.asList("&6QuestCreator >> &7Le mot &c{word} &7n'est pas toléré."),
			"it_IT", Utils.asList("&6QuestCreator >> &7La parola &c{word} &7non è tollerata."),
			"pt_BR", Utils.asList("&6QuestCreator >> &7Mundo &c{word} &7não é tolerado."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7禁止使用 &c{word} &7。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7La palabra &c{word} &7no es tolerada."),
			"lt_LT", Utils.asList("&6QuestCreator >> &7Pasaulis &c{word} &7isn't tolerated."),
			"zh_TW", Utils.asList("&6QuestCreator >> &7禁止使用 &c{word} "),
			"pl_PL", Utils.asList("&6QuestCreator >> &7Słowo &c{word} &7nie jest tolerowane.")
			);

	public static final Text MSG_QUESTCREATOR_SAMEBLOCKDELAYERROR = new Text(
			"MSG_QUESTCREATOR_SAMEBLOCKDELAYERROR", file,
			"en_US", Utils.asList("&6QuestCreator >> &7A quest action was done on this block too recently."),
			"fr_FR", Utils.asList("&6QuestCreator >> &7Une action de quête a été effectuée sur ce bloc trop récemment."),
			"es_ES", Utils.asList("&6QuestCreator >> &7Una acción de la misión fue hecha en este bloque recientemente."),
			"zh_TW", Utils.asList("&6QuestCreator >> &7相同方塊判定限制冷卻中，目前的動作將不計入任務"),
			"pl_PL", Utils.asList("&6QuestCreator >> &7Minęło zbyt mało czasu od ostatniego zadnia związanego z tym blokiem.")
			);

	public static final Text MSG_QUESTCREATOR_SAMEPLAYERDELAYERROR = new Text(
			"MSG_QUESTCREATOR_SAMEPLAYERDELAYERROR", file,
			"en_US", Utils.asList("&6QuestCreator >> &7A quest action was done on this player too recently."),
			"fr_FR", Utils.asList("&6QuestCreator >> &7Une action de quête a été effectuée sur ce joueur trop récemment."),
			"es_ES", Utils.asList("&6QuestCreator >> &7Una acción de la misión fue hecha sobre este jugador recientemente."),
			"zh_TW", Utils.asList("&6QuestCreator >> &7相同玩家判定限制冷卻中，目前的動作將不計入任務"),
			"pl_PL", Utils.asList("&6QuestCreator >> &7Minęło zbyt mało czasu od ostatniego zadnia.")
			);

	// ----------------------------------------------------------------------
	// Quest detail
	// ----------------------------------------------------------------------

	public static final Text MISC_QUESTCREATOR_QUESTDETAIL_HEADER = new Text(
			"MISC_QUESTCREATOR_QUESTDETAIL_HEADER", file,
			"en_US", "&2&l&m      &r &2&l{quest} &m     ",
			"fr_FR", "&2&l&m      &r &2&l{quest} &m     ",
			"it_IT", Utils.asList("&2&l&m      &r &2&l{quest} &m     "),
			"pt_BR", Utils.asList("&2&l&m      &r &2&l{quest} &m     "),
			"zh_CN", Utils.asList("&2&l&m      &r &2&l{quest} &m     "),
			"es_ES", Utils.asList("&2&l&m      &r &2&l{quest} &m     "),
			"lt_LT", Utils.asList("&2&l&m      &r &2&l{quest} &m     "),
			"zh_TW", Utils.asList("&2&l&m      &r &2&l{quest} &m     "),
			"pl_PL", Utils.asList("&2&l&m      &r &2&l{quest} &m     ")
			);

	public static final Text MISC_QUESTCREATOR_QUESTDETAIL_HEADERADMIN = new Text(
			"MISC_QUESTCREATOR_QUESTDETAIL_HEADERADMIN", file,
			"en_US", "&2&l&m     &r &2&l{quest} &r&2&l({quest_id}) &m     ",
			"fr_FR", "&2&l&m     &r &2&l{quest} &r&2&l({quest_id}) &m     ",
			"it_IT", Utils.asList("&2&l&m     &r &2&l{quest} &r&2&l({quest_id}) &m     "),
			"pt_BR", Utils.asList("&2&l&m     &r &2&l{quest} &r&2&l({quest_id}) &m     "),
			"zh_CN", Utils.asList("&2&l&m     &r &2&l{quest} &r&2&l({quest_id}) &m     "),
			"es_ES", Utils.asList("&2&l&m     &r &2&l{quest} &r&2&l({quest_id}) &m     "),
			"lt_LT", Utils.asList("&2&l&m     &r &2&l{quest} &r&2&l({quest_id}) &m     "),
			"zh_TW", Utils.asList("&2&l&m     &r &2&l{quest} &r&2&l({quest_id}) &m     "),
			"pl_PL", Utils.asList("&2&l&m     &r &2&l{quest} &r&2&l({quest_id}) &m     ")
			);

	public static final Text MISC_QUESTCREATOR_QUESTDETAIL_STARTED = new Text(
			"MISC_QUESTCREATOR_QUESTDETAIL_STARTED", file,
			"en_US", "&7Started : &a{date}",
			"fr_FR", "&7Démarré : &a{date}",
			"it_IT", Utils.asList("&7Iniziata : &a{date}"),
			"pt_BR", Utils.asList("&7Iniciado : &a{date}"),
			"zh_CN", Utils.asList("&7已开始 : &a{date}"),
			"es_ES", Utils.asList("&7Comenzó : &a{date}"),
			"lt_LT", Utils.asList("&7Pradėta : &a{date}"),
			"zh_TW", Utils.asList("&7已開始 : &a{date}"),
			"pl_PL", Utils.asList("&7Rozpoczęto : &a{date}")
			);

	public static final Text MISC_QUESTCREATOR_QUESTDETAIL_STARTEDADMIN = new Text(
			"MISC_QUESTCREATOR_QUESTDETAIL_STARTEDADMIN", file,
			"en_US", "&7Started : &a{date} &7(&a{reason}&7)",
			"fr_FR", "&7Démarré : &a{date} &7(&a{reason}&7)",
			"it_IT", Utils.asList("&7Iniziata : &a{date} &7(&a{reason}&7)"),
			"pt_BR", Utils.asList("&7Iniciado : &a{date} &7(&a{reason}&7)"),
			"zh_CN", Utils.asList("&7已开始 : &a{date} &7(&a{reason}&7)"),
			"es_ES", Utils.asList("&7Iniciado : &a{date} &7(&a{reason}&7)"),
			"lt_LT", Utils.asList("&7Pradėta : &a{date} &7(&a{reason}&7)"),
			"zh_TW", Utils.asList("&7已開始 : &a{data} &7(&a{reason}&7)"),
			"pl_PL", Utils.asList("&7Rozpoczęto : &a{date} &7(&a{reason}&7)")
			);

	public static final Text MISC_QUESTCREATOR_QUESTDETAIL_LASTACTION = new Text(
			"MISC_QUESTCREATOR_QUESTDETAIL_LASTACTION", file,
			"en_US", "&7Last action : &a{date}",
			"fr_FR", "&7Dernière action : &a{date}",
			"it_IT", Utils.asList("&7Ultima azione : &a{date}"),
			"pt_BR", Utils.asList("&7Última ação : &a{date}"),
			"zh_CN", Utils.asList("&7最后行动 : &a{date}"),
			"es_ES", Utils.asList("&7Última acción : &a{date}"),
			"lt_LT", Utils.asList("&7Paskutinis veiksmas : &a{date}"),
			"zh_TW", Utils.asList("&7最後動作 : &a{data}"),
			"pl_PL", Utils.asList("&7Ostatnia akcja : &a{date}")
			);

	public static final Text MISC_QUESTCREATOR_QUESTDETAIL_LEADER = new Text(
			"MISC_QUESTCREATOR_QUESTDETAIL_LEADER", file,
			"en_US", "&7Leader : &a{leader}",
			"fr_FR", "&7Meneur : &a{leader}",
			"it_IT", Utils.asList("&7Leader : &a{leader}"),
			"pt_BR", Utils.asList("&7Líder : &a{leader}"),
			"zh_CN", Utils.asList("&7队长 : &a{leader}"),
			"es_ES", Utils.asList("&7Líder : &a{leader}"),
			"lt_LT", Utils.asList("&7Lyderis : &a{leader}"),
			"zh_TW", Utils.asList("&7隊長 : &a{leader}"),
			"pl_PL", Utils.asList("&7Lider : &a{leader}")
			);

	public static final Text MISC_QUESTCREATOR_QUESTDETAIL_PLAYERS = new Text(
			"MISC_QUESTCREATOR_QUESTDETAIL_PLAYERS", file,
			"en_US", "&7Players : &a{players}",
			"fr_FR", "&7Joueurs : &a{players}",
			"it_IT", Utils.asList("&7Giocatori : &a{players}"),
			"pt_BR", Utils.asList("&7Jogadores : &a{players}"),
			"zh_CN", Utils.asList("&7玩家 : &a{players}"),
			"es_ES", Utils.asList("&7Jugadores : &a{players}"),
			"lt_LT", Utils.asList("&7Žaidėjas : &a{players}"),
			"zh_TW", Utils.asList("&7隊員 : &a{players}"),
			"pl_PL", Utils.asList("&7Gracze : &a{players}")
			);

	public static final Text MISC_QUESTCREATOR_QUESTDETAIL_FOLLOWEDPATH = new Text(
			"MISC_QUESTCREATOR_QUESTDETAIL_FOLLOWEDPATH", file,
			"en_US", "&7Followed path : &a{followed_path}",
			"fr_FR", "&7Chemin suivi : &a{followed_path}",
			"it_IT", Utils.asList("&7Followed path : &a{followed_path}"),
			"pt_BR", Utils.asList("&7Caminho seguido : &a{followed_path}"),
			"zh_CN", Utils.asList("&7跟随路径 : &a{followed_path}"),
			"es_ES", Utils.asList("&7Siguiendo el camino : &a{followed_path}"),
			"lt_LT", Utils.asList("&7Nueitas kelias : &a{followed_path}"),
			"zh_TW", Utils.asList("&7跟隨路徑 : &a{followed_path}"),
			"pl_PL", Utils.asList("&7Śledzona scieżka : &a{followed_path}")
			);

	public static final Text MISC_QUESTCREATOR_QUESTDETAIL_BRANCHNAME = new Text(
			"MISC_QUESTCREATOR_QUESTDETAIL_BRANCHNAME", file,
			"en_US", "&a&l{branch_name}",
			"pt_BR", Utils.asList("&a&l{branch_name}"),
			"es_ES", Utils.asList("&a&l{branch_name}"),
			"lt_LT", Utils.asList("&a&l{branch_name}"),
			"zh_TW", Utils.asList("&a&l{branch_name}"),
			"pl_PL", Utils.asList("&a&l{branch_name}")
			);

	public static final Text MISC_QUESTCREATOR_QUESTDETAIL_BRANCHNAMESECRET = new Text(
			"MISC_QUESTCREATOR_QUESTDETAIL_BRANCHNAMESECRET", file,
			"en_US", "&a&l???",
			"pt_BR", Utils.asList("&a&l???"),
			"es_ES", Utils.asList("&a&l???"),
			"lt_LT", Utils.asList("&a&l???"),
			"zh_TW", Utils.asList("&a&l???"),
			"pl_PL", Utils.asList("&a&l???")
			);

	public static final Text MISC_QUESTCREATOR_QUESTDETAIL_OBJECTSECRET = new Text(
			"MISC_QUESTCREATOR_QUESTDETAILOBJECTSECRET", file,
			"en_US", "&7&l..."
			);

	public static final Text MISC_QUESTCREATOR_QUESTDETAILFOOTER = new Text(
			"MISC_QUESTCREATOR_QUESTDETAILFOOTER", file,
			"en_US", "&2&l",
			"pt_BR", Utils.asList("&2&l"),
			"es_ES", Utils.asList("&2&l"),
			"lt_LT", Utils.asList("&2&l"),
			"zh_TW", Utils.asList("&2&l"),
			"pl_PL", Utils.asList("&2&l")
			);

	public static final Text MISC_QUESTCREATOR_STOPQUESTGUINAME = new Text(
			"MISC_QUESTCREATOR_STOPQUESTGUINAME", file,
			"en_US", "Stop quest",
			"fr_FR", "Arrêter quête",
			"es_ES", Utils.asList("Parar misión   "),
			"lt_LT", Utils.asList("Nutraukta misija"),
			"zh_TW", Utils.asList("停止任務"),
			"pl_PL", Utils.asList("Zatrzymaj zadanie")
			);

	public static final Text MISC_QUESTCREATOR_QUEUESGUINAME = new Text(
			"MISC_QUESTCREATOR_QUEUESGUINAME", file,
			"en_US", "Queues",
			"fr_FR", "Queues",
			"pl_PL", Utils.asList("Kolejki")
			);

	// regular
	public static final Text MISC_QUESTCREATOR_QUESTDETAIL_OBJECT = new Text(
			"MISC_QUESTCREATOR_QUESTDETAIL_OBJECT", file,
			"en_US", "&a> &7{objective_detail_name} &7(&a{objective_detail_progress}&7/&a{objective_detail_goal}&7 - &a{objective_detail_percentage}%&7)",
			"pt_BR", Utils.asList("&a> &7{objective_detail_name} &7(&a{objective_detail_progress}&7/&a{objective_detail_goal}&7"),
			"es_ES", Utils.asList("&a> &7{objective_detail_name} &7(&a{objective_detail_progress}&7/&a{objective_detail_goal}&7"),
			"lt_LT", Utils.asList("&a> &7{objective_detail_name} &7(&a{objective_detail_progress}&7/&a{objective_detail_goal}&7"),
			"zh_TW", Utils.asList("&a> &7{objective_detail_name} &7(&a{objective_detail_progress}&7/&a{objective_detail_goal}&7)"),
			"pl_PL", Utils.asList("&a> &7{objective_detail_name} &7(&a{objective_detail_progress}&7/&a{objective_detail_goal}&7")
			);

	public static final Text MISC_QUESTCREATOR_QUESTDETAIL_OBJECTDISTANCE = new Text(
			"MISC_QUESTCREATOR_QUESTDETAIL_OBJECTDISTANCE", file,
			"en_US", Utils.asList("&a- &7{objective_detail_name} &7(&7distance : &a{objective_detail_progress}&7)"),
			"pt_BR", Utils.asList("&a- &7{objective_detail_name} &7(&7distance : &a{objective_detail_progress}&7)"),
			"zh_CN", Utils.asList("&a- &7{objective_detail_name} &7(&7距离 : &a{objective_detail_progress}&7)"),
			"es_ES", Utils.asList("&a- &7{objective_detail_name} &7(&7distancia : &a{objective_detail_progress}&7)"),
			"lt_LT", Utils.asList("&a- &7{objective_detail_name} &7(&7distance : &a{objective_detail_progress}&7)"),
			"zh_TW", Utils.asList("&a- &7{objective_detail_name} &7(&7直線距離: &a{objective_detail_progress}公尺&7)"),
			"pl_PL", Utils.asList("&a- &7{objective_detail_name} &7(&7distance : &a{objective_detail_progress}&7)")
			);

	// scoreboard
	public static final Text MISC_QUESTCREATOR_QUESTDETAIL_OBJECTSCOREBOARD = new Text(
			"MISC_QUESTCREATOR_QUESTDETAIL_OBJECTSCOREBOARD", file,
			"en_US", "&a> &7{objective_detail_name} &7(&a{objective_detail_progress}&7/&a{objective_detail_goal}&7)",
			"pt_BR", Utils.asList("&a> &7{objective_detail_name} &7(&a{objective_detail_progress}&7/&a{objective_detail_goal}&7)"),
			"es_ES", Utils.asList("&a> &7{objective_detail_name} &7(&a{objective_detail_progress}&7/&a{objective_detail_goal}&7)"),
			"lt_LT", Utils.asList("&a> &7{objective_detail_name} &7(&a{objective_detail_progress}&7/&a{objective_detail_goal}&7)"),
			"zh_TW", Utils.asList("&a> &7{objective_detail_name} &7(&a{objective_detail_progress}&7/&a{objective_detail_goal}&7)"),
			"pl_PL", Utils.asList("&a> &7{objective_detail_name} &7(&a{objective_detail_progress}&7/&a{objective_detail_goal}&7)")
			);

	public static final Text MISC_QUESTCREATOR_QUESTDETAIL_OBJECTDISTANCESCOREBOARD = new Text(
			"MISC_QUESTCREATOR_QUESTDETAIL_OBJECTDISTANCESCOREBOARD", file,
			"en_US", "&a- &7{objective_detail_name} &7(&7dist. &a{objective_detail_progress}m&7)",
			"pt_BR", Utils.asList("&a- &7{objective_detail_name} &7(&7dist. &a{objective_detail_progress}m&7)"),
			"es_ES", Utils.asList("&a- &7{objective_detail_name} &7(&7dist. &a{objective_detail_progress}m&7)"),
			"lt_LT", Utils.asList("&a- &7{objective_detail_name} &7(&7dist. &a{objective_detail_progress}m&7)"),
			"zh_TW", Utils.asList("&a- &7{objective_detail_name} &7(&7直線距離: &a{objective_detail_progress}公尺&7)"),
			"pl_PL", Utils.asList("&a- &7{objective_detail_name} &7(&7dist. &a{objective_detail_progress}m&7)")
			);

	// actionbar
	public static final Text MISC_QUESTCREATOR_QUESTDETAIL_OBJECTACTIONBAR = new Text(
			"MISC_QUESTCREATOR_QUESTDETAIL_OBJECTACTIONBAR", file,
			"en_US", Utils.asList("&a{objective_detail_name} &7(&a{objective_detail_progress}&7/&a{objective_detail_goal}&7)"),
			"zh_TW", Utils.asList("&a{objective_detail_name} &7(&a{objective_detail_progress}&7/&a{objective_detail_goal}&7"),
			"pl_PL", Utils.asList("&a{objective_detail_name} &7(&a{objective_detail_progress}&7/&a{objective_detail_goal}&7)")
			);

	public static final Text MISC_QUESTCREATOR_QUESTDETAIL_OBJECTDISTANCEACTIONBAR = new Text(
			"MISC_QUESTCREATOR_QUESTDETAIL_OBJECTDISTANCEACTIONBAR", file,
			"en_US", Utils.asList("&a{objective_detail_name} &7(distance : &a{objective_detail_progress}m&7)"),
			"fr_FR", Utils.asList("&a{objective_detail_name} &7(distance : &a{objective_detail_progress}m&7)"),
			"it_IT", Utils.asList("&a{objective_detail_name} &7(distance : &a{objective_detail_progress}m&7)"),
			"pt_BR", Utils.asList("&a{objective_detail_name} &7(distance : &a{objective_detail_progress}m&7)"),
			"zh_CN", Utils.asList("&a{objective_detail_name} &7(距离 : &a{objective_detail_progress}m&7)"),
			"es_ES", Utils.asList("&a{objective_detail_name} &7(distancia : &a{objective_detail_progress}m&7)"),
			"lt_LT", Utils.asList("&a{objective_detail_name} &7(distance : &a{objective_detail_progress}m&7)"),
			"zh_TW", Utils.asList("&a{objective_detail_name} &7(&7直線距離: &a{objective_detail_progress}公尺&7)"),
			"pl_PL", Utils.asList("&a{objective_detail_name} &7(dystans : &a{objective_detail_progress}m&7)")
			);

	public static final Text MISC_QUESTCREATOR_QUESTDETAIL_OBJECTACTIONBARSECRET = new Text(
			"MISC_QUESTCREATOR_QUESTDETAIL_OBJECTACTIONBARSECRET", file,
			"en_US", "&a&l...",
			"pt_BR", Utils.asList("&a&l..."),
			"es_ES", Utils.asList("&a&l..."),
			"lt_LT", Utils.asList("&a&l..."),
			"zh_TW", Utils.asList("&a&l..."),
			"pl_PL", Utils.asList("")
			);

	// bossbar
	public static final Text MISC_QUESTCREATOR_QUESTDETAIL_OBJECTBOSSBAR = new Text(
			"MISC_QUESTCREATOR_QUESTDETAIL_OBJECTBOSSBAR", file,
			"en_US", "&a{objective_detail_name} &7(&a{objective_detail_progress}&7/&a{objective_detail_goal}&7 - &a{objective_detail_percentage}%&7)",
			"pt_BR", Utils.asList("&a{objective_detail_name} &7(&a{objective_detail_progress}&7/&a{objective_detail_goal}&7"),
			"es_ES", Utils.asList("&a{objective_detail_name} &7(&a{objective_detail_progress}&7/&a{objective_detail_goal}&7"),
			"lt_LT", Utils.asList("&a{objective_detail_name} &7(&a{objective_detail_progress}&7/&a{objective_detail_goal}&7"),
			"zh_TW", Utils.asList("&a{objective_detail_name} &7(&a{objective_detail_progress}&7/&a{objective_detail_goal}&7)"),
			"pl_PL", Utils.asList("&a{objective_detail_name} &7(&a{objective_detail_progress}&7/&a{objective_detail_goal}&7")
			);

	public static final Text MISC_QUESTCREATOR_QUESTDETAIL_OBJECTDISTANCEBOSSBAR = new Text(
			"MISC_QUESTCREATOR_QUESTDETAIL_OBJECTDISTANCEBOSSBAR", file,
			"en_US", Utils.asList("&a{objective_detail_name} &7(distance : &a{objective_detail_progress}m&7)"),
			"fr_FR", Utils.asList("&a{objective_detail_name} &7(distance : &a{objective_detail_progress}m&7)"),
			"it_IT", Utils.asList("&a{objective_detail_name} &7(distance : &a{objective_detail_progress}m&7)"),
			"pt_BR", Utils.asList("&a{objective_detail_name} &7(distance : &a{objective_detail_progress}m&7)"),
			"zh_CN", Utils.asList("&a{objective_detail_name} &7(距离 : &a{objective_detail_progress}m&7)"),
			"es_ES", Utils.asList("&a{objective_detail_name} &7(distancia : &a{objective_detail_progress}m&7)"),
			"lt_LT", Utils.asList("&a{objective_detail_name} &7(distance : &a{objective_detail_progress}m&7)"),
			"zh_TW", Utils.asList("&a{objective_detail_name} &7(&7直線距離: &a{objective_detail_progress}公尺&7)"),
			"pl_PL", Utils.asList("&a{objective_detail_name} &7(dystans : &a{objective_detail_progress}m&7)")
			);

	public static final Text MISC_QUESTCREATOR_QUESTDETAIL_OBJECTBOSSBARSECRET = new Text(
			"MISC_QUESTCREATOR_QUESTDETAIL_OBJECTBOSSBARSECRET", file,
			"en_US", "&a&l...",
			"pt_BR", Utils.asList("&a&l..."),
			"es_ES", Utils.asList("&a&l..."),
			"lt_LT", Utils.asList("&a&l..."),
			"zh_TW", Utils.asList("&a&l..."),
			"pl_PL", Utils.asList("&a&l...")
			);

	// ----------------------------------------------------------------------
	// Misc texts
	// ----------------------------------------------------------------------

	public static final Text MISC_QUESTCREATOR_COOPQUESTDESC = new Text(
			"MISC_QUESTCREATOR_COOPQUESTDESC", file,
			"en_US", Utils.asList("", "&6Coop quest (leader : &e{leader}&6)"),
			"fr_FR", Utils.asList("", "&6Quête en coopération (leader : &e{leader}&6)"),
			"es_ES", Utils.asList("", "&6Misión cooperativa (líder : &e{leader}&6)"),
			"zh_TW", Utils.asList("", "&6目前正在進行組隊任務 (隊長: &e{leader} &6)"),
			"pl_PL", Utils.asList("", "&6Zadanie kooperacyjne (leader : &e{leader}&6)")
			);

	public static final Text MISC_QUESTCREATOR_JOINCLICKCHAT = new Text(
			"MISC_QUESTCREATOR_JOINCLICKCHAT", file,
			"en_US", "&b&l [join]",
			"fr_FR", "&b&l [rejoindre]",
			"es_ES", Utils.asList("&b&l [Unirse]"),
			"lt_LT", Utils.asList("&b&l [prisijungti]"),
			"zh_TW", Utils.asList("&f&l [點擊加入]"),
			"pl_PL", Utils.asList("&b&l [dołącz]")
			);

	public static final Text MISC_QUESTCREATOR_JOURNALITEM = new Text(
			"MISC_QUESTCREATOR_JOURNALITEM", file,
			"en_US", "&6&lQuest Journal",
			"fr_FR", "&6&lJournal de Quêtes",
			"it_IT", Utils.asList("&6&lLibro delle quest"),
			"pt_BR", Utils.asList("&6&lDiário de missões"),
			"zh_CN", Utils.asList("&6&l任务日志"),
			"es_ES", Utils.asList("&6&lDiario de Misiones"),
			"lt_LT", Utils.asList("&6&lMisijų žurnalas"),
			"zh_TW", Utils.asList("&6&l任務日誌"),
			"pl_PL", Utils.asList("&6&lDziennik zadań")
			);

	public static final Text MISC_QUESTCREATOR_JOURNALITEMLORE = new Text(
			"MISC_QUESTCREATOR_JOURNALITEMLORE", file,
			"en_US", Utils.asList("&7&oThis journal will follow you", "&7&othrough your adventures."),
			"fr_FR", Utils.asList("&7&oCe journal vous suivra tout", "&7&oau long de vos adventures."),
			"it_IT", Utils.asList("&7&oQuesto diario ti seguirà", "&7&oattraverso le tue avventure."),
			"pt_BR", Utils.asList("&7&oEste diário irá segui-lo", "&7&oatravés de suas aventuras."),
			"zh_CN", Utils.asList("&7&o这本日志将", "&7&o跟随着你走过你的冒险旅程."),
			"es_ES", Utils.asList("&7&o Este diario lo seguirá", "&7&oa través de sus aventuras"),
			"lt_LT", Utils.asList("&7&oŠis žurnalas seks jus", "&7&oPer jūsų nuotykius."),
			"zh_TW", Utils.asList("&7&o這本日誌將陪著你", "&7&o記錄著每一刻冒險時光。"),
			"pl_PL", Utils.asList("&7&oTen dziennik będzie śledził", "&7&otwoją przygodę.")
			);

	public static final Text MISC_QUESTCREATOR_SOUNDDESCRIBE = new Text(
			"MISC_QUESTCREATOR_SOUNDDESCRIBE", file,
			"en_US", "{sound}, volume {volume}, pitch {pitch}",
			"fr_FR", "{sound}, volume {volume}, déformation {pitch}",
			"it_IT", Utils.asList("{sound}, volume {volume}, intonazione {pitch}"),
			"pt_BR", Utils.asList("{sound}, volume {volume}, pitch {pitch}"),
			"zh_CN", Utils.asList("{sound}, 音量: {volume}, 音高: {pitch}"),
			"es_ES", Utils.asList("{sound}, volumen {volume}, tono {pitch}"),
			"lt_LT", Utils.asList("{sound}, garsas {volume}, žingsnis {pitch}"),
			"zh_TW", Utils.asList("{sound}, 音量: {volume}, 音高: {pitch}"),
			"pl_PL", Utils.asList("{sound}, volume {volume}, pitch {pitch}")
			);

	public static final Text MISC_QUESTCREATOR_CONDITIONCOUNT = new Text(
			"MISC_QUESTCREATOR_CONDITIONCOUNT", file,
			"en_US", "{count} condition{plural}",
			"fr_FR", "{count} condition{plural}",
			"it_IT", Utils.asList("{count} condition{plural}"),
			"pt_BR", Utils.asList("{count} condition{plural}"),
			"zh_CN", Utils.asList("{count} 条件{plural}"),
			"es_ES", Utils.asList("{count} condición{plural}"),
			"lt_LT", Utils.asList("{count} sąlyga{plural}"),
			"zh_TW", Utils.asList("{count} 條件{plural}"),
			"pl_PL", Utils.asList("{count} warunek{plural}")
			);

	public static final Text MISC_QUESTCREATOR_INFINITE = new Text(
			"MISC_QUESTCREATOR_INFINITE", file,
			"en_US", "infinite",
			"fr_FR", "infini",
			"it_IT", Utils.asList("infinito"),
			"pt_BR", Utils.asList("infinita"),
			"zh_CN", Utils.asList("无限"),
			"es_ES", Utils.asList("infinito"),
			"lt_LT", Utils.asList("begalinis"),
			"zh_TW", Utils.asList("無限"),
			"pl_PL", Utils.asList("nieskończony")
			);

	public static final Text MISC_QUESTCREATOR_ITEMCOUNT = new Text(
			"MISC_QUESTCREATOR_ITEMCOUNT", file,
			"en_US", "{count} item{plural}",
			"fr_FR", "{count} item{plural}",
			"it_IT", Utils.asList("{count} item{plural}"),
			"pt_BR", Utils.asList("{count} item{plural}"),
			"zh_CN", Utils.asList("{count}物品{plural}"),
			"es_ES", Utils.asList("{count} item{plural}"),
			"lt_LT", Utils.asList("{count} dainus{plural}"),
			"zh_TW", Utils.asList("{count} 物品{plural}"),
			"pl_PL", Utils.asList("{count} przedmiot{plural}")
			);

	public static final Text MISC_QUESTCREATOR_EFFECTCOUNT = new Text(
			"MISC_QUESTCREATOR_EFFECTCOUNT", file,
			"en_US", "{count} effect{plural}",
			"fr_FR", "{count} effet{plural}",
			"it_IT", Utils.asList("{count} effetto{plural}"),
			"pt_BR", Utils.asList("{count} efeito{plural}"),
			"zh_CN", Utils.asList("{count} 效果{plural}"),
			"es_ES", Utils.asList("{count} efecto{plural}"),
			"lt_LT", Utils.asList("{count} efektas{plural}"),
			"zh_TW", Utils.asList("{count} 效果{plural}"),
			"pl_PL", Utils.asList("{count} efekt{plural}")
			);

	public static final Text MISC_QUESTCREATOR_DYNMAPMARKERNAME = new Text(
			"MISC_QUESTCREATOR_DYNMAPMARKERNAME", file,
			"en_US", "Quests",
			"fr_FR", "Quests",
			"it_IT", Utils.asList("Quests"),
			"pt_BR", Utils.asList("Missões"),
			"zh_CN", Utils.asList("任务"),
			"es_ES", Utils.asList("Misiones"),
			"lt_LT", Utils.asList("Misijos"),
			"zh_TW", Utils.asList("任務"),
			"pl_PL", Utils.asList("Zadania")
			);

	public static final Text MISC_QUESTCREATOR_DYNMAPMARKERQUESTNAME = new Text(
			"MISC_QUESTCREATOR_DYNMAPMARKERQUESTNAME", file,
			"en_US", "<span style=\"font-weight: 650;color: #FF8C00;\">Quest : {name}</span>",
			"es_ES", Utils.asList("<span style=\"font-weight: 650;color: #FF8C00;\">Misión : {name}</span>"),
			"lt_LT", Utils.asList("<span style=\"font-weight: 650;color: #FF8C00;\">Misija : {name}</span>"),
			"zh_TW", Utils.asList("<span style=\"font-weight: 650;color: #FF8C00;\"&9>任務 : {name}</span>"),
			"pl_PL", Utils.asList("<span style=\"font-weight: 650;color: #FF8C00;\">Zadanie : {name}</span>")
			);

	public static final Text MISC_QUESTCREATOR_SCOREBOARDNAME = new Text(
			"MISC_QUESTCREATOR_SCOREBOARDNAME", file,
			"en_US", "&6Quest : &e{quest}",
			"fr_FR", "&6Quête : &e{quest}",
			"it_IT", Utils.asList("&6Quest : &e{quest}"),
			"pt_BR", Utils.asList("&6Missão : &e{quest}"),
			"zh_CN", Utils.asList("&6任务 : &e{quest}"),
			"es_ES", Utils.asList("&6Misión : &e{quest}"),
			"lt_LT", Utils.asList("&6Misija : &e{quest}"),
			"zh_TW", Utils.asList("&6任務 : &e{quest}"),
			"pl_PL", Utils.asList("&6Zadanie : &e{quest}")
			);

	public static final Text MISC_QUESTCREATOR_SCOREBOARDBODY = new Text(
			"MISC_QUESTCREATOR_SCOREBOARDBODY", file,
			"en_US", Utils.asList("", "{detailed_progression}"),
			"es_ES", Utils.asList("", "{detailed_progression}"),
			"lt_LT", Utils.asList("", "{detailed_progression}"),
			"zh_TW", Utils.asList("", "{detailed_progression}"),
			"pl_PL", Utils.asList("", "{detailed_progression}")
			);

	// ----------------------------------------------------------------------
	// GUI texts
	// ----------------------------------------------------------------------

	public static final Text GUI_QUESTCREATOR_CONFIRMSTARTQUESTNAME = new Text(
			"GUI_QUESTCREATOR_CONFIRMSTARTQUESTNAME", file,
			"en_US", "&aStart quest {quest}",
			"fr_FR", "&aDémarrer la quête {quest}",
			"es_ES", Utils.asList("&aComenzar misión"),
			"lt_LT", Utils.asList("&aPradėti misiją {quest}"),
			"zh_TW", Utils.asList("&a確認"),
			"pl_PL", Utils.asList("&aRozpocznij zadanie {quest}")
			);

	public static final Text GUI_QUESTCREATOR_SELECTQUESTNAME = new Text(
			"GUI_QUESTCREATOR_SELECTQUESTNAME", file,
			"en_US", "Select a quest",
			"fr_FR", "Sélectionnez une quête",
			"pt_BR", Utils.asList("Selecionar a missão"),
			"es_ES", Utils.asList("Seleccione una misión"),
			"lt_LT", Utils.asList("Pasirinkti misiją"),
			"zh_TW", Utils.asList("選擇一個任務"),
			"pl_PL", Utils.asList("Wybierz zadanie")
			);

	public static final Text GUI_QUESTCREATOR_MODELSELECTNAME = new Text(
			"GUI_QUESTCREATOR_MODELSELECTNAME", file,
			"en_US", "Select a quest model",
			"fr_FR", "Sélectionnez une quête",
			"it_IT", Utils.asList("Seleziona una quest modello"),
			"pt_BR", Utils.asList("Selecionar o modelo de missão"),
			"zh_CN", Utils.asList("选择一个任务模型"),
			"es_ES", Utils.asList("Seleccione un modelo de misión"),
			"lt_LT", Utils.asList("Pasirinkti misijos modėlį"),
			"zh_TW", Utils.asList("選擇一個任務模型"),
			"pl_PL", Utils.asList("Wybierz model zadania")
			);

	public static final Text GUI_QUESTCREATOR_STOPSELECTNAME = new Text(
			"GUI_QUESTCREATOR_STOPSELECTNAME", file,
			"en_US", "Select a quest to stop for {player}",
			"fr_FR", "Sélectionnez une quête à arrêter pour {player}",
			"it_IT", Utils.asList("Seleziona una quest da bloccare per {player}"),
			"pt_BR", Utils.asList("Selecione uma missão para parar de um {player}"),
			"zh_CN", Utils.asList("选择终止的{player}的任务"),
			"es_ES", Utils.asList("Seleccione la misión a frenar de un {player}"),
			"lt_LT", Utils.asList("Pasirinkite misiją kurią norite nutraukti žaidėjui {player}"),
			"zh_TW", Utils.asList("選擇一個選項停止 {player} 進行中的任務"),
			"pl_PL", Utils.asList("Wybierz zadanie, aby zatrzymać dla {player}")
			);

	public static final Text GUI_QUESTCREATOR_SETSELECTNAME = new Text(
			"GUI_QUESTCREATOR_SETSELECTNAME", file,
			"en_US", "Select a quest to set for {player}",
			"fr_FR", "Sélectionnez une quête à définir pour {player}",
			"pt_BR", Utils.asList("Selecione uma missão para definir {player}"),
			"es_ES", Utils.asList("Seleccione una misión para definir {player}"),
			"lt_LT", Utils.asList("Pasirinkite kurią misiją norite nustatyti žaidėjui {player}"),
			"zh_TW", Utils.asList("選擇一個任務並將這設置套用到 {player} 進行中的任務"),
			"pl_PL", Utils.asList("Wybierz zadanie, aby ustawić dla {player}")
			);

	public static final Text GUI_QUESTCREATOR_RESETSELECTNAME = new Text(
			"GUI_QUESTCREATOR_RESETSELECTNAME", file,
			"en_US", "Select a quest to reset for {player}",
			"fr_FR", "Sélectionnez une quête à réinitialiser pour {player}",
			"it_IT", Utils.asList("Seleziona una quest da resettare per {player}"),
			"pt_BR", Utils.asList("Selecione uma missão para redefinir{player}"),
			"zh_CN", Utils.asList("选择重置{player}的任务"),
			"es_ES", Utils.asList("Seleccione una misión para reiniciar para {player}"),
			"lt_LT", Utils.asList("Pasirinkite misiją kurią norite nustatyti iš naujo žaidėjui {player}"),
			"zh_TW", Utils.asList("選擇一個選項重設 {player} 進行中的任務"),
			"pl_PL", Utils.asList("Wybierz zadanie, aby zresetować dla {player}")
			);

	public static final Text GUI_QUESTCREATOR_SKIPSELECTNAME = new Text(
			"GUI_QUESTCREATOR_SKIPSELECTNAME", file,
			"en_US", "Select a quest to skip for {player}",
			"fr_FR", "Sélectionnez une quête à passer pour {player}",
			"it_IT", Utils.asList("Seleziona una quest da far passare a {player}"),
			"pt_BR", Utils.asList("Selecione uma missão para pular para {player}"),
			"zh_CN", Utils.asList("选择跳过{player}的任务"),
			"es_ES", Utils.asList("Seleccione una misión para saltearla para {player}"),
			"lt_LT", Utils.asList("Pasirinkite misiją kuria norite praleisti žaidėjui {player}"),
			"zh_TW", Utils.asList("選擇一個選項跳過 {player} 進行中的任務"),
			"pl_PL", Utils.asList("Wybierz zadanie, aby anulować dla {player}")
			);

	public static final Text GUI_QUESTCREATOR_CONFIRMITEMCONFIRM = new Text(
			"GUI_QUESTCREATOR_CONFIRMITEMCONFIRM", file,
			"en_US", "&cConfirm",
			"fr_FR", "&cConfirmer",
			"it_IT", Utils.asList("&cConferma"),
			"pt_BR", Utils.asList("&cConfirmar"),
			"zh_CN", Utils.asList("&c确认"),
			"es_ES", Utils.asList("&cConfirmar"),
			"lt_LT", Utils.asList("&cPatvirtinti"),
			"zh_TW", Utils.asList("&c確認"),
			"pl_PL", Utils.asList("&cPotwierdź")
			);

	public static final Text GUI_QUESTCREATOR_CONFIRMITEMCONFIRMLORE = new Text(
			"GUI_QUESTCREATOR_CONFIRMITEMCONFIRMLORE", file,
			"en_US", Utils.asList("&7Click here to &c{action}"),
			"fr_FR", Utils.asList("&7Cliquez ici pour &c{action}"),
			"it_IT", Utils.asList("&7Clicca qui per &c{action}"),
			"pt_BR", Utils.asList("&7Clique aqui para &c{action}"),
			"zh_CN", Utils.asList("&7点击这里来&c{action}"),
			"es_ES", Utils.asList("&7Haga click para &c{action}"),
			"lt_LT", Utils.asList("&7Spustelkite čia &c{action}"),
			"zh_TW", Utils.asList("&7點擊這裡 &c{action}"),
			"pl_PL", Utils.asList("&7Kliknij tutaj, aby &c{action}")
			);

	public static final Text GUI_QUESTCREATOR_QUEUEITEMLORE = new Text(
			"GUI_QUESTCREATOR_CANCELQUEUEITEMLORE", file,
			"en_US", Utils.asList("&7Place : &a{place}&7/&a{size}", "&7Players : &a{players}", "&dRight-click to cancel queue"),
			"fr_FR", Utils.asList("&7Place : &a{place}&7/&a{size}", "&7Joueurs : &a{players}", "&dClic droit pour annuler la queue")
			);

	public static final Text GUI_QUESTCREATOR_RANKINGITEMLORE = new Text(
			"GUI_QUESTCREATOR_RANKINGITEMLORE", file,
			"en_US", Utils.asList("&7Ranking : &a{ranking}", "&7Points : &a{points}"),
			"fr_FR", Utils.asList("&7Classement : &a{ranking}", "&7Points : &a{points}"),
			"pl_PL", Utils.asList("&7Ranking : &a{ranking}", "&7Punkty : &a{points}")
			);

}
