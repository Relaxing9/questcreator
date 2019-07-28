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
			"pt_BR", Utils.asList("&6Missões >> &7Parametro &c{parameter} &7deve ser um modelo de missão existente."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7参数 &c{parameter} &7必须是已存在的任务模型。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7El parámetro &c{parameter} &7 debería ser un modelo")
			);

	public static final Text MSG_QUESTCREATOR_INVALIDBRANCHPARAM = new Text(
			"MSG_QUESTCREATOR_INVALIDBRANCHPARAM", file,
			"en_US", "&6QuestCreator >> &7Parameter &c{parameter} &7should be an existing quest branch.",
			"fr_FR", "&6QuestCreator >> &7Le paramètre &c{parameter} &7devrait être une branche de quête existante.",
			"it_IT", Utils.asList("&6QuestCreator >> &7Il paramentro &c{parameter} &7dovrebbe essere un branco di quest esistenti."),
			"pt_BR", Utils.asList("&6Missões >> &7Parametro &c{parameter} &7deve ser um ramo de missão existente."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7参数 &c{parameter} &7必须是已存在的任务分支。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7El parámetro c{parameter} &7debería ser una rama de")
			);

	public static final Text MSG_QUESTCREATOR_INVALIDOBJECTPARAM = new Text(
			"MSG_QUESTCREATOR_INVALIDOBJECTPARAM", file,
			"en_US", "&6QuestCreator >> &7Parameter &c{parameter} &7should be an existing quest object.",
			"fr_FR", "&6QuestCreator >> &7Le paramètre &c{parameter} &7devrait être un objet de quête existant.",
			"it_IT", Utils.asList("&6QuestCreator >> &7Il paramentro &c{parameter} &7dovrebbe essere un oggetto di quest esistenti."),
			"pt_BR", Utils.asList("&6Missões >> &7Parametro &c{parameter} &7deve ser um objeto de busca existente."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7参数 &c{parameter} &7必须是已存在的任务目标。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7El parámetro &c{parameter} &7debería ser un objeto de")
			);

	public static final Text MSG_QUESTCREATOR_INVALIDPOOLPARAM = new Text(
			"MSG_QUESTCREATOR_INVALIDPOOLPARAM", file,
			"en_US", "&6QuestCreator >> &7Parameter &c{parameter} &7should be an existing quest pool.",
			"fr_FR", "&6QuestCreator >> &7Le paramètre &c{parameter} &7devrait être un pool de quêtes existant.",
			"pt_BR", Utils.asList("&6Missões >> &7Parametro &c{parameter} &7deve ser um pool de busca existente."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7参数 &c{parameter} &7必须是已存在的任务池。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7El parámetro &c{parameter} &7 debería ser un grupo de")
			);

	public static final Text MSG_QUESTCREATOR_INVALIDMODEL = new Text(
			"MSG_QUESTCREATOR_INVALIDMODEL", file,
			"en_US", "&6QuestCreator >> &cUnknown quest model.",
			"fr_FR", "&6QuestCreator >> &cModèle de quête invalide.",
			"pt_BR", Utils.asList("&6Missões >> &cModelo de missão desconhecida."),
			"zh_CN", Utils.asList("&6QuestCreator >> &c未知的任务模型。"),
			"es_ES", Utils.asList("&6QuestCreator >> &cModelo de misión desconocido.")
			);

	public static final Text MSG_QUESTCREATOR_INVALIDMODELACTIVATOR = new Text(
			"MSG_QUESTCREATOR_INVALIDMODELACTIVATOR", file,
			"en_US", "&6QuestCreator >> &cThis quest model has no activator.",
			"fr_FR", "&6QuestCreator >> &cCe modèle de quête n'a pas d'activateur.",
			"pt_BR", Utils.asList("&6Missões >> &cEste modelo de missão não tem ativador."),
			"zh_CN", Utils.asList("&6QuestCreator >> &c这个任务没有激活器(activator)。"),
			"es_ES", Utils.asList("&6QuestCreator >> &cEste modelo de misión no tiene activador.")
			);

	public static final Text MSG_QUESTCREATOR_DISALLOWEDSTARTCONTEXT = new Text(
			"MSG_QUESTCREATOR_DISALLOWEDSTARTCONTEXT", file,
			"en_US", "&6QuestCreator >> &cYou can't start this quest this way.",
			"fr_FR", "&6QuestCreator >> &cVous ne pouvez pas démarrer cette quête de la sorte.",
			"pt_BR", Utils.asList("&6Missões >> &cVocê não pode começar essa busca dessa maneira."),
			"zh_CN", Utils.asList("&6QuestCreator >> &c你不能这样开始这个任务。"),
			"es_ES", Utils.asList("&6QuestCreator >> &cNo puedes comensar la misión de esta manera.")
			);

	public static final Text MSG_QUESTCREATOR_NOACTIVEQUEST = new Text(
			"MSG_QUESTCREATOR_NOACTIVEQUEST", file,
			"en_US", "&6QuestCreator >> &c{player} &7isn't following any quest.",
			"fr_FR", "&6QuestCreator >> &c{player} &7ne suis aucune quête.",
			"it_IT", Utils.asList("&6QuestCreator >> &c{player} &7non sta facendo nessuna quest."),
			"pt_BR", Utils.asList("&6Missões >> &c{player} &7não está seguindo nenhuma missão."),
			"zh_CN", Utils.asList("&6QuestCreator >> &c{player} &7没有进行任何任务。"),
			"es_ES", Utils.asList("&6QuestCreator >> &c{player} &7no está realizando ninguna misión")
			);

	public static final Text MSG_QUESTCREATOR_NOTACTIVEQUEST = new Text(
			"MSG_QUESTCREATOR_NOTACTIVEQUEST", file,
			"en_US", "&6QuestCreator >> &c{player} &7isn't following quest &c{quest}&7.",
			"fr_FR", "&6QuestCreator >> &c{player} &7ne suit pas la quête &c{quest}&7.",
			"it_IT", Utils.asList("&6QuestCreator >> &c{player} &7non sta seguendo la quest &c{quest}&7."),
			"pt_BR", Utils.asList("&6Missões >> &c{player} &7não está seguindo a missão &c{quest}&7."),
			"zh_CN", Utils.asList("&6QuestCreator >> &c{player} &7未进行任务 &c{quest}&7。"),
			"es_ES", Utils.asList("&6QuestCreator >> &c{player} &7no está realizando la misión &c{quest}&7")
			);

	public static final Text MSG_QUESTCREATOR_NOTCOMPLETEDQUEST = new Text(
			"MSG_QUESTCREATOR_NOTCOMPLETEDQUEST", file,
			"en_US", "&6QuestCreator >> &c{player} &7hasn't completed any quest.",
			"fr_FR", "&6QuestCreator >> &c{player} &7n'a complété aucune quête.",
			"it_IT", Utils.asList("&6QuestCreator >> &c{player} &7non ha completato nessuna questa."),
			"pt_BR", Utils.asList("&6Missões >> &c{player} &7não completou nenhuma missão."),
			"zh_CN", Utils.asList("&6QuestCreator >> &c{player} &7还未完成任何任务。"),
			"es_ES", Utils.asList("&6QuestCreator >> &c{player} &7no ha completado ninguna misión")
			);

	public static final Text MSG_QUESTCREATOR_NOPOOLHISTORY = new Text(
			"MSG_QUESTCREATOR_NOPOOLHISTORY", file,
			"en_US", "&6QuestCreator >> &c{player} &7has no quest pool history.",
			"fr_FR", "&6QuestCreator >> &c{player} &7n'a aucun historique de pool de quête",
			"pt_BR", Utils.asList("&6Missões >> &c{player} &7não tem histórico de pool de missões."),
			"zh_CN", Utils.asList("&6QuestCreator >> &c{player} &7没有任务池记录。"),
			"es_ES", Utils.asList("&6QuestCreator >> &c{player} &7no tiene historial de grupos de misiones.")
			);

	public static final Text MSG_QUESTCREATOR_NOCOOP = new Text(
			"MSG_QUESTCREATOR_NOCOOP", file,
			"en_US", "&6QuestCreator >> &7You didn't start any coop quest.",
			"fr_FR", "&6QuestCreator >> &7Vous n'avez commencé aucune quête en coopération.",
			"it_IT", Utils.asList("&6QuestCreator >> &7Non hai iniziato nessuna questa in cooperativa."),
			"pt_BR", Utils.asList("&6Missões >> &7Você não iniciou nenhuma missão de cooperação."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7你没有接受任何组队任务。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7No has comenzado ninguna misión cooperativa")
			);

	public static final Text MSG_QUESTCREATOR_ONLYLEADERSTART = new Text(
			"MSG_QUESTCREATOR_ONLYLEADERSTART", file,
			"en_US", "&6Quest {quest} >> &7Only the quest leader can start it.",
			"fr_FR", "&6Quest {quest} >> &7Seul le meneur de la quête peut la commencer.",
			"it_IT", Utils.asList("&6Quest {quest} >> &7Solo i capo delle quest può iniziarle."),
			"pt_BR", Utils.asList("&6Quest {quest} >> &7Apenas o líder da missão pode iniciá-lo."),
			"zh_CN", Utils.asList("&6Quest {quest} >> &7只有队长可以开始任务。"),
			"es_ES", Utils.asList("&6Quest {quest} >> &7Solo el líder de la misión la puede comenzar.")
			);

	public static final Text MSG_QUESTCREATOR_ONLYLEADERDIVERGE = new Text(
			"MSG_QUESTCREATOR_ONLYLEADERDIVERGE", file,
			"en_US", "&6Quest {quest} >> &7Only the quest leader can make choices.",
			"fr_FR", "&6Quest {quest} >> &7Seul le meneur de la quête peut faire des choix.",
			"it_IT", Utils.asList("&6Quest {quest} >> &7Solo il capo delle quest può fare le scelte."),
			"pt_BR", Utils.asList("&6Quest {quest} >> &7Apenas o líder da missão pode fazer escolhas."),
			"zh_CN", Utils.asList("&6Quest {quest} >> &7只有队长可以做出决定。"),
			"es_ES", Utils.asList("&6Quest {quest} >> &7Solo el líder de la misión puede tomar decisiones")
			);

	public static final Text MSG_QUESTCREATOR_NOTENOUGHCOOP = new Text(
			"MSG_QUESTCREATOR_NOTENOUGHCOOP", file,
			"en_US", "&6Quest {quest} >> &7There aren't enough players.",
			"fr_FR", "&6Quest {quest} >> &7Il n'y a pas assez de joueurs.",
			"it_IT", Utils.asList("&6Quest {quest} >> &7Non ci sono abbastanza giocatori."),
			"pt_BR", Utils.asList("&6Quest {quest} >> &7Não há jogadores suficientes."),
			"zh_CN", Utils.asList("&6Quest {quest} >> &7玩家数不足。"),
			"es_ES", Utils.asList("&6Quest {quest} >> &7No hay suficientes jugadores.")
			);

	public static final Text MSG_QUESTCREATOR_COOPQUESTALREADY = new Text(
			"MSG_QUESTCREATOR_COOPQUESTALREADY", file,
			"en_US", "&6Quest {quest} >> &7This player is already in your coop quest.",
			"fr_FR", "&6Quest {quest} >> &7Ce joueur est déjà dans votre quête en coopération.",
			"it_IT", Utils.asList("&6Quest {quest} >> &7Questo giocatore è già in coop con te."),
			"pt_BR", Utils.asList("&6Quest {quest} >> &7Este jogador já está em sua missão."),
			"zh_CN", Utils.asList("&6Quest {quest} >> &7这名玩家已加入你的任务队伍中。"),
			"es_ES", Utils.asList("&6Quest {quest} >> &7Este jugador ya está en tu misión cooperativa.")
			);

	public static final Text MSG_QUESTCREATOR_COOPQUESTALREADYSELF = new Text(
			"MSG_QUESTCREATOR_COOPQUESTALREADYSELF", file,
			"en_US", "&6Quest {quest} >> &7You already are in this quest.",
			"fr_FR", "&6Quest {quest} >> &7Vous êtes déjà dans cette quête.",
			"it_IT", Utils.asList("&6Quest {quest} >> &7Sei già in questa quest."),
			"pt_BR", Utils.asList("&6Quest {quest} >> &7Você já está nessa missão."),
			"zh_CN", Utils.asList("&6Quest {quest} >> &7你已经接受了这个任务。"),
			"es_ES", Utils.asList("&6Quest {quest} >> &7Ya estás realizando esta misión")
			);

	public static final Text MSG_QUESTCREATOR_COOPQUESTFULL = new Text(
			"MSG_QUESTCREATOR_COOPQUESTFULL", file,
			"en_US", "&6Quest {quest} >> &7This quest is full.",
			"fr_FR", "&6Quest {quest} >> &7Cette quête est pleine.",
			"it_IT", Utils.asList("&6Quest {quest} >> &7Questa quest è piena."),
			"pt_BR", Utils.asList("&6Quest {quest} >> &7Essa missão está cheia."),
			"zh_CN", Utils.asList("&6Quest {quest} >> &7任务已满。"),
			"es_ES", Utils.asList("&6Quest {quest} >> &7La misión esta llena")
			);

	public static final Text MSG_QUESTCREATOR_CANTDAMAGEMOB = new Text(
			"MSG_QUESTCREATOR_CANTDAMAGEMOB", file,
			"en_US", "&6QuestCreator >> &7You can't damage this quest mob.",
			"fr_FR", "&6QuestCreator >> &7Vous ne pouvez pas faire de dégâts à ce mob de quête.",
			"it_IT", Utils.asList("&6QuestCreator >> &7Non puoi far danno a questo quest mob."),
			"pt_BR", Utils.asList("&6Missões >> &7Você não pode danificar esta turma de busca."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7你不能伤害这个任务怪物。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7No puedes dañar a este mob de misión")
			);

	public static final Text MSG_QUESTCREATOR_CANTABANDONITEM = new Text(
			"MSG_QUESTCREATOR_CANTABANDONITEM", file,
			"en_US", "&6QuestCreator >> &7You can't abandon this quest item.",
			"fr_FR", "&6QuestCreator >> &7Vous ne pouvez pas abandonner cet item de quête.",
			"it_IT", Utils.asList("&6QuestCreator >> &7Non puoi abbandonare questi item delle quest."),
			"pt_BR", Utils.asList("&6Missões >> &7Você não pode abandonar este item da missão."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7你不能丢弃这个任务物品。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7No puedes abandonar este item de misión")
			);

	public static final Text MSG_QUESTCREATOR_CANTMODIFYITEM = new Text(
			"MSG_QUESTCREATOR_CANTMODIFYITEM", file,
			"en_US", "&6QuestCreator >> &7You can't modify this quest item.",
			"fr_FR", "&6QuestCreator >> &7Vous ne pouvez pas modifier cet item de quête.",
			"es_ES", Utils.asList("&6QuestCreator >> &7No puedes modificar este item de la misión.")
			);

	public static final Text MSG_QUESTCREATOR_NOPOOLTOKEN = new Text(
			"MSG_QUESTCREATOR_NOPOOLTOKEN", file,
			"en_US", "&6QuestCreator >> &7You already completed this quest for the current time period.",
			"fr_FR", "&6QuestCreator >> &7Vous avez déjà complété cette quête pour la période de temps actuelle.",
			"pt_BR", Utils.asList("&6Missões >> &7Você já concluiu esta missão para o período de tempo atual."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7你已经在当前周期内完成了该任务。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7Ya has completado esta misión para este período de tiempo")
			);

	public static final Text MSG_QUESTCREATOR_NOPOOLTOKENCOOP = new Text(
			"MSG_QUESTCREATOR_NOPOOLTOKENCOOP", file,
			"en_US", "&6QuestCreator >> &c{player} &7already completed this quest for the current time period.",
			"fr_FR", "&6QuestCreator >> &c{player} &7a déjà complété cette quête pour la période de temps actuelle.",
			"pt_BR", Utils.asList("&6Missões >> &c{player} &7já completou essa busca pelo período de tempo atual."),
			"zh_CN", Utils.asList("&6QuestCreator >> &c{player} &7已经在当前周期内完成了该任务。"),
			"es_ES", Utils.asList("&6QuestCreator >> &c{player} &7ya ha completado esta misión para este período")
			);

	public static final Text MSG_QUESTCREATOR_QUESTALREADY = new Text(
			"MSG_QUESTCREATOR_QUESTALREADY", file,
			"en_US", "&6QuestCreator >> &7You're already following this quest.",
			"fr_FR", "&6QuestCreator >> &7Vous êtes déjà en train de suivre cette quête.",
			"it_IT", Utils.asList("&6QuestCreator >> &7Stai già seguendo questa quest."),
			"pt_BR", Utils.asList("&6Missões >> &7Você já está seguindo essa missão."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7你已经在进行这个任务了。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7Ya estas realizando esta misión")
			);

	public static final Text MSG_QUESTCREATOR_QUESTALREADYCOOP = new Text(
			"MSG_QUESTCREATOR_QUESTALREADYCOOP", file,
			"en_US", "&6QuestCreator >> &c{player} &7is already following this quest.",
			"fr_FR", "&6QuestCreator >> &c{player} &7est déjà en train de suivre cette quête.",
			"pt_BR", Utils.asList("&6Missões >> &c{player} &7já está seguindo essa missão."),
			"zh_CN", Utils.asList("&6QuestCreator >> &c{player} &7已经在进行这个任务了。"),
			"es_ES", Utils.asList("&6QuestCreator >> &c{player} &7esta realizando esta misión.")
			);

	public static final Text MSG_QUESTCREATOR_QUESTMAX = new Text(
			"MSG_QUESTCREATOR_QUESTMAX", file,
			"en_US", "&6QuestCreator >> &7You have too many active quests.",
			"fr_FR", "&6QuestCreator >> &7Vous avez déjà trop de quêtes actives.",
			"pt_BR", Utils.asList("&6Missões >> &7Você tem muitas missões ativas."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7你已有过多的进行中任务。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7No puedes empezar más que &c{max} &7misiones{plural}.")
			);

	public static final Text MSG_QUESTCREATOR_QUESTMAXCOOP = new Text(
			"MSG_QUESTCREATOR_QUESTMAXCOOP", file,
			"en_US", "&6QuestCreator >> &c{player} &7already has too many actuve quests.",
			"fr_FR", "&6QuestCreator >> &c{player} &7a déjà trop de quêtes active..",
			"pt_BR", Utils.asList("&6Missões >> &c{player} &7já tem muitas missões ativas."),
			"zh_CN", Utils.asList("&6QuestCreator >> &c{player} &7已有过多的进行中任务。"),
			"es_ES", Utils.asList("&6QuestCreator >> &c{player} &7ya posee demasiadas misiones activas")
			);

	public static final Text MSG_QUESTCREATOR_QUESTMAXGROUP = new Text(
			"MSG_QUESTCREATOR_QUESTMAXGROUP", file,
			"en_US", "&6QuestCreator >> &7You have too many quests from the same group.",
			"fr_FR", "&6QuestCreator >> &7Vous avez trop de quêtes du même groupe.",
			"pt_BR", Utils.asList("&6Missões >> &7Você tem muitas missões do mesmo grupo."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7你已在相同任务组内接取了过多的任务。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7Ya estás realizando demasiadas misiones del mismo grupo")
			);

	public static final Text MSG_QUESTCREATOR_QUESTMAXGROUPCOOP = new Text(
			"MSG_QUESTCREATOR_QUESTMAXGROUPCOOP", file,
			"en_US", "&6QuestCreator >> &c{player} &7has too many quests from the same group.",
			"fr_FR", "&6QuestCreator >> &c{player} &7a trop de quêtes du même groupe.",
			"pt_BR", Utils.asList("&6Missões >> &c{player} &7tem muitas missões do mesmo grupo."),
			"zh_CN", Utils.asList("&6QuestCreator >> &c{player} &7已在相同任务组内接取了过多的任务。"),
			"es_ES", Utils.asList("&6QuestCreator >> &c{player} &7ya está realizando demasiadas misiones del")
			);

	public static final Text MSG_QUESTCREATOR_QUESTPREVIOUSGROUP = new Text(
			"MSG_QUESTCREATOR_QUESTPREVIOUSGROUP", file,
			"en_US", "&6QuestCreator >> &7You need to complete the previous group quest first.",
			"fr_FR", "&6QuestCreator >> &7Vous devez d'abord compléter la quête précédente du groupe.",
			"pt_BR", Utils.asList("&6Missões >> &7Você precisa completar a missão do grupo anterior primeiro."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7你需要先完成前置任务组中的任务。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7Debes completar la misión de grupo anterior primero.")
			);

	public static final Text MSG_QUESTCREATOR_QUESTPREVIOUSGROUPCOOP = new Text(
			"MSG_QUESTCREATOR_QUESTPREVIOUSGROUPCOOP", file,
			"en_US", "&6QuestCreator >> &c{player} &7needs to complete the previous group quest first.",
			"fr_FR", "&6QuestCreator >> &c{player} &7doit d'abord compléter la quête précédente du groupe.",
			"pt_BR", Utils.asList("&6Missões >> &c{player} &7precisa completar a missão do grupo anterior primeiro."),
			"zh_CN", Utils.asList("&6QuestCreator >> &c{player} &7需要先完成前置任务组中的任务。"),
			"es_ES", Utils.asList("&6QuestCreator >> &c{player} &7debe completar la misión de grupo anterior")
			);

	public static final Text MSG_QUESTCREATOR_QUESTALREADYCOMPLETED = new Text(
			"MSG_QUESTCREATOR_QUESTALREADYCOMPLETED", file,
			"en_US", "&6QuestCreator >> &7You already completed this quest.",
			"fr_FR", "&6QuestCreator >> &7Vous avez déjà complété cette quête.",
			"pt_BR", Utils.asList("&6Missões >> &7Você já completou essa missão."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7你已经完成了该任务。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7Ya has completado esta misión")
			);

	public static final Text MSG_QUESTCREATOR_QUESTALREADYCOMPLETEDCOOP = new Text(
			"MSG_QUESTCREATOR_QUESTALREADYCOMPLETEDCOOP", file,
			"en_US", "&6QuestCreator >> &c{player} &7already completed this quest.",
			"fr_FR", "&6QuestCreator >> &c{player} &7a déjà complété cette quête.",
			"pt_BR", Utils.asList("&6Missões >> &c{player} &7já completou essa quest."),
			"zh_CN", Utils.asList("&6QuestCreator >> &c{player} &7已经完成了该任务。"),
			"es_ES", Utils.asList("&6QuestCreator >> &c{player} &7ya ha completado esta misión")
			);

	public static final Text MSG_QUESTCREATOR_QUESTMAXINSTANCES = new Text(
			"MSG_QUESTCREATOR_QUESTMAXINSTANCES", file,
			"en_US", "&6QuestCreator >> &7Too many players are following this quest.",
			"fr_FR", "&6QuestCreator >> &7Trop de joueurs suivent cette quête.",
			"it_IT", Utils.asList("&6QuestCreator >> &7Troppi giocatori stanno seguendo questa quest."),
			"pt_BR", Utils.asList("&6Missões >> &7Muitos jogadores estão seguindo essa missão."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7接受这个任务的玩家太多了。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7Demasiados jugadores están realizando esta misión")
			);

	public static final Text MSG_QUESTCREATOR_NOPERMISSIONCOOP = new Text(
			"MSG_QUESTCREATOR_NOPERMISSIONCOOP", file,
			"en_US", "&6QuestCreator >> &c{player} &7doesn't has the permission to start this quest.",
			"fr_FR", "&6QuestCreator >> &c{player} &7n'a pas la permission de démarrer cette quête.",
			"pt_BR", Utils.asList("&6Missões >> &c{player} &7não tem permissão para começar esta missão."),
			"zh_CN", Utils.asList("&6QuestCreator >> &c{player} &7没有权限开始这个任务。"),
			"es_ES", Utils.asList("&6QuestCreator >> &c{player} &7no posee permiso para comenzar esta misión")
			);

	public static final Text MSG_QUESTCREATOR_DISALLOWEDWORLD = new Text(
			"MSG_QUESTCREATOR_DISALLOWEDWORLD", file,
			"en_US", "&6QuestCreator >> &7You're in a disallowed world for this quest.",
			"fr_FR", "&6QuestCreator >> &7Vous êtes dans un monde interdit pour cette quête.",
			"pt_BR", Utils.asList("&6Missões >> &7Você está em um mundo proibido para essa missão."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7你所在的世界不能进行该任务。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7Te encuentras en un mundo no permitido para esta misión")
			);

	public static final Text MSG_QUESTCREATOR_DISALLOWEDWORLDCOOP = new Text(
			"MSG_QUESTCREATOR_DISALLOWEDWORLDCOOP", file,
			"en_US", "&6QuestCreator >> &c{player} &7is in a disallowed world for this quest.",
			"fr_FR", "&6QuestCreator >> &c{player} &7est dans un monde interdit pour cette quête.",
			"pt_BR", Utils.asList("&6Missões >> &c{player} &7está em um mundo proibido para esta busca."),
			"zh_CN", Utils.asList("&6QuestCreator >> &c{player} &7所在的世界不能进行该任务。"),
			"es_ES", Utils.asList("&6QuestCreator >> &c{player} &7se encuentra en un mundo no permitido para")
			);

	public static final Text MSG_QUESTCREATOR_COOPOFFLINE = new Text(
			"MSG_QUESTCREATOR_COOPOFFLINE", file,
			"en_US", "&6Quest {quest} >> &7Player &c{player} &7is offline, so couldn't add him to the current coop quest.",
			"fr_FR", "&6Quest {quest} >> &7Le joueur &c{player} &7est hors-ligne, impossible de l'ajouter à la quête en coopération actuelle.",
			"it_IT", Utils.asList("&6Quest {quest} >> &7il giocatore &c{player} &7è offline, per quest non puoi aggiungerlo nelle quest di coop."),
			"pt_BR", Utils.asList("&6Quest {quest} >> &7Jogador &c{player} &7está offline, então não poderia adicioná-lo à missão atual do coop."),
			"zh_CN", Utils.asList("&6Quest {quest} >> &7玩家 &c{player} &7不在线, 因此无法邀请他到任务队伍中。"),
			"es_ES", Utils.asList("&6Quest {quest} >> &7Player &c{player} &7está desconectado, entonces no")
			);

	public static final Text MSG_QUESTCREATOR_PREVIOUSNOTCOMPLETED = new Text(
			"MSG_QUESTCREATOR_PREVIOUSNOTCOMPLETED", file,
			"en_US", "&cPlease complete the previous quest first !",
			"fr_FR", "&cComplétez d'abord la quête précédente !",
			"it_IT", Utils.asList("&cPrima completa la quest precedente!"),
			"pt_BR", Utils.asList("&cPor favor complete a missão anterior primeiro!"),
			"zh_CN", Utils.asList("&c请先完成上一个任务!"),
			"es_ES", Utils.asList("&cPor favor, complete la misión anterior primero.")
			);

	public static final Text MSG_QUESTCREATOR_CANTSTOPQUEST = new Text(
			"MSG_QUESTCREATOR_CANTSTOPQUEST", file,
			"en_US", "&6QuestCreator >> &7You can't stop quest &c{quest}&7.",
			"fr_FR", "&6QuestCreator >> &7Vous ne pouvez pas arrêter la quête &c{quest}&7.",
			"pt_BR", Utils.asList("&6Missões >> &7Você não pode parar a missao &c{quest}&7."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7你不能终止任务 &c{quest}&7。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7No puedes interrumpir la misión &c{quest}&7.")
			);

	public static final Text MSG_QUESTCREATOR_CANTLEAVECOOPQUEST = new Text(
			"MSG_QUESTCREATOR_CANTLEAVECOOPQUEST", file,
			"en_US", "&6QuestCreator >> &7You can't leave coop quest &c{quest}&7, otherwise it wouldn't have enough players. Ask the quest leader to stop it.",
			"fr_FR", "&6QuestCreator >> &7Vous ne pouvez pas quitter la quête en coopération &c{quest}&7, sinon elle n'aurait pas assez de joueurs. Demandez au leader de la quête de l'arrêter.",
			"es_ES", Utils.asList("&6QuestCreator >> &7No puedes salir de la misión &c{quest}&7, de lo contrario")
			);

	public static final Text MSG_QUESTCREATOR_STOPQUEST = new Text(
			"MSG_QUESTCREATOR_STOPQUEST", file,
			"en_US", "&6QuestCreator >> &7You stopped quest &c{quest} &7for &c{player}&7.",
			"fr_FR", "&6QuestCreator >> &7Vous avez arrêté la quête &c{quest} &7pour &c{player}&7.",
			"it_IT", Utils.asList("&6QuestCreator >> &7Hai fermato la quest &c{quest} &7per &c{player}&7."),
			"pt_BR", Utils.asList("&6Missões >> &7Você parou a missao &c{quest} &7para &c{player}&7."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7你终止了&c{player}的 &c{quest} &7任务。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7Has interrumpido la misión &c{quest} &7para &c{player}&7.")
			);

	public static final Text MSG_QUESTCREATOR_STOPQUESTBY = new Text(
			"MSG_QUESTCREATOR_STOPQUESTBY", file,
			"en_US", "&6QuestCreator >> &c{player} &7stopped your quest &c{quest}&7.",
			"fr_FR", "&6QuestCreator >> &c{player} &7a arrêté votre quête &c{quest}&7.",
			"it_IT", Utils.asList("&6QuestCreator >> &c{player} &7ha fermato la tua quest &c{quest}&7."),
			"pt_BR", Utils.asList("&6Missões >> &c{player} &7parou sua busca &c{quest}&7."),
			"zh_CN", Utils.asList("&6QuestCreator >> &c{player} &7终止了你的任务 &c{quest}&7。"),
			"es_ES", Utils.asList("&6QuestCreator >> &c{player} &7ha interrumpido tu misión &c{quest}&7.")
			);

	public static final Text MSG_QUESTCREATOR_RESETQUEST = new Text(
			"MSG_QUESTCREATOR_RESETQUEST", file,
			"en_US", "&6QuestCreator >> &7You reinitialized quest history &c{quest} &7for &c{player}&7.",
			"fr_FR", "&6QuestCreator >> &7Vous avez réinitialisé l'historique de la quête &c{quest} &7pour &c{player}&7.",
			"it_IT", Utils.asList("&6QuestCreator >> &7Hai resettato le quest &c{quest} &7per &c{player}&7."),
			"pt_BR", Utils.asList("&6Missões >> &7Você reinicializou o histórico de missões &c{quest} &7para &c{player}&7."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7你重置了&c{player}&7的任务纪录 &c{quest}。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7Has reanudado la historia de misión &c{quest} &7de &c{player}&7.")
			);

	public static final Text MSG_QUESTCREATOR_RESETQUESTBY = new Text(
			"MSG_QUESTCREATOR_RESETQUESTBY", file,
			"en_US", "&6QuestCreator >> &c{player} &7reinitialized your quest history for &c{quest}&7.",
			"fr_FR", "&6QuestCreator >> &c{player} &7a réinitialisé votre historique pour la quête &c{quest}&7.",
			"it_IT", Utils.asList("&6QuestCreator >> &c{player} &7ha resettato le tue quest per &c{quest}&7."),
			"pt_BR", Utils.asList("&6Missões >> &c{player} &7reinicializou seu histórico de missões para &c{quest}&7."),
			"zh_CN", Utils.asList("&6QuestCreator >> &c{player} &7重置了你的任务纪录 &c{quest}&7。"),
			"es_ES", Utils.asList("&6QuestCreator >> &c{player} &7Ha reiniciado su historial de la misión para")
			);

	public static final Text MSG_QUESTCREATOR_RESETQUESTNPCS = new Text(
			"MSG_QUESTCREATOR_RESETQUESTNPCS", file,
			"en_US", "&6QuestCreator >> &7You reinitialized quest NPCs &c{quest} &7for &c{player}&7.",
			"fr_FR", "&6QuestCreator >> &7Vous avez réinitialisé les NPCs de la quête &c{quest} &7pour &c{player}&7.",
			"es_ES", Utils.asList("&6QuestCreator >> &7Has re inicializado la misión por NPCs &c{quest} &7para &c{player}&7.")
			);

	public static final Text MSG_QUESTCREATOR_RESETQUESTNPCSBY = new Text(
			"MSG_QUESTCREATOR_RESETQUESTNPCSBY", file,
			"en_US", "&6QuestCreator >> &c{player} &7reinitialized your quest NPCs for &c{quest}&7.",
			"fr_FR", "&6QuestCreator >> &c{player} &7a réinitialisé votre NPCs pour la quête &c{quest}&7.",
			"es_ES", Utils.asList("&6QuestCreator >> &c{player} &7ha re inicializado tu misión por NPCs &c{quest}&7.")
			);

	public static final Text MSG_QUESTCREATOR_RESETPOOL = new Text(
			"MSG_QUESTCREATOR_RESETPOOL", file,
			"en_US", "&6QuestCreator >> &7You reinitialized quest pool history &c{pool} &7for &c{player}&7.",
			"fr_FR", "&6QuestCreator >> &7Vous avez réinitialisé l'historique du pool de quêtes &c{pool} &7pour &c{player}&7.",
			"pt_BR", Utils.asList("&6Missões >> &7Você reinicializou o histórico do pool de missões &c{pool} &7para"),
			"zh_CN", Utils.asList("&6QuestCreator >> &7你重置了玩家&c{player}&7的 &c{pool}&7 任务池的记录。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7Has reanudado el grupo de historias de misión &c{pool}")
			);

	public static final Text MSG_QUESTCREATOR_RESETPOOLBY = new Text(
			"MSG_QUESTCREATOR_RESETPOOLBY", file,
			"en_US", "&6QuestCreator >> &c{player} &7reinitialized your quest pool history for &c{pool}&7.",
			"fr_FR", "&6QuestCreator >> &c{player} &7a réinitialisé votre historique pour le pool de quêtes &c{pool}&7.",
			"pt_BR", Utils.asList("&6Missões >> &c{player} &7reinicializou seu histórico do pool de missões para"),
			"zh_CN", Utils.asList("&6QuestCreator >> &7玩家&c{player}&7重置了你的 &c{pool}&7 任务池的记录。"),
			"es_ES", Utils.asList("&6QuestCreator >> &c{player} &7ha reanudado tu grupo de historias de misión")
			);

	public static final Text MSG_QUESTCREATOR_SETCOMPLETEDQUEST = new Text(
			"MSG_QUESTCREATOR_SETCOMPLETEDQUEST", file,
			"en_US", "&6QuestCreator >> &7You set quest history of quest &a{quest} &7to &a{amount} &7completion{plural} for &a{player}&7.",
			"fr_FR", "&6QuestCreator >> &7Vous avez défini l'historique de la quête &a{quest} &7à &a{amount} &7complétion{plural} pour &a{player}&7.",
			"pt_BR", Utils.asList("&6Missões >> &7Você definiu a história da missão &a{quest} &7para &a{amount}"),
			"zh_CN", Utils.asList("&6QuestCreator >> &7你将&a {player} &7的 &a{quest} &7 任务记录设置为:&a{amount}&7完成{plural}。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7Has colocado la historia de la misión &a{quest} &7en")
			);

	public static final Text MSG_QUESTCREATOR_SETCOMPLETEDQUESTBY = new Text(
			"MSG_QUESTCREATOR_SETCOMPLETEDQUESTBY", file,
			"en_US", "&6QuestCreator >> &c{player} &7set your history of quest &a{quest} &7to &a{amount} &7completion{plural}.",
			"fr_FR", "&6QuestCreator >> &c{player} &7a défini votre historique de la quête &a{quest} &7à &a{amount} &7complétion{plural}.",
			"pt_BR", Utils.asList("&6Missões >> &c{player} &7definiu seu histórico de missão &a{quest} &7para"),
			"zh_CN", Utils.asList("&6QuestCreator >> &c{player} &7将你的 &a{quest} &7 任务记录设置为:&a{amount}&7完成{plural}。"),
			"es_ES", Utils.asList("&6QuestCreator >> &c{player} &7ha colocado la historia de la misión &a{quest}")
			);

	public static final Text MSG_QUESTCREATOR_RESETALL = new Text(
			"MSG_QUESTCREATOR_RESETALL", file,
			"en_US", "&6QuestCreator >> &7You reinitialized quest history for &c{player}&7.",
			"fr_FR", "&6QuestCreator >> &7Vous avez réinitializé l'historique de quêtes &7pour &c{player}&7.",
			"it_IT", Utils.asList("&6QuestCreator >> &7Hai resettato le quest per &c{player}&7."),
			"pt_BR", Utils.asList("&6Missões >> &7Você reinicializou o histórico de missões para &c{player}&7."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7你重置了&c{player}&7的任务纪录。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7Has reanudado el historial de misión para el jugador")
			);

	public static final Text MSG_QUESTCREATOR_RESETALLBY = new Text(
			"MSG_QUESTCREATOR_RESETALLBY", file,
			"en_US", "&6QuestCreator >> &c{player} &7reinitialized your quest history.",
			"fr_FR", "&6QuestCreator >> &c{player} &7a réinitialisé votre historique de quêtes.",
			"it_IT", Utils.asList("&6QuestCreator >> &c{player} &7ha resettato le tue quest."),
			"pt_BR", Utils.asList("&6Missões >> &c{player} &7reinicializou seu histórico de missões."),
			"zh_CN", Utils.asList("&6QuestCreator >> &c{player} &7重置了你的任务纪录。"),
			"es_ES", Utils.asList("&6QuestCreator >> &c{player} &7ha reanudado tu historial de misión")
			);

	public static final Text MSG_QUESTCREATOR_RESETALLNPCS = new Text(
			"MSG_QUESTCREATOR_RESETALLNPCS", file,
			"en_US", "&6QuestCreator >> &7You reinitialized quest NPCs for &c{player}&7.",
			"fr_FR", "&6QuestCreator >> &7Vous avez réinitializé les NPCs de quêtes &7pour &c{player}&7.",
			"es_ES", Utils.asList("&6QuestCreator >> &7Has re inicializado las misiones por NPCs para &c{player}&7.")
			);

	public static final Text MSG_QUESTCREATOR_RESETALLNPCSBY = new Text(
			"MSG_QUESTCREATOR_RESETALLNPCSBY", file,
			"en_US", "&6QuestCreator >> &c{player} &7reinitialized your quest history.",
			"fr_FR", "&6QuestCreator >> &c{player} &7a réinitialisé votre historique de quêtes.",
			"es_ES", Utils.asList("&6QuestCreator >> &c{player} &7reinicío tu historial de misiones.")
			);

	public static final Text MSG_QUESTCREATOR_RESETPOOLALL = new Text(
			"MSG_QUESTCREATOR_RESETPOOLALL", file,
			"en_US", "&6QuestCreator >> &7You reinitialized quest pool history for &c{player}&7.",
			"fr_FR", "&6QuestCreator >> &7Vous avez réinitializé l'historique de pools de quêtes &7pour &c{player}&7.",
			"pt_BR", Utils.asList("&6Missões >> &7Você reinicializou o histórico do pool de missões para &c{player}&7."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7你重置了&c{player}&7的任务池记录。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7Has reanudado el historial de grupo de misiones para")
			);

	public static final Text MSG_QUESTCREATOR_RESETPOOLALLBY = new Text(
			"MSG_QUESTCREATOR_RESETPOOLALLBY", file,
			"en_US", "&6QuestCreator >> &c{player} &7reinitialized your quest pool history.",
			"fr_FR", "&6QuestCreator >> &c{player} &7a réinitialisé votre historique de pools de quêtes.",
			"pt_BR", Utils.asList("&6Missões >> &c{player} &7reinicializou seu histórico do pool de missões."),
			"zh_CN", Utils.asList("&6QuestCreator >> &c{player}&7重置了你的任务池记录。"),
			"es_ES", Utils.asList("&6QuestCreator >> &c{player} &7ha reanudado tu historial de grupos de misiones")
			);

	public static final Text MSG_QUESTCREATOR_SKIPOBJECT = new Text(
			"MSG_QUESTCREATOR_SKIPOBJECT", file,
			"en_US", "&6QuestCreator >> &7You skipped active objects of quest &c{quest} &7for &c{player}&7.",
			"fr_FR", "&6QuestCreator >> &7Vous avez passé les objects actifs de la quête &c{quest} &7pour &c{player}&7.",
			"it_IT", Utils.asList("&6QuestCreator >> &7Hai passato gli obbiettivi attivi della quest &c{quest} &7per"),
			"pt_BR", Utils.asList("&6Missões >> &7Você pulou objetos ativos de missão &c{quest} &7para"),
			"zh_CN", Utils.asList("&6QuestCreator >> &7你跳过了玩家&c{player}&7的&c{quest}的任务目标。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7Has salteado objetos activos de misión &c{quest} &7para")
			);

	public static final Text MSG_QUESTCREATOR_SKIPOBJECTBY = new Text(
			"MSG_QUESTCREATOR_SKIPOBJECTBY", file,
			"en_US", "&6QuestCreator >> &c{player} &7skipped active objects of your quest &c{quest}&7.",
			"fr_FR", "&6QuestCreator >> &c{player} &7a passé les objects active de votre quête &c{quest}&7.",
			"it_IT", Utils.asList("&6QuestCreator >> &c{player} &7ha passato gli obbiettivi attivi della tua quest &c{quest}&7."),
			"pt_BR", Utils.asList("&6Missões >> &c{player} &7o jogador pulou objetos ativos da sua missão &c{quest}&7."),
			"zh_CN", Utils.asList("&6QuestCreator >> &c{player} &7跳过了你&c{quest}&7任务的目标。"),
			"es_ES", Utils.asList("&6QuestCreator >> &c{player} &7ha salteado objetos activos de tu misión")
			);

	public static final Text MSG_QUESTCREATOR_GOTO = new Text(
			"MSG_QUESTCREATOR_GOTO", file,
			"en_US", "&6QuestCreator >> &7You went to to object &a{branch}.{object} &7of quest &a{quest} &7for &a{player}&7.",
			"fr_FR", "&6QuestCreator >> &7You êtes allé à l'objet &a{branch}.{object} &7de la quête &a{quest} &7pour &a{player}&7.",
			"it_IT", Utils.asList("&6QuestCreator >> &7Sei andato a concludere l'obbiettivo &a{branch}.{object} &7della quest &a{quest} &7per &a{player}&7."),
			"pt_BR", Utils.asList("&6Missões >> &7Você foi para se opor &a{branch}.{object} &7da missão"),
			"zh_CN", Utils.asList("&6QuestCreator >> &7你到达了目标&a{branch}.&a{quest}任务的{object} ,&7玩家: &a{player}&7。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7Has cambiado el objeto &a{branch}.{object} &7de la misión")
			);

	public static final Text MSG_QUESTCREATOR_GOTOBY = new Text(
			"MSG_QUESTCREATOR_GOTOBY", file,
			"en_US", "&6QuestCreator >> &a{player} &7went to object &a{branch}.{object} &7of quest &a{quest} &7for you.",
			"fr_FR", "&6QuestCreator >> &a{player} &7est allé à l'objet &a{branch}.{object} &7de la quête &a{quest} &7pour vous.",
			"it_IT", Utils.asList("&6QuestCreator >> &a{player} &7è all'obbiettivo &a{branch}.{object} &7della quest &a{quest} &7per voi."),
			"pt_BR", Utils.asList("&6Missões >> &a{player} &7foi para o objeto &a{branch}.{object} &7da missão"),
			"zh_CN", Utils.asList("&6QuestCreator >> &a{player} &7到达了目标&a{branch}.&a{quest}任务的{object}。"),
			"es_ES", Utils.asList("&6QuestCreator >> &a{player} &7te ha cambiado el objeto de misión a &a{branch}.{object}")
			);

	public static final Text MSG_QUESTCREATOR_QUESTQUEUEPLACE = new Text(
			"MSG_QUESTCREATOR_QUESTQUEUEPLACE", file,
			"en_US", "&6Quest {quest} >> &7Your place in queue : &a{queue_place}&7/&a{queue_size}",
			"fr_FR", "&6Quest {quest} >> &7Votre place dans la file d'attente : &a{queue_place}&7/&a{queue_size}",
			"it_IT", Utils.asList("&6Quest {quest} >> &7Il tuo posto nella fila d'attesa : &a{queue_place}&7/&a{queue_size}"),
			"pt_BR", Utils.asList("&6Quest {quest} >> &7Seu lugar na fila : &a{queue_place}&7/&a{queue_size}"),
			"zh_CN", Utils.asList("&6Quest {quest} >> &7排队中: &a{queue_place}&7/&a{queue_size}"),
			"es_ES", Utils.asList("&6Quest {quest} >> &7Tu lugar en la cola : &a{queue_place}&7/&a{queue_size}")
			);

	public static final Text MSG_QUESTCREATOR_JOURNALRESET = new Text(
			"MSG_QUESTCREATOR_JOURNALRESET", file,
			"en_US", "&6QuestCreator >> &7You reset quest journal of &c{player}&7.",
			"fr_FR", "&6QuestCreator >> &7Vous avez réinitialisé le journal de quêtes de &c{player}&7.",
			"it_IT", Utils.asList("&6QuestCreator >> &7Hai resettato il giornale delle quest di &c{player}&7."),
			"pt_BR", Utils.asList("&6Missões >> &7Você redefine o diário de missões de &c{player}&7."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7你重置了玩家&c{player}&7的任务日志。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7Has reiniciado el diario de misiones para &c{player}&7.")
			);

	public static final Text MSG_QUESTCREATOR_JOURNALRESETBY = new Text(
			"MSG_QUESTCREATOR_JOURNALRESETBY", file,
			"en_US", "&6QuestCreator >> &c{player} &7reset your quest journal.",
			"fr_FR", "&6QuestCreator >> &c{player} &7a réinitialisé votre journal de quêtes.",
			"it_IT", Utils.asList("&6QuestCreator >> &c{player} &7ha resettato il tuo giornale delle quest."),
			"pt_BR", Utils.asList("&6Missões >> &c{player} &7 redefiniu seu diário de missões."),
			"zh_CN", Utils.asList("&6QuestCreator >> &c{player} &7重置了你的任务日志。"),
			"es_ES", Utils.asList("&6QuestCreator >> &c{player} &7ha reiniciado tu diario de misiones")
			);

	public static final Text MSG_QUESTCREATOR_JOURNALTOGGLEON = new Text(
			"MSG_QUESTCREATOR_JOURNALTOGGLEON", file,
			"en_US", "&6QuestCreator >> &7Your quest journal is now &ain your inventory&7.",
			"fr_FR", "&6QuestCreator >> &7Votre journal de quêtes est maintenant &adans votre inventaire&7.",
			"it_IT", Utils.asList("&6QuestCreator >> &7Il tuo giornale delle quest è &anel tuo inventario&7."),
			"pt_BR", Utils.asList("&6Missões >> &7Seu diário de missões está agora &ano seu inventário&7."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7任务日志已&a放到你的背包内&7。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7Ahora posees el diario de misiones &aen tu inventorio")
			);

	public static final Text MSG_QUESTCREATOR_JOURNALTOGGLEOFF = new Text(
			"MSG_QUESTCREATOR_JOURNALTOGGLEOFF", file,
			"en_US", "&6QuestCreator >> &7Your quest journal was &cremoved from your inventory&7.",
			"fr_FR", "&6QuestCreator >> &7Votre journal de quêtes a été &cretiré de votre inventaire&7.",
			"it_IT", Utils.asList("&6QuestCreator >> &7Il giornale delle quest è stato rimosso dal tuo inventario."),
			"pt_BR", Utils.asList("&6Missões >> &7Seu diário de missões foi removido do seu inventário."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7任务日志已从你的背包内移除。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7El diario de misiones ha sido &cremovido de tu inventario&7.")
			);

	public static final Text MSG_QUESTCREATOR_JOURNALTOGGLEONSENDER = new Text(
			"MSG_QUESTCREATOR_JOURNALTOGGLEONSENDER", file,
			"en_US", "&6QuestCreator >> &7The quest journal of &a{player} &7is now &ain his inventory&7.",
			"fr_FR", "&6QuestCreator >> &7Le journal de quêtes de &a{player} &7est maintenant &adans son inventaire&7.",
			"es_ES", Utils.asList("&6QuestCreator >> &7El diario de misiones de &a{player} &7está ahora &aen")
			);

	public static final Text MSG_QUESTCREATOR_JOURNALTOGGLEOFFSENDER = new Text(
			"MSG_QUESTCREATOR_JOURNALTOGGLEOFFSENDER", file,
			"en_US", "&6QuestCreator >> &7The quest journal of &c{player} &7was &cremoved from his inventory&7.",
			"fr_FR", "&6QuestCreator >> &7Le journal de quêtes de &c{player} &7a été &cretiré de son inventaire&7.",
			"es_ES", Utils.asList("&6QuestCreator >> &7El diario de misiones de &c{player} &7ha sido &cremovido")
			);

	public static final Text MSG_QUESTCREATOR_SCOREBOARDTOGGLEOFF = new Text(
			"MSG_QUESTCREATOR_SCOREBOARDTOGGLEOFF", file,
			"en_US", "&6QuestCreator >> &7Your quest scoreboard is no longer shown.",
			"fr_FR", "&6QuestCreator >> &7Votre scoreboard de quête n'est désormais plus affiché.",
			"it_IT", Utils.asList("&6QuestCreator >> &7La scoreboard delle quest non è più attiva."),
			"pt_BR", Utils.asList("&6Missões >> &7Sua scoreboard de missões não é mais mostrado."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7已隐藏你的任务计分版。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7Tu lista de puntajes de misiones ya no está siendo mostrada")
			);

	public static final Text MSG_QUESTCREATOR_SCOREBOARDTOGGLEON = new Text(
			"MSG_QUESTCREATOR_SCOREBOARDTOGGLEON", file,
			"en_US", "&6QuestCreator >> &7Your quest scoreboard is now enabled.",
			"fr_FR", "&6QuestCreator >> &7Votre scoreboard de quête est maintenant activé.",
			"it_IT", Utils.asList("&6QuestCreator >> &7La scoreboard delle quest è attiva."),
			"pt_BR", Utils.asList("&6Missões >> &7Sua scoreboard de missões está ativado."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7已显示你的任务计分版。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7Tu lista de puntajes de misiones ahora está activado")
			);

	public static final Text MSG_QUESTCREATOR_STATS = new Text(
			"MSG_QUESTCREATOR_STATS", file,
			"en_US", Utils.asList("&2QuestCreator >> Statistics ({player}) :", "&aActive quests : &7{active_quests}", "&aCompleted quests : &7{completed_quests}"),
			"fr_FR", Utils.asList("&2QuestCreator >> Statistiques ({player}) :", "&aQuêtes actives : &7{active_quests}", "&aQuêtes complétées : &7{completed_quests}"),
			"it_IT", Utils.asList("&2QuestCreator >> Statistiche ({player}) :", "&aQuest attive: &7{active_quests}", "&aQuest completate: &7{completed_quests}"),
			"pt_BR", Utils.asList("&2Missões >> Estatísticas ({player}) :", "&aMissões ativadas : &7{active_quests}", "&aMissões completas : &7{completed_quests}"),
			"zh_CN", Utils.asList("&2QuestCreator >> 统计 ({player}) :", "&a进行中的任务 : &7{active_quests}", "&a完成的任务 : &7{completed_quests}"),
			"es_ES", Utils.asList("&2QuestCreator >> Estadísticas ({player}) :", "&aMisiones activas : &7{active_quests}", "&aMisiones completadas: &7{completed_quests}")
			);

	public static final Text MSG_QUESTCREATOR_COOPREQUEST = new Text(
			"MSG_QUESTCREATOR_COOPREQUEST", file,
			"en_US", Utils.asList("&6Quest {quest} >> &a{player} &7invited you to join his coop quest.", "&6Quest {quest} >> &aClick here to accept !"),
			"fr_FR", Utils.asList("&6Quest {quest} >> &a{player} &7vous a invité dans sa quête en coopération.", "&6Quest {quest} >> &aCliquez ici pour accepter !"),
			"it_IT", Utils.asList("&6Quest {quest} >> &a{player} &7ti ha invitato a fare una quest in cooperativa.", "&6Quest {quest} >> &aClicca per accettare!"),
			"pt_BR", Utils.asList("&6Missão {quest} >> &a{player} &7O jogador convidou você para participar da missão.", "&6Missão {quest} >> &aClique para aceitar o convite!"),
			"zh_CN", Utils.asList("&6Quest {quest} >> &a{player} &7邀请你加入到任务队伍中.", "&6Quest {quest} >> &a点击接受!"),
			"es_ES", Utils.asList("&6Misión {quest} >> &a{player} &7te ha invitado a su misión cooperativa.", "&6Misión {quest} >> &aClick para aceptar!")
			);

	public static final Text MSG_QUESTCREATOR_COOPREQUESTSELF = new Text(
			"MSG_QUESTCREATOR_COOPREQUESTSELF", file,
			"en_US", "&6Quest {quest} >> &7A join request has been sent.",
			"fr_FR", "&6Quest {quest} >> &7Une demande a été envoyée.",
			"it_IT", Utils.asList("&6Quest {quest} >> &7La richiesta di join è stata inviata."),
			"pt_BR", Utils.asList("&6Quest {quest} >> &7Uma solicitação para entrar foi enviada."),
			"zh_CN", Utils.asList("&6Quest {quest} >> &7已发送组队邀请。"),
			"es_ES", Utils.asList("&6Quest {quest} >> &7Se ha enviado la invitación")
			);

	public static final Text MSG_QUESTCREATOR_CREATEMODEL = new Text(
			"MSG_QUESTCREATOR_CREATEMODEL", file,
			"en_US", "&6QuestCreator >> &7Created quest model with id &a{id}&7.",
			"fr_FR", "&6QuestCreator >> &7Le modèle de quête à l'id &a{id} &7a été créé.",
			"it_IT", Utils.asList("&6QuestCreator >> &7Il modello della questa ha l'id &a{id}&7."),
			"pt_BR", Utils.asList("&6Missões >> &7Modelo de busca criado com id &a{id}&7."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7创建id为&a{id}&7的任务模型。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7Se ha creado un modelo de misión con id &a{id}&7.")
			);

	public static final Text MSG_QUESTCREATOR_CREATEBRANCH = new Text(
			"MSG_QUESTCREATOR_CREATEBRANCH", file,
			"en_US", "&6QuestCreator >> &7Created branch with id &a{id} &7for model &a{model}&7.",
			"fr_FR", "&6QuestCreator >> &7La branche à l'id &a{id} &7a été créée pour le modèle de quête &a{model}&7.",
			"it_IT", Utils.asList("&6QuestCreator >> &7Il ramo con l'id &a{id} &7per il modello &a{model}&7."),
			"pt_BR", Utils.asList("&6Missões >> &7Filial criada com id &a{id} &7para o modelo &a{model}&7."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7创建id为&a{id}的&a{model}&7任务模型的分支。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7Se ha creado una rama de misión con id&a{id} &7para")
			);

	public static final Text MSG_QUESTCREATOR_CREATEOBJECT = new Text(
			"MSG_QUESTCREATOR_CREATEOBJECT", file,
			"en_US", "&6QuestCreator >> &7Created object with id &a{id} &7for branch &a{branch}&7.",
			"fr_FR", "&6QuestCreator >> &7L'objet à l'id &a{id} &7a été créé pour la branche &a{branch}&7.",
			"it_IT", Utils.asList("&6QuestCreator >> &7Creato l'oggetto con l'id &a{id} &7per il ramo &a{branch}&7."),
			"pt_BR", Utils.asList("&6Missões >> &7Objeto criado com id &a{id} &7para filial &a{branch}&7."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7为分支&a{branch}&7创建id为&a{id}的任务目标。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7Se ha creado un objeto con id &a{id} &7para la rama")
			);

	public static final Text MSG_QUESTCREATOR_CREATEOBJECTEND = new Text(
			"MSG_QUESTCREATOR_CREATEOBJECTEND", file,
			"en_US", "&6QuestCreator >> &7Created object with id &a{id} &7.",
			"fr_FR", "&6QuestCreator >> &7L'objet à l'id &a{id} &7a été créé&7.",
			"it_IT", Utils.asList("&6QuestCreator >> &7Creato l'oggetto con l'id &a{id} &7."),
			"pt_BR", Utils.asList("&6Missões >> &7Objeto criado com id &a{id} &7."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7创建id为&a{id}的任务目标 &7。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7Se ha creado un objeto con id &a{id} &7.")
			);

	public static final Text MSG_QUESTCREATOR_DISALLOWEDOBJECTTYPE = new Text(
			"MSG_QUESTCREATOR_DISALLOWEDOBJECTTYPE", file,
			"en_US", "&6QuestCreator >> &7This object type isn't allowed here.",
			"fr_FR", "&6QuestCreator >> &7Ce type d'objet n'est pas autorisé ici.",
			"it_IT", Utils.asList("&6QuestCreator >> &7Questo tipo di oggetto non è accettato qui."),
			"pt_BR", Utils.asList("&6Missões >> &7Este tipo de objeto não é permitido aqui."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7你不能在这里使用这种任务类型。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7Este objeto no está permitido aquí")
			);

	public static final Text MSG_QUESTCREATOR_QUESTINFO = new Text(
			"MSG_QUESTCREATOR_QUESTINFO", file,
			"en_US", "&a{name} &f- &a{description}",
			"fr_FR", "&a{name} &f- &a{description}",
			"it_IT", Utils.asList("&a{name} &f- &a{description}"),
			"pt_BR", Utils.asList("&a{name} &f- &a{description}"),
			"zh_CN", Utils.asList("&a{name} &f- &a{description}"),
			"es_ES", Utils.asList("&a{name} &f- &a{description}")
			);

	public static final Text MSG_QUESTCREATOR_OBJECTCOMPLETE = new Text(
			"MSG_QUESTCREATOR_OBJECTCOMPLETE", file,
			"en_US", "&6Quest {quest} >> &7You just completed objective &a{objective}&7.",
			"fr_FR", "&6Quest {quest} >> &7Vous avez complété l'objectif &a{objective}&7.",
			"it_IT", Utils.asList("&6Quest {quest} >> &7Hai completato l'obbiettivo &a{objective}&7."),
			"pt_BR", Utils.asList("&6Quest {quest} >> &7Você acabou de completar o objetivo &a{objective}&7."),
			"zh_CN", Utils.asList("&6Quest {quest} >> &7你完成了任务目标 &a{objective}&7。"),
			"es_ES", Utils.asList("&6Quest {quest} >> &7Has completado el objetivo &a{objective}&7.")
			);

	public static final Text MSG_QUESTCREATOR_QUESTEND = new Text(
			"MSG_QUESTCREATOR_QUESTEND", file,
			"en_US", "&6Quest {quest} >> &7The quest has been ended.",
			"fr_FR", "&6Quest {quest} >> &7La quête a été arrêtée.",
			"it_IT", Utils.asList("&6Quest {quest} >> &7La quest è finita."),
			"pt_BR", Utils.asList("&6Quest {quest} >> &7A missão terminou."),
			"zh_CN", Utils.asList("&6Quest {quest} >> &7任务结束。"),
			"es_ES", Utils.asList("&6Quest {quest} >> &7La misión ha finalizado")
			);

	public static final Text MSG_QUESTCREATOR_QUESTENDSUCCESS = new Text(
			"MSG_QUESTCREATOR_QUESTENDSUCCESS", file,
			"en_US", "&6Quest {quest} >> &7The quest is over !",
			"fr_FR", "&6Quest {quest} >> &7La quête est terminée !",
			"it_IT", Utils.asList("&6Quest {quest} >> &7La quest è terminata!"),
			"pt_BR", Utils.asList("&6Quest {quest} >> &7A missão acabou !"),
			"zh_CN", Utils.asList("&6Quest {quest} >> &7任务完成！"),
			"es_ES", Utils.asList("&6Quest {quest} >> &7La misión ha acabado!")
			);

	public static final Text MSG_QUESTCREATOR_QUESTENDMAXTIME = new Text(
			"MSG_QUESTCREATOR_QUESTENDMAXTIME", file,
			"en_US", "&6Quest {quest} >> &7Your didn't manage to finish the quest in less than &c{time} &7so it was ended.",
			"fr_FR", "&6Quest {quest} >> &7Vous n'avez pas réussi à terminer la quête en moins de &c{time} &7et a été arrêtée.",
			"it_IT", Utils.asList("&6Quest {quest} >> &7Non sei riuscito a finire la missione in meno di &c{time} &7quindi è finita."),
			"pt_BR", Utils.asList("&6Quest {quest} >> &7Você não conseguiu concluir a missão em menos de &c{time} &7então acabou."),
			"zh_CN", Utils.asList("&6Quest {quest} >> &7你未在&c{time} 内完成任务&7，任务结束。"),
			"es_ES", Utils.asList("&6Quest {quest} >> &7No conseguiste terminar la misión en menos de &c{time}")
			);

	public static final Text MSG_QUESTCREATOR_QUESTENDINACTIVE = new Text(
			"MSG_QUESTCREATOR_QUESTENDINACTIVE", file,
			"en_US", "&6Quest {quest} >> &7Quest was inactive for &c{time} &7so it was ended.",
			"fr_FR", "&6Quest {quest} >> &7La quête a été inactive pendant &c{time} &7et a été arrêtée.",
			"it_IT", Utils.asList("&6Quest {quest} >> &7La quest è stata inattiva per &c{time} &7per questo è finita."),
			"pt_BR", Utils.asList("&6Quest {quest} >> &7A missão ficou inativa por {time}, então acabou."),
			"zh_CN", Utils.asList("&6Quest {quest} >> &7任务持续&c{time}都没有进展&7，任务结束。"),
			"es_ES", Utils.asList("&6Quest {quest} >> &7La misión ha estado inactiva por &c{time} &7asi que")
			);

	public static final Text MSG_QUESTCREATOR_COOPCANSTART = new Text(
			"MSG_QUESTCREATOR_COOPCANSTART", file,
			"en_US", "&6Quest {quest} >> &7There are enough players. You can start the quest if you wish, with &a/quest start&7.",
			"fr_FR", "&6Quest {quest} >> &7Il y a assez de joueurs. Vous pouvez commencer la quête si vous le voulez, avec &a/quest start&7.",
			"it_IT", Utils.asList("&6Quest {quest} >> &7Ci sono abbastanza giocatori. Puoi iniziare la quest se vuoi, con &a/quest start&7."),
			"pt_BR", Utils.asList("&6Quest {quest} >> &7Existem jogadores suficientes. Você pode começar a missão se quiser, com &a/missão iniciar&7."),
			"zh_CN", Utils.asList("&6Quest {quest} >> &7玩家充足。你可以输入&a/quest start&7开始任务。"),
			"es_ES", Utils.asList("&6Quest {quest} >> &7Hay suficientes jugadores, puedes empezar la misión")
			);

	public static final Text MSG_QUESTCREATOR_COOPNEW = new Text(
			"MSG_QUESTCREATOR_COOPNEW", file,
			"en_US", "&6Quest {quest} >> &7Invite players in your coop quest with &a/quest invite&7.",
			"fr_FR", "&6Quest {quest} >> &7Invitez des joueurs dans votre quête en coopération avec &a/quest invite&7.",
			"it_IT", Utils.asList("&6Quest {quest} >> &7Invita giocatori nella tua cooperativa con &a/quest invite&7."),
			"pt_BR", Utils.asList("&6Quest {quest} >> &7Convide jogadores em sua missão de cooperação com &a/missão convidar&7."),
			"zh_CN", Utils.asList("&6Quest {quest} >> &7输入&a/quest invite&7邀请玩家到你的队伍中。"),
			"es_ES", Utils.asList("&6Quest {quest} >> &7Invite jugadores a su grupo cooperativo utilizando")
			);

	public static final Text MSG_QUESTCREATOR_COOPSTART = new Text(
			"MSG_QUESTCREATOR_COOPSTART", file,
			"en_US", "&6Quest {quest} >> &7The quest was started.",
			"fr_FR", "&6Quest {quest} >> &7La quêt a été démarrée.",
			"it_IT", Utils.asList("&6Quest {quest} >> &7La quest è iniziata."),
			"pt_BR", Utils.asList("&6Quest {quest} >> &7A missão foi iniciada."),
			"zh_CN", Utils.asList("&6Quest {quest} >> &7任务已开始。"),
			"es_ES", Utils.asList("&6Quest {quest} >> &7La misión cooperativa a comenzado")
			);

	public static final Text MSG_QUESTCREATOR_COOPJOIN = new Text(
			"MSG_QUESTCREATOR_COOPJOIN", file,
			"en_US", "&6Quest {quest} >> &a{player} &7joined the quest.",
			"fr_FR", "&6Quest {quest} >> &a{player} &7a rejoint la quête.",
			"it_IT", Utils.asList("&6Quest {quest} >> &a{player} &7è entrato nella coop."),
			"pt_BR", Utils.asList("&6Quest {quest} >> &a{player} &7se juntou a missão."),
			"zh_CN", Utils.asList("&6Quest {quest} >> &a{player} &7加入了任务队伍。"),
			"es_ES", Utils.asList("&6Quest {quest} >> &a{player} &7se ha unido a la misión")
			);

	public static final Text MSG_QUESTCREATOR_COOPQUIT = new Text(
			"MSG_QUESTCREATOR_COOPQUIT", file,
			"en_US", "&6Quest {quest} >> &c{player} &7left the quest.",
			"fr_FR", "&6Quest {quest} >> &c{player} &7a quitté la quête.",
			"it_IT", Utils.asList("&6Quest {quest} >> &c{player} &7è uscito dalla coop."),
			"pt_BR", Utils.asList("&6Quest {quest} >> &c{player} &7saiu da missão."),
			"zh_CN", Utils.asList("&6Quest {quest} >> &c{player} &7离开了任务队伍。"),
			"es_ES", Utils.asList("&6Quest {quest} >> &c{player} &7se ha ido de la misión")
			);

	public static final Text MSG_QUESTCREATOR_QUESTCOOLDOWN = new Text(
			"MSG_QUESTCREATOR_QUESTCOOLDOWN", file,
			"en_US", "&6QuestCreator >> &7You have to wait &c{time} &7to follow this quest again.",
			"fr_FR", "&6QuestCreator >> &7Vous devez attendre &c{time} &7pour suivre cette quête à nouveau.",
			"pt_BR", Utils.asList("&6Missões >> &7Você tem que esperar &c{time} &7para seguir essa missão novamente."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7你需要等待&c{time} &7才能再次接取这个任务。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7Debes esperar &c{time} &7para volver a realizar esta")
			);

	public static final Text MSG_QUESTCREATOR_QUESTCOOLDOWNCOOP = new Text(
			"MSG_QUESTCREATOR_QUESTCOOLDOWNCOOP", file,
			"en_US", "&6QuestCreator >> &c{player} &7has to wait &c{time} &7to follow this quest again.",
			"fr_FR", "&6QuestCreator >> &c{player} &7doit attendre &c{time} &7pour suivre cette quête à nouveau.",
			"pt_BR", Utils.asList("&6Missões >> &c{player} &7tem que esperar &c{time} &7para seguir essa missão novamente."),
			"zh_CN", Utils.asList("&6QuestCreator >> &c{player} &7需要等待&c{time} &7才能再次接取这个任务。"),
			"es_ES", Utils.asList("&6QuestCreator >> &c{player} &7debe esperar &c{time} &7antes de volver a")
			);

	public static final Text MSG_QUESTCREATOR_JOURNALEMPTY = new Text(
			"MSG_QUESTCREATOR_JOURNALEMPTY", file,
			"en_US", "&6QuestCreator >> &7&oYour Quest Journal is empty.",
			"fr_FR", "&6QuestCreator >> &7&oVotre Journal de Quêtes est vide.",
			"it_IT", Utils.asList("&6QuestCreator >> &7&oIl tuo giornale delle quest è vuoto."),
			"pt_BR", Utils.asList("&6Missões >> &7&oSeu diário de missões está vazio."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7&o你的任务日志是空的。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7&oTu diario de misiones se encuentra vacío.")
			);

	public static final Text MSG_QUESTCREATOR_OUTSIDERANGE = new Text(
			"MSG_QUESTCREATOR_OUTSIDERANGE", file,
			"en_US", "&6QuestCreator >> &7This value should be between &c{min} &7and &c{max}&7.",
			"fr_FR", "&6QuestCreator >> &7Cette valeur doit être entre &c{min} &7et &c{max}&7.",
			"it_IT", Utils.asList("&6QuestCreator >> &7Questo valore deve essere tra &c{min} &7e &c{max}&7."),
			"pt_BR", Utils.asList("&6Missões >> &7Este valor deve estar entre &c{min} &7e &c{max}&7."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7这个数值应该介于 &c{min} &7和 &c{max}&7之间。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7El valor debe estar entre &c{min} &7y &c{max}&7.")
			);

	public static final Text MSG_QUESTCREATOR_ALLENCHANTS = new Text(
			"MSG_QUESTCREATOR_ALLENCHANTS", file,
			"en_US", "&6QuestCreator >> &7All enchantments types are already on this item.",
			"fr_FR", "&6QuestCreator >> &7Tous les types d'enchantements sont déjà sur cet item.",
			"it_IT", Utils.asList("&6QuestCreator >> &7Tutti i tipi di incantesimi sono già in questo oggetto."),
			"pt_BR", Utils.asList("&6Missões >> &7Todos os tipos de encantamentos já estão neste item."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7这个物品已拥有所有类型的附魔。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7Todos los tipos de encantamiento ya se encuentran en")
			);

	public static final Text MSG_QUESTCREATOR_DIVERGECHOICEPREFIX = new Text(
			"MSG_QUESTCREATOR_DIVERGECHOICEPREFIX", file,
			"en_US", "&7 > &r",
			"fr_FR", "&7 > &r",
			"it_IT", Utils.asList("&7 > &r"),
			"pt_BR", Utils.asList("&7 > &r"),
			"zh_CN", Utils.asList("&7 > &r"),
			"es_ES", Utils.asList("&7 > &r")
			);

	public static final Text MSG_QUESTCREATOR_CHATERRORSHORT = new Text(
			"MSG_QUESTCREATOR_CHATERRORSHORT", file,
			"en_US", Utils.asList("&6QuestCreator >> &7This value is too short (minimum &c{min} &7character{plural})."),
			"fr_FR", Utils.asList("&6QuestCreator >> &7Cette valeur est trop courte (minimum &c{min} &7caractère{plural})."),
			"it_IT", Utils.asList("&6QuestCreator >> &7Questo valore è troppo corto (minimo &c{min} &7caratteri{plural})."),
			"pt_BR", Utils.asList("&6Missões >> &7Este valor é muito curto (minimum &c{min} &7character{plural})."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7这个数值太短了 (最少为 &c{min} &7字符{plural})。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7El valor es demasiado corto (&c{min} &7character{plural}).")
			);

	public static final Text MSG_QUESTCREATOR_CHATERRORLONG = new Text(
			"MSG_QUESTCREATOR_CHATERRORLONG", file,
			"en_US", Utils.asList("&6QuestCreator >> &7This value is too long (maximum &c{max} &7character{plural})."),
			"fr_FR", Utils.asList("&6QuestCreator >> &7Cette valeur est trop longue (maximum &c{max} &7caractères{plural})."),
			"it_IT", Utils.asList("&6QuestCreator >> &7Questo valore è troppo grande (Massimo &c{max} &7caratteri{plural})."),
			"pt_BR", Utils.asList("&6Missões >> &7Este valor é muito longo (maximum &c{max} &7character{plural})."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7这个数值太长了 (最多为 &c{max} &7字符{plural})。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7El valor es demasiado largo (máximo &c{max} &7character{plural}).")
			);

	public static final Text MSG_QUESTCREATOR_CHATDISALLOWEDWORD = new Text(
			"MSG_QUESTCREATOR_CHATDISALLOWEDWORD", file,
			"en_US", Utils.asList("&6QuestCreator >> &7Word &c{word} &7isn't tolerated."),
			"fr_FR", Utils.asList("&6QuestCreator >> &7Le mot &c{word} &7n'est pas toléré."),
			"it_IT", Utils.asList("&6QuestCreator >> &7La parola &c{word} &7non è tollerata."),
			"pt_BR", Utils.asList("&6Missões >> &7Mundo &c{word} &7não é tolerado."),
			"zh_CN", Utils.asList("&6QuestCreator >> &7禁止使用 &c{word} &7。"),
			"es_ES", Utils.asList("&6QuestCreator >> &7La palabra &c{word} &7no es tolerada.")
			);

	public static final Text MSG_QUESTCREATOR_SAMEBLOCKDELAYERROR = new Text(
			"MSG_QUESTCREATOR_SAMEBLOCKDELAYERROR", file,
			"en_US", Utils.asList("&6QuestCreator >> &7A quest action was done on this block too recently."),
			"fr_FR", Utils.asList("&6QuestCreator >> &7Une action de quête a été effectuée sur ce bloc trop récemment."),
			"es_ES", Utils.asList("&6QuestCreator >> &7Una acción de la misión fue hecha en este bloque recientemente.")
			);

	public static final Text MSG_QUESTCREATOR_SAMEPLAYERDELAYERROR = new Text(
			"MSG_QUESTCREATOR_SAMEPLAYERDELAYERROR", file,
			"en_US", Utils.asList("&6QuestCreator >> &7A quest action was done on this player too recently."),
			"fr_FR", Utils.asList("&6QuestCreator >> &7Une action de quête a été effectuée sur ce joueur trop récemment."),
			"es_ES", Utils.asList("&6QuestCreator >> &7Una acción de la misión fue hecha sobre este jugador recientemente.")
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
			"es_ES", Utils.asList("&2&l&m      &r &2&l{quest} &m     ")
			);

	public static final Text MISC_QUESTCREATOR_QUESTDETAIL_HEADERADMIN = new Text(
			"MISC_QUESTCREATOR_QUESTDETAIL_HEADERADMIN", file,
			"en_US", "&2&l&m     &r &2&l{quest} &r&2&l({quest_id}) &m     ",
			"fr_FR", "&2&l&m     &r &2&l{quest} &r&2&l({quest_id}) &m     ",
			"it_IT", Utils.asList("&2&l&m     &r &2&l{quest} &r&2&l({quest_id}) &m     "),
			"pt_BR", Utils.asList("&2&l&m     &r &2&l{quest} &r&2&l({quest_id}) &m     "),
			"zh_CN", Utils.asList("&2&l&m     &r &2&l{quest} &r&2&l({quest_id}) &m     "),
			"es_ES", Utils.asList("&2&l&m     &r &2&l{quest} &r&2&l({quest_id}) &m     ")
			);

	public static final Text MISC_QUESTCREATOR_QUESTDETAIL_STARTED = new Text(
			"MISC_QUESTCREATOR_QUESTDETAIL_STARTED", file,
			"en_US", "&7Started : &a{date}",
			"fr_FR", "&7Démarré : &a{date}",
			"it_IT", Utils.asList("&7Iniziata : &a{date}"),
			"pt_BR", Utils.asList("&7Iniciado : &a{date}"),
			"zh_CN", Utils.asList("&7已开始 : &a{date}"),
			"es_ES", Utils.asList("&7Comenzó : &a{date}")
			);

	public static final Text MISC_QUESTCREATOR_QUESTDETAIL_STARTEDADMIN = new Text(
			"MISC_QUESTCREATOR_QUESTDETAIL_STARTEDADMIN", file,
			"en_US", "&7Started : &a{date} &7(&a{reason}&7)",
			"fr_FR", "&7Démarré : &a{date} &7(&a{reason}&7)",
			"it_IT", Utils.asList("&7Iniziata : &a{date} &7(&a{reason}&7)"),
			"pt_BR", Utils.asList("&7Iniciado : &a{date} &7(&a{reason}&7)"),
			"zh_CN", Utils.asList("&7已开始 : &a{date} &7(&a{reason}&7)"),
			"es_ES", Utils.asList("&7Iniciado : &a{date} &7(&a{reason}&7)")
			);

	public static final Text MISC_QUESTCREATOR_QUESTDETAIL_LASTACTION = new Text(
			"MISC_QUESTCREATOR_QUESTDETAIL_LASTACTION", file,
			"en_US", "&7Last action : &a{date}",
			"fr_FR", "&7Dernière action : &a{date}",
			"it_IT", Utils.asList("&7Ultima azione : &a{date}"),
			"pt_BR", Utils.asList("&7Última ação : &a{date}"),
			"zh_CN", Utils.asList("&7最后行动 : &a{date}"),
			"es_ES", Utils.asList("&7Última acción : &a{date}")
			);

	public static final Text MISC_QUESTCREATOR_QUESTDETAIL_LEADER = new Text(
			"MISC_QUESTCREATOR_QUESTDETAIL_LEADER", file,
			"en_US", "&7Leader : &a{leader}",
			"fr_FR", "&7Meneur : &a{leader}",
			"it_IT", Utils.asList("&7Leader : &a{leader}"),
			"pt_BR", Utils.asList("&7Líder : &a{leader}"),
			"zh_CN", Utils.asList("&7队长 : &a{leader}"),
			"es_ES", Utils.asList("&7Líder : &a{leader}")
			);

	public static final Text MISC_QUESTCREATOR_QUESTDETAIL_PLAYERS = new Text(
			"MISC_QUESTCREATOR_QUESTDETAIL_PLAYERS", file,
			"en_US", "&7Players : &a{players}",
			"fr_FR", "&7Joueurs : &a{players}",
			"it_IT", Utils.asList("&7Giocatori : &a{players}"),
			"pt_BR", Utils.asList("&7Jogadores : &a{players}"),
			"zh_CN", Utils.asList("&7玩家 : &a{players}"),
			"es_ES", Utils.asList("&7Jugadores : &a{players}")
			);

	public static final Text MISC_QUESTCREATOR_QUESTDETAIL_FOLLOWEDPATH = new Text(
			"MISC_QUESTCREATOR_QUESTDETAIL_FOLLOWEDPATH", file,
			"en_US", "&7Followed path : &a{followed_path}",
			"fr_FR", "&7Chemin suivi : &a{followed_path}",
			"it_IT", Utils.asList("&7Followed path : &a{followed_path}"),
			"pt_BR", Utils.asList("&7Caminho seguido : &a{followed_path}"),
			"zh_CN", Utils.asList("&7跟随路径 : &a{followed_path}"),
			"es_ES", Utils.asList("&7Siguiendo el camino : &a{followed_path}")
			);

	public static final Text MISC_QUESTCREATOR_QUESTDETAIL_BRANCHNAME = new Text(
			"MISC_QUESTCREATOR_QUESTDETAIL_BRANCHNAME", file,
			"en_US", "&a&l{branch_name}",
			"pt_BR", Utils.asList("&a&l{branch_name}"),
			"es_ES", Utils.asList("&a&l{branch_name}")
			);

	public static final Text MISC_QUESTCREATOR_QUESTDETAIL_BRANCHNAMESECRET = new Text(
			"MISC_QUESTCREATOR_QUESTDETAIL_BRANCHNAMESECRET", file,
			"en_US", "&a&l???",
			"pt_BR", Utils.asList("&a&l???"),
			"es_ES", Utils.asList("&a&l???")
			);

	public static final Text MISC_QUESTCREATOR_QUESTDETAIL_OBJECTSECRET = new Text(
			"MISC_QUESTCREATOR_QUESTDETAILOBJECTSECRET", file,
			"en_US", "&7&l..."
			);

	public static final Text MISC_QUESTCREATOR_QUESTDETAILFOOTER = new Text(
			"MISC_QUESTCREATOR_QUESTDETAILFOOTER", file,
			"en_US", "&2&l",
			"pt_BR", Utils.asList("&2&l"),
			"es_ES", Utils.asList("&2&l")
			);

	public static final Text MISC_QUESTCREATOR_STOPQUESTGUINAME = new Text(
			"MISC_QUESTCREATOR_STOPQUESTGUINAME", file,
			"en_US", "Stop quest",
			"fr_FR", "Arrêter quête",
			"es_ES", Utils.asList("Parar misión   ")
			);

	// regular
	public static final Text MISC_QUESTCREATOR_QUESTDETAIL_OBJECT = new Text(
			"MISC_QUESTCREATOR_QUESTDETAIL_OBJECT", file,
			"en_US", "&a> &7{objective_detail_name} &7(&a{objective_detail_progress}&7/&a{objective_detail_goal}&7 - &a{objective_detail_percentage}%&7)",
			"pt_BR", Utils.asList("&a> &7{objective_detail_name} &7(&a{objective_detail_progress}&7/&a{objective_detail_goal}&7"),
			"es_ES", Utils.asList("&a> &7{objective_detail_name} &7(&a{objective_detail_progress}&7/&a{objective_detail_goal}&7")
			);

	public static final Text MISC_QUESTCREATOR_QUESTDETAIL_OBJECTDISTANCE = new Text(
			"MISC_QUESTCREATOR_QUESTDETAIL_OBJECTDISTANCE", file,
			"en_US", Utils.asList("&a- &7{objective_detail_name} &7(&7distance : &a{objective_detail_progress}&7)"),
			"pt_BR", Utils.asList("&a- &7{objective_detail_name} &7(&7distance : &a{objective_detail_progress}&7)"),
			"zh_CN", Utils.asList("&a- &7{objective_detail_name} &7(&7距离 : &a{objective_detail_progress}&7)"),
			"es_ES", Utils.asList("&a- &7{objective_detail_name} &7(&7distancia : &a{objective_detail_progress}&7)")
			);

	// scoreboard
	public static final Text MISC_QUESTCREATOR_QUESTDETAIL_OBJECTSCOREBOARD = new Text(
			"MISC_QUESTCREATOR_QUESTDETAIL_OBJECTSCOREBOARD", file,
			"en_US", "&a> &7{objective_detail_name} &7(&a{objective_detail_progress}&7/&a{objective_detail_goal}&7)",
			"pt_BR", Utils.asList("&a> &7{objective_detail_name} &7(&a{objective_detail_progress}&7/&a{objective_detail_goal}&7)"),
			"es_ES", Utils.asList("&a> &7{objective_detail_name} &7(&a{objective_detail_progress}&7/&a{objective_detail_goal}&7)")
			);

	public static final Text MISC_QUESTCREATOR_QUESTDETAIL_OBJECTDISTANCESCOREBOARD = new Text(
			"MISC_QUESTCREATOR_QUESTDETAIL_OBJECTDISTANCESCOREBOARD", file,
			"en_US", "&a- &7{objective_detail_name} &7(&7dist. &a{objective_detail_progress}m&7)",
			"pt_BR", Utils.asList("&a- &7{objective_detail_name} &7(&7dist. &a{objective_detail_progress}m&7)"),
			"es_ES", Utils.asList("&a- &7{objective_detail_name} &7(&7dist. &a{objective_detail_progress}m&7)")
			);

	// actionbar
	public static final Text MISC_QUESTCREATOR_QUESTDETAIL_OBJECTACTIONBAR = new Text(
			"MISC_QUESTCREATOR_QUESTDETAIL_OBJECTACTIONBAR", file,
			"en_US", "&a{objective_detail_name} &7(&a{objective_detail_progress}&7/&a{objective_detail_goal}&7 - &a{objective_detail_percentage}%&7)",
			"pt_BR", Utils.asList("&a{objective_detail_name} &7(&a{objective_detail_progress}&7/&a{objective_detail_goal}&7"),
			"es_ES", Utils.asList("&a{objective_detail_name} &7(&a{objective_detail_progress}&7/&a{objective_detail_goal}&7")
			);

	public static final Text MISC_QUESTCREATOR_QUESTDETAIL_OBJECTDISTANCEACTIONBAR = new Text(
			"MISC_QUESTCREATOR_QUESTDETAIL_OBJECTDISTANCEACTIONBAR", file,
			"en_US", Utils.asList("&a{objective_detail_name} &7(distance : &a{objective_detail_progress}m&7)"),
			"fr_FR", Utils.asList("&a{objective_detail_name} &7(distance : &a{objective_detail_progress}m&7)"),
			"it_IT", Utils.asList("&a{objective_detail_name} &7(distance : &a{objective_detail_progress}m&7)"),
			"pt_BR", Utils.asList("&a{objective_detail_name} &7(distance : &a{objective_detail_progress}m&7)"),
			"zh_CN", Utils.asList("&a{objective_detail_name} &7(距离 : &a{objective_detail_progress}m&7)"),
			"es_ES", Utils.asList("&a{objective_detail_name} &7(distancia : &a{objective_detail_progress}m&7)")
			);

	public static final Text MISC_QUESTCREATOR_QUESTDETAIL_OBJECTACTIONBARSECRET = new Text(
			"MISC_QUESTCREATOR_QUESTDETAIL_OBJECTACTIONBARSECRET", file,
			"en_US", "&a&l...",
			"pt_BR", Utils.asList("&a&l..."),
			"es_ES", Utils.asList("&a&l...")
			);

	// bossbar
	public static final Text MISC_QUESTCREATOR_QUESTDETAIL_OBJECTBOSSBAR = new Text(
			"MISC_QUESTCREATOR_QUESTDETAIL_OBJECTBOSSBAR", file,
			"en_US", "&a{objective_detail_name} &7(&a{objective_detail_progress}&7/&a{objective_detail_goal}&7 - &a{objective_detail_percentage}%&7)",
			"pt_BR", Utils.asList("&a{objective_detail_name} &7(&a{objective_detail_progress}&7/&a{objective_detail_goal}&7"),
			"es_ES", Utils.asList("&a{objective_detail_name} &7(&a{objective_detail_progress}&7/&a{objective_detail_goal}&7")
			);

	public static final Text MISC_QUESTCREATOR_QUESTDETAIL_OBJECTDISTANCEBOSSBAR = new Text(
			"MISC_QUESTCREATOR_QUESTDETAIL_OBJECTDISTANCEBOSSBAR", file,
			"en_US", Utils.asList("&a{objective_detail_name} &7(distance : &a{objective_detail_progress}m&7)"),
			"fr_FR", Utils.asList("&a{objective_detail_name} &7(distance : &a{objective_detail_progress}m&7)"),
			"it_IT", Utils.asList("&a{objective_detail_name} &7(distance : &a{objective_detail_progress}m&7)"),
			"pt_BR", Utils.asList("&a{objective_detail_name} &7(distance : &a{objective_detail_progress}m&7)"),
			"zh_CN", Utils.asList("&a{objective_detail_name} &7(距离 : &a{objective_detail_progress}m&7)"),
			"es_ES", Utils.asList("&a{objective_detail_name} &7(distancia : &a{objective_detail_progress}m&7)")
			);

	public static final Text MISC_QUESTCREATOR_QUESTDETAIL_OBJECTBOSSBARSECRET = new Text(
			"MISC_QUESTCREATOR_QUESTDETAIL_OBJECTBOSSBARSECRET", file,
			"en_US", "&a&l...",
			"pt_BR", Utils.asList("&a&l..."),
			"es_ES", Utils.asList("&a&l...")
			);

	// ----------------------------------------------------------------------
	// Misc texts
	// ----------------------------------------------------------------------

	public static final Text MISC_QUESTCREATOR_COOPQUESTDESC = new Text(
			"MISC_QUESTCREATOR_COOPQUESTDESC", file,
			"en_US", Utils.asList("", "&6Coop quest (leader : &e{leader}&6)"),
			"fr_FR", Utils.asList("", "&6Quête en coopération (leader : &e{leader}&6)"),
			"es_ES", Utils.asList("", "&6Misión cooperativa (líder : &e{leader}&6)")
			);

	public static final Text MISC_QUESTCREATOR_JOINCLICKCHAT = new Text(
			"MISC_QUESTCREATOR_JOINCLICKCHAT", file,
			"en_US", "&b&l [join]",
			"fr_FR", "&b&l [rejoindre]",
			"es_ES", Utils.asList("&b&l [Unirse]")
			);

	public static final Text MISC_QUESTCREATOR_JOURNALITEM = new Text(
			"MISC_QUESTCREATOR_JOURNALITEM", file,
			"en_US", "&6&lQuest Journal",
			"fr_FR", "&6&lJournal de Quêtes",
			"it_IT", Utils.asList("&6&lLibro delle quest"),
			"pt_BR", Utils.asList("&6&lDiário de missões"),
			"zh_CN", Utils.asList("&6&l任务日志"),
			"es_ES", Utils.asList("&6&lDiario de Misiones")
			);

	public static final Text MISC_QUESTCREATOR_JOURNALITEMLORE = new Text(
			"MISC_QUESTCREATOR_JOURNALITEMLORE", file,
			"en_US", Utils.asList("&7&oThis journal will follow you", "&7&othrough your adventures."),
			"fr_FR", Utils.asList("&7&oCe journal vous suivra tout", "&7&oau long de vos adventures."),
			"it_IT", Utils.asList("&7&oQuesto diario ti seguirà", "&7&oattraverso le tue avventure."),
			"pt_BR", Utils.asList("&7&oEste diário irá segui-lo", "&7&oatravés de suas aventuras."),
			"zh_CN", Utils.asList("&7&o这本日志将", "&7&o跟随着你走过你的冒险旅程."),
			"es_ES", Utils.asList("&7&o Este diario lo seguirá", "&7&oa través de sus aventuras")
			);

	public static final Text MISC_QUESTCREATOR_SOUNDDESCRIBE = new Text(
			"MISC_QUESTCREATOR_SOUNDDESCRIBE", file,
			"en_US", "{sound}, volume {volume}, pitch {pitch}",
			"fr_FR", "{sound}, volume {volume}, déformation {pitch}",
			"it_IT", Utils.asList("{sound}, volume {volume}, intonazione {pitch}"),
			"pt_BR", Utils.asList("{sound}, volume {volume}, pitch {pitch}"),
			"zh_CN", Utils.asList("{sound}, 音量: {volume}, 音高: {pitch}"),
			"es_ES", Utils.asList("{sound}, volumen {volume}, tono {pitch}")
			);

	public static final Text MISC_QUESTCREATOR_CONDITIONCOUNT = new Text(
			"MISC_QUESTCREATOR_CONDITIONCOUNT", file,
			"en_US", "{count} condition{plural}",
			"fr_FR", "{count} condition{plural}",
			"it_IT", Utils.asList("{count} condition{plural}"),
			"pt_BR", Utils.asList("{count} condition{plural}"),
			"zh_CN", Utils.asList("{count} 条件{plural}"),
			"es_ES", Utils.asList("{count} condición{plural}")
			);

	public static final Text MISC_QUESTCREATOR_INFINITE = new Text(
			"MISC_QUESTCREATOR_INFINITE", file,
			"en_US", "infinite",
			"fr_FR", "infini",
			"it_IT", Utils.asList("infinito"),
			"pt_BR", Utils.asList("infinita"),
			"zh_CN", Utils.asList("无限"),
			"es_ES", Utils.asList("infinito")
			);

	public static final Text MISC_QUESTCREATOR_ITEMCOUNT = new Text(
			"MISC_QUESTCREATOR_ITEMCOUNT", file,
			"en_US", "{count} item{plural}",
			"fr_FR", "{count} item{plural}",
			"it_IT", Utils.asList("{count} item{plural}"),
			"pt_BR", Utils.asList("{count} item{plural}"),
			"zh_CN", Utils.asList("{count}物品{plural}"),
			"es_ES", Utils.asList("{count} item{plural}")
			);

	public static final Text MISC_QUESTCREATOR_EFFECTCOUNT = new Text(
			"MISC_QUESTCREATOR_EFFECTCOUNT", file,
			"en_US", "{count} effect{plural}",
			"fr_FR", "{count} effet{plural}",
			"it_IT", Utils.asList("{count} effetto{plural}"),
			"pt_BR", Utils.asList("{count} efeito{plural}"),
			"zh_CN", Utils.asList("{count} 效果{plural}"),
			"es_ES", Utils.asList("{count} efecto{plural}")
			);

	public static final Text MISC_QUESTCREATOR_DYNMAPMARKERNAME = new Text(
			"MISC_QUESTCREATOR_DYNMAPMARKERNAME", file,
			"en_US", "Quests",
			"fr_FR", "Quests",
			"it_IT", Utils.asList("Quests"),
			"pt_BR", Utils.asList("Missões"),
			"zh_CN", Utils.asList("任务"),
			"es_ES", Utils.asList("Misiones")
			);

	public static final Text MISC_QUESTCREATOR_DYNMAPMARKERQUESTNAME = new Text(
			"MISC_QUESTCREATOR_DYNMAPMARKERQUESTNAME", file,
			"en_US", "<span style=\"font-weight: 650;color: #FF8C00;\">Quest : {name}</span>",
			"es_ES", Utils.asList("<span style=\"font-weight: 650;color: #FF8C00;\">Misión : {name}</span>")
			);

	public static final Text MISC_QUESTCREATOR_SCOREBOARDNAME = new Text(
			"MISC_QUESTCREATOR_SCOREBOARDNAME", file,
			"en_US", "§6Quest : §e{quest}",
			"fr_FR", "§6Quête : §e{quest}",
			"it_IT", Utils.asList("&6Quest : &e{quest}"),
			"pt_BR", Utils.asList("&6Missão : &e{quest}"),
			"zh_CN", Utils.asList("&6任务 : &e{quest}"),
			"es_ES", Utils.asList("&6Misión : &e{quest}")
			);

	public static final Text MISC_QUESTCREATOR_SCOREBOARDBODY = new Text(
			"MISC_QUESTCREATOR_SCOREBOARDBODY", file,
			"en_US", Utils.asList("", "{detailed_progression}"),
			"es_ES", Utils.asList("", "{detailed_progression}")
			);

	// ----------------------------------------------------------------------
	// GUI texts
	// ----------------------------------------------------------------------

	public static final Text GUI_QUESTCREATOR_CONFIRMSTARTQUESTNAME = new Text(
			"GUI_QUESTCREATOR_CONFIRMSTARTQUESTNAME", file,
			"en_US", "&aStart quest {quest}",
			"fr_FR", "&aDémarrer la quête {quest}",
			"es_ES", Utils.asList("&aComenzar misión")
			);

	public static final Text GUI_QUESTCREATOR_SELECTQUESTNAME = new Text(
			"GUI_QUESTCREATOR_SELECTQUESTNAME", file,
			"en_US", "Select a quest",
			"fr_FR", "Sélectionnez une quête",
			"pt_BR", Utils.asList("Selecionar a missão"),
			"es_ES", Utils.asList("Seleccione una misión")
			);

	public static final Text GUI_QUESTCREATOR_MODELSELECTNAME = new Text(
			"GUI_QUESTCREATOR_MODELSELECTNAME", file,
			"en_US", "Select a quest model",
			"fr_FR", "Sélectionnez une quête",
			"it_IT", Utils.asList("Seleziona una quest modello"),
			"pt_BR", Utils.asList("Selecionar o modelo de missão"),
			"zh_CN", Utils.asList("选择一个任务模型"),
			"es_ES", Utils.asList("Seleccione un modelo de misión")
			);

	public static final Text GUI_QUESTCREATOR_STOPSELECTNAME = new Text(
			"GUI_QUESTCREATOR_STOPSELECTNAME", file,
			"en_US", "Select a quest to stop for {player}",
			"fr_FR", "Sélectionnez une quête à arrêter pour {player}",
			"it_IT", Utils.asList("Seleziona una quest da bloccare per {player}"),
			"pt_BR", Utils.asList("Selecione uma missão para parar de um {player}"),
			"zh_CN", Utils.asList("选择终止的{player}的任务"),
			"es_ES", Utils.asList("Seleccione la misión a frenar de un {player}")
			);

	public static final Text GUI_QUESTCREATOR_SETSELECTNAME = new Text(
			"GUI_QUESTCREATOR_SETSELECTNAME", file,
			"en_US", "Select a quest to set for {player}",
			"fr_FR", "Sélectionnez une quête à définir pour {player}",
			"pt_BR", Utils.asList("Selecione uma missão para definir {player}"),
			"es_ES", Utils.asList("Seleccione una misión para definir {player}")
			);

	public static final Text GUI_QUESTCREATOR_RESETSELECTNAME = new Text(
			"GUI_QUESTCREATOR_RESETSELECTNAME", file,
			"en_US", "Select a quest to reset for {player}",
			"fr_FR", "Sélectionnez une quête à réinitialiser pour {player}",
			"it_IT", Utils.asList("Seleziona una quest da resettare per {player}"),
			"pt_BR", Utils.asList("Selecione uma missão para redefinir{player}"),
			"zh_CN", Utils.asList("选择重置{player}的任务"),
			"es_ES", Utils.asList("Seleccione una misión para reiniciar para {player}")
			);

	public static final Text GUI_QUESTCREATOR_SKIPSELECTNAME = new Text(
			"GUI_QUESTCREATOR_SKIPSELECTNAME", file,
			"en_US", "Select a quest to skip for {player}",
			"fr_FR", "Sélectionnez une quête à passer pour {player}",
			"it_IT", Utils.asList("Seleziona una quest da far passare a {player}"),
			"pt_BR", Utils.asList("Selecione uma missão para pular para {player}"),
			"zh_CN", Utils.asList("选择跳过{player}的任务"),
			"es_ES", Utils.asList("Seleccione una misión para saltearla para {player}")
			);

	public static final Text GUI_QUESTCREATOR_EDITORACTIVEQUESTSNAME = new Text(
			"GUI_QUESTCREATOR_EDITORACTIVEQUESTSNAME", file,
			"en_US", "Active quests",
			"fr_FR", "Quêtes actives",
			"it_IT", Utils.asList("Attiva quest"),
			"pt_BR", Utils.asList("Missões ativadas"),
			"zh_CN", Utils.asList("进行中的任务"),
			"es_ES", Utils.asList("Misiones activas")
			);

	public static final Text GUI_QUESTCREATOR_CONFIRMITEMCONFIRM = new Text(
			"GUI_QUESTCREATOR_CONFIRMITEMCONFIRM", file,
			"en_US", "&cConfirm",
			"fr_FR", "&cConfirmer",
			"it_IT", Utils.asList("&cConferma"),
			"pt_BR", Utils.asList("&cConfirmar"),
			"zh_CN", Utils.asList("&c确认"),
			"es_ES", Utils.asList("&cConfirmar")
			);

	public static final Text GUI_QUESTCREATOR_CONFIRMITEMCONFIRMLORE = new Text(
			"GUI_QUESTCREATOR_CONFIRMITEMCONFIRMLORE", file,
			"en_US", Utils.asList("&7Click here to &c{action}"),
			"fr_FR", Utils.asList("&7Cliquez ici pour &c{action}"),
			"it_IT", Utils.asList("&7Clicca qui per &c{action}"),
			"pt_BR", Utils.asList("&7Clique aqui para &c{action}"),
			"zh_CN", Utils.asList("&7点击这里来&c{action}"),
			"es_ES", Utils.asList("&7Haga click para &c{action}")
			);

	// editor : control items
	public static final Text GUI_QUESTCREATOR_EDITORQUESTS = new Text(
			"GUI_QUESTCREATOR_EDITORQUESTS", file,
			"en_US", "&6Quest models",
			"fr_FR", "&6Modèles de quête",
			"it_IT", Utils.asList("&6Modello della quest"),
			"pt_BR", Utils.asList("&6Modelo de missões"),
			"zh_CN", Utils.asList("&6任务模型"),
			"es_ES", Utils.asList("&6Modelos de misiones")
			);

	public static final Text GUI_QUESTCREATOR_EDITORQUESTSLORE = new Text(
			"GUI_QUESTCREATOR_EDITORQUESTSLORE", file,
			"en_US", Utils.asList("&7Create new quest models and start", "&7 creating your adventures"),
			"fr_FR", Utils.asList("&7Créer de nouveaux modèles de quête", "&7 et commencez à créer vos aventures"),
			"it_IT", Utils.asList("&7Crea nuovi modelli delle quest", "&7 e inizia a creare le tue avventure"),
			"pt_BR", Utils.asList("&7Crie novos modelos de missões e comece", "&7a criar suas aventuras"),
			"zh_CN", Utils.asList("&7创建新的任务模型并", "&7创建你的冒险旅程"),
			"es_ES", Utils.asList("&7Crear nuevos modelos de misión y comience", "&7 a crear sus aventuras")
			);

	public static final Text GUI_QUESTCREATOR_EDITORGLOBALVARIABLES = new Text(
			"GUI_QUESTCREATOR_EDITORGLOBALVARIABLES", file,
			"en_US", "&6Global variables",
			"fr_FR", "&6Variables globales",
			"it_IT", Utils.asList("&6Variabili globali"),
			"pt_BR", Utils.asList("&6Variáveis globais"),
			"zh_CN", Utils.asList("&6全局变量"),
			"es_ES", Utils.asList("&6Variables globales")
			);

	public static final Text GUI_QUESTCREATOR_EDITORGLOBALVARIABLESLORE = new Text(
			"GUI_QUESTCREATOR_EDITORGLOBALVARIABLESLORE", file,
			"en_US", Utils.asList("&7Create and edit the global variables"),
			"fr_FR", Utils.asList("&7Créez et éditez les variables globales"),
			"it_IT", Utils.asList("&7Crea e modifica le variabili globali"),
			"pt_BR", Utils.asList("&7Crie e edite as variáveis globais"),
			"zh_CN", Utils.asList("&7创建和编辑全局变量"),
			"es_ES", Utils.asList("&7Cree y edite las variables globales")
			);

	public static final Text GUI_QUESTCREATOR_EDITORCONDITIONS = new Text(
			"GUI_QUESTCREATOR_EDITORCONDITIONS", file,
			"en_US", "&6Conditions",
			"es_ES", Utils.asList("&6Condiciones")
			);

	public static final Text GUI_QUESTCREATOR_EDITORCONDITIONSLORE = new Text(
			"GUI_QUESTCREATOR_EDITORCONDITIONSLORE", file,
			"en_US", Utils.asList("&7Create and edit the global conditions"),
			"fr_FR", Utils.asList("&7Créez et éditez les conditions globales"),
			"es_ES", Utils.asList("&7Cree y edite las condiciones globales")
			);

	public static final Text GUI_QUESTCREATOR_EDITORREGISTRATION = new Text(
			"GUI_QUESTCREATOR_EDITORREGISTRATION", file,
			"en_US", "&6Registration and activators",
			"fr_FR", "&6Enregistrement et activateurs",
			"pt_BR", Utils.asList("&6Registro e ativadores"),
			"zh_CN", Utils.asList("&6注册和激活器。"),
			"es_ES", Utils.asList("&6Registros y activadores")
			);

	public static final Text GUI_QUESTCREATOR_EDITORREGISTRATIONLORE = new Text(
			"GUI_QUESTCREATOR_EDITORREGISTRATIONLORE", file,
			"en_US", Utils.asList("&7Register your quest models and define under", "&7 which conditions they can be started"),
			"fr_FR", Utils.asList("&7Enregistrez vos modèles de quête et définissez", "&7 sous quelles conditions elles peuvent démarrer"),
			"pt_BR", Utils.asList("&7Registre seus modelos de missão e defina sob", "&7quais condições eles podem ser iniciados."),
			"zh_CN", Utils.asList("&7注册你的任务模型", "&7并且指定任务应该在什么条件下开始"),
			"es_ES", Utils.asList("&7Registre sus modelos de misión y defina", "&7 bajo que condiciones pueden ser empezadas")
			);

	public static final Text GUI_QUESTCREATOR_EDITORREGISTRATION_MODELS = new Text(
			"GUI_QUESTCREATOR_EDITORREGISTRATION_MODELS", file,
			"en_US", "&6Register models",
			"fr_FR", "&6Enregistrement des modèles",
			"pt_BR", Utils.asList("&6Registre modelos."),
			"zh_CN", Utils.asList("&6注册模型"),
			"es_ES", Utils.asList("&6Registre modelos")
			);

	public static final Text GUI_QUESTCREATOR_EDITORREGISTRATION_MODELSLORE = new Text(
			"GUI_QUESTCREATOR_EDITORREGISTRATION_MODELSLORE", file,
			"en_US", Utils.asList("&7Register your quest models"),
			"fr_FR", Utils.asList("&7Enregistrez vos modèles de quête"),
			"pt_BR", Utils.asList("&7Registre seus modelos de missões."),
			"zh_CN", Utils.asList("&7注册你的任务模型"),
			"es_ES", Utils.asList("&7Registre sus modelos de misión")
			);

	public static final Text GUI_QUESTCREATOR_EDITORREGISTRATION_ACTIVATORS = new Text(
			"GUI_QUESTCREATOR_EDITORREGISTRATION_ACTIVATORS", file,
			"en_US", "&6Quest activators",
			"fr_FR", "&6Activateurs de quête",
			"pt_BR", Utils.asList("&6Ativadores de missões."),
			"zh_CN", Utils.asList("&6任务激活器"),
			"es_ES", Utils.asList("&6Activadores de misión")
			);

	public static final Text GUI_QUESTCREATOR_EDITORREGISTRATION_ACTIVATORSLORE = new Text(
			"GUI_QUESTCREATOR_EDITORREGISTRATION_ACTIVATORSLORE", file,
			"en_US", Utils.asList("&7Create activators for your quests"),
			"fr_FR", Utils.asList("&7Créez des activateurs pour vos quêtes"),
			"pt_BR", Utils.asList("&7Crie ativadores para suas missões."),
			"zh_CN", Utils.asList("&7为你的任务创建激活器"),
			"es_ES", Utils.asList("&7Cree activadores para sus misiones")
			);

	public static final Text GUI_QUESTCREATOR_EDITORREGISTRATION_GROUPS = new Text(
			"GUI_QUESTCREATOR_EDITORREGISTRATION_GROUPS", file,
			"en_US", "&6Quest groups",
			"fr_FR", "&6Groupes de quête",
			"pt_BR", Utils.asList("&6Grupos de busca"),
			"zh_CN", Utils.asList("&6任务组"),
			"es_ES", Utils.asList("&6Grupos de misiones")
			);

	public static final Text GUI_QUESTCREATOR_EDITORREGISTRATION_GROUPSLORE = new Text(
			"GUI_QUESTCREATOR_EDITORREGISTRATION_GROUPSLORE", file,
			"en_US", Utils.asList("&7Group your quests"),
			"fr_FR", Utils.asList("&7Groupez vos quêtes"),
			"pt_BR", Utils.asList("&7Agrupe suas missões"),
			"zh_CN", Utils.asList("&7为你的任务指定组。"),
			"es_ES", Utils.asList("&7Agrupe sus misiones")
			);

	public static final Text GUI_QUESTCREATOR_EDITORQUESTPOOLS = new Text(
			"GUI_QUESTCREATOR_EDITORQUESTPOOLS", file,
			"en_US", "&6Quest pools",
			"fr_FR", "&6Pools de quêtes",
			"pt_BR", Utils.asList("&6Pools de busca"),
			"zh_CN", Utils.asList("&6任务池"),
			"es_ES", Utils.asList("&6Grupos de misiones")
			);

	public static final Text GUI_QUESTCREATOR_EDITORQUESTPOOLSLORE = new Text(
			"GUI_QUESTCREATOR_EDITORQUESTPOOLSLORE", file,
			"en_US", Utils.asList("&7Create daily/weekly/monthly actions", "&7 for your quests"),
			"fr_FR", Utils.asList("&7Créer des actions journalières/hebdomadaires", "&7 /mensuelles pour vos quêtes"),
			"pt_BR", Utils.asList("&7Crie ações diárias/semanais/mensais", "&7para suas missões"),
			"zh_CN", Utils.asList("&7为你的任务", "&7创建日/周/月常动作"),
			"es_ES", Utils.asList("&7Cree acciones diarias/semanales/mensuales", "&7 para sus misiones")
			);

	public static final Text GUI_QUESTCREATOR_EDITORGUIS = new Text(
			"GUI_QUESTCREATOR_EDITORGUIS", file,
			"en_US", "&6GUI menus",
			"fr_FR", "&6Menus GUI",
			"pt_BR", Utils.asList("&6GUI menus"),
			"zh_CN", Utils.asList("&6图形菜单"),
			"es_ES", Utils.asList("&6Menús GUI")
			);

	public static final Text GUI_QUESTCREATOR_EDITORGUISLORE = new Text(
			"GUI_QUESTCREATOR_EDITORGUISLORE", file,
			"en_US", Utils.asList("&7Customize GUI menus"),
			"fr_FR", Utils.asList("&7Personnalisez les menus GUI"),
			"pt_BR", Utils.asList("&7Customize GUI menus"),
			"zh_CN", Utils.asList("&7自定义图形菜单"),
			"es_ES", Utils.asList("&7Personalice sus menús GUI")
			);

	// editor : generic settings
	public static final Text GUI_QUESTCREATOR_EDITOR_GENERIC_SETTINGLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_GENERIC_SETTINGLORE", file,
			"en_US", "&6Setting (if applicable)",
			"fr_FR", "&6Paramètre (si applicable)",
			"pt_BR", Utils.asList("&6Configuração (se aplicável)"),
			"zh_CN", Utils.asList("&6设置(如果可用)"),
			"es_ES", Utils.asList("&6Parámetro (si es aplicable)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_GENERIC_OPERATIONLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_GENERIC_OPERATIONLORE", file,
			"en_US", Utils.asList("&7Operation to perform/check"),
			"fr_FR", Utils.asList("&7Opération à effectuer/vérifier"),
			"it_IT", Utils.asList("&7Operazione da effettuale/verificare"),
			"pt_BR", Utils.asList("&7Operação para executar / verificark"),
			"zh_CN", Utils.asList("&7执行/检测的操作"),
			"es_ES", Utils.asList("&7Operación para realizar/corroborar")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_GENERIC_ACTIONLEADERONLYLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_GENERIC_ACTIONLEADERONLYLORE", file,
			"en_US", Utils.asList("&7Should the action be performed only for", "&7 the quest leader"),
			"fr_FR", Utils.asList("&7Est-ce que l'action doit être exécutée", "&7 uniquement pour le leader de la quête"),
			"it_IT", Utils.asList("&7L'azione può essere eseguita solo dal", "&7 leader delle quest"),
			"pt_BR", Utils.asList("&7A ação deve ser executada apenas para", "&7o líder da missão"),
			"zh_CN", Utils.asList("&7任务是否由", "&7队长执行"),
			"es_ES", Utils.asList("&7Debería ser la acción solo para", "&7 el líder de la misión")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_GENERIC_TYPELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_GENERIC_TYPELORE", file,
			"en_US", Utils.asList("&7Type of action"),
			"fr_FR", Utils.asList("&7Type d'action"),
			"it_IT", Utils.asList("&7Tipo di azione"),
			"pt_BR", Utils.asList("&7Tipo de ação"),
			"zh_CN", Utils.asList("&7行为类型"),
			"es_ES", Utils.asList("&7Tipo de acción")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_GENERIC_EFFECTLISTLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_GENERIC_EFFECTLISTLORE", file,
			"en_US", Utils.asList("&7Effects settings"),
			"fr_FR", Utils.asList("&7Paramètres d'effets"),
			"it_IT", Utils.asList("&7Parametri degli effetti"),
			"pt_BR", Utils.asList("&7Configurações de efeitos"),
			"zh_CN", Utils.asList("&7效果设置"),
			"es_ES", Utils.asList("&7Parámetros de los efectos")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_GENERIC_ITEMLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_GENERIC_ITEMLORE", file,
			"en_US", Utils.asList("&7Item settings"),
			"fr_FR", Utils.asList("&7Paramètres d'item"),
			"it_IT", Utils.asList("&7Parametri degli oggetti"),
			"pt_BR", Utils.asList("&7Configurações de itens"),
			"zh_CN", Utils.asList("&7物品设置"),
			"es_ES", Utils.asList("&7Parámetros de los items")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_GENERIC_ITEMSLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_GENERIC_ITEMLORE", file,
			"en_US", Utils.asList("&7Items settings"),
			"fr_FR", Utils.asList("&7Paramètres d'items")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_GENERIC_MOBLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_GENERIC_MOBLORE", file,
			"en_US", Utils.asList("&7Mob settings"),
			"fr_FR", Utils.asList("&7Paramètres de mob"),
			"it_IT", Utils.asList("&7Parametri dei mob"),
			"pt_BR", Utils.asList("&7Configurações de mob"),
			"zh_CN", Utils.asList("&7怪物设置"),
			"es_ES", Utils.asList("&7Parámetros del mob")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_GENERIC_BLOCKLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_GENERIC_BLOCKLORE", file,
			"en_US", Utils.asList("&7Block settings"),
			"fr_FR", Utils.asList("&7Paramètres de bloc"),
			"it_IT", Utils.asList("&7Parametri dei blocchi"),
			"pt_BR", Utils.asList("&7Configurações de blocos"),
			"zh_CN", Utils.asList("&7方块设置"),
			"es_ES", Utils.asList("&7Parámetros de los bloques")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE", file,
			"en_US", Utils.asList("&7Amount / amount of times the action", "&7 has to be repeated"),
			"fr_FR", Utils.asList("&7Montant / nombre de fois que l'action", "7 doit être répétée"),
			"it_IT", Utils.asList("&7Quantità / quantità di volte che l'azione", "&7 deve essere ripetuta"),
			"pt_BR", Utils.asList("&7Quantas / quantas vezes a ação", "&7tem que ser repetida"),
			"zh_CN", Utils.asList("&7需重复", "&7的行为的次数"),
			"es_ES", Utils.asList("&7Número de veces que la acción", "&7 debe ser repetida")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_GENERIC_ITEMAMOUNTLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_GENERIC_ITEMAMOUNTLORE", file,
			"en_US", Utils.asList("&7Item amount"),
			"fr_FR", Utils.asList("&7Montant de l'itme"),
			"pt_BR", Utils.asList("&7Quantidade do item"),
			"zh_CN", Utils.asList("&7物品数量"),
			"es_ES", Utils.asList("&7Cantidad del Item")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_GENERIC_ITEMSNEEDEDLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_GENERIC_ITEMSNEEDEDLORE", file,
			"en_US", Utils.asList("&7Amount of different items required (in the &6items &7list)"),
			"fr_FR", Utils.asList("&7Nombre d'items différents requis (dans la liste &6items&7)"),
			"es_ES", Utils.asList("&7Cantidad de los diferentes items requeridos (de la &7list de &6items)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_GENERIC_VALUELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_GENERIC_VALUELORE", file,
			"en_US", Utils.asList("&7Value modifier"),
			"fr_FR", Utils.asList("&7Valeur modifiante"),
			"it_IT", Utils.asList("&7Modificatore di valore"),
			"pt_BR", Utils.asList("&7Modificador de valor"),
			"zh_CN", Utils.asList("&7调节器数值"),
			"es_ES", Utils.asList("&7Modificador de valor")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_GENERIC_XPLEVELLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_GENERIC_XPLEVELLORE", file,
			"en_US", Utils.asList("&7Player XP level"),
			"fr_FR", Utils.asList("&7Niveau du joueur"),
			"it_IT", Utils.asList("&7Livello di XP del giocatore"),
			"pt_BR", Utils.asList("&7Nível de XP do jogador"),
			"zh_CN", Utils.asList("&7玩家经验等级"),
			"es_ES", Utils.asList("&7Nivel de XP del jugador")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_GENERIC_PERMISSIONLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_GENERIC_PERMISSIONLORE", file,
			"en_US", Utils.asList("&7Permission"),
			"it_IT", Utils.asList("&7Permessi"),
			"pt_BR", Utils.asList("&7Permissão"),
			"zh_CN", Utils.asList("&7权限"),
			"es_ES", Utils.asList("&7Permisos")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_GENERIC_MODELLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_GENERIC_MODELLORE", file,
			"en_US", Utils.asList("&7Quest model id"),
			"fr_FR", Utils.asList("&7Id du modèle de quête"),
			"it_IT", Utils.asList("&7Id del modello delle quest"),
			"pt_BR", Utils.asList("&7ID do modelo da missão"),
			"zh_CN", Utils.asList("&7任务模型id"),
			"es_ES", Utils.asList("&7Id del modelo de misión")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_GENERIC_BRANCHLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_GENERIC_BRANCHLORE", file,
			"en_US", Utils.asList("&7Quest branch id"),
			"fr_FR", Utils.asList("&7Id de la branche de quête"),
			"it_IT", Utils.asList("&7Id del ramo delle quest"),
			"pt_BR", Utils.asList("&7ID do ramo de missão"),
			"zh_CN", Utils.asList("&7任务分支id"),
			"es_ES", Utils.asList("&7Id de la rama de misión")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_GENERIC_OBJECTLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_GENERIC_OBJECTLORE", file,
			"en_US", Utils.asList("&7Quest object id"),
			"fr_FR", Utils.asList("&7Id de l'objet de quête"),
			"it_IT", Utils.asList("&7Quest object id"),
			"pt_BR", Utils.asList("&7ID do objeto da missão"),
			"zh_CN", Utils.asList("&7任务目标id"),
			"es_ES", Utils.asList("&7Id del objeto de misión")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_GENERIC_QUESTLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_GENERIC_QUESTLORE", file,
			"en_US", Utils.asList("&7Quest model id"),
			"fr_FR", Utils.asList("&7Id du modèle de quête"),
			"it_IT", Utils.asList("&7Id del modello delle quest"),
			"pt_BR", Utils.asList("&7ID do modelo da missão"),
			"zh_CN", Utils.asList("&7任务模型id"),
			"es_ES", Utils.asList("&7Id del modelo de quest")
			);

	// editor : location setting
	public static final Text GUI_QUESTCREATOR_EDITOR_LOCATION_BASELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_LOCATION_BASELORE", file,
			"en_US", Utils.asList("&7Base location, use this to specify", "&7 a block or a single place for example"),
			"fr_FR", Utils.asList("&7Location de base, utilisez ceci pour", "&7 pour spécifier un bloc ou un simple", "&7 endroit par exemple"),
			"it_IT", Utils.asList("&7Posizione di base, utilizzare questo", "&7 per specificare un blocco o un' ", "&7 singolo posto, ad esempio"),
			"pt_BR", Utils.asList("&7Base de localização, use isso para especificar", "&7um bloco ou um único lugar por exemplo"),
			"zh_CN", Utils.asList("&7基础地点, 比如可用这个来", "&7指定一个方块或一个地点"),
			"es_ES", Utils.asList("&7Localización base, use esto para especificar", "&7 un bloque o un único lugar por ejemplo")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_LOCATION_NEARLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_LOCATION_NEARLORE", file,
			"en_US", Utils.asList("&7Near circle radius, combine this with &6base"),
			"fr_FR", Utils.asList("&7Rayon du cerle de proximité, combinez ceci avec &6base"),
			"it_IT", Utils.asList("&7Vicino al raggio del cerchio, combinare questo con &6base"),
			"pt_BR", Utils.asList("&7Próximo ao raio do círculo, combine isso com a &6base"),
			"zh_CN", Utils.asList("&7内圆半径, 与&6base &7结合使用"),
			"es_ES", Utils.asList("&7Círculo de proximidad, combinarlo con &6base")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_LOCATION_AWAYLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_LOCATION_AWAYLORE", file,
			"en_US", Utils.asList("&7Away circle radius, combine this with &6base"),
			"fr_FR", Utils.asList("&7Rayon du cerle d'éloignement, combinez ceci avec &6base"),
			"it_IT", Utils.asList("&7Lontano dal raggio del cerchio, combina questo con &6base"),
			"pt_BR", Utils.asList("&7Raio do círculo afastado, combinar isso com a &6base"),
			"zh_CN", Utils.asList("&7外圆半径 combine this with &6base"),
			"es_ES", Utils.asList("&7Circulo de lejanía, combinelo con &6base")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_LOCATION_BOUNDLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_LOCATION_BOUNDLORE", file,
			"en_US", Utils.asList("&7Bound location, use this to create", "&7 zones, combined with &6base"),
			"fr_FR", Utils.asList("&7Location de limite, utilisez ceci pour", "&7 créer des zones, combiné avec &6base"),
			"it_IT", Utils.asList("&7Posizione rilegata, utilizzare questa", "&7 opzione per creare zone, combinate' ", "&7 con la &6base"),
			"pt_BR", Utils.asList("&7Local vinculado, use isso para criar", "&7zonas, combinadas com a &6base"),
			"zh_CN", Utils.asList("&7绑定地点, 用这个来", "&7创建区域, 与&6base &7结合使用"),
			"es_ES", Utils.asList("&7Localizaciones ligadas, use esto para crear", "&7 zonas, combinadas con &6base")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_LOCATION_WORLDLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_LOCATION_WORLDLORE", file,
			"en_US", Utils.asList("&7An entire world"),
			"fr_FR", Utils.asList("&7Un monde entier"),
			"it_IT", Utils.asList("&7Un mondo intero"),
			"pt_BR", Utils.asList("&7Um mundo inteiro"),
			"zh_CN", Utils.asList("&7整个世界"),
			"es_ES", Utils.asList("&7Un mundo entero")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_LOCATION_WORLDGUARDREGIONLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_LOCATION_WORLDGUARDREGIONLORE", file,
			"en_US", Utils.asList("&7WorldGuard region id, combine this with &6world"),
			"fr_FR", Utils.asList("&7Id de région WorldGuard, combinez ceci avec &6world"),
			"it_IT", Utils.asList("&7Id della region di WorldGuard, combinate con il &6mondo"),
			"pt_BR", Utils.asList("&7WorldGuard id da região, combine isso com &6mundo"),
			"zh_CN", Utils.asList("&7WorldGuard 区域 id, 与&6world &7结合使用"),
			"es_ES", Utils.asList("&7Id de la región de WorldGuard, combine con &6world")
			);

	// editor : player relative location
	public static final Text GUI_QUESTCREATOR_EDITOR_PLAYERRELATIVELOCATION_HORIZONTALANGLELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_PLAYERRELATIVELOCATION_HORIZONTALANGLELORE", file,
			"en_US", Utils.asList("&7Horizontal angle (around player)"),
			"fr_FR", Utils.asList("&7Angle horizontal (autour du joueur)"),
			"it_IT", Utils.asList("&7Angolo orizzontale (Attorno al giocatore)"),
			"pt_BR", Utils.asList("&7Ângulo horizontal (em torno do jogador)"),
			"zh_CN", Utils.asList("&7水平角 (玩家周围)"),
			"es_ES", Utils.asList("&7Ángulo horizontal (alrededor del jugador)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_PLAYERRELATIVELOCATION_VERTICALOFFSETLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_PLAYERRELATIVELOCATION_VERTICALOFFSETLORE", file,
			"en_US", Utils.asList("&7Y axis offset"),
			"fr_FR", Utils.asList("&7Différence verticale sur l'axe Y"),
			"it_IT", Utils.asList("&7Differenza verticale sull'asse Y"),
			"pt_BR", Utils.asList("&7Deslocamento do eixo Y"),
			"zh_CN", Utils.asList("&7Y 轴偏移"),
			"es_ES", Utils.asList("&7Diferencia en el eje Y")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_PLAYERRELATIVELOCATION_DISTANCELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_PLAYERRELATIVELOCATION_DISTANCELORE", file,
			"en_US", Utils.asList("&7Distance (to player)"),
			"fr_FR", Utils.asList("&7Distance (au joueur)"),
			"it_IT", Utils.asList("&7Distanza (dal giocatore)"),
			"pt_BR", Utils.asList("&7Distância (para o jogador)"),
			"zh_CN", Utils.asList("&7距离 (离玩家)"),
			"es_ES", Utils.asList("&7Distancia (al jugador)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_PLAYERRELATIVELOCATION_RANDOMPLAYERLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_PLAYERRELATIVELOCATION_RANDOMPLAYERLORE", file,
			"en_US", Utils.asList("&7Should a random player be selected", "&7 instead of the quest leader"),
			"fr_FR", Utils.asList("&7Est-ce qu'un joueur aléatoire doit", "&7 être sélectionné au lieu du leader", "&7 de la quête"),
			"it_IT", Utils.asList("&7Un giocatore random potrebbe essere", "&7 scelto invece del leader delle quest"),
			"pt_BR", Utils.asList("&7Se um jogador aleatório for selecionado"),
			"zh_CN", Utils.asList("&7是否随机选择玩家", "&7 而不是只选择队长"),
			"es_ES", Utils.asList("&7Debería seleccionarse un jugador al azar", "&7 en vez del líder de la misión")
			);

	// editor : quest pool
	public static final Text GUI_QUESTCREATOR_EDITOR_QUESTPOOL_QUESTFORCESTOPLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_QUESTPOOL_QUESTFORCESTOPLORE", file,
			"en_US", Utils.asList("&7Before the pool starts a processing, should this", "&7 quest be stopped first if active for the player"),
			"fr_FR", Utils.asList("&7Avant que le pool commence son processing, est-ce que", "&7 cette quête doit être arrêtée si active pour le joueur"),
			"es_ES", Utils.asList("&7Antes de que empiece a procesarse el grupo de misiones", "&7 debería frenar esta misión si está activa para el jugador")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_QUESTPOOL_QUESTFORCERESETLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_QUESTPOOL_QUESTFORCERESETLORE", file,
			"en_US", Utils.asList("&7Before the pool starts a processing, should the", "&7 history of this quest be reset for the player"),
			"fr_FR", Utils.asList("&7Avant que le pool commence son processing, est-ce que", "&7 l'historique de cette quête doit être", "&7 réinitialisé pour le joueur"),
			"es_ES", Utils.asList("&7Antes de que comienze el procesamiento debería", "&7 resetearse la historial de la misión para el jugador")
			);
	public static final Text GUI_QUESTCREATOR_EDITOR_QUESTPOOL_QUESTSTOPLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_QUESTPOOL_QUESTSTOPLORE", file,
			"en_US", Utils.asList("&7When this quest is selected by the pool,", "&7 should it be stopped if active for the player"),
			"fr_FR", Utils.asList("&7Lorsque la quête est sélectionnée par le pool", "&7 est-ce qu'elle doit être arrêtée", "&7 si active pour le joueur"),
			"pt_BR", Utils.asList("&7Quando esta missão é selecionada pelo pool,", "&7deve ser parada se estiver ativo para o jogador"),
			"zh_CN", Utils.asList("&7当玩家的进行中任务被任务池选中", "&7 是否停止该任务"),
			"es_ES", Utils.asList("&7Cuándo la misión sea seleccionada del grupo,", "&7 debería frenarse si está activa para el jugador")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_QUESTPOOL_QUESTRESETLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_QUESTPOOL_QUESTRESETLORE", file,
			"en_US", Utils.asList("&7When this quest is selected by the pool,", "&7 should its history be reset for the player"),
			"fr_FR", Utils.asList("&7Lorsque la quête est sélectionnée par le pool", "&7 est-ce son historique doit être", "&7 réinitialisé pour le joueur"),
			"pt_BR", Utils.asList("&7Quando esta quest é selecionada pelo pool,", "&7seu histórico deve ser redefinido para o jogador."),
			"zh_CN", Utils.asList("&7当该任务被任务池选中时", "&7 是否重置玩家的该任务的记录"),
			"es_ES", Utils.asList("&7Cuándo la misión es seleccionada del grupo,", "&7 su historial debería reiniciarse para el jugador")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_QUESTPOOL_QUESTTOKENSLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_QUESTPOOL_QUESTTOKENSLORE", file,
			"en_US", Utils.asList("&7When this quest is selected by the pool,", "&7 how many start tokens should it receive"),
			"fr_FR", Utils.asList("&7Lorsque la quête est sélectionnée par le pool", "&7 combien de tokens de démarrage doit-elle reçevoir"),
			"pt_BR", Utils.asList("&7Quando esta quest é selecionada pelo pool,", "&7quantos tokens de início deve receber."),
			"zh_CN", Utils.asList("&7当该任务被任务池选中时", "&7 需要传递多少个token"),
			"es_ES", Utils.asList("&7Cuándo la misión es seleccionada del grupo,", "&7 cuantos tokens de comienzo se deberían recibir")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_QUESTPOOL_TIMEFRAMESLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_QUESTPOOL_TIMEFRAMESLORE", file,
			"en_US", Utils.asList("&7Time frames during which the quests", "&7 attempt to start"),
			"fr_FR", Utils.asList("&7Périodes durant lesquelles les quêtes", "&7 essaient de démarrer"),
			"pt_BR", Utils.asList("&7Cronogramas durante os quais as", "&7missões tentam começar"),
			"zh_CN", Utils.asList("&7任务尝试开始的时间范围"),
			"es_ES", Utils.asList("&7Rangos del tiempo durante el cual", "&7 las misiones intentan comenzar")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_QUESTPOOL_STARTTYPELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_QUESTPOOL_STARTTYPELORE", file,
			"en_US", Utils.asList("&7In what order should the quest attempt to start", "&7 (random or in list order)"),
			"fr_FR", Utils.asList("&7Dans quel ordre est-ce que les quêtes doivent", "&7 essayer de démarrer (aléatoirement ou dans l'ordre de la liste)"),
			"pt_BR", Utils.asList("&7Em que ordem a tentativa deve começar", "&7(aleatória ou em ordem de lista)"),
			"zh_CN", Utils.asList("&7任务应该以什么顺序尝试开始", "&7 (随机或按列表顺序)"),
			"es_ES", Utils.asList("&7En qué orden deberían intentar comenzar las misiones", "&7 (al azar o en el orden de lista)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_QUESTPOOL_ACTIVEAMOUNTLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_QUESTPOOL_ACTIVEAMOUNTLORE", file,
			"en_US", Utils.asList("&7Keep attempting to start a new quest as long ", "&7 as there're still available quests in the list", "&7 and until X quests in the list are active", "&7 or completed. A quest that is already active when attempting", "&7 will be counted - if you wish the quest to", "&7 restart, then put it in &estop_quests &7first."),
			"fr_FR", Utils.asList("&7Continuer d'essayer de démarrer une nouvelle", "&7 quête tant qu'il y en a toujours de disponibles", "&7 dans la liste et jusqu'à ce que X quêtes dans", "&7 la liste soivnet actives ou complétées. Une quête qui est", "&7 déjà active lors de la tentative sera comptée - si", "&7 vous voulez que la quête soit redémarrée, mettez-là", "&7 dans &estop_quests &7d'abord."),
			"pt_BR", Utils.asList("&7Continue tentando iniciar uma nova missão", "&7desde que ainda haja missões disponíveis na", "&7lista e até que as missões X na lista estejam", "&7ativas ou concluídas. Uma missão que já está", "&7ativa ao tentar será contada - se você deseja que", "&7a missão reinicie, coloque-a &estop_quests &7primeiro."),
			"zh_CN", Utils.asList("&7只要列表中还有可接受任务", "&7 就持续尝试开始一个新的任务", "&7 直到列表中只剩下X个任务可接受或已完成", "&7 在尝试过程中就已经是进行中的任务会被算进X中", "&7 如果你想重新开始这个任务，先将其放进&estop_quests&7."),
			"es_ES", Utils.asList("&7Siga intentando empezar una misión ", "&7 mientras haya misiones disponibles en la lista", "&7 y hasta que X misiones en la lista estén activas", "&7 o completadas. Una misión ya activa, será ", "&7 contada. si deseas que la misión reinicie", "&7 entonces coloca &estop_quests &7primero.")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_QUESTPOOL_QUESTSLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_QUESTPOOL_QUESTSLORE", file,
			"en_US", Utils.asList("&7Quests of this pool"),
			"fr_FR", Utils.asList("&7Quêtes de ce pool"),
			"pt_BR", Utils.asList("&7Missões desta pool"),
			"zh_CN", Utils.asList("&7该任务池中的任务"),
			"es_ES", Utils.asList("&7Misiones de este grupo")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_QUESTPOOL_STARTDATELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_QUESTPOOL_STARTDATELORE", file,
			"en_US", Utils.asList("&7Start date"),
			"fr_FR", Utils.asList("&7Date de début"),
			"pt_BR", Utils.asList("&7Data de início"),
			"zh_CN", Utils.asList("&7开始日期"),
			"es_ES", Utils.asList("&7Fecha de comienzo")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_QUESTPOOL_ENDDATELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_QUESTPOOL_ENDDATELORE", file,
			"en_US", Utils.asList("&7End date"),
			"fr_FR", Utils.asList("&7Date de fin"),
			"pt_BR", Utils.asList("&7Data final"),
			"zh_CN", Utils.asList("&7结束日期"),
			"es_ES", Utils.asList("&7Fecha de finalización")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_QUESTPOOL_PERIODLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_QUESTPOOL_PERIODLORE", file,
			"en_US", Utils.asList("&7Period (&ein minutes&7)"),
			"fr_FR", Utils.asList("&7Période (&een minutes&7)"),
			"pt_BR", Utils.asList("&7Período (&eem minutos&7)"),
			"zh_CN", Utils.asList("&7周期 (&e分钟)"),
			"es_ES", Utils.asList("&7Período(&een minutos&7)")
			);

	// editor : quest group
	public static final Text GUI_QUESTCREATOR_EDITOR_QUESTGROUP_MAXCONCURRENTLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_QUESTGROUP_MAXCONCURRENTLORE", file,
			"en_US", Utils.asList("&7Max concurrent running quests", "&7 for this group"),
			"fr_FR", Utils.asList("&7Quêtes actives maximales en même", "&7 temps pour ce groupe"),
			"it_IT", Utils.asList("&7Numero massimo di missioni simultanee", "&7 in esecuzione per questa groupa"),
			"pt_BR", Utils.asList("&7Máximo de missões de corrida simultâneas", "&7para esse grupo."),
			"zh_CN", Utils.asList("&7该任务组的最大同时进行任务数"),
			"es_ES", Utils.asList("&7Máximas misiones ejecutándose de manera concurrente", "&7 para este grupo")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_QUESTGROUP_EXECUTIONORDERLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_QUESTGROUP_EXECUTIONORDERLORE", file,
			"en_US", Utils.asList("&7Should the quests be done in the", " &7order of registration (requires the previous", "&7 quest to be done every time)"),
			"fr_FR", Utils.asList("&7Est-ce que les quêtes doivent être", "&7 faites dans l'ordre d'enregistrement (requière", "&7 que la quête précédente soit faite", "&7 à chaque fois)"),
			"pt_BR", Utils.asList("&7Como as missões devem ser feitas sem ordem ", "&7de inscrição (requer que a missão anterior seja", "&7feita sempre)"),
			"zh_CN", Utils.asList("&7任务是否需要按照注册顺序来完成", "&7 (每次都需要先完成前置任务)"),
			"es_ES", Utils.asList("&7Deberían realizarse las misiones en el", "&7 orden de registro (requiere que la misión previa", "&7 sea realizada cada vez)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_QUESTGROUP_GUILORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_QUESTGROUP_GUILORE", file,
			"en_US", Utils.asList("&7To what GUI should the quest be linked"),
			"fr_FR", Utils.asList("&7À quel GUI doit être liée la quête"),
			"pt_BR", Utils.asList("&7Para qual GUI a missão deve estar vinculada"),
			"zh_CN", Utils.asList("&7该任务应该关联到哪个图形菜单"),
			"es_ES", Utils.asList("&7A que GUI se debería anclar la misión")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_REGISTEREDMODEL_ACTIVATORSLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_REGISTEREDMODEL_ACTIVATORSLORE", file,
			"en_US", Utils.asList("&7List of activators for this quest"),
			"fr_FR", Utils.asList("&7Liste d'activateurs pour cette quête"),
			"pt_BR", Utils.asList("&7Lista de ativadores para esta missão"),
			"zh_CN", Utils.asList("&7该任务的激活器的列表"),
			"es_ES", Utils.asList("&7Lista de activadores de esta misión")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_REGISTEREDMODEL_GROUPLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_REGISTEREDMODEL_GROUPLORE", file,
			"en_US", Utils.asList("&7In what group should the quest be"),
			"fr_FR", Utils.asList("&7Dans quel groupe est-ce que la quête doit être"),
			"pt_BR", Utils.asList("&7Em que grupo a missão deve ser"),
			"zh_CN", Utils.asList("&7任务应该在哪个任务组"),
			"es_ES", Utils.asList("&7En que grupo debería encontrarse la misión")
			);

	// editor : gui
	public static final Text GUI_QUESTCREATOR_EDITOR_GUI_NAMELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_GUI_NAMELORE", file,
			"en_US", Utils.asList("&7The name of the GUI"),
			"fr_FR", Utils.asList("&7Le nom du GUI"),
			"pt_BR", Utils.asList("&7Tamanho do menu GUI"),
			"zh_CN", Utils.asList("&7图形界面的大小"),
			"es_ES", Utils.asList("&7El tamaño de la GUI")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_GUI_SIZELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_GUI_NAMELORE", file,
			"en_US", Utils.asList("&7The size of the GUI"),
			"fr_FR", Utils.asList("&7La taille du GUI")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_GUI_CONTENTLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_GUI_CONTENTLORE", file,
			"en_US", Utils.asList("&7The content of the GUI"),
			"fr_FR", Utils.asList("&7Le contenu du GUI"),
			"pt_BR", Utils.asList("&7O conteúdo do GUI"),
			"zh_CN", Utils.asList("&7图形界面的内容"),
			"es_ES", Utils.asList("&7El contenido de la GUI")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_GUI_CONTENT_TYPELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_GUI_CONTENT_TYPELORE", file,
			"en_US", Utils.asList("&7The type of content"),
			"fr_FR", Utils.asList("&7Le type de contenu"),
			"pt_BR", Utils.asList("&7O tipo de conteúdo"),
			"zh_CN", Utils.asList("&7内容的类型"),
			"es_ES", Utils.asList("&7El tipo de contenido")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_GUI_CONTENT_ITEMLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_GUI_CONTENT_ITEMLORE", file,
			"en_US", Utils.asList("&7The item"),
			"fr_FR", Utils.asList("&7L'item"),
			"pt_BR", Utils.asList("&7O item"),
			"zh_CN", Utils.asList("&7物品"),
			"es_ES", Utils.asList("&7El item")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_GUI_CONTENT_COMMANDSLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_GUI_CONTENT_COMMANDSLORE", file,
			"en_US", Utils.asList("&7The commands performed on click"),
			"fr_FR", Utils.asList("&7Les commandes exécutées au click"),
			"pt_BR", Utils.asList("&7Os comandos executados no clique"),
			"zh_CN", Utils.asList("&7点击时运行命令"),
			"es_ES", Utils.asList("&7Los comandos realizados ante un click")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_GUI_QUESTSLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_GUI_QUESTSLORE", file,
			"en_US", Utils.asList("&7The additionnal quests of the GUI", "&7 (added after &6content&7)", "&7 (use &egroup:ID &7for groups)"),
			"fr_FR", Utils.asList("&7Les quêtes additionnelles du GUI", "&7 (ajoutées après &6content&7)", "&7 (utilisez &egroup:ID &7pour les groupes)"),
			"pt_BR", Utils.asList("&7As missões adicionais do GUI", "&7 (adicionadas depois de &6content&7)", "&7 (use &egroup:ID &7para os grupos)"),
			"zh_CN", Utils.asList("&7图形菜单的额外任务", "&7 (添加在&6content&7后)", "&7 (使用 &egroup:ID &7指定任务组)"),
			"es_ES", Utils.asList("&7El grupo adicional de misiones de un GUI", "&7 (necesario después de &6content&7)", "&7 (usando &egroup:ID para los grupos)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_GUI_CLICKTYPEINFOLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_GUI_CLICKTYPEINFOLORE", file,
			"en_US", Utils.asList("&7Click type to display quest informations"),
			"fr_FR", Utils.asList("&7Type de clic pour afficher les informations de quête"),
			"pt_BR", Utils.asList("&7Clique em tipo para exibir informações da missão"),
			"zh_CN", Utils.asList("&7显示任务信息的点击类型"),
			"es_ES", Utils.asList("&7Haga click para mostrar información de la misión")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_GUI_CLICKTYPESTARTLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_GUI_CLICKTYPESTARTLORE", file,
			"en_US", Utils.asList("&7Click type to start a quest"),
			"fr_FR", Utils.asList("&7Type de clic pour démarrer une quête"),
			"pt_BR", Utils.asList("&7Clique no tipo para iniciar uma missão"),
			"zh_CN", Utils.asList("&7开始任务的点击类型"),
			"es_ES", Utils.asList("&7Haga click para comenzar la misión")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_GUI_CLICKTYPESTOPLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_GUI_CLICKTYPESTOPLORE", file,
			"en_US", Utils.asList("&7Click type to stop a quest"),
			"fr_FR", Utils.asList("&7Type de clic pour arrêter une quête"),
			"pt_BR", Utils.asList("&7Clique no tipo para parar uma missão"),
			"zh_CN", Utils.asList("&7中止任务的点击类型"),
			"es_ES", Utils.asList("&7Haga click para frenar la misión")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_GUI_SHOWQUESTAVAILABLELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_GUI_SHOWQUESTAVAILABLELORE", file,
			"en_US", Utils.asList("&7Should those quests be visible"),
			"fr_FR", Utils.asList("&7Est-ce que ces quêtes doivent être visibles"),
			"pt_BR", Utils.asList("&7Essas buscas devem ser visíveis."),
			"zh_CN", Utils.asList("&7任务是否应该可见"),
			"es_ES", Utils.asList("&7Deberían ser visibles esas misiones")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_GUI_SHOWQUESTPROGRESSLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_GUI_SHOWQUESTPROGRESSLORE", file,
			"en_US", Utils.asList("&7Should those quests be visible"),
			"fr_FR", Utils.asList("&7Est-ce que ces quêtes doivent être visibles"),
			"pt_BR", Utils.asList("&7Essas buscas devem ser visíveis."),
			"zh_CN", Utils.asList("&7任务是否应该可见"),
			"es_ES", Utils.asList("&7Deberían ser visibles esas misiones")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_GUI_SHOWQUESTCOOLDOWNLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_GUI_SHOWQUESTCOOLDOWNLORE", file,
			"en_US", Utils.asList("&7Should those quests be visible"),
			"fr_FR", Utils.asList("&7Est-ce que ces quêtes doivent être visibles"),
			"pt_BR", Utils.asList("&7Essas buscas devem ser visíveis."),
			"zh_CN", Utils.asList("&7任务是否应该可见"),
			"es_ES", Utils.asList("&7Deberían ser visibles esas misiones")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_GUI_SHOWQUESTCOMPLETEDLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_GUI_SHOWQUESTCOMPLETEDLORE", file,
			"en_US", Utils.asList("&7Should those quests be visible"),
			"fr_FR", Utils.asList("&7Est-ce que ces quêtes doivent être visibles"),
			"pt_BR", Utils.asList("&7Essas buscas devem ser visíveis."),
			"zh_CN", Utils.asList("&7任务是否应该可见"),
			"es_ES", Utils.asList("&7Deberían ser visibles esas misiones")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_GUI_SHOWQUESTUNAVAILABLELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_GUI_SHOWQUESTUNAVAILABLELORE", file,
			"en_US", Utils.asList("&7Should those quests be visible"),
			"fr_FR", Utils.asList("&7Est-ce que ces quêtes doivent être visibles"),
			"pt_BR", Utils.asList("&7Essas buscas devem ser visíveis."),
			"zh_CN", Utils.asList("&7任务是否应该可见"),
			"es_ES", Utils.asList("&7Deberían ser visibles esas misiones")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_GUI_ACTIVATORCUSTOMGUILORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_GUI_ACTIVATORCUSTOMGUILORE", file,
			"en_US", Utils.asList("&7What custom GUI should be linked to this activator"),
			"fr_FR", Utils.asList("&7Quel GUI personnalisé doit être lié à cet activateur"),
			"es_ES", Utils.asList("&7Cuál GUI personalizada debería ser enlazada a este activador")
			);

	// editor : condition
	public static final Text GUI_QUESTCREATOR_EDITORT_CONDITION_NEXTLINELORE = new Text(
			"GUI_QUESTCREATOR_EDITORT_CONDITION_NEXTLINELORE", file,
			"en_US", Utils.asList("&e{current}", "", "&7Edit the id", "", "&a&lLeft-click to edit", "&a&lRight-click to delete"),
			"fr_FR", Utils.asList("&e{current}", "", "&7Éditer l'ID", "", "&a&lClic gauche pour éditer", "&a&lClic droit pour supprimer"),
			"it_IT", Utils.asList("&e{current}", "", "&7Modifica il ID valore", "", "&a&lTasto sinistro per modificare", "&a&lTasto destro per eliminare"),
			"es_ES", Utils.asList("&e{current}", "", "&7Edite la id", "", "&a&lClick izquierdo para editar", "&a&lClick derecho para borrar")
			);

	public static final Text GUI_QUESTCREATOR_EDITORT_CONDITION_TOGGLEMODE = new Text(
			"GUI_QUESTCREATOR_EDITORT_CONDITION_TOGGLEMODE", file,
			"en_US", Utils.asList("&6Change mode"),
			"fr_FR", Utils.asList("&6Changer de mode"),
			"es_ES", Utils.asList("&6Cambio de modo")
			);

	public static final Text GUI_QUESTCREATOR_EDITORT_CONDITION_TOGGLETOLOCALLORE = new Text(
			"GUI_QUESTCREATOR_EDITORT_CONDITION_TOGGLETOLOCALLORE", file,
			"en_US", Utils.asList("&7Current mode : &ereferenced IDs (conditions are registered in", "&e conditions.yml and only referenced here)", "", "&c&lThis action is irreversible", "&cClick to switch to local elements (conditions configuration will", "&c be in this file)", "&cAny referenced condition here will be copy/pasted locally"),
			"fr_FR", Utils.asList("&7Mode actuel : &eIDs référencés (les conditions sont enregistrées", "&e dans conditions.yml et seulement référencées ici)", "", "&c&lCette action est irréversible", "&cClic pour passer aux éléments locaux (la configuration des conditions", "&c sera dans ce fichier)", "&cLes conditions référencées ici seront copié/collées localement"),
			"es_ES", Utils.asList("&7Modo actual: &ereferenced Ids (las condiciones son registradas en", "&e conditions.yml y solo son referenciadas aquí", "", "&c&lEsta acción es irreversible!", "&cClick para cambiar a elementos locales (la configuración de condiciones", "&c estará en este archivo)", "&cCualquier referencia a una condición será copiada y pegada localmente.")
			);

	public static final Text GUI_QUESTCREATOR_EDITORT_CONDITION_TOGGLETOREFERENCELORE = new Text(
			"GUI_QUESTCREATOR_EDITORT_CONDITION_TOGGLETOREFERENCELORE", file,
			"en_US", Utils.asList("&7Current mode : &elocal (conditions configuration is in this file)", "", "&c&lThis action is irreversible", "&cClick to switch to referenced IDs (conditions will be registered", "&c in conditions.yml and only references here)", "&cAny local condition here will be copy/pasted in", "&c conditions.yml and referenced here"),
			"fr_FR", Utils.asList("&7Mode actuel : &elocal (la configuration des conditions", "&e se trouve dans ce fichier", "", "&c&lCette action est irréversible", "&cClic pour passer aux IDs référencés (les conditions seront enregistrées", "&c dans conditions.yml et seulement référencées ici)", "&cLes conditions locales ici seront copié/collées dans", "&c conditions.yml et référencées ici"),
			"es_ES", Utils.asList("&7Modo actual: &elocal (las condiciones son registradas en este archivo)", "", "&c&lEsta acción es irreversible!", "&cClick para cambiar las Ids referenciadas (las condiciones serán registradas", "&c en conditions.yml, y referenciadas aquí))", "&c Cualquier condición local será copiada y pegada en conditions.yml", "&c y referenciada aquí.")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_TYPELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_TYPELORE", file,
			"en_US", Utils.asList("&7Type of condition"),
			"fr_FR", Utils.asList("&7Type de condition"),
			"it_IT", Utils.asList("&7Tipo di condizione"),
			"pt_BR", Utils.asList("&7Tipo de condição"),
			"zh_CN", Utils.asList("&7条件类型"),
			"es_ES", Utils.asList("&7Tipo de condición")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_ONLYFORROLELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_ONLYFORROLELORE", file,
			"en_US", Utils.asList("&7Should the condition be checked only for", "&7 a specific role (&eempty = disabled&7)"),
			"fr_FR", Utils.asList("&7Est-ce que la condition doit être vérifiée", "&7 uniquement pour un rôle spécifique (&evide = désactivé&7)"),
			"pt_BR", Utils.asList("&7Se a condição for verificada apenas para", "&7uma função específica (&eempty = disabled&7)"),
			"zh_CN", Utils.asList("&7是否只检查一个特定成员的执行条件", "&7 (为空则不检查)"),
			"es_ES", Utils.asList("&7Debería verificarse la condición", "&7 solo para un rol específico? (&evació = inhabilitado&7)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_TAKEAFTERCOMPLETIONLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_TAKEAFTERCOMPLETIONLORE", file,
			"en_US", Utils.asList("&7Should the condition be taken", "&7 after completion (if applicable)"),
			"fr_FR", Utils.asList("&7Est-ce que la condition doit être", "&7 retirée après complétion (si applicable)"),
			"it_IT", Utils.asList("&7La condizione dovrebbe essere rimossa", "&7 dopo la completazione (se applicato)"),
			"pt_BR", Utils.asList("&7Se a condição for tomada", "&7após a conclusão (se aplicável)"),
			"zh_CN", Utils.asList("&7是否在完成后", "&7取消条件 (如果可用)"),
			"es_ES", Utils.asList("&7Si la condición es tomada", "&7 después de la completición (en caso de ser aplicable)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_ERRORMESSAGELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_ERRORMESSAGELORE", file,
			"en_US", Utils.asList("&7An error message displayed when", "&7 the condition isn't completed"),
			"fr_FR", Utils.asList("&7Un message d'erreur affiché quand", "&7 la condition n'est pas complétée"),
			"it_IT", Utils.asList("&7Un messaggio di errore mostrato quando", "&7 la condizione non è completata"),
			"pt_BR", Utils.asList("&7Uma mensagem de erro exibida quando", "&7a condição não está concluída"),
			"zh_CN", Utils.asList("&7未符合条件时", "&7发送的错误消息"),
			"es_ES", Utils.asList("&7Un mensaje de error mostrado cuando", "&7 la condición no está completa.")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_ERRORMESSAGETYPELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_ERRORMESSAGETYPELORE", file,
			"en_US", Utils.asList("&7Should the error message be a list of messages sent, or ", "&7 should a random message of the list be sent"),
			"fr_FR", Utils.asList("&7Est-ce que le message d'erreur doit être une liste de", "&7 messages envoyés, ou bien est-ce qu'un message aléatoire", "&7 de la liste doit être envoyé"),
			"es_ES", Utils.asList("&7¿Debería el mensaje de error estar en una lista de mensajes enviados, o ", "&7 debería un mensaje de la lista ser enviado de manera aleatoria?")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_ITEMSLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_ITEMSLORE", file,
			"en_US", Utils.asList("&7List of items needed"),
			"fr_FR", Utils.asList("&7Liste d'items requis"),
			"it_IT", Utils.asList("&7Lista degli oggetti necessari"),
			"pt_BR", Utils.asList("&7Lista de itens necessários"),
			"zh_CN", Utils.asList("&7所需物品列表"),
			"es_ES", Utils.asList("&7Lista de items requeridos")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_PLACEHOLDERAPILORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_PLACEHOLDERAPILORE", file,
			"en_US", Utils.asList("&7Should PlaceholderAPI be used"),
			"fr_FR", Utils.asList("&7Est-ce que PlaceholderAPI doit être utilisé"),
			"it_IT", Utils.asList("&7PlaceholderAPI potrebbe essere usato"),
			"pt_BR", Utils.asList("&7Deve ser usado o PlaceholderAPI"),
			"zh_CN", Utils.asList("&7是否使用PlaceholderAPI"),
			"es_ES", Utils.asList("&7Debería usarse PlaceholderAPI")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_VARIABLELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_VARIABLELORE", file,
			"en_US", Utils.asList("&7Name of variable"),
			"fr_FR", Utils.asList("&7Nom de la variable"),
			"it_IT", Utils.asList("&7Nome della variabile"),
			"pt_BR", Utils.asList("&7Nome da variável"),
			"zh_CN", Utils.asList("&7变量名"),
			"es_ES", Utils.asList("&7Nombre de la variable")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_VALUELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_VALUELORE", file,
			"en_US", Utils.asList("&7Value of variable"),
			"fr_FR", Utils.asList("&7Valeur de la variable"),
			"it_IT", Utils.asList("&7Valore della variabile"),
			"pt_BR", Utils.asList("&7Valor da variável"),
			"zh_CN", Utils.asList("&7变量数值"),
			"es_ES", Utils.asList("&7Valor de la variable")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_CHECKLASTCOMPLETIONONLYLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_CHECKLASTCOMPLETIONONLYLORE", file,
			"en_US", Utils.asList("&7Restricts checks to the latest completion"),
			"fr_FR", Utils.asList("&7Restreindre les vérifications à la dernière completion"),
			"it_IT", Utils.asList("&7Limita i controlli al completamento più recente"),
			"pt_BR", Utils.asList("&7Restringe as verificações para a conclusão mais recente"),
			"zh_CN", Utils.asList("&7将检测限制为最后完成"),
			"es_ES", Utils.asList("&7Restringe las verificaciones a la última completición")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_MAXDELAYLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_MAXDELAYLORE", file,
			"en_US", Utils.asList("&7Maximum authorized completion delay"),
			"fr_FR", Utils.asList("&7Délai de complétion maximum autorisé"),
			"it_IT", Utils.asList("&7Ritardo massimo di completamento autorizzato"),
			"pt_BR", Utils.asList("&7Atraso de conclusão autorizado máximo"),
			"zh_CN", Utils.asList("&7最大授权完成延迟"),
			"es_ES", Utils.asList("&7Máximo retraso autorizado para la completición")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_WORLDLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_WORLDLORE", file,
			"en_US", Utils.asList("&7Name of world"),
			"fr_FR", Utils.asList("&7Nom du monde"),
			"it_IT", Utils.asList("&7Nome del mondo"),
			"pt_BR", Utils.asList("&7Nome do Mundo"),
			"zh_CN", Utils.asList("&7世界名"),
			"es_ES", Utils.asList("&7Nombre del mundo")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_REGIONLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_REGIONLORE", file,
			"en_US", Utils.asList("&7Id of WorldGuard region"),
			"fr_FR", Utils.asList("&7Id de la région WorldGuard"),
			"it_IT", Utils.asList("&7Id della region di WorldGuard"),
			"pt_BR", Utils.asList("&7Id da regiao do worldguard"),
			"zh_CN", Utils.asList("&7WorldGuard区域id"),
			"es_ES", Utils.asList("&7Id de la región de WorldGuard")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_CITIZENSNPCIDLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_CITIZENSNPCIDLORE", file,
			"en_US", Utils.asList("&7Id of Citizens NPS"),
			"fr_FR", Utils.asList("&7Id du NPC Citizens"),
			"it_IT", Utils.asList("&7Id dell'NPS di Citizens"),
			"pt_BR", Utils.asList("&7Id do Citizens NPC"),
			"zh_CN", Utils.asList("&7Citizens的NPC的id"),
			"es_ES", Utils.asList("&7Id del NPC de Citizens")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_MINQUESTSFORGUILORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_MINQUESTSFORGUILORE", file,
			"en_US", Utils.asList("&7Starting at how many quests shoud the selection", "&7 gui be opened"),
			"fr_FR", Utils.asList("&7À partir de combien de quêtes est-ce que le GUI de", "&7 de sélection doit être ouvert"),
			"pt_BR", Utils.asList("&7Começando em quantas missões a interface de seleção", "&7deve ser aberta"),
			"es_ES", Utils.asList("&7Comenzando cuantas quests debería abrirse", "&7 el gui de selección")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_ALLOWGUICLICKSTARTLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_ALLOWGUICLICKSTARTLORE", file,
			"en_US", Utils.asList("&7Should the quest be started when", "&7 right-clicked in a regular GUI"),
			"fr_FR", Utils.asList("&7Est-ce que la quête doit être démarrée", "&7 lors du clic-droit dans un GUI normal"),
			"it_IT", Utils.asList("&7La missione dovrebbe essere iniziata quando", "&7 si clicca col tasto destro in una GUI regolare"),
			"pt_BR", Utils.asList("&7A quest deve ser iniciada quando", "&7clicada com o botão direito do mouse em um GUI normal"),
			"zh_CN", Utils.asList("&7是否在右击普通菜单时", "&7开始任务"),
			"es_ES", Utils.asList("&7Debería comenzarse la misión cuando", "&7 se realiza click derecho en un GUI normal")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_TIMESTARTTICKSLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_TIMESTARTTICKSLORE", file,
			"en_US", Utils.asList("&7Time frame start ticks"),
			"fr_FR", Utils.asList("&7Ticks de début de période"),
			"pt_BR", Utils.asList("&7Tempo em tick que ira iniciar"),
			"es_ES", Utils.asList("&7Ticks para el comienzo del período")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_TIMEENDTICKSLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_TIMEENDTICKSLORE", file,
			"en_US", Utils.asList("&7Time frame end ticks"),
			"fr_FR", Utils.asList("&7Ticks de fin de la période"),
			"pt_BR", Utils.asList("&7Tempo em tick que ira finalizar"),
			"es_ES", Utils.asList("&7Ticks para finalizar el período")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_TIMESTARTDAYLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_TIMESTARTDAYLORE", file,
			"en_US", Utils.asList("&7Time frame start day"),
			"fr_FR", Utils.asList("&7Jour de début de la période"),
			"pt_BR", Utils.asList("&7Dia de início do período de tempo."),
			"es_ES", Utils.asList("&7Dia de inicio del período")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_TIMEENDDAYLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_TIMEENDDAYLORE", file,
			"en_US", Utils.asList("&7Time frame end day"),
			"fr_FR", Utils.asList("&7Jour de fin de la période"),
			"pt_BR", Utils.asList("&7Dia final do prazo"),
			"es_ES", Utils.asList("&7Dia de finalización del período")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_TIMESTARTHOURLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_TIMESTARTHOURLORE", file,
			"en_US", Utils.asList("&7Time frame start hour"),
			"fr_FR", Utils.asList("&7Heure de début de la période"),
			"pt_BR", Utils.asList("&7Hora de início do período de tempo"),
			"es_ES", Utils.asList("&7Hora de comienzo del período")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_TIMESTARTMINUTELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_TIMESTARTMINUTELORE", file,
			"en_US", Utils.asList("&7Time frame start minute"),
			"fr_FR", Utils.asList("&7Minute de début de la période"),
			"pt_BR", Utils.asList("&7Minuto de início do período de tempo"),
			"es_ES", Utils.asList("&7Minuto de comienzo del período")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_TIMEENDHOURLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_TIMEENDHOURLORE", file,
			"en_US", Utils.asList("&7Time frame end hour"),
			"fr_FR", Utils.asList("&7Heure de fin de la période"),
			"pt_BR", Utils.asList("&7Hora final do período de tempo"),
			"es_ES", Utils.asList("&7Hora final del período del tiempo")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_TIMEENDMINUTELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_TIMEENDMINUTELORE", file,
			"en_US", Utils.asList("&7Time frame end minute"),
			"fr_FR", Utils.asList("&7Minute de fin de la période"),
			"pt_BR", Utils.asList("&7Minuto final do período de tempo"),
			"es_ES", Utils.asList("&7Minuto de finalización del período")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_INTERACTIONCLICKTYPELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_INTERACTIONCLICKTYPELORE", file,
			"en_US", Utils.asList("&7Type of click that starts/stop a quest or", "&7 opens the quest model selection GUI"),
			"fr_FR", Utils.asList("&7Type de clic qui démarre/arrête une quête ou", "&7 qui ouvre le GUI de sélection de", "&7 modèle de quête"),
			"it_IT", Utils.asList("&7Tipo di clic che avvia una missione o", "&7 apre la GUI di selezione del modello di ricerca"),
			"pt_BR", Utils.asList("&7Tipo de clique que inicia/interrompe uma missão ou", "&7abre o GUI de seleção de modelo de missão"),
			"zh_CN", Utils.asList("&7开始任务或打开任务模型选择菜单", "&7的点击类型"),
			"es_ES", Utils.asList("&7Tipo de click para empezar/frenar una misión o", "&7 abrir el GUI de selección de modelo de misión")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_SNEAKCLICKCANCELLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_SNEAKCLICKCANCELLORE", file,
			"en_US", Utils.asList("&7Should the cancel quest GUI be opened", "&7 on sneak-click"),
			"fr_FR", Utils.asList("&7Est-ce que le GUI d'annulation de quête", "&7 au clic-accroupi"),
			"it_IT", Utils.asList("&7Dovrebbe essere aperta la GUI della richiesta di cancellazione", "&7 allo sneak-click"),
			"pt_BR", Utils.asList("&7Caso a GUI cancelar a missão seja", "&7aberta com um clique."),
			"zh_CN", Utils.asList("&7是否打开取消任务菜单", "&7 on sneak-click"),
			"es_ES", Utils.asList("&7Debería abrirse el GUI de cancelación de misiones", "&7 al agacharse y clickear")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_PARTICLEAVAILABLELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_PARTICLEAVAILABLELORE", file,
			"en_US", Utils.asList("&7Particle displayed when a quest", "&7 is available"),
			"fr_FR", Utils.asList("&7Particule affichée lorsqu'une quête", "&7 est disponible"),
			"it_IT", Utils.asList("&7Particelle mostrate quando una quest", "&7 è disponibile"),
			"pt_BR", Utils.asList("&7Partícula exibida quando uma missão", "&7está disponível."),
			"zh_CN", Utils.asList("&7有可接受任务时", "&7显示的粒子效果"),
			"es_ES", Utils.asList("&7Particula mostrada cuándo una misión", "&7 está disponible")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_PARTICLEPROGRESSLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_PARTICLEPROGRESSLORE", file,
			"en_US", Utils.asList("&7Particle displayed when a quest", "&7 is in progress"),
			"fr_FR", Utils.asList("&7Particule affichée lorsqu'une quête", "&7 est en progression"),
			"it_IT", Utils.asList("&7Particelle mostrate quando una quest", "&7 è in progresso"),
			"pt_BR", Utils.asList("&7Partícula exibida quando uma missão", "&7está em progresso."),
			"zh_CN", Utils.asList("&7任务进行时", "&7显示的粒子效果"),
			"es_ES", Utils.asList("&7Partícula mostrada cuándo una misión", "&7 está en progreso")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_PARTICLECOOLDOWNLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_PARTICLECOOLDOWNLORE", file,
			"en_US", Utils.asList("&7Particle displayed when a quest", "&7 is in cooldown"),
			"fr_FR", Utils.asList("&7Particule affichée lorsqu'une quête", "&7 est en cooldown"),
			"it_IT", Utils.asList("&7Particelle mostrate quando una quest", "&7 è in cooldown"),
			"pt_BR", Utils.asList("&7Partícula exibida quando uma missão", "&7está em cooldown."),
			"zh_CN", Utils.asList("&7任务冷却中", "&7显示的粒子效果"),
			"es_ES", Utils.asList("&7Partícula mostrada cuándo una misión", "&7 está en enfriamiento")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_PARTICLECOMPLETEDLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_PARTICLECOMPLETEDLORE", file,
			"en_US", Utils.asList("&7Particle displayed when a quest", "&7 is completed"),
			"fr_FR", Utils.asList("&7Particule affichée lorsqu'une quête", "&7 est complétée"),
			"it_IT", Utils.asList("&7Particelle mostrate quando una quest", "&7 è completa"),
			"pt_BR", Utils.asList("&7Partícula exibida quando uma missão", "&7 está completa."),
			"zh_CN", Utils.asList("&7任务完成时", "&7显示的粒子效果"),
			"es_ES", Utils.asList("&7Partícula mostrada cuándo una misión", "&7 ha sido completada ")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_PARTICLEUNAVAILABLELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_PARTICLEUNAVAILABLELORE", file,
			"en_US", Utils.asList("&7Particle displayed when a quest", "&7 is not available"),
			"fr_FR", Utils.asList("&7Particule affichée lorsqu'une quête", "&7 n'est pas disponible"),
			"pt_BR", Utils.asList("&7Partícula exibida quando uma missão", "&7não está disponível."),
			"zh_CN", Utils.asList("&7任务不可用时", "&7显示的粒子效果"),
			"es_ES", Utils.asList("&7Partícula mostrada cuándo una misión", "&7 no está disponible")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_BLOCKLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_BLOCKLORE", file,
			"en_US", Utils.asList("&7Location of block"),
			"fr_FR", Utils.asList("&7Emplacement du bloc"),
			"it_IT", Utils.asList("&7Posizione del blocco"),
			"pt_BR", Utils.asList("&7Localização do bloco"),
			"zh_CN", Utils.asList("&7方块的地点"),
			"es_ES", Utils.asList("&7Localización del bloque")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_OFFYLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_OFFYLORE", file,
			"en_US", Utils.asList("&7Y axis particle offset"),
			"fr_FR", Utils.asList("&7Différence de particule sur l'axe Y"),
			"it_IT", Utils.asList("&7Offset delle particelle sull'asse Y."),
			"pt_BR", Utils.asList("&7Deslocamento da partícula do eixo Y"),
			"zh_CN", Utils.asList("&7Y 轴粒子偏移"),
			"es_ES", Utils.asList("&7Desplazamiento en el eje Y del efecto de las partículas")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_OFFXLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_OFFXLORE", file,
			"en_US", Utils.asList("&7X axis particle offset"),
			"fr_FR", Utils.asList("&7Différence de particule sur l'axe X"),
			"zh_CN", Utils.asList("&7X 轴粒子偏移"),
			"it_IT", Utils.asList("&7Offset delle particelle sull'asse X."),
			"es_ES", Utils.asList("&7Desplazamiento en el eje X del efecto de las partículas")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_OFFZLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_OFFZLORE", file,
			"en_US", Utils.asList("&7Z axis particle offset"),
			"fr_FR", Utils.asList("&7Différence de particule sur l'axe Z"),
			"zh_CN", Utils.asList("&7Z 轴粒子偏移"),
			"it_IT", Utils.asList("&7Offset delle particelle sull'asse Z."),
			"es_ES", Utils.asList("&7Desplazamiento en el eje Z del efecto de las partículas")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_ENTITYNAMELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_ENTITYNAMELORE", file,
			"en_US", Utils.asList("&7Name of entity (can be secret)"),
			"fr_FR", Utils.asList("&7Nom de l'entité (peut être secret)"),
			"it_IT", Utils.asList("&7Nome dell'entità (Può essere segreto)"),
			"pt_BR", Utils.asList("&7Nome da entidade (pode ser secreto)"),
			"zh_CN", Utils.asList("&7实体名 (可隐藏)"),
			"es_ES", Utils.asList("&7Nombre de la entidad (puede ser secreto)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_ENTITYUUIDLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_ENTITYUUIDLORE", file,
			"en_US", Utils.asList("&7UUID of entity"),
			"fr_FR", Utils.asList("&7UUID de l'entité"),
			"it_IT", Utils.asList("&7UUID dell'entità"),
			"pt_BR", Utils.asList("&7UUID de entidade"),
			"zh_CN", Utils.asList("&7实体的UUID"),
			"es_ES", Utils.asList("&7UUID de la entidad")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_DELAYLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_DELAYLORE", file,
			"en_US", Utils.asList("&7Delay (in minutes)"),
			"fr_FR", Utils.asList("&7Délai (en minutes)"),
			"it_IT", Utils.asList("&7Ritardo (in minuti)"),
			"pt_BR", Utils.asList("&7Tempo (em minutos)"),
			"zh_CN", Utils.asList("&7延迟 (单位为分钟)"),
			"es_ES", Utils.asList("&7Retraso (en minutos)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_HOUROFDAYLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_HOUROFDAYLORE", file,
			"en_US", Utils.asList("&7Hour of day (24h format)"),
			"fr_FR", Utils.asList("&7Heure de la journée (format 24h)"),
			"it_IT", Utils.asList("&7Ore del giorno (Formato 24h )"),
			"pt_BR", Utils.asList("&7Hora do dia (24h formato)"),
			"zh_CN", Utils.asList("&7一天的时间 (24h 时间格式)"),
			"es_ES", Utils.asList("&7Hora del día (en formato 24h)")
			);

	// editor : model
	public static final Text GUI_QUESTCREATOR_EDITOR_MODEL_NAMELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_MODEL_NAMELORE", file,
			"en_US", Utils.asList("&7How should this quest be named"),
			"fr_FR", Utils.asList("&7Comment cette quête doit être appelée"),
			"it_IT", Utils.asList("&7Come dovrebbe essere chiamata questa ricerca"),
			"pt_BR", Utils.asList("&7Como essa quest deve ser nomeada"),
			"zh_CN", Utils.asList("&7如何命名这个任务"),
			"es_ES", Utils.asList("&7Cómo debería llamarse esta misión")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_MODEL_DESCRIPTIONLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_MODEL_DESCRIPTIONLORE", file,
			"en_US", Utils.asList("&7A quick description of this quest"),
			"fr_FR", Utils.asList("&7Une description rapide de cette quête"),
			"it_IT", Utils.asList("&7Una breve descrizione di questa ricerca"),
			"pt_BR", Utils.asList("&7Uma descrição rápida dessa missão"),
			"zh_CN", Utils.asList("&7任务简介"),
			"es_ES", Utils.asList("&7Una descripción rápida de esta misión")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_MODEL_MAXCONCURRENTINSTANCESLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_MODEL_MAXCONCURRENTINSTANCESLORE", file,
			"en_US", Utils.asList("&7Maximum amount of running quests with", "&7 this quest model"),
			"fr_FR", Utils.asList("&7Nombre maximum de quêtes actives avec", "&7 ce modèle de quête"),
			"it_IT", Utils.asList("&7Numero massimo di missioni in esecuzione", "&7 con questo modello di ricerca"),
			"pt_BR", Utils.asList("&7Quantidade máxima de missões em execução", "&7com este modelo de missão"),
			"zh_CN", Utils.asList("&7这个任务模型的", "&7最大可接受任务数"),
			"es_ES", Utils.asList("&7Cantidad máxima de misiones activas en", "&7 este modelo de misión")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_MODEL_MAXCONCURRENTINSTANCESQUEUELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_MODEL_MAXCONCURRENTINSTANCESQUEUELORE", file,
			"en_US", Utils.asList("&7Should there be an automatic queue when", "&6 max_concurrent_instances &7is reached"),
			"fr_FR", Utils.asList("&7Est-ce qu'il doit y avoir une queue automatique", "&7 lorsque &6max_concurrent_instances &7est atteint"),
			"it_IT", Utils.asList("&7Dovrebbe esserci una coda automatica quando", "&6 max_concurrent_instances &7è raggiunto"),
			"pt_BR", Utils.asList("&7Deve haver uma fila automática", "&6max_concurrent_instances &7é atingida"),
			"zh_CN", Utils.asList("&7是否在达到max_concurrent_instances后", "&6使用自动任务排队"),
			"es_ES", Utils.asList("&7Debería haber una cola automática cuándo", "&7 se llega al &6número máximo concurrente &7 de instancias?")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_MODEL_MINPLAYERSLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_MODEL_MINPLAYERSLORE", file,
			"en_US", Utils.asList("&7Minimum amount of players for this quest"),
			"fr_FR", Utils.asList("&7Nombre de joueurs minimum pour cette quête"),
			"it_IT", Utils.asList("&7Quantità minima di giocatori per questa quest"),
			"pt_BR", Utils.asList("&7Quantidade mínima de jogadores para esta missão"),
			"zh_CN", Utils.asList("&7接受任务所需最小玩家数"),
			"es_ES", Utils.asList("&7Cantidad mínima de jugadores para esta misión")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_MODEL_MAXPLAYERSLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_MODEL_MAXPLAYERSLORE", file,
			"en_US", Utils.asList("&7Maximum amount of players for this quest"),
			"fr_FR", Utils.asList("&7Nombre de joueurs maximum pour cette quête"),
			"it_IT", Utils.asList("&7Numero massimo di giocatori per questa quest"),
			"pt_BR", Utils.asList("&7Quantidade máxima de jogadores para esta missão"),
			"zh_CN", Utils.asList("&7接受任务所需最大玩家数"),
			"es_ES", Utils.asList("&7Cantidad máxima de jugadores para esta misión")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_MODEL_MAXCOMPLETIONSLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_MODEL_MAXCOMPLETIONSLORE", file,
			"en_US", Utils.asList("&7Maximum amount of completions for this quest"),
			"fr_FR", Utils.asList("&7Nombre de complétions maximum pour cette quête"),
			"it_IT", Utils.asList("&7Numero massimo di competizioni per questa quest"),
			"pt_BR", Utils.asList("&7Quantidade máxima de conclusões para esta missão"),
			"zh_CN", Utils.asList("&7这个任务可完成的最大次数"),
			"es_ES", Utils.asList("&7Cantidad máxima de completiciones para esta misión")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_MODEL_COOLDOWNLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_MODEL_COOLDOWNLORE", file,
			"en_US", Utils.asList("&7Configure the cooldown options for this quest", "&7 if &6max_completions &7is more than 1"),
			"fr_FR", Utils.asList("&7Configurez les options de cooldown pour cette quête", "&7 si &6max_completions &7est plus de 1"),
			"it_IT", Utils.asList("&7Configura le opzioni del cooldown per la quest", "&7 se &6max_completions &7è più di 1"),
			"pt_BR", Utils.asList("&7Configure as opções de cooldown para essa missão", "&7 e se &6max_completions &7é mais que 1"),
			"zh_CN", Utils.asList("&7如果&6max_completions &7大于1'  ", "&7则设置这个任务的冷却"),
			"es_ES", Utils.asList("&7Configure las opciones de enfriamiento para esta misión", "&7 si &6max_complitions &7es mayor que 1")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_MODEL_TIMELIMITLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_MODEL_TIMELIMITLORE", file,
			"en_US", Utils.asList("&7Limit of time before the quest", "&7 is failed (in minutes)"),
			"fr_FR", Utils.asList("&7Limite de temps avant que la quête", "&7 échoue (en minutes)"),
			"it_IT", Utils.asList("&7Limite del tempo prima che la quest", "&7 fallisca (in minuti)"),
			"pt_BR", Utils.asList("&7Limite de tempo antes que a missão", "&7falhe (em minutos)"),
			"zh_CN", Utils.asList("&7任务失败后的", "&7时间限制(单位为分钟)"),
			"es_ES", Utils.asList("&7Tiempo límite antes de que la misión", "&7 falle (en minutos)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_MODEL_ACTIONBARLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_MODEL_ACTIONBARLORE", file,
			"en_US", Utils.asList("&7Action bar displayed when this quest is running"),
			"fr_FR", Utils.asList("&7Action bar affichée quand cette quête est active"),
			"it_IT", Utils.asList("&7Barra delle azioni visualizzata quando questa missione è in esecuzione"),
			"pt_BR", Utils.asList("&7Action bar exibida quando esta missão está sendo executada"),
			"zh_CN", Utils.asList("&7进行任务中显示的消息条"),
			"es_ES", Utils.asList("&7Barra de acciones mostrada cuándo la misión está en ejecución")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_MODEL_BOSSBARLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_MODEL_BOSSBARLORE", file,
			"en_US", Utils.asList("&7Boss bar displayed when this quest is running"),
			"fr_FR", Utils.asList("&7Boss bar affichée quand cette quête est active"),
			"pt_BR", Utils.asList("&7Boss bar exibido quando esta missão está sendo executada"),
			"zh_CN", Utils.asList("&7进行任务中显示的BOSS信息条"),
			"es_ES", Utils.asList("&7Boss bar se mostrará cuándo la misión está en ejecución")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_MODEL_SENDSTATUSMESSAGELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_MODEL_SENDSTATUSMESSAGELORE", file,
			"en_US", Utils.asList("&7Should the default status message", "&7 be sent (on quest stop for example)"),
			"fr_FR", Utils.asList("&7Est-ce que les messages de status", "&7 par défaut doivent être envoyés (à", "&7 l'arrêt de la quête par exemple)"),
			"it_IT", Utils.asList("&7Dovrebbe essere inviato il messaggio predefinito", "&7 (ad esempio, allo stop)"),
			"pt_BR", Utils.asList("&7A mensagem de status padrão deve ", "&7ser enviada (por exemplo, no ponto de parada)"),
			"zh_CN", Utils.asList("&7是否发送默认状态消息", "&7(比如在任务停止时发送)"),
			"es_ES", Utils.asList("&7Debería enviarse el mensaje de estado", "&7 por defecto (por ejemplo al finalizar la misión)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_MODEL_COOLDOWNONLYFORROLELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_MODEL_COOLDOWNONLYFORROLELORE", file,
			"en_US", Utils.asList("&7Should only a specific role receive the", "&7 (&eempty = disabled&7)"),
			"fr_FR", Utils.asList("&7Est-ce qu'un rôle spécifique uniquement", "&7 doit recevoir le cooldown (&evide = désactivé&7)"),
			"pt_BR", Utils.asList("&7Deve apenas uma função específica receber o", "&7 (&eempty = disabled&7)"),
			"es_ES", Utils.asList("&7Debería recibirlo el unicamente de un rol específico", "&7 (&evació = inhabilitado&7)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_COMPLETEONLYFORROLELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_COMPLETEONLYFORROLELORE", file,
			"en_US", Utils.asList("&7Should only a specific role get the quest", "&7 marked as completed (&eempty = disabled&7)"),
			"fr_FR", Utils.asList("&7Est-ce qu'un rôle spécifique uniquement", "&7 doit avoir la quête marquée comme complétée", "&7 (&evide = désactivé&7)"),
			"pt_BR", Utils.asList("&7Apenas uma função específica deve", "&7marcar a missão como concluída (&eempty = disabled&7)"),
			"zh_CN", Utils.asList("&7是否只让特定的角色的该任务设为已完成", "&7(为空则不执行)"),
			"es_ES", Utils.asList("&7Solamente un rol específico", "&7 debería obtener la quest marcada como completa", "&7(&evació = inhabilitado&7)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_MODEL_SENDOBJECTUPDATELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_MODEL_SENDOBJECTUPDATELORE", file,
			"en_US", Utils.asList("&7Should the object completion message be sent", "&7 when one of the objects of a &6GROUP &7object", "&7 is completed"),
			"fr_FR", Utils.asList("&7Est-ce que le message de complétion d'objet", "&7 doit être envoyé lorsque l'un des objets d'un", "&7 objet &6GROUP &7est complété"),
			"it_IT", Utils.asList("&7Dovrebbe essere inviato il messaggio di completamento dell'oggetto", "&7 quando uno degli obbiettivi di un &6GRUPPO &7di obbiettivi", "&7 è completo"),
			"pt_BR", Utils.asList("&7A mensagem de conclusão do objeto deve ser enviada", "&7quando um dos objetos de um &6GRUPO &7objeto", "&7é concluído"),
			"zh_CN", Utils.asList("&7当&6一组任务目标&7完成时", "&7是否发送任务目标完成的消息"),
			"es_ES", Utils.asList("&7Debería el mensaje de objeto de misión ser enviado", "&7 cuando uno de los objetos del grupo &6GROUP &7objeto", "&7 es completado")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_MODEL_ALLOWSTOPLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_MODEL_ALLOWSTOPLORE", file,
			"en_US", Utils.asList("&7Should the quest leader/players be allowed to stop", "&7 the quest (if no special permission)"),
			"fr_FR", Utils.asList("&7Est-ce le leader/les joueurs d'une quête sont autorisés", "&7 à l'arrêter (si pas de permission spéciale)"),
			"pt_BR", Utils.asList("&7Os jogadores/líderes da missão devem ser autorizados a parar a missão", "&7(se não houver permissão especial)"),
			"zh_CN", Utils.asList("&7任务队长/成员是否可以中止任务", "&7 (如果没有特殊的权限)"),
			"es_ES", Utils.asList("&7Deberían el líder de la misión/los jugadores", "&7 poder frenarla (sin permisos específicos)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_MODEL_WORLDWHITELISTLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_MODEL_WORLDWHITELISTLORE", file,
			"en_US", Utils.asList("&7If not empty, this quest will only be started/progressed", "&7 in these worlds"),
			"fr_FR", Utils.asList("&7Si non vide, cette quête pourra uniquement être", "&7 démarrée/progressée dans ces mondes"),
			"it_IT", Utils.asList("&7Se non è pieno, la quest sarà solo iniziata/progredita", "&7 in queste parole"),
			"pt_BR", Utils.asList("&7Se não estiver vazia, esta missão só será iniciada/progredida", "&7nesses mundos"),
			"zh_CN", Utils.asList("&7如果未留空,这个任务", "&7只能在这些世界内接受或进行"),
			"es_ES", Utils.asList("&7Si no se encuentra vacío, la misión podrá ser comenzada/avanzada", "&7 unicamente en estos mundos")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_MODEL_WORLDBLACKLISTLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_MODEL_WORLDBLACKLISTLORE", file,
			"en_US", Utils.asList("&7If not empty, this quest won't be started/progressed", "&7 in these worlds"),
			"fr_FR", Utils.asList("&7Si non vide, cette quête ne sera pas", "&7 démarrée/progressée dans ces mondes"),
			"pt_BR", Utils.asList("&7Se não estiver vazio, esta missão não será iniciada/progredida", "&7nesses mundos"),
			"zh_CN", Utils.asList("&7如果未留空,这个任务", "&7不能在这些世界内接受或进行"),
			"es_ES", Utils.asList("&7Si no se encuentra vació, la misión no podrá ser comenzada/avanzada", "&7 en estos mundos")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_MODEL_DISABLEDCOMMANDSLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_MODEL_DISABLEDCOMMANDSLORE", file,
			"en_US", Utils.asList("&7If not empty, these commands won't be available during the quest"),
			"fr_FR", Utils.asList("&7Si non vide, ces commandes ne seront pas disponibles durant la quête"),
			"es_ES", Utils.asList("&7Si no está vació, esos comandos no podrán ser usados durante la misión")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_MODEL_PERMISSIONLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_MODEL_PERMISSIONLORE", file,
			"en_US", Utils.asList("&7Permission required to start this quest"),
			"fr_FR", Utils.asList("&7Permission requise pour commencer la quête"),
			"it_IT", Utils.asList("&7È richiesta l'autorizzazione per iniziare questa ricerca"),
			"pt_BR", Utils.asList("&7Permissão necessária para iniciar esta missão"),
			"zh_CN", Utils.asList("&7开始任务所需权限"),
			"es_ES", Utils.asList("&7Permiso requerido para comenzar la misión")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_MODEL_ITEMAVAILABLELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_MODEL_ITEMAVAILABLELORE", file,
			"en_US", Utils.asList("&7Item displayed in GUIs when the quest", "&7 is available"),
			"fr_FR", Utils.asList("&7Item affiché dans les GUIs lorsque la", "&7 quête est disponible"),
			"it_IT", Utils.asList("&7Oggetto mostrato nella GUI quando la quest", "&7 è disponibile"),
			"pt_BR", Utils.asList("&7Item exibido nos GUIs quando a missão", "&7está disponível"),
			"zh_CN", Utils.asList("&7当有可接受任务时", "&7在菜单内显示的图标"),
			"es_ES", Utils.asList("&7Item mostrado en los GUI cuando la quest", "&7 está disponible")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_MODEL_ITEMPROGRESSLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_MODEL_ITEMPROGRESSLORE", file,
			"en_US", Utils.asList("&7Item displayed in GUIs when the quest", "&7 is in progress"),
			"fr_FR", Utils.asList("&7Item affiché dans les GUIs lorsque la", "&7 quête est en progression"),
			"it_IT", Utils.asList("&7Oggetto mostrato nella GUI quando la quest", "&7 in progresso"),
			"pt_BR", Utils.asList("&7Item exibido nos GUIs quando a missão", "&7está em progresso"),
			"zh_CN", Utils.asList("&7在任务进行时", "&7在菜单内显示的图标"),
			"es_ES", Utils.asList("&7Item mostrado en los GUI cuando la quest", "&7 está en progreso")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_MODEL_ITEMCOOLDOWNLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_MODEL_ITEMCOOLDOWNLORE", file,
			"en_US", Utils.asList("&7Item displayed in GUIs when the quest", "&7 is in cooldown"),
			"fr_FR", Utils.asList("&7Item affiché dans les GUIs lorsque la", "&7 quête est en cooldown"),
			"it_IT", Utils.asList("&7Oggetto mostrato nella GUI quando la quest", "&7 è in cooldown"),
			"pt_BR", Utils.asList("&7Item exibido nos GUIs quando a missão", "&7está em cooldown"),
			"zh_CN", Utils.asList("&7当任务冷却时", "&7在菜单内显示的图标"),
			"es_ES", Utils.asList("&7Item mostrado en los GUI cuando la quest", "&7 está en enfriamiento")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_MODEL_ITEMCOOLDOWNPOOLLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_MODEL_ITEMCOOLDOWNPOOLLORE", file,
			"en_US", Utils.asList("&7Item displayed in GUIs when the quest", "&7 is in pool cooldown"),
			"fr_FR", Utils.asList("&7Item affiché dans les GUIs lorsque la", "&7 quête est en cooldown de pool"),
			"pt_BR", Utils.asList("&7Item exibido nos GUIs quando a missão", "&7está no cooldown da pool"),
			"zh_CN", Utils.asList("&7当任务在任务池内冷却时", "&7在菜单内显示的图标"),
			"es_ES", Utils.asList("&7Item mostrado en los GUI cuando la quest", "&7 está en enfriamiento grupal")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_MODEL_ITEMCOMPLETEDLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_MODEL_ITEMCOMPLETEDLORE", file,
			"en_US", Utils.asList("&7Item displayed in GUIs when the quest", "&7 has been completed"),
			"fr_FR", Utils.asList("&7Item affiché dans les GUIs lorsque la", "&7 quête a été complétée"),
			"it_IT", Utils.asList("&7Oggetto mostrato nella GUI quando la quest", "&7 è completo"),
			"pt_BR", Utils.asList("&7Item exibido nos GUIs quando a missão", "&7está completa"),
			"zh_CN", Utils.asList("&7当任务完成时", "&7在菜单内显示的图标"),
			"es_ES", Utils.asList("&7Item mostrado en los GUI cuando la quest", "&7 ha sido completada ")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_MODEL_ITEMUNAVAILABLELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_MODEL_ITEMUNAVAILABLELORE", file,
			"en_US", Utils.asList("&7Item displayed in GUIs when the quest", "&7 is unavailable"),
			"fr_FR", Utils.asList("&7Item affiché dans les GUIs lorsque la", "&7 quête n'est pas disponible"),
			"it_IT", Utils.asList("&7Oggetto mostrato nella GUI quando la quest", "&7 non è disponibile"),
			"pt_BR", Utils.asList("&7Item exibido nos GUIs quando a missão", "&7está indisponível"),
			"zh_CN", Utils.asList("&7当任务无法接受时", "&7在菜单内显示的图标"),
			"es_ES", Utils.asList("&7Item mostrado en los GUI cuando la quest", "&7 no está disponible ")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_MODEL_SCOREBOARDENABLELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_MODEL_SCOREBOARDENABLELORE", file,
			"en_US", Utils.asList("&7Should the progression of this quest", "&7 be displayed on a scoreboard"),
			"fr_FR", Utils.asList("&7Est-ce que la progression de cette quête", "&7 doit être affichée sur un scoreboard"),
			"pt_BR", Utils.asList("&7A progressão desta missão deve ser", "&7exibida na scoreboard"),
			"zh_CN", Utils.asList("&7是否在计分版", "&7显示任务进度"),
			"es_ES", Utils.asList("&7Debería mostrarse la progresión", "&7 de la misión en el tablero de puntajes")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_MODEL_GPSENABLELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_MODEL_GPSENABLELORE", file,
			"en_US", Utils.asList("&7Should the arrow of the &6GPS &7plugin point", "&7 towards objectives (when applicable)"),
			"fr_FR", Utils.asList("&7Est-ce que la flèche du plugin &6GPS &7doit", "&7 pointer vers les objectifs (si applicable)"),
			"it_IT", Utils.asList("&7La freccia del plugin &6GPS &7deve puntare", "&7 verso gli obiettivi (quando applicabile)"),
			"pt_BR", Utils.asList("&7Se a seta do plugin &6GPS &7apontar para", "&7objetivos (quando aplicável) "),
			"zh_CN", Utils.asList("&7&6GPS &7的箭头是否指向", "&7 任务目标 (如果可用)"),
			"es_ES", Utils.asList("&7Debería la flecha GPS apuntar", "&7 a los objetivos(cuándo es aplicable)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_MODEL_DYNMAPMARKERLOCATIONLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_MODEL_DYNMAPMARKERLOCATIONLORE", file,
			"en_US", Utils.asList("&7If specified, a marker will be displayed at", "&7 the specified location on the &6dynmap"),
			"fr_FR", Utils.asList("&7Si spécifié, un marqueur sera affiché à l'endroit", "&7 spécifié sur la &6dynmap"),
			"it_IT", Utils.asList("&7Se specificato, un mercato verrà mostrato", "&7 alla posizione specifica su &6dynmap"),
			"pt_BR", Utils.asList("&7Se especificado, um marcador será exibido no ", "&7local especificado no &6dynmap"),
			"zh_CN", Utils.asList("&7如果设置,则会在&6dynmap上", "&7显示指定地点的标志"),
			"es_ES", Utils.asList("&7Si está especificado, un marcador se mostrará", "&7 en la localización específica de &6DynMap")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_MODEL_SAVINGLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_MODEL_SAVINGLORE", file,
			"en_US", Utils.asList("&7Type of saving for this quest", "&7- &6ENABLED &7will save data on disk/database", "&7- &6SERVER_EPHEMERIAL &7will save data until reload/restart", "&7- &6PLAYER_EPHEMERIAL &7will save data until player disconnects"),
			"fr_FR", Utils.asList("&7Type de sauvegarde pour cette quête", "&7- &6ENABLED &7sauvera les données sur le disque/base de données", "&7- &6SERVER_EPHEMERIAL &7sauvera les données jusqu'au reload/redémarrage", "&7- &6PLAYER_EPHEMERIAL &7sauvera les données jusqu'à déconnexion du joueur"),
			"it_IT", Utils.asList("&7Tipo di salvataggio per questa ricerca", "&7- &6ABILITATO &7salverà i dati su disco / database", "&7- &6SERVER_EPHEMERIAL &7salverà i dati fino al ricaricamento / riavvio", "&7- &6PLAYER_EPHEMERIAL &7salverà i dati fino a quando il giocatore si disconnette"),
			"pt_BR", Utils.asList("&7Tipo de salvamento para esta missão", "&7- &6ATIVADO &7irá salvar dados em disco/banco de dados", "&7- &6SERVER_EPHEMERIAL &7irá salvar os dados até recarregar/reiniciar", "&7- &6PLAYER_EPHEMERIAL &7salvará os dados até que o jogador desconecte"),
			"zh_CN", Utils.asList("&7保存任务的列席", "&7- &6ENABLED &7将会保存数据到硬盘/数据库内", "&7- &6SERVER_EPHEMERIAL &7会到重载/重启时才保存", "&7- &6PLAYER_EPHEMERIAL &7会在玩家离开服务器时保存"),
			"es_ES", Utils.asList("&7Tipo de guardado para esta misión", "&7- &6ENABLED &7guardará los datos en disco/base de datos", "&7- &6SERVER_EPHEMERIAL &7guardará los datos hasta recargar/reiniciar", "&7- &6PLAYER_EPHEMERIAL &7guardará los datos hasta que se desconecte el jugador")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_MODEL_STARTCONDITIONSLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_MODEL_STARTCONDITIONSLORE", file,
			"en_US", Utils.asList("&7List of conditions needed to start this quest"),
			"fr_FR", Utils.asList("&7Liste de conditions nécessaire pour commencer cette quête"),
			"it_IT", Utils.asList("&7Elenco delle condizioni necessarie per iniziare questa ricerca"),
			"pt_BR", Utils.asList("&7Lista de condições necessárias para iniciar esta missão"),
			"zh_CN", Utils.asList("&7开始任务所需的条件列表"),
			"es_ES", Utils.asList("&7Lista de condiciones necesarias para comenzar la misión")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_MODEL_BRANCHESLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_MODEL_BRANCHESLORE", file,
			"en_US", Utils.asList("&7List of branches for this quest"),
			"fr_FR", Utils.asList("&7Liste des branches pour cette quête"),
			"it_IT", Utils.asList("&7Elenco di rami per questa ricerca"),
			"pt_BR", Utils.asList("&7Lista de objetivos para essa missão"),
			"zh_CN", Utils.asList("&7任务分支列表"),
			"es_ES", Utils.asList("&7Lista de ramas para esta misión")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_MODEL_SUCCESSOBJECTSLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_MODEL_SUCCESSOBJECTSLORE", file,
			"en_US", Utils.asList("&7Objects performed when the quest", "&7 is succeded (only SERVER objects allowed)"),
			"fr_FR", Utils.asList("&7Objets exécutés lorsque la quête", "&7 est réussie (uniquement des objets SERVER)"),
			"it_IT", Utils.asList("&7Oggetti eseguiti quando la ricerca", "&7 è riuscita (sono ammessi solo oggetti SERVER)"),
			"pt_BR", Utils.asList("&7Objetos executados quando a missão", "&7é obtida (somente objetos SERVER permitidos)"),
			"zh_CN", Utils.asList("&7任务完成时执行的", "&7任务目标(只允许使用服务器任务目标)"),
			"es_ES", Utils.asList("&7Objetos ejecutados por la misión es exitosa", "&7 de ser exitosa (solo objetos del servidor permitidos)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_MODEL_FAILOBJECTSLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_MODEL_FAILOBJECTSLORE", file,
			"en_US", Utils.asList("&7Objects performed when the quest", "&7 is failed (only SERVER objects allowed)"),
			"fr_FR", Utils.asList("&7Objets exécutés lorsque la quête", "&7 est échouée (uniquement des objets SERVER)"),
			"it_IT", Utils.asList("&7Oggetti eseguiti quando la ricerca", "&7 fallisce (sono ammessi solo oggetti SERVER)"),
			"pt_BR", Utils.asList("&7Objetos executados quando a missão", "&7falha (somente são permitidos objetos SERVER)"),
			"zh_CN", Utils.asList("&7任务失败时执行的", "&7任务目标(只允许使用服务器任务目标)"),
			"es_ES", Utils.asList("&7Objetos ejecutados por la misión", "&7 de ser fallida (solo objetos del servidor permitidos)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_MODEL_CANCELOBJECTSLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_MODEL_CANCELOBJECTSLORE", file,
			"en_US", Utils.asList("&7Objects performed when the quest", "&7 is cancelled (only SERVER objects allowed)"),
			"fr_FR", Utils.asList("&7Objets exécutés lorsque la quête", "&7 est annulée (uniquement des objets SERVER)"),
			"it_IT", Utils.asList("&7Oggetti eseguiti quando la ricerca", "&7 è cancellata (sono ammessi solo oggetti SERVER)"),
			"pt_BR", Utils.asList("&7Objetos executados quando a missão", "&7é cancelada (somente objetos SERVER permitidos)"),
			"zh_CN", Utils.asList("&7任务取消时执行的", "&7任务目标(只允许使用服务器任务目标)"),
			"es_ES", Utils.asList("&7Objetos ejecutados por el servidor", "&7 de ser cancelada (solo objetos del servidor permitidos)")
			);

	// editor : branch
	public static final Text GUI_QUESTCREATOR_EDITOR_BRANCH_NAMELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_BRANCH_NAMELORE", file,
			"en_US", Utils.asList("&7Name of branch"),
			"fr_FR", Utils.asList("&7Nom de la branche"),
			"it_IT", Utils.asList("&7Nome del ramo"),
			"pt_BR", Utils.asList("&7Name of branch"),
			"zh_CN", Utils.asList("&7任务分支名称"),
			"es_ES", Utils.asList("&7Nombre de la rama")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_BRANCH_AUTOSTARTLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_BRANCH_AUTOSTARTLORE", file,
			"en_US", Utils.asList("&7Should the branch start automatically", "&7 when the quest starts"),
			"fr_FR", Utils.asList("&7Est-ce que la branche doit démarrer", "&7 automatiquement lorsque la quête commence"),
			"it_IT", Utils.asList("&7Il ramo dovrebbe iniziare automaticamente", "&7 quando inizia la missione"),
			"pt_BR", Utils.asList("&7Should the branch start automatically", "&7 when the quest starts"),
			"zh_CN", Utils.asList("&7是否在任务开始时", "&7自动开始任务分支"),
			"es_ES", Utils.asList("&7Debería comenzar automáticamente la rama", "&7 cuando comienza la misión")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_BRANCH_MANDATORYLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_BRANCH_MANDATORYLORE", file,
			"en_US", Utils.asList("&7Should the branch obligatorily be completed", "&7 for the quest to complete"),
			"fr_FR", Utils.asList("&7Est-ce que la branche doit obligatoirement être", "&7 complétée pour que la quête soit complète"),
			"it_IT", Utils.asList("&7Il ramo deve essere obbligatoriamente completato", "&7 per completare la missione"),
			"pt_BR", Utils.asList("&7Should the branch obligatorily be completed", "&7 for the quest to complete"),
			"zh_CN", Utils.asList("&7是否在任务完成时", "&7强制完成任务分支"),
			"es_ES", Utils.asList("&7Debería obligatoriamente completarse la rama", "&7 para poder completar la misión")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_BRANCH_STARTSATLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_BRANCH_STARTSATLORE", file,
			"en_US", Utils.asList("&7At which object does the branch start"),
			"fr_FR", Utils.asList("&7A quel objet est-ce que la branche commence"),
			"it_IT", Utils.asList("&7A quale oggetto inizia il ramo"),
			"pt_BR", Utils.asList("&7At which object does the branch start"),
			"zh_CN", Utils.asList("&7任务分支在哪个任务目标时开始"),
			"es_ES", Utils.asList("&7En que objeto comienza la rama")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_BRANCH_OBJECTSLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_BRANCH_OBJECTSLORE", file,
			"en_US", Utils.asList("&7The objects of this branch"),
			"fr_FR", Utils.asList("&7Les objets de cette branche"),
			"it_IT", Utils.asList("&7Gli oggetti di questo ramo"),
			"pt_BR", Utils.asList("&7The objects of this branch"),
			"zh_CN", Utils.asList("&7这一分支的任务目标"),
			"es_ES", Utils.asList("&7Objetos de esta rama")
			);

	// editor : object
	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_TYPELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_TYPELORE", file,
			"en_US", Utils.asList("&7Type of object"),
			"fr_FR", Utils.asList("&7Type d'objet"),
			"it_IT", Utils.asList("&7Tipo di oggetto"),
			"pt_BR", Utils.asList("&7Tipo do Objeto"),
			"zh_CN", Utils.asList("&7任务目标类型"),
			"es_ES", Utils.asList("&7Tipo de objeto")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_NAMELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_NAMELORE", file,
			"en_US", Utils.asList("&7Name of object"),
			"fr_FR", Utils.asList("&7Nom de l'objet"),
			"it_IT", Utils.asList("&7Nome dell'oggetto"),
			"pt_BR", Utils.asList("&7Nome do Objeto"),
			"zh_CN", Utils.asList("&7任务目标名"),
			"es_ES", Utils.asList("&7Nombre del objeto")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_PROGRESSNAMELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_PROGRESSNAMELORE", file,
			"en_US", Utils.asList("&7Progress name of object, used for", "&7 actionbar, GUIs and /qc progress"),
			"fr_FR", Utils.asList("&7Nom de progression de l'objet, utilisé", "&7 pour l'actionbar, les GUIs et /qc progress"),
			"it_IT", Utils.asList("&7Nome progressivo dell'oggetto, utilizzato per", "&7 barra delle azioni, GUI e /qc progresso"),
			"pt_BR", Utils.asList("&7Nome de progresso do objeto, usado para", "&7 actionbar, GUIs e /qc progress"),
			"zh_CN", Utils.asList("&7任务目标的进度名,", "&7 用于消息条、菜单和/qc progress"),
			"es_ES", Utils.asList("&7Nombre de la barra de progreso del objeto utilizada para", "&7 la barra de acciones, las GUI, y /qc progress")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_TIMELIMITACTIONBARLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_TIMELIMITACTIONBARLORE", file,
			"en_US", Utils.asList("&7If &6time_limit &7is specified and it has reached a value", "&7 contained in the config.yml list, this will be displayed", "&7Use {time} to display the remaining time"),
			"fr_FR", Utils.asList("&7Si &6time_limit &7est spécifié et qu'elle a atteint une valeur", "&7 contenue dans la liste du config.yml, ceci s'affichera", "&7Utilisez {time} pour afficher le temps restant"),
			"es_ES", Utils.asList("&7Si &6time_limit &7esta especificado y ha alcanzado un valor", "&7 contenido en la lista del config.yml, esto se mostrará", "&7Utilice {time} para mostrar el tiempo restante")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_TIMELIMITBOSSBARLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_TIMELIMITBOSSBARLORE", file,
			"en_US", Utils.asList("&7If &6time_limit &7is specified and it has reached a value", "&7 contained in the config.yml list, this will be displayed", "&7Use {time} to display the remaining time"),
			"fr_FR", Utils.asList("&7Si &6time_limit &7est spécifié et qu'elle a atteint une valeur", "&7 contenue dans la liste du config.yml, ceci s'affichera", "&7Utilisez {time} pour afficher le temps restant"),
			"es_ES", Utils.asList("&7Si &6time_limit &7esta especificado y ha alcanzado un valor", "&7 contenido en la lista del config.yml, esto se mostrará", "&7Utilice {time} para mostrar el tiempo restante")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_TIMELIMITTITLELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_TIMELIMITTITLELORE", file,
			"en_US", Utils.asList("&7If &6time_limit &7is specified and it has reached a value", "&7 contained in the config.yml list, this will be displayed", "&7Use {time} to display the remaining time", "&7Use ,, to separate title and subtitle"),
			"fr_FR", Utils.asList("&7Si &6time_limit &7est spécifié et qu'elle a atteint une valeur", "&7 contenue dans la liste du config.yml, ceci s'affichera", "&7Utilisez {time} pour afficher le temps restant", "&7Utilisez ,, pour séparer le titre et le sous-titre"),
			"es_ES", Utils.asList("&7Si &6time_limit &7esta especificado y ha alcanzado un valor", "&7 contenido en la lista del config.yml, esto se mostrará", "&7Utilice {time} para mostrar el tiempo restante", "&7Utilice ,, para separar el título y el subtítulo")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_TIMELIMITCHATLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_TIMELIMITCHATLORE", file,
			"en_US", Utils.asList("&7If &6time_limit &7is specified and it has reached a value", "&7 contained in the config.yml list, this will be displayed", "&7Use {time} to display the remaining time"),
			"fr_FR", Utils.asList("&7Si &6time_limit &7est spécifié et qu'elle a atteint une valeur", "&7 contenue dans la liste du config.yml, ceci s'affichera", "&7Utilisez {time} pour afficher le temps restant"),
			"es_ES", Utils.asList("&7Si &6time_limit &7esta especificado y ha alcanzado un valor", "&7 contenido en la lista del config.yml, esto se mostrará", "&7Utilice {time} para mostrar el tiempo restante")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_GOTOLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_GOTOLORE", file,
			"en_US", Utils.asList("&7When this object is over, where should", "&7 we go, what should be done next"),
			"fr_FR", Utils.asList("&7Quand cet objet est terminé, où va-t-on,", "&7 que fait-on ensuite"),
			"it_IT", Utils.asList("&7Quando questo oggetto è finito", "&7 cosa dovrebbe essere fatto"),
			"pt_BR", Utils.asList("&7Quando esse objeto acabar, para onde", "&7devemos ir, o que deve ser feito a seguir"),
			"zh_CN", Utils.asList("&7当这个任务目标结束时, ", "&7玩家该去哪里,该做什么"),
			"es_ES", Utils.asList("&7Cuando el objeto es terminado, donde", "&7 deberíamos ir, que deberíamos hacer")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_GOTOSTARTBRANCHESLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_GOTOSTARTBRANCHESLORE", file,
			"en_US", Utils.asList("&7When this object is over, what branches should", "&7 be started in addition to the regular goto"),
			"fr_FR", Utils.asList("&7Lorsque cet objet est terminé, quelles branches", "&7 devrait être démarrées en plus du goto normal"),
			"es_ES", Utils.asList("&7Cuándo el objetivo esta terminado, ¿Cuál rama debería", "&7 ser empezada en adición al regular goto?")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_GOTOSTARTINDIVIDUALBRANCHESLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_GOTOSTARTINDIVIDUALBRANCHESLORE", file,
			"en_US", Utils.asList("&7When this object is over, what branches should", "&7 be started for this player individually (for the last", "&7 player who completed the object)"),
			"fr_FR", Utils.asList("&7Lorsque cet objet est terminé, quelles branches", "&7 devrait être démarrées pour le joueur individuellement", "&7 (pour le dernier joueur qui a complété l'objet)"),
			"es_ES", Utils.asList("&7Cuándo el objetivo esta terminado, ¿Cuál rama debería", "&7 ser empezada para este jugador individial? (para el último", "&7 quien haya completado el objetivo)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_MESSAGELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_MESSAGELORE", file,
			"en_US", Utils.asList("&7Message sent when this object starts"),
			"fr_FR", Utils.asList("&7Message envoyé lorsque cet objet commence"),
			"it_IT", Utils.asList("&7Messaggio inviato all'avvio di questo oggetto"),
			"pt_BR", Utils.asList("&7Mensagem enviada quando este objeto é iniciado"),
			"zh_CN", Utils.asList("&7开始任务目标时发送的消息"),
			"es_ES", Utils.asList("&7Mensaje enviado por cuando este objeto comienza")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_SOUNDLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_SOUNDLORE", file,
			"en_US", Utils.asList("&7Sound played when this object starts"),
			"fr_FR", Utils.asList("&7Son joué lorsque cet objet commence"),
			"it_IT", Utils.asList("&7Suono riprodotto all'avvio di questo oggetto"),
			"pt_BR", Utils.asList("&7Som tocado quando este objeto começa"),
			"zh_CN", Utils.asList("&7开始任务目标时播放的音效"),
			"es_ES", Utils.asList("&7Sonido ejecutado cuando este objeto comienza")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_POSTMESSAGELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_POSTMESSAGELORE", file,
			"en_US", Utils.asList("&7Message sent when this object is over"),
			"fr_FR", Utils.asList("&7Message envoyé lorsque cet objet est terminé"),
			"it_IT", Utils.asList("&7Messaggio inviato quando questo oggetto è finito"),
			"pt_BR", Utils.asList("&7Mensagem enviada quando este objeto acabar"),
			"zh_CN", Utils.asList("&7结束任务目标时发送的消息"),
			"es_ES", Utils.asList("&7Mensaje enviado cuando este objeto comienza")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_POSTSOUNDLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_POSTSOUNDLORE", file,
			"en_US", Utils.asList("&7Sound played when this object is over"),
			"fr_FR", Utils.asList("&7Son joué lorsque cet objet est terminé"),
			"it_IT", Utils.asList("&7Suono riprodotto quando questo oggetto è finito"),
			"pt_BR", Utils.asList("&7Som tocado quando este objeto acabar"),
			"zh_CN", Utils.asList("&7结束任务目标时播放的音效"),
			"es_ES", Utils.asList("&7Sonido ejecutado cuando este objeto finaliza")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_WAITINGTIMELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_WAITINGTIMELORE", file,
			"en_US", Utils.asList("&7Time to wait before this object", "&7 starts (in seconds)"),
			"fr_FR", Utils.asList("&7Temps à attendre avant que cet", "&7 objet commence (en secondes)"),
			"it_IT", Utils.asList("&7Tempo da aspettare prima che l'obbiettivo", "&7 inizi (in secondi)"),
			"pt_BR", Utils.asList("&7Hora de esperar antes que este", "&7objeto comece (em segundos)"),
			"zh_CN", Utils.asList("&7在这个任务目标卡死前", "&7玩家需等待的时间(单位为秒)"),
			"es_ES", Utils.asList("&7Tiempo hasta que el objeto", "&7 comience (en segundos)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_ONLYFORROLELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_ONLYFORROLELORE", file,
			"en_US", Utils.asList("&7Should only a specific role be able to", "&7 progress that object (&eempty = disabled&7)"),
			"fr_FR", Utils.asList("&7Est-ce qu'un rôle spécifique uniquement", "&7 doit être autorisé à progresser cet objet", "&7 (&evide = désactivé&7)"),
			"pt_BR", Utils.asList("&7Deve apenas um papel específico ser capaz", "&7de progredir esse objeto (&eempty = disabled&7)"),
			"zh_CN", Utils.asList("&7是否只让特定的角色完成那个目标", "&7 (留空则不指定)"),
			"es_ES", Utils.asList("&7 Debería poder progresar el objeto", "&7(&evació = inhabilitado&7) unicamente un rol específico")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_TIMELIMITLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_TIMELIMITLORE", file,
			"en_US", Utils.asList("&7Limit of time before &etime_limit_fail_goto", "&7 is called (in seconds) (&e-1 = disabled&7)"),
			"fr_FR", Utils.asList("&7Limite de temps avant que &etime_limit_fail_goto", "&7 soit appelé (en secondes) (&e-1 = désactivé&7)"),
			"pt_BR", Utils.asList("&7Limite de tempo antes &etime_limit_fail_goto", "&7é chamado (em segundos) (&e-1 = disabled&7)"),
			"zh_CN", Utils.asList("&etime_limit_fail_goto&7前的时间限制的描述", "&7 (&e-1=disabled&7)"),
			"es_ES", Utils.asList("&7Límite de tiempo antes de que &etime_limit_fail_goto", "&7 sea llamado (en segundos) (&e-1 = inhabilitado&7)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_TIMELIMITFAILGOTOLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_TIMELIMITFAILGOTOLORE", file,
			"en_US", Utils.asList("&7Goto called if the &etime_limit &7is passed"),
			"fr_FR", Utils.asList("&7Goto appelé lorsque la &etime_limit &7est dépassée"),
			"pt_BR", Utils.asList("&7Vá para chamado se o &etime_limit &7é passado"),
			"zh_CN", Utils.asList("&7当&etime_limit &7超时后，goto到:"),
			"es_ES", Utils.asList("&7Goto(ir a) llamado cuando el &etime_limit &7ha pasado")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_CHANCELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_CHANCELORE", file,
			"en_US", Utils.asList("&7Chance percentage for this object to be", "&7 started (otherwise &6goto &7is directly", "&7 called) (0.0-100.0)"),
			"fr_FR", Utils.asList("&7Pourcentage de chance pour cet objet d'être", "&7 commencé (sinon &6goto &7est directement", "&7 appelé) (0.0-100.0)"),
			"it_IT", Utils.asList("&7Chance in percentuale per questo obbiettivo ", "&7 per essere inziato (altrimenti &6goto &7viene", "&7 chiamato direttamente) (0.0-100.0)"),
			"pt_BR", Utils.asList("&7Percentual de chance para este objeto ser", "&7iniciado (caso contrário &6vá para &7é chamado", "&7 diretamente) (0.0-100.0)"),
			"zh_CN", Utils.asList("&7开始这个任务目标的几率", "&7)未开始则直接执行&6goto &7", "&7 called) (0.0-100.0)"),
			"es_ES", Utils.asList("&7Chances(porcentaje) de que este objeto sea", "&7 iniciado (si no, &6goto &7 es directamente", "&7 llamado) (0.0-100.0)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_PROGRESSCHANCELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_PROGRESSCHANCELORE", file,
			"en_US", Utils.asList("&7Chance percentage for this object to be", "&7 progressed (when the progression could be", "&7 added) (0.0-100.0)"),
			"fr_FR", Utils.asList("&7Pourcentage de chance pour cet objet d'être", "&7 progressé (lorsque la progression pourrait", "&7 être augmentée) (0.0-100.0)"),
			"es_ES", Utils.asList("&7Porcentaje de chances de que este objeto", "&7 sea progresado (cuando la progresión", "&7 pueda ser añadida) (0.0-100.0)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_FORBIDDENLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_FORBIDDENLORE", file,
			"en_US", Utils.asList("&7Actions forbidden when this object is running"),
			"fr_FR", Utils.asList("&7Actions interdites quand cet objet est actif"),
			"it_IT", Utils.asList("&7Azioni vietate quando questo oggetto è in esecuzione"),
			"pt_BR", Utils.asList("&7Ações proibidas quando este objeto está em execução"),
			"zh_CN", Utils.asList("&7进行这个任务目标时禁止的行为"),
			"es_ES", Utils.asList("&7Acciones prohibidas cuando este objeto se esta ejecutando")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_LOCATIONLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_LOCATIONLORE", file,
			"en_US", Utils.asList("&7Miscallenous settings about where the object", "&7 should be done"),
			"fr_FR", Utils.asList("&7Divers paramètres à propos d'où cet objet", "&7 doit être exécuté"),
			"it_IT", Utils.asList("&7Impostazioni varie su dove ", "&7 l'obbiettivo dovrebbe essere fatto"),
			"pt_BR", Utils.asList("&7Configurações diversas sobre onde o objeto", "&7deve ser feito"),
			"zh_CN", Utils.asList("&7完成任务目标的", "&7杂项设置"),
			"es_ES", Utils.asList("&7Otras configuraciones sobre el objeto", "&7 debe ser realizado")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_CANCELEVENTLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_CANCELEVENTLORE", file,
			"en_US", Utils.asList("&7Should the event be cancelled"),
			"fr_FR", Utils.asList("&7Est-ce que l'event doit être annulé"),
			"it_IT", Utils.asList("&7L'evento dovrebbe essere cancellato"),
			"pt_BR", Utils.asList("&7O evento deve ser cancelado"),
			"zh_CN", Utils.asList("&7是否取消事件"),
			"es_ES", Utils.asList("&7Debería cancelarse el evento")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_CONDITIONSLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_CONDITIONSLORE", file,
			"en_US", Utils.asList("&7List of conditions"),
			"fr_FR", Utils.asList("&7Liste de conditions"),
			"it_IT", Utils.asList("&7Lista delle condizioni"),
			"pt_BR", Utils.asList("&7Lista de condições"),
			"zh_CN", Utils.asList("&7条件列表"),
			"es_ES", Utils.asList("&7Lista de condiciones")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_PROGRESSCONDITIONSLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_PROGRESSCONDITIONSLORE", file,
			"en_US", Utils.asList("&7List of conditions required to progress the object"),
			"fr_FR", Utils.asList("&7Liste de conditions requises pour progresser l'objet"),
			"es_ES", Utils.asList("&7Lista de condiciones requeridas para progresar el objeto")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_CONDITIONSREQUIREDVALIDLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_CONDITIONSREQUIREDVALIDLORE", file,
			"en_US", Utils.asList("&7How many conditions needs to be valid"),
			"fr_FR", Utils.asList("&7Combien de conditions doivent être valides"),
			"pt_BR", Utils.asList("&7Quantas condições precisam ser válidas"),
			"zh_CN", Utils.asList("&7多少个条件需要被满足"),
			"es_ES", Utils.asList("&7Cuantas condiciones deben ser válidas")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_CONDITIONSREQUIREDNOTVALIDLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_CONDITIONSREQUIREDNOTVALIDLORE", file,
			"en_US", Utils.asList("&7How many conditions needs to be NOT valid"),
			"fr_FR", Utils.asList("&7Combien de conditions doivent être NON valides"),
			"pt_BR", Utils.asList("&7Quantas condições precisam NÃO ser válidas"),
			"zh_CN", Utils.asList("&7多少个条件需要不满足"),
			"es_ES", Utils.asList("&7Cuantas condiciones deben ser inválidas")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_CONDITIONSGOTOIFNOTVALIDLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_CONDITIONSGOTOIFNOTVALIDLORE", file,
			"en_US", Utils.asList("&7If specified, and if the conditions are", "&7 not completed, this goto will be called"),
			"fr_FR", Utils.asList("&7Si spécifié, et si les conditions ne sont", "&7 pas complétées, ce goto sera appelé"),
			"it_IT", Utils.asList("&7Se specificato, e se le condizioni non sono", "&7 complete, il goto sarà chiamato"),
			"pt_BR", Utils.asList("&7Se especificado, e se as condições", "&7não forem completadas, isso irá se chamar"),
			"zh_CN", Utils.asList("&7如果设置了这项, 如条件未完成,", "&7将执行这个goto"),
			"es_ES", Utils.asList("&7Si está especificado y las condiciones", "&7 no están completas, el goto será cancelado")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_CONDITIONSGENERALERRORMESSAGELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_CONDITIONSGENERALERRORMESSAGELORE", file,
			"en_US", Utils.asList("&7If this is specified, then this message will be", "&7 sent if the conditions are not completed", "&7 instead of all the conditions error messages"),
			"fr_FR", Utils.asList("&7Si ceci est spécifié, alors ce message sera", "&7 envoyé si les conditions ne sont pas complétées", "&7 au lieu de tous les messages d'erreurs des conditions"),
			"es_ES", Utils.asList("&7Si esto es especificado, entonces este mensaje será", "&7 enviado si las condiciones no están completas", "&7 en vez de los mensajes de error de todas las condiciones")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_CHOICETEXTLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_CHOICETEXTLORE", file,
			"en_US", Utils.asList("&7Clickeable text for this divergence"),
			"fr_FR", Utils.asList("&7Texte clickable pour cette divergence"),
			"it_IT", Utils.asList("&7Testo cliccabile per questa divergenza"),
			"pt_BR", Utils.asList("&7Texto clicável para essa divergência"),
			"zh_CN", Utils.asList("&7这个分支的可点击文本信息"),
			"es_ES", Utils.asList("&7Texto clickeable para esta divergencia")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_CHOICEREDOTEXTLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_CHOICEREDOTEXTLORE", file,
			"en_US", Utils.asList("&7Clickeable text for this divergence, displayed when", "&7 the player already clicked it once before"),
			"fr_FR", Utils.asList("&7Texte clickable pour cette divergence, affiché lorsque", "&7 le joueur l'a déjà cliqué une fois auparavant"),
			"it_IT", Utils.asList("&7Testo cliccabile per questa divergenza, visualizzato quando", "&7 il giocatore l'ha già fatto una volta"),
			"pt_BR", Utils.asList("&7Texto clicável para essa divergência, exibido quando", "&7o jogador já clicou uma vez antes"),
			"zh_CN", Utils.asList("&7这个分支的可点击文本信息,", "&7在玩家已点击一次后显示的信息"),
			"es_ES", Utils.asList("&7Texto clickeable para esta divergencia", "&7 cuando el jugador ya lo ha clickeado antes")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_CHOICEGOTOLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_CHOICEGOTOLORE", file,
			"en_US", Utils.asList("&7Where should we go when this choice is clicked"),
			"fr_FR", Utils.asList("&7Où doit-on aller lorsque ce choix est cliqué"),
			"it_IT", Utils.asList("&7Dove dovremmo andare quando viene cliccata questa scelta"),
			"pt_BR", Utils.asList("&7Para onde devemos ir quando esta escolha é clicada"),
			"zh_CN", Utils.asList("&7如果点击这一抉择则执行什么"),
			"es_ES", Utils.asList("&7A donde debería ir cuando la opción es elegida?")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_CHOICECONDITIONSLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_CHOICECONDITIONSLORE", file,
			"en_US", Utils.asList("&7List of conditions for the choice to appear"),
			"fr_FR", Utils.asList("&7Liste de conditions pour que le choix apparaisse"),
			"it_IT", Utils.asList("&7Elenco delle condizioni per la scelta di apparire"),
			"pt_BR", Utils.asList("&7Lista de condições para a escolha aparecer"),
			"zh_CN", Utils.asList("&7出现抉择的条件列表"),
			"es_ES", Utils.asList("&7Lista de condiciones para que aparezca la opción")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_PHYSICALCHOICEOBJECTLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_PHYSICALCHOICEOBJECTLORE", file,
			"en_US", Utils.asList("&7Action to do for this divergence"),
			"fr_FR", Utils.asList("&7Action à faire pour cette divergence"),
			"pt_BR", Utils.asList("&7Ação a fazer por esta divergência"),
			"es_ES", Utils.asList("&7La acción para realizar para esta divergencia")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_PHYSICALCHOICECONDITIONSLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_PHYSICALCHOICECONDITIONSLORE", file,
			"en_US", Utils.asList("&7List of conditions for the choice to appear"),
			"fr_FR", Utils.asList("&7Liste de conditions pour que le choix apparaisse"),
			"it_IT", Utils.asList("&7Elenco delle condizioni per la scelta di apparire"),
			"pt_BR", Utils.asList("&7Lista de condições para a escolha aparecer"),
			"zh_CN", Utils.asList("&7出现抉择的条件列表"),
			"es_ES", Utils.asList("&7Lista de condiciones para que aparezca la opción")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_PHYSICALCHOICEGOTOLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_PHYSICALCHOICEGOTOLORE", file,
			"en_US", Utils.asList("&7Where should we go when this choice is done"),
			"fr_FR", Utils.asList("&7Où doit-on aller lorsque ce choix est effectué"),
			"pt_BR", Utils.asList("&7Para onde devemos ir quando esta escolha é feita"),
			"zh_CN", Utils.asList("&7当这个选择完成时，我们应该去哪"),
			"es_ES", Utils.asList("&7A donde deberíamos ir cuando la elección haya sido hecha")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_REPEATDELAYLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_REPEATDELAYLORE", file,
			"en_US", Utils.asList("&7The choice will resend itself in the chat", "&7 every X seconds"),
			"fr_FR", Utils.asList("&7Le choix sera renvoyé dans le chat toutes", "&7 les X secondes"),
			"it_IT", Utils.asList("&7La scelta sarà rinviata nella chat", "&7 ogni X secondi"),
			"pt_BR", Utils.asList("&7A escolha será reenviada no chat", "&7a cada X segundos"),
			"zh_CN", Utils.asList("&7抉择信息会在每 X 秒后", "&7发送到聊天框内"),
			"es_ES", Utils.asList("&7La elección sera reenviada al chat", "&7 cada X segundos")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_DIVERGENCESLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_DIVERGENCESLORE", file,
			"en_US", Utils.asList("&7List of choices that the player can click"),
			"fr_FR", Utils.asList("&7Liste de choix que ce joueur peut cliquer"),
			"it_IT", Utils.asList("&7Elenco delle scelte a cui il giocatore può fare click"),
			"pt_BR", Utils.asList("&7Lista de opções que o jogador pode clicar"),
			"zh_CN", Utils.asList("&7玩家可点击的抉择列表"),
			"es_ES", Utils.asList("&7Lista de opciones que el jugador puede clickear")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_DIVERGENCESPHYSICALLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_DIVERGENCESPHYSICALLORE", file,
			"en_US", Utils.asList("&7List of actions that the player can choose"),
			"fr_FR", Utils.asList("&7Liste d'actions que le joueur peut choisir"),
			"pt_BR", Utils.asList("&7Lista de ações que o jogador pode escolher"),
			"zh_CN", Utils.asList("&7玩家可以执行的动作列表"),
			"es_ES", Utils.asList("&7Lista de acciones que el jugador puede elegir")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_GROUPREQUIREDOBJECTSLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_GROUPREQUIREDOBJECTSLORE", file,
			"en_US", Utils.asList("&7How many objects should be completed for this object", "&7 to be completed"),
			"fr_FR", Utils.asList("&7Combien d'objets doivent être complétés pour que cet", "&7 objet soit complété"),
			"it_IT", Utils.asList("&7Quanti obbiettivi dovrebbero essere completati ", "&7 per completare questo obbiettivo"),
			"pt_BR", Utils.asList("&7Quantos objetos devem ser preenchidos para este objeto", "&7ser completado"),
			"zh_CN", Utils.asList("&7完成这个任务目标所需的", "&7任务目标数"),
			"es_ES", Utils.asList("&7Cuantos objetos pueden ser completados para que este objeto", "&7 se considere completado")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_GROUPOBJECTSLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_GROUPOBJECTSLORE", file,
			"en_US", Utils.asList("&7The objects for this group"),
			"fr_FR", Utils.asList("&7Les objets pour ce groupe"),
			"it_IT", Utils.asList("&7Gli oggetti per questo gruppo"),
			"pt_BR", Utils.asList("&7Os objetos para este grupo"),
			"zh_CN", Utils.asList("&7这一组的任务目标"),
			"es_ES", Utils.asList("&7Los objetos para este grupo")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_EXECUTIONORDERLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_EXECUTIONORDERLORE", file,
			"en_US", Utils.asList("&7Should the objects be completed in the specified", "&7 order, or freely"),
			"fr_FR", Utils.asList("&7Est-ce que les objets doivent être complétés dans", "&7 l'ordre spécifié, ou bien librement"),
			"it_IT", Utils.asList("&7Gli obbiettivi devono essere completati nell'ordine", "&7 specificato, o liberamente"),
			"pt_BR", Utils.asList("&7Os objetos devem ser preenchidos na ordem", "&7especificada ou livremente"),
			"zh_CN", Utils.asList("&7任务目标是否需", "&7按顺序完成"),
			"es_ES", Utils.asList("&7Deberían ser los objetos completados en un", "&7 orden específico o libremente?")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_RANDOMOBJECTSLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_RANDOMOBJECTSLORE", file,
			"en_US", Utils.asList("&7List of things that can randomly selected", "&7Format is the same way as a &6goto &7setting"),
			"fr_FR", Utils.asList("&7Liste de choses qui peuvent être sélectionnées aléatoirement", "&7Formattez le de la même manière qu'un paramètre &6goto"),
			"it_IT", Utils.asList("&7Lista di cose che possono essere selezionate random", "&7Il formato è lo stesso di un &6goto"),
			"pt_BR", Utils.asList("&7Lista de coisas que podem ser selecionadas aleatoriamente", "&7O formato é o mesmo que &6ir para a &7configuração"),
			"zh_CN", Utils.asList("&7可随机选择的列表", "&7格式和&6goto &7设置一样"),
			"es_ES", Utils.asList("&7Lista de cosas que pueden ser seleccionadas al azar", "&7Posee el mismo formato que la configuración &6goto")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_RANDOMALLDONEGOTOLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_RANDOMALLDONEGOTOLORE", file,
			"en_US", Utils.asList("&7If this setting is specified, the plugin will", "&7 not select a random OBJECT/BRANCH that was already", "&7 completed once. If there are no more options", "&7 available, this goto will be called."),
			"fr_FR", Utils.asList("&7Si ce paramètre est spécifié, le plugin ne", "&7 sélectionnera pas un OBJECT/BRANCH aléatoire qui a", "&7 déjà été complété une fois. S'il n'y a plus", "&7 d'options disponibles, ce goto sera appelé."),
			"it_IT", Utils.asList("&7Se questa impostazione è specificata, il plugin lo farà", "&7 non selezionare un OGGETTO / RAMO casuale che era già", "&7 completato una volta. Se non ci sono più opzioni", "&7 disponibile, questo goto sarà chiamato."),
			"pt_BR", Utils.asList("&7Se esta configuração for especificada, o plugin ", "&7não selecionará um OBJECT / BRANCH aleatório", "&7que já tenha sido concluído uma vez. Se não ", "&7houver mais opções disponíveis, isso vai ser chamado."),
			"zh_CN", Utils.asList("&7如果设置了这项, 插件", "&7不会随机选择", "&7已完成的任务目标/任务分支. 如果没有更多可用选项", "&7则执行这个goto."),
			"es_ES", Utils.asList("&7Si esta configuración es especificada, el plugin", "&7 no seleccionara al azar a un objeto/rama, que", "&7 ya hayan sido completados una vez. Si no hay mas opciones", "&7 el goto será cancelado.")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_INVENTORYTYPELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_INVENTORYTYPELORE", file,
			"en_US", Utils.asList("&7Type of inventory"),
			"fr_FR", Utils.asList("&7Type d'inventaire"),
			"it_IT", Utils.asList("&7Tipo di inventario"),
			"pt_BR", Utils.asList("&7Tipo de inventário"),
			"zh_CN", Utils.asList("&7背包类型"),
			"es_ES", Utils.asList("&7Tipo de inventario")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_MANIPULATIONTYPELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_MANIPULATIONTYPELORE", file,
			"en_US", Utils.asList("&7Type of manipulation"),
			"fr_FR", Utils.asList("&7Type de manipulation"),
			"it_IT", Utils.asList("&7Tipo di manipulazione"),
			"pt_BR", Utils.asList("&7Tipo de manipulação"),
			"zh_CN", Utils.asList("&7操作类型"),
			"es_ES", Utils.asList("&7Tipo de manipulación")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_CHATMESSAGELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_CHATMESSAGELORE", file,
			"en_US", Utils.asList("&7Text the chat message must contains"),
			"fr_FR", Utils.asList("&7Text que le message dans le chat doit contenir"),
			"it_IT", Utils.asList("&7Testo che il messaggio di chat deve contenere"),
			"pt_BR", Utils.asList("&7Texto que a mensagem de bate-papo deve conter"),
			"zh_CN", Utils.asList("&7聊天信息必须包含的内容"),
			"es_ES", Utils.asList("&7Texto que debe contener el mensaje(de chat)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_CHATVARIABLELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_CHATVARIABLELORE", file,
			"en_US", Utils.asList("&7Variable in which the message will be stocked"),
			"fr_FR", Utils.asList("&7Variable dans laquelle le message sera stocké"),
			"it_IT", Utils.asList("&7Variabile in cui il messaggio sarà immagazzinato"),
			"pt_BR", Utils.asList("&7Variável na qual a mensagem será armazenada"),
			"zh_CN", Utils.asList("&7存储消息的变量"),
			"es_ES", Utils.asList("&7Variable en la cual el mensaje(de chat) sera contenido")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_CHATMINLENGTHLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_CHATMINLENGTHLORE", file,
			"en_US", Utils.asList("&7Minimum size for the chat message"),
			"fr_FR", Utils.asList("&7Longueur minimum pour le message dans le chat"),
			"it_IT", Utils.asList("&7Dimensione minima per il messaggio di chat"),
			"pt_BR", Utils.asList("&7Tamanho mínimo da mensagem de bate-papo"),
			"zh_CN", Utils.asList("&7最短聊天消息"),
			"es_ES", Utils.asList("&7Tamaño mínimo para el mensaje(de chat)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_CHATMAXLENGTHLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_CHATMAXLENGTHLORE", file,
			"en_US", Utils.asList("&7Size limit for the chat message"),
			"fr_FR", Utils.asList("&7Limite de longueur pour le message dans le chat"),
			"it_IT", Utils.asList("&7Limite di dimensioni per il messaggio di chat"),
			"pt_BR", Utils.asList("&7Limite de tamanho da mensagem de bate-papo"),
			"zh_CN", Utils.asList("&7聊天消息限制"),
			"es_ES", Utils.asList("&7Límite de tamaño para el mensaje(de chat)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_CHATDISALLOWEDWORDSLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_CHATDISALLOWEDWORDSLORE", file,
			"en_US", Utils.asList("&7List of words that the player can't write"),
			"fr_FR", Utils.asList("&7Liste de mots que le joueur ne peut pas écrire"),
			"it_IT", Utils.asList("&7Elenco di parole che il giocatore non può scrivere"),
			"pt_BR", Utils.asList("&7Lista de palavras que o jogador não pode escrever"),
			"zh_CN", Utils.asList("&7玩家无法说的话"),
			"es_ES", Utils.asList("&7Lista de palabras que el jugador no puede escribir")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_VOTESITELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_VOTESITELORE", file,
			"en_US", Utils.asList("&7List of sites that are allowed"),
			"fr_FR", Utils.asList("&7Liste de sites qui sont autorisés"),
			"es_ES", Utils.asList("&7Lista de sitios cuales está permitida")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_BUCKETTYPELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_BUCKETTYPELORE", file,
			"en_US", Utils.asList("&7Type of bucket"),
			"fr_FR", Utils.asList("&7Type de seau"),
			"it_IT", Utils.asList("&7Tipo di secchio"),
			"pt_BR", Utils.asList("&7Tipo de balde"),
			"zh_CN", Utils.asList("&7桶类型"),
			"es_ES", Utils.asList("&7Tipo de balde")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_CLICKTYPELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_CLICKTYPELORE", file,
			"en_US", Utils.asList("&7Type of click"),
			"fr_FR", Utils.asList("&7Type de clic"),
			"it_IT", Utils.asList("&7Tipo di click"),
			"pt_BR", Utils.asList("&7Tipo de clique"),
			"zh_CN", Utils.asList("&7点击类型"),
			"es_ES", Utils.asList("&7Tipo de click")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_IGNORESILKTOUCHLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_IGNORESILKTOUCHLORE", file,
			"en_US", Utils.asList("&7Should blocks breaked with a silk touch pickaxe", "&7 be ignored"),
			"fr_FR", Utils.asList("&7Est-ce que les blocs cassés avec une pioche silk", "&7 touch doivent être ignorés"),
			"it_IT", Utils.asList("&7Se i blocchi si rompono con il tocco di velluto", "&7 sarà ignorato"),
			"pt_BR", Utils.asList("&7Se os blocos quebrados com uma picareta de toque de seda", "&7forem ignorados"),
			"zh_CN", Utils.asList("&7是否忽略", "&7用精准采集破坏的方块"),
			"es_ES", Utils.asList("&7Deberían ignorarse los bloques rotos con", "&7 un pico con el encantamiento SilkTouch")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_IGNORESAMEBLOCKDELAYLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_IGNORESAMEBLOCKDELAYLORE", file,
			"en_US", Utils.asList("&7Should this block be ignored if the action", "&7 is repeated on it under that delay"),
			"fr_FR", Utils.asList("&7Est-ce que ce bloc doit être ignoré si l'action", "&7 est répétée dessus sous ce delay"),
			"es_ES", Utils.asList("&7Debería ignorarse el bloque si la acción", "&7 es repetida debajo del retraso")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_IGNORESAMEBPLAYERDELAYLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_IGNORESAMEBPLAYERDELAYLORE", file,
			"en_US", Utils.asList("&7Should this player be ignored if the action", "&7 is repeated on it under that delay"),
			"fr_FR", Utils.asList("&7Est-ce que ce joueur doit être ignoré si l'action", "&7 est répétée dessus sous ce delay"),
			"es_ES", Utils.asList("&7Debería ignorarse el jugador si la acción", " es repetida debajo del retraso")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_VILLAGERGIVENITEMSLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_VILLAGERGIVENITEMSLORE", file,
			"en_US", Utils.asList("&7What items should be given in the trade", "&7 (set no items for any trade)"),
			"fr_FR", Utils.asList("&7Quels items devraient être donnés dans l'échange", "&7 (ne mettez aucun item pour tous les échanges)"),
			"es_ES", Utils.asList("&7Que items deberían darse en el trade", "&7 (no coloque ningun item para cualquier trade)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_VILLAGERRECEIVEDITEMSLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_VILLAGERRECEIVEDITEMSLORE", file,
			"en_US", Utils.asList("&7What items should be received in the trade", "&7 (set no items for any trade)"),
			"fr_FR", Utils.asList("&7Quels items devraient être reçus dans l'échange", "&7 (ne mettez aucun item pour tous les échanges)"),
			"es_ES", Utils.asList("&7Que items deberían recibirse", "&7 (no coloque ningun item para cualquier trade)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_CAUGHTTOLERANCELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_CAUGHTTOLERANCELORE", file,
			"en_US", Utils.asList("&7What can the player grab (fish and/or", "&7 entity (including dropped items))"),
			"fr_FR", Utils.asList("&7Qu'est-ce que le joueur peut attrabber", "&7 (poisson ou entités (y compris les items droppés))"),
			"es_ES", Utils.asList("&7Que puede agarrar el jugador (pescando o", "&7 a partir de entidades (incluyendo items tirados))")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_ENDHEALTHLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_ENDHEALTHLORE", file,
			"en_US", Utils.asList("&7Health that the player must have at the end"),
			"fr_FR", Utils.asList("&7Vie que le joueur doit avoir à la fin"),
			"it_IT", Utils.asList("&7Salute che il giocatore deve avere alla fine"),
			"pt_BR", Utils.asList("&7Saúde que o jogador deve ter no final"),
			"zh_CN", Utils.asList("&7在最后玩家所需的生命值"),
			"es_ES", Utils.asList("&7Vida que el jugador debe poseer en el final")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_WALKDISTANCELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_WALKDISTANCELORE", file,
			"en_US", Utils.asList("&7Distance to walk"),
			"fr_FR", Utils.asList("&7Distance à marcher"),
			"it_IT", Utils.asList("&7Distanza da percorrere"),
			"pt_BR", Utils.asList("&7Distância para caminhar"),
			"zh_CN", Utils.asList("&7移动距离"),
			"es_ES", Utils.asList("&7Distancia a caminar")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_SPRINTDISTANCELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_SPRINTDISTANCELORE", file,
			"en_US", Utils.asList("&7Distance to sprint"),
			"fr_FR", Utils.asList("&7Distance à courir"),
			"it_IT", Utils.asList("&7Distanza dallo sprint"),
			"pt_BR", Utils.asList("&7Distância para sprint"),
			"zh_CN", Utils.asList("&7冲刺距离"),
			"es_ES", Utils.asList("&7Distancia a correr")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_VEHICLEDISTANCELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_VEHICLEDISTANCELORE", file,
			"en_US", Utils.asList("&7Distance to travel within a vehicle"),
			"fr_FR", Utils.asList("&7Distance à parcourir en véhicule"),
			"it_IT", Utils.asList("&7Distanza da percorrere all'interno di un veicolo"),
			"pt_BR", Utils.asList("&7Distância para viajar dentro de um veículo"),
			"zh_CN", Utils.asList("&7载具航程"),
			"es_ES", Utils.asList("&7Distancia a viajar en vehículo")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_WALKTYPELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_WALKTYPELORE", file,
			"en_US", Utils.asList("&7Type of walk (related to &6location&7)"),
			"fr_FR", Utils.asList("&7Type de marche (par rapport à &6location&7)"),
			"it_IT", Utils.asList("&7Tipo di camminata (relazionata alla &6posizione&7)"),
			"pt_BR", Utils.asList("&7Tipo de caminhada (relacionado ao &6local&7)"),
			"zh_CN", Utils.asList("&7移动类型 (与 &6地点&7有关)"),
			"es_ES", Utils.asList("&7Tipo de caminata (relacionada con &6localización&7)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_TIMELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_TIMELORE", file,
			"en_US", Utils.asList("&7Amount of time to wait (in seconds)"),
			"fr_FR", Utils.asList("&7Temps à attendre (en seconds)"),
			"it_IT", Utils.asList("&7Quantità di tempo di attesa (in secondi)"),
			"pt_BR", Utils.asList("&7Quantidade de tempo a esperar (em segundos)"),
			"zh_CN", Utils.asList("&7等待时间 (单位为秒)"),
			"es_ES", Utils.asList("&7Cantidad del tiempo a esperar(en segundos)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_TIMESNEAKLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_TIMESNEAKLORE", file,
			"en_US", Utils.asList("&7Amount of time to sneak (in seconds)"),
			"fr_FR", Utils.asList("&7Temps à s'accroupir (en seconds)"),
			"it_IT", Utils.asList("&7Quantità di tempo per intrufolarsi (in secondi)"),
			"pt_BR", Utils.asList("&7Quantidade de tempo para esgueirar-se (em segundos)"),
			"zh_CN", Utils.asList("&7潜行时间 (单位为秒)"),
			"es_ES", Utils.asList("&7Cantidad de tiempo a agacharse (en segundos)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_VEHICELTYPELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_VEHICLETYPELORE", file,
			"en_US", Utils.asList("&7Type of vehicle"),
			"fr_FR", Utils.asList("&7Type de véhicule")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_PROJECTILETYPELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_PROJECTILETYPELORE", file,
			"en_US", Utils.asList("&7Type of projectile"),
			"fr_FR", Utils.asList("&7Type de projectile"),
			"it_IT", Utils.asList("&7Tipo di proiettile"),
			"pt_BR", Utils.asList("&7Tipo de projétil"),
			"zh_CN", Utils.asList("&7抛射物类型"),
			"es_ES", Utils.asList("&7Tipo de proyectil")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_TREETYPELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_TREETYPELORE", file,
			"en_US", Utils.asList("&7Type of tree"),
			"fr_FR", Utils.asList("&7Type d'arbre"),
			"pt_BR", Utils.asList("&7Tipo de árvore"),
			"zh_CN", Utils.asList("&7树的类型"),
			"es_ES", Utils.asList("&7Tipo de árbol")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_EFFECTTYPELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_EFFECTTYPELORE", file,
			"en_US", Utils.asList("&7Type of potion effect"),
			"fr_FR", Utils.asList("&7Type d'effet de potion"),
			"it_IT", Utils.asList("&7Tipo di effetto della pozione"),
			"pt_BR", Utils.asList("&7Tipo de efeito de poção"),
			"zh_CN", Utils.asList("&7药水效果类型"),
			"es_ES", Utils.asList("&7Tipo de efecto de poción")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_FAILGOTOPRESSUREPLATELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_FAILGOTOPRESSUREPLATELORE", file,
			"en_US", Utils.asList("&7If the player doesn't press the right", "&7 pressure plate, this goto will be called"),
			"fr_FR", Utils.asList("&7Si le joueur n'appuie pas sur la bonne", "&7 plaque de pression, ce goto sera appelé"),
			"it_IT", Utils.asList("&7Se il giocatore non preme la piastra di pressione giusta,", "&7 verrà chiamato questo goto"),
			"pt_BR", Utils.asList("&7Se o jogador não apertar a placa de pressão", "&7certa, isso vai ser chamado"),
			"zh_CN", Utils.asList("&7如果玩家没有", "&7踩上正确的压力版, 将执行这个goto"),
			"es_ES", Utils.asList("&7Si el jugador no presiona la placa de presión correcta", "&7 este goto será cancelado")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_PLAYERNAMELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_PLAYERNAMELORE", file,
			"en_US", Utils.asList("&7Name of player to kill"),
			"fr_FR", Utils.asList("&7Nom du joueur à tuer"),
			"it_IT", Utils.asList("&7Nome del giocatore da uccidere"),
			"pt_BR", Utils.asList("&7Nome do jogador a matar"),
			"zh_CN", Utils.asList("&7需击杀的玩家的名字"),
			"es_ES", Utils.asList("&7Nombre del jugador a matar")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_VARIABLELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_VARIABLELORE", file,
			"en_US", Utils.asList("&7The variable to modify"),
			"fr_FR", Utils.asList("&7La variable à modifier"),
			"it_IT", Utils.asList("&7La variabile da modificare"),
			"pt_BR", Utils.asList("&7A variável a modificar"),
			"zh_CN", Utils.asList("&7调节的变量"),
			"es_ES", Utils.asList("&7Nombre de la variable a modificar")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_VALUELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_VALUELORE", file,
			"en_US", Utils.asList("&7The modifier value"),
			"fr_FR", Utils.asList("&7La valeur modifiante"),
			"it_IT", Utils.asList("&7Il valore del modificatore"),
			"pt_BR", Utils.asList("&7O valor do modificador"),
			"zh_CN", Utils.asList("&7调节器数值"),
			"es_ES", Utils.asList("&7Valor del modificador")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_LEADERONLYLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_LEADERONLYLORE", file,
			"en_US", Utils.asList("&7Should the action be performed only for", "&7 the quest leader"),
			"fr_FR", Utils.asList("&7Est-ce que l'action doit être exécutée", "&7 uniquement pour le leader de la quête"),
			"it_IT", Utils.asList("&7L'azione deve essere eseguita solo per", "&7 il leader della missione"),
			"pt_BR", Utils.asList("&7A ação deve ser executada apenas para", "&7o líder da missão"),
			"zh_CN", Utils.asList("&7是否只有任务队长", "&7才能执行这个行为"),
			"es_ES", Utils.asList("&7Debería realizarse esta acción", "&7 unicamente para el líder de misión")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_PARTICLETYPELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_PARTICLETYPELORE", file,
			"en_US", Utils.asList("&7Type of particle"),
			"fr_FR", Utils.asList("&7Type de particule"),
			"it_IT", Utils.asList("&7Tipo di particelle"),
			"pt_BR", Utils.asList("&7Tipo de partícula"),
			"zh_CN", Utils.asList("&7粒子效果乐西"),
			"es_ES", Utils.asList("&7Tipo de partícula")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_PARTICLEQUESTPLAYERSONLYLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_PARTICLEQUESTPLAYERONLYLORE", file,
			"en_US", Utils.asList("&7Should the particles be seen only by the", "&7 quest players"),
			"fr_FR", Utils.asList("&7Est-ce que les particules doivent être", "&7 visibles uniquement pour les joueurs de la quête")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_MOBTELEPORTTOLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_MOBTELEPORTTOLORE", file,
			"en_US", Utils.asList("&7Where should the mobs be teleported"),
			"fr_FR", Utils.asList("&7Où est-ce que les mobs doivent être téléportés"),
			"it_IT", Utils.asList("&7Dove dovrebbero essere teletrasportati i mob"),
			"pt_BR", Utils.asList("&7Onde os mobs deveriam ser teleportadas"),
			"zh_CN", Utils.asList("&7怪物应该被传送到哪里"),
			"es_ES", Utils.asList("&7Donde deberían tele-transportarse los mobs")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_QUESTLIMITEDMOBLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_QUESTLIMITEDMOBLORE", file,
			"en_US", Utils.asList("&7Should the PvE be restricted to the quest", "&7 players for the spawned mobs"),
			"fr_FR", Utils.asList("&7Est-ce que le PvE doit être restreint aux", "&7 joueurs de la quête pour les mobs spawnés"),
			"it_IT", Utils.asList("&7Il PvE dovrebbe essere limitato ai giocatori della quest", "&7 per i mob spawnati"),
			"pt_BR", Utils.asList("&7O PvE deve ser restrito aos jogadores da missão", "&7para os mobs gerados"),
			"zh_CN", Utils.asList("&7是否在这个任务中限制", "&7生成的怪物和玩家间的PvE"),
			"es_ES", Utils.asList("&7Debería restringirse el PVE de los mobs generados", "&7durante la misión a los jugadores que la están realizando")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_LIGHTNINGDAMAGELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_LIGHTNINGDAMAGELORE", file,
			"en_US", Utils.asList("&7Should the lightning strike deal damage", "&7 to players"),
			"fr_FR", Utils.asList("&7Est-ce que la foudre doit faire des dégâts", "&7 aux joueurs"),
			"it_IT", Utils.asList("&7Se il colpo di fulmine infligge danni ai giocatori"),
			"pt_BR", Utils.asList("&7O raio deve causar dano", "&7para jogadores"),
			"zh_CN", Utils.asList("&7雷击是否", "&7对玩家造成伤害"),
			"es_ES", Utils.asList("&7Deberían dañar los truenos", "&7 a los jugadores?")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_ENTRYIDLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_ENTRYIDLORE", file,
			"en_US", Utils.asList("&7Id of entry"),
			"fr_FR", Utils.asList("&7Id de l'entrée"),
			"it_IT", Utils.asList("&7Id dell'entrata"),
			"pt_BR", Utils.asList("&7Id de entrada"),
			"zh_CN", Utils.asList("&7入口Id"),
			"es_ES", Utils.asList("&7Id de la entrada")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_ENTRYTITLELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_ENTRYTITLELORE", file,
			"en_US", Utils.asList("&7Title of entry"),
			"fr_FR", Utils.asList("&7Titre de l'entrée"),
			"it_IT", Utils.asList("&7Titolo di entrata"),
			"pt_BR", Utils.asList("&7Titulo de entrada"),
			"zh_CN", Utils.asList("&7入口标题"),
			"es_ES", Utils.asList("&7Id de la entrada")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_ENTRYDETAILLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_ENTRYDETAILLORE", file,
			"en_US", Utils.asList("&7Details of entry"),
			"fr_FR", Utils.asList("&7Détails de l'entrée"),
			"it_IT", Utils.asList("&7Dettagli dell'entrata"),
			"pt_BR", Utils.asList("&7Detalhes da entrada"),
			"zh_CN", Utils.asList("&7入口详细设置"),
			"es_ES", Utils.asList("&7Detalles de la entrada")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_PREVENTABANDONMENTLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_PREVENTABANDONMENTLORE", file,
			"en_US", Utils.asList("&7Should the players be prevented to drop", "&7 or move the item to a container"),
			"fr_FR", Utils.asList("&7Est-ce que les joueurs doivent être empêchés", "&7 d'abandonner ou de bouger l'item vers", "&7 un conteneur"),
			"it_IT", Utils.asList("&7Dovrebbe essere impedito ai giocatori di lasciare cadere", "&7 o spostare l'oggetto in un contenitore"),
			"pt_BR", Utils.asList("&7Os jogadores devem ser impedidos de dropar", "&7ou mover o item para um contêiner"),
			"zh_CN", Utils.asList("&7玩家是否", "&7无法移动容器内的物品"),
			"es_ES", Utils.asList("&7Debería evitarse que los jugadores tiren", "&7 o muevan items a un container")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_FIREWORKPOWERLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_FIREWORKPOWERLORE", file,
			"en_US", Utils.asList("&7Power of firework"),
			"fr_FR", Utils.asList("&7Puissance du feu d'artifice"),
			"it_IT", Utils.asList("&7Potenza del razzetto"),
			"pt_BR", Utils.asList("&7Power of firework"),
			"zh_CN", Utils.asList("&7烟花强度"),
			"es_ES", Utils.asList("&7Poder de los fuegos artificiales")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_FIREWORKTYPELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_FIREWORKTYPELORE", file,
			"en_US", Utils.asList("&7Type of firework"),
			"fr_FR", Utils.asList("&7Type du feu d'artifice"),
			"it_IT", Utils.asList("&7Tipo di razzetto"),
			"pt_BR", Utils.asList("&7Tipo de firework"),
			"zh_CN", Utils.asList("&7烟花类型"),
			"es_ES", Utils.asList("&7Tipo de fuego artificial")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_COLORLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_COLORLORE", file,
			"en_US", Utils.asList("&7Color of firework"),
			"fr_FR", Utils.asList("&7Couleur du feu d'artifice"),
			"it_IT", Utils.asList("&7Colore del razzetto"),
			"pt_BR", Utils.asList("&7Color of firework"),
			"zh_CN", Utils.asList("&7烟花类型"),
			"es_ES", Utils.asList("&7Color del fuego artificial")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_FADECOLORLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_FADECOLORLORE", file,
			"en_US", Utils.asList("&7Fade color of firework"),
			"fr_FR", Utils.asList("&7Couleur d'effacement du feu d'artifice"),
			"it_IT", Utils.asList("&7Dissolvenza del razzetto"),
			"pt_BR", Utils.asList("&7Fade color of firework"),
			"zh_CN", Utils.asList("&7烟花淡出类型"),
			"es_ES", Utils.asList("&7Desvanecimiento del color del fuego artificial")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_FLICKERLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_FLICKERLORE", file,
			"en_US", Utils.asList("&7Should the firework flicker"),
			"fr_FR", Utils.asList("&7Est-ce que le feu d'artifice doit flicker"),
			"it_IT", Utils.asList("&7Dovrebbe sfarfallare il fuoco d'artificio"),
			"pt_BR", Utils.asList("&7Should the firework flicker"),
			"zh_CN", Utils.asList("&7烟花是否闪烁"),
			"es_ES", Utils.asList("&7Debería titilar el fuego artificial")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_TRAILLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_TRAILLORE", file,
			"en_US", Utils.asList("&7Should the firework leave a trail"),
			"fr_FR", Utils.asList("&7Est-ce que "),
			"it_IT", Utils.asList("&7I fuochi d'artificio dovrebbero lasciare una scia"),
			"pt_BR", Utils.asList("&7Should the firework leave a trail"),
			"zh_CN", Utils.asList("&7烟花是否留下痕迹"),
			"es_ES", Utils.asList("&7Debería dejar un sendero el fuego artificial")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_EXPLOSIONPOWERLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_EXPLOSIONPOWERLORE", file,
			"en_US", Utils.asList("&7Power of explosion"),
			"fr_FR", Utils.asList("&7Puissance de l'explosion"),
			"it_IT", Utils.asList("&7Potenza dell'esplosione"),
			"pt_BR", Utils.asList("&7Power of explosion"),
			"zh_CN", Utils.asList("&7爆炸强度"),
			"es_ES", Utils.asList("&7Poder de la explosión")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_COMMANDSLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_COMMANDSLORE", file,
			"en_US", Utils.asList("&7List of commands to be performed"),
			"fr_FR", Utils.asList("&7Liste de commandes qui seront exécutées"),
			"it_IT", Utils.asList("&7Elenco dei comandi da eseguire"),
			"pt_BR", Utils.asList("&7Lista de comandos a serem executados"),
			"zh_CN", Utils.asList("&7执行的指令列表"),
			"es_ES", Utils.asList("&7Lista de comandos que serán realizados")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_EXECUTIONTYPELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_EXECUTIONTYPELORE", file,
			"en_US", Utils.asList("&7Under which context should the commands", "&7 be performed"),
			"fr_FR", Utils.asList("&7Sous quel contexte est-ce que les commandes", "&7 doivent être exécutées"),
			"it_IT", Utils.asList("&7Sotto quale contesto devono essere", "&7 eseguiti i comandi"),
			"pt_BR", Utils.asList("&7Em que contexto os comandos", "&7devem ser executados"),
			"zh_CN", Utils.asList("&7在哪种情况下", "&7执行指令"),
			"es_ES", Utils.asList("&7En que contexto se realizarán", "&7 los comandos")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_CHECKPOINTBRANCHLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_CHECKPOINTBRANCHLORE", file,
			"en_US", Utils.asList("&7In which branch should we restart to", "&7 the latest checkpoint"),
			"fr_FR", Utils.asList("&7Dans quelle branche doit-on redémarrer", "&7 au dernier checkpoint"),
			"it_IT", Utils.asList("&7In quale ramo dovremmo riavviare", "&7 all'ultimo checkpoint"),
			"pt_BR", Utils.asList("&7Em qual branch devemos recomeçar", "&7para o último checkpoint"),
			"zh_CN", Utils.asList("&7选择在哪个分支内", "&7使玩家在最后的任务记录点重新开始任务"),
			"es_ES", Utils.asList("&7En que rama se debe reiniciar al", "&7 último punto de control")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_RANDOMMAXAMOUNT = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_RANDOMMAXAMOUNT", file,
			"en_US", Utils.asList("&7If specified, this object will place random blocks in the", "&7 specified &6location &7until it reaches that amount"),
			"fr_FR", Utils.asList("&7Si spécifié, cet objet placera des blocs aléatoires dans la", "&7 &6location &7spécifiée jusqu'à ce qu'il atteigne ce montant"),
			"es_ES", Utils.asList("&7Si esta especificado, este objetivo colocará bloques aleatorios en el", "&7 la &6location &7especificada hasta que alcance esa cantidad")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_RESTARTGOTOLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_RESTARTGOTOLORE", file,
			"en_US", Utils.asList("&7Where should we go when this checkpoint is called"),
			"fr_FR", Utils.asList("&7Où doit-on aller lorsque ce checkpoint est appelé"),
			"it_IT", Utils.asList("&7Dove dovremmo andare quando viene chiamato questo checkpoint"),
			"pt_BR", Utils.asList("&7Para onde devemos ir quando esse ponto de verificação é chamado"),
			"zh_CN", Utils.asList("&7触发这个任务记录点时执行什么"),
			"es_ES", Utils.asList("&7Donde deberíamos ir cuando el punto de control es llamado")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_CAMERATOGGLELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_CAMERATOGGLELORE", file,
			"en_US", Utils.asList("&7Should the camera mode be enabled or disabled"),
			"fr_FR", Utils.asList("&7Est-ce que le mode caméra doit être activé ou désactivé"),
			"it_IT", Utils.asList("&7Dovrebbe essere abilitata o disabilitata la modalità fotocamera"),
			"pt_BR", Utils.asList("&7O modo de câmera deve estar ativado ou desativado"),
			"zh_CN", Utils.asList("&7是否启用电影模式"),
			"es_ES", Utils.asList("&7Debería activarse el modo cámara o no")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_BRANCHACTIONSLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_BRANCHACTIONSLORE", file,
			"en_US", Utils.asList("&7What actions should be performed", "&7- &6START my_branch_id &7to start a branch", "&7 &6STOP my_branch_id &7to stop a branch"),
			"fr_FR", Utils.asList("&7Quelles actions doivent être exécutées", "&7- &6START my_branch_id &7pour démarrer une branche", "&7 &6STOP my_branch_id &7pour arrêter une branche"),
			"it_IT", Utils.asList("&7Quali azioni dovrebbero essere eseguite", "&7- &6START my_branch_id &7per inizare un ramo", "&7 &6STOP my_branch_id &7per finire un ramo"),
			"pt_BR", Utils.asList("&7Quais ações devem ser executadas", "&7- &6START my_branch_id &7para iniciar um branch", "&7 &6STOP my_branch_id &7para parar o branch"),
			"zh_CN", Utils.asList("&7执行的行为", "&7- &6START 分支id &7 来开始分支", "&7 &6STOP 分支id &7 来停止分支"),
			"es_ES", Utils.asList("&7Que acciones deberían ser realizadas", "&7- &6START my_branch_id &7para comenzar la rama", "&7 &6STOP my_branch_id &7para finalizar la rama")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_ACTIONSLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_ACTIONSLORE", file,
			"en_US", Utils.asList("&7What actions should be performed",
					"&7- &6WAIT [seconds] &7to wait",
					"&7- &6MESSAGE [message] &7to send a message",
					"&7- &6COMMAND [execution_type] [leader_only] [command]", "&7 to perform a command",
					"&7- &6TITLE [fadein] [duration] [fadeout] [title],[subtitle]", "&7  to send a title",
					"&7- &6SOUND [type] [volume] [pitch] &7to play a sound",
					"&7- &6PARTICLES [type] [amount] [quest players only] [world,x,y,z]", "&7  to display particles",
					"&7- &6EFFECT [type] [level] [ticks] &7to give a potion effect",
					"&7- &6OBJECT [branch id] [object id] &7to perform", "&7  an object (only SERVER objects allowed)",
					"&7- &6STARTBRANCH [branch id] &7to start a branch",
					"&7- &6STOPBRANCH [branch id] &7to stop a branch"),
			"fr_FR", Utils.asList("&7Quelles actions doivent être exécutées",
					"&7- &6WAIT [seconds] &7pour attendre",
					"&7- &6MESSAGE [message] &7pour envoyer un message",
					"&7- COMMAND [execution_type] [leader_only] [command]", "&7 pour faire une commande",
					"&7- &6TITLE [fadein] [duration] [fadeout] [title],[subtitle]", "&7  pour envoyer un message",
					"&7- &6SOUND [type] [volume] [pitch] &7pour jouer un son",
					"&7- &6PARTICLES [type] [amount] [quest players only] [world,x,y,z]", "&7  pour afficher des particules",
					"&7- &6EFFECT [type] [level] [ticks] &7pour donner un effet de potion",
					"&7- &6OBJECT [branch id] [object id] &7pour exécuter", "&7  un objet (uniquement des objets SERVER autorisés)",
					"&7- &6STARTBRANCH [branch id] &7pour commencer une branche",
					"&7- &6STOPBRANCH [branch id] &7pour arrêter une branche"),
			"pt_BR", Utils.asList("&7Quais ações devem ser executadas", "&7- &6WAIT [seconds] &7para esperar", "&7- &6MESSAGE [message] &7mandar uma mensagem", "&7- &6COMMAND [execution_type] [leader_only] [command]", "&7 executar um comando", "&7- &6TITLE [fadein] [duration] [fadeout] [title],[subtitle]", "&7  para enviar um título", "&7- &6SOUND [type] [volume] [pitch] &7para tocar um som", "&7- &6PARTICLES [type] [amount] [quest players only] [world,x,y,z]", "&7  para exibir partículas", "&7- &6EFFECT [type] [level] [ticks] &7para dar um efeito de poção", "&7- &6OBJECT [branch id] [object id] &7givar", "&7  um objetos SERVER permitidos)", "&7- &6STARTBRANCH [branch id] &7para iniciar o branch", "&7- &6STOPBRANCH [branch id] &7para parar o branch"),
			"es_ES", Utils.asList("&7Que acciones se deberían realizar", "&7- &6WAIT [seconds] &7para esperar", "&7- &6MESSAGE [message] &7para enviar un mensaje", "&7- &6COMMAND [execution_type] [leader_only] [command]", "&7 para ejecutar un comando", "&7- &6TITLE [fadein] [duration] [fadeout] [title],[subtitle]", "&7  para enviar un título", "&7- &6SOUND [type] [volume] [pitch] &7para reproducir un sonido", "&7- &6PARTICLES [type] [amount] [quest players only] [world,x,y,z]", "&7  para mostrar unas particulas", "&7- &6EFFECT [type] [level] [ticks] &7para dar un efecto de poción", "&7- &6OBJECT [branch id] [object id] &7para realizar", "&7  un objeto (solo objetos de servidor permitidos)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_ACTIONBARLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_ACTIONBARLORE", file,
			"en_US", Utils.asList("&7The actionbar to be sent"),
			"fr_FR", Utils.asList("&7L'actionbar à envoyer"),
			"it_IT", Utils.asList("&7La actionbar da inviare"),
			"pt_BR", Utils.asList("&7A barra de ação a ser enviada"),
			"zh_CN", Utils.asList("&7发送的消息条"),
			"es_ES", Utils.asList("&7La barra de acciones para enviar")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_ACHIEVEMENTLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_ACHIEVEMENTLORE", file,
			"en_US", Utils.asList("&7Type of achievement"),
			"fr_FR", Utils.asList("&7Type de succès"),
			"it_IT", Utils.asList("&7Tipo di achievement"),
			"pt_BR", Utils.asList("&7Tipo de achievement"),
			"zh_CN", Utils.asList("&7成就类型"),
			"es_ES", Utils.asList("&7Tipo de encantamiento")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_TITLELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_TITLELORE", file,
			"en_US", Utils.asList("&7The title to be sent"),
			"fr_FR", Utils.asList("&7Le titre à envoyer"),
			"it_IT", Utils.asList("&7Il titolo da inviare"),
			"pt_BR", Utils.asList("&7O título a ser enviado"),
			"zh_CN", Utils.asList("&7发送的标题"),
			"es_ES", Utils.asList("&7El título para enviar")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_TABLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_TABLORE", file,
			"en_US", Utils.asList("&7The tab to be sent"),
			"fr_FR", Utils.asList("&7Le tab à envoyer"),
			"it_IT", Utils.asList("&7La tab da inviare"),
			"pt_BR", Utils.asList("&7The tab to be sent"),
			"zh_CN", Utils.asList("&7发送的tab"),
			"es_ES", Utils.asList("&7La tab para enviar")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_SCHEMATICFILELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_SCHEMATICFILELORE", file,
			"en_US", Utils.asList("&7Schematic file name (for example 'castle.schematic')"),
			"fr_FR", Utils.asList("&7Nom du fichier schematic (par exemple 'castle.schematic')"),
			"it_IT", Utils.asList("&7Nome della schematica (per esempio 'castle.schematic')"),
			"pt_BR", Utils.asList("&7Schematic file name (for example 'castle.schematic')"),
			"zh_CN", Utils.asList("&7Schematic文件名(比如 ''castle.schematic'')"),
			"es_ES", Utils.asList("&7El nombre del archivo schematic (por ejemplo 'castle.schematic')")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_SKILLAPICLASSLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_SKILLAPICLASSLORE", file,
			"en_US", Utils.asList("&7Name of SkillAPI class"),
			"fr_FR", Utils.asList("&7Nom de la classe SkillAPI"),
			"it_IT", Utils.asList("&7Nome della classe di SkillAPI"),
			"pt_BR", Utils.asList("&7Name of SkillAPI class"),
			"zh_CN", Utils.asList("&7SkillAPI职业名"),
			"es_ES", Utils.asList("&7Nombre de la clase de SkillAPI")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_SKILLAPISKILLLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_SKILLAPISKILLLORE", file,
			"en_US", Utils.asList("&7Name of SkillAPI skill"),
			"fr_FR", Utils.asList("&7Nom du skill SkillAPI"),
			"it_IT", Utils.asList("&7Nomi delle skill di SkillAPI"),
			"pt_BR", Utils.asList("&7Name of SkillAPI skill"),
			"zh_CN", Utils.asList("&7SkillAPI技能名"),
			"es_ES", Utils.asList("&7Nombre del skill de SkillAPI")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_SKILLAPIGROUPLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_SKILLAPIGROUPLORE", file,
			"en_US", Utils.asList("&7Name of SkillAPI group"),
			"fr_FR", Utils.asList("&7Nom du groupe SkillAPI"),
			"it_IT", Utils.asList("&7Nome del gruppo di SkillAPI"),
			"pt_BR", Utils.asList("&7Name of SkillAPI group"),
			"zh_CN", Utils.asList("&7SkillAPI组名"),
			"es_ES", Utils.asList("&7Nombre del grupo de SkillAPI")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_RACENAMELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_RACENAMELORE", file,
			"en_US", Utils.asList("&7Name of RacesOfThana race"),
			"fr_FR", Utils.asList("&7Nom de la race RacesOfThana"),
			"it_IT", Utils.asList("&7Nome della corsa di RacesOfThana"),
			"pt_BR", Utils.asList("&7Name of RacesOfThana race"),
			"zh_CN", Utils.asList("&7RacesOfThana种族名"),
			"es_ES", Utils.asList("&7Nombre de la raza de RacesOfThana")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_QUANTUMRPGITEMLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_QUANTUMRPGITEMLORE", file,
			"en_US", Utils.asList("&7Name of QuantumRPG item"),
			"fr_FR", Utils.asList("&7Nom de l'item QuantumRPG"),
			"it_IT", Utils.asList("&7Livello dell'oggetto"),
			"pt_BR", Utils.asList("&7Nível de item"),
			"zh_CN", Utils.asList("&7物品等级"),
			"es_ES", Utils.asList("&7Nivel del item")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_QUANTUMRPGITEMIDLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_QUANTUMRPGITEMIDLORE", file,
			"en_US", Utils.asList("&7Id of QuantumRPG item"),
			"fr_FR", Utils.asList("&7Id de l'item QuantumRPG"),
			"it_IT", Utils.asList("&7Id dell'oggetto di QuantumRPG"),
			"pt_BR", Utils.asList("&7Id of QuantumRPG item"),
			"zh_CN", Utils.asList("&7QuantumRPG物品id"),
			"es_ES", Utils.asList("&7Id del item de Quantum RPG")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_QUANTUMRPGTOMEIDLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_QUANTUMRPGTOMEIDLORE", file,
			"en_US", Utils.asList("&7Id of QuantumRPG tome"),
			"fr_FR", Utils.asList("&7Id du tome QuantumRPG"),
			"pt_BR", Utils.asList("&7Id of QuantumRPG tome"),
			"es_ES", Utils.asList("&7Id del tomo de QuantumRPG")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_QUANTUMRPGITEMLEVELLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_QUANTUMRPGITEMLORE", file,
			"en_US", Utils.asList("&7Level of item"),
			"fr_FR", Utils.asList("&7Niveau de l'item")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_QUANTUMRPGITEMSUCCESSRATELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_QUANTUMRPGITEMSUCCESSRATELORE", file,
			"en_US", Utils.asList("&7Success rate (if applicable)"),
			"fr_FR", Utils.asList("&7Taux de réussite (si applicable)"),
			"it_IT", Utils.asList("&7Tassi di successo (se applicabile)"),
			"pt_BR", Utils.asList("&7Taxa de sucesso (se aplicável)"),
			"zh_CN", Utils.asList("&7成功几率 (如果可用)"),
			"es_ES", Utils.asList("&7Tasa de éxito (si es aplicable)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_QUANTUMRPGMODULELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_QUANTUMRPGMODULELORE", file,
			"en_US", Utils.asList("&7Name of QuantumRPG module"),
			"fr_FR", Utils.asList("&7Nom du module QuantumRPG"),
			"it_IT", Utils.asList("&7Nome del modulo di QuantumRPG"),
			"pt_BR", Utils.asList("&7Name of QuantumRPG module"),
			"zh_CN", Utils.asList("&7QuantumRPG模块名"),
			"es_ES", Utils.asList("&7Nombre del módulo de QuantumRPG")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_QUANTUMRPGSOCKETLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_QUANTUMRPGSOCKETLORE", file,
			"en_US", Utils.asList("&7Name of QuantumRPG socket"),
			"fr_FR", Utils.asList("&7Nom du socket QuantumRPG"),
			"pt_BR", Utils.asList("&7Name of QuantumRPG socket"),
			"zh_CN", Utils.asList("&7QuantumRPG接口名"),
			"es_ES", Utils.asList("&7Nombre de la ranura(socket) de QuantumRPG")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_MMOITEMTYPELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_MMOITEMTYPELORE", file,
			"en_US", Utils.asList("&7Type of MMOItems item"),
			"fr_FR", Utils.asList("&7Type de l'item MMOItems"),
			"pt_BR", Utils.asList("&7Tipo de MMOItems item"),
			"zh_CN", Utils.asList("&7MMOItems物品类型"),
			"es_ES", Utils.asList("&7Tipo de item de MMOItems")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_MMOITEMIDLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_MMOITEMIDLORE", file,
			"en_US", Utils.asList("&7Id of MMOItems item"),
			"fr_FR", Utils.asList("&7Id de l'item MMOItems"),
			"pt_BR", Utils.asList("&7Id of MMOItems item"),
			"zh_CN", Utils.asList("&7MMOItems物品ID"),
			"es_ES", Utils.asList("&7Id del item de MMOItems")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_DUNGEONSXLDUNGEONNAMELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_DUNGEONSXLDUNGEONNAMELORE", file,
			"en_US", Utils.asList("&7Name of DungeonsXL dungeon"),
			"fr_FR", Utils.asList("&7Nom du donjon DungeonsXL"),
			"pt_BR", Utils.asList("&7Name of DungeonsXL dungeon"),
			"zh_CN", Utils.asList("&7DungeonsXL副本名字"),
			"es_ES", Utils.asList("&7Nombre de la catacumba de DungeonsXL")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_MYTHICMOBNAMELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_MYTHICMOBNAMELORE", file,
			"en_US", Utils.asList("&7Name of MythicMob mob"),
			"fr_FR", Utils.asList("&7Nom du mob MythicMob"),
			"it_IT", Utils.asList("&7Nome del mob di MythicMob"),
			"pt_BR", Utils.asList("&7Name of MythicMob mob"),
			"zh_CN", Utils.asList("&7MythicMob怪物名"),
			"es_ES", Utils.asList("&7Nombre del mob de MythicMobs")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_MYTHICMOBIDLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_MYTHICMOBIDLORE", file,
			"en_US", Utils.asList("&7Id of MythicMob mob, depending on &6mob_id_method"),
			"fr_FR", Utils.asList("&7Id du mob MythicMob, en fonction de &6mob_id_method"),
			"it_IT", Utils.asList("&7Id del mob di MythicMob , in funzione di &6mob_id_method"),
			"pt_BR", Utils.asList("&7Id of MythicMob mob, depending on &6mob_id_method"),
			"zh_CN", Utils.asList("&7MythicMob怪物id名, 取决于 &6mob_id_method"),
			"es_ES", Utils.asList("&7Id del mob de MythicMobs, dependiendo de &6mob_id_method")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_MAGICMOBIDLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_MAGICMOBIDLORE", file,
			"en_US", Utils.asList("&7Id of Magic mob"),
			"fr_FR", Utils.asList("&7Id du mob Magic"),
			"pt_BR", Utils.asList("&7Id of Magic mob"),
			"zh_CN", Utils.asList("&7Magic怪物id名"),
			"es_ES", Utils.asList("&7Id del mob de Magic")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_MAGICSPELLIDLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_MAGICSPELLIDLORE", file,
			"en_US", Utils.asList("&7Id of Magic spell"),
			"fr_FR", Utils.asList("&7Id du sort Magic"),
			"pt_BR", Utils.asList("&7Id of Magic spell"),
			"zh_CN", Utils.asList("&7Magic spell的ID"),
			"es_ES", Utils.asList("&7Id del hechizo de Magic")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_MAGICWANDIDLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_MAGICWANDIDLORE", file,
			"en_US", Utils.asList("&7Id of Magic wand"),
			"fr_FR", Utils.asList("&7Id du baton Magic"),
			"pt_BR", Utils.asList("&7Id of Magic wand"),
			"zh_CN", Utils.asList("&7Magic wand的ID"),
			"es_ES", Utils.asList("&7Id de la Vara de Magic")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_MYTHICMOBIDMETHODLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_MYTHICMOBIDMETHODLORE", file,
			"en_US", Utils.asList("&7Mob identification method for &6id"),
			"fr_FR", Utils.asList("&7Méthode d'identification de mob pour &6id"),
			"it_IT", Utils.asList("&7Metodo d'inteficazione del mob per &6id"),
			"pt_BR", Utils.asList("&7Mob identification method for &6id"),
			"zh_CN", Utils.asList("&7怪物&6id &7的认证方式"),
			"es_ES", Utils.asList("&7Método de identificación de mob para &6id")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_MCRPGABILITYLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_MCRPGABILITYLORE", file,
			"en_US", Utils.asList("&7McRPG ability"),
			"fr_FR", Utils.asList("&7Capacité McRPG"),
			"it_IT", Utils.asList("&7Abilità McRPG"),
			"pt_BR", Utils.asList("&7McRPG abilidade"),
			"zh_CN", Utils.asList("&7McRPG能力"),
			"es_ES", Utils.asList("&7Habilidad de McRPG")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_MCMMOSKILLLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_MCMMOSKILLLORE", file,
			"en_US", Utils.asList("&7Name of McMMO skill"),
			"fr_FR", Utils.asList("&7Nom du skill McMMO"),
			"it_IT", Utils.asList("&7Nome delle skill McMMO"),
			"pt_BR", Utils.asList("&7Nome do McMMO skill"),
			"zh_CN", Utils.asList("&7McMMO技能名"),
			"es_ES", Utils.asList("&7Nombre del Skill de MCMMO")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_JOBSJOBNAME = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_JOBSJOBNAME", file,
			"en_US", Utils.asList("&7Name of job"),
			"fr_FR", Utils.asList("&7Nom du job"),
			"it_IT", Utils.asList("&7Nome del lavoro"),
			"pt_BR", Utils.asList("&7Nome do trabalho"),
			"zh_CN", Utils.asList("&7工作名"),
			"es_ES", Utils.asList("&7Nombre del trabajo")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_HEROESCLASSLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_HEROESCLASSLORE", file,
			"en_US", Utils.asList("&7Name of Heroes class"),
			"fr_FR", Utils.asList("&7Nom de la classe Heroes"),
			"it_IT", Utils.asList("&7Nome della classe Heroes"),
			"pt_BR", Utils.asList("&7Name of Heroes class"),
			"zh_CN", Utils.asList("&7Heroes职业名"),
			"es_ES", Utils.asList("&7Nombre de la clase de Heroes")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_HEROESSKILLLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_HEROESSKILLLORE", file,
			"en_US", Utils.asList("&7Name of Heroes skill"),
			"fr_FR", Utils.asList("&7Nom du skill Heroes"),
			"it_IT", Utils.asList("&7Nome della skill Heroes"),
			"pt_BR", Utils.asList("&7Name of Heroes skill"),
			"zh_CN", Utils.asList("&7Heroes技能名"),
			"es_ES", Utils.asList("&7Nombre del skill de Heroes")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_HEROESSKILLTYPELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_HEROESSKILLTYPELORE", file,
			"en_US", Utils.asList("&7Type of Heroes skill"),
			"fr_FR", Utils.asList("&7Type de skil Heroes"),
			"it_IT", Utils.asList("&7Tipo delle Heroes skill"),
			"pt_BR", Utils.asList("&7Tipo de Heroes skill"),
			"zh_CN", Utils.asList("&7Heroes技能名"),
			"es_ES", Utils.asList("&7Nombre del skill de heroes")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_HEROESCLASSTYPELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_HEROESCLASSTYPELORE", file,
			"en_US", Utils.asList("&7Type of Heroes class"),
			"fr_FR", Utils.asList("&7Type de classe Heroes"),
			"it_IT", Utils.asList("&7Tipo di classe Heroes"),
			"pt_BR", Utils.asList("&7Tipo de Heroes class"),
			"zh_CN", Utils.asList("&7Heroes职业名"),
			"es_ES", Utils.asList("&7Tipo de clase de Heroes")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_CITIZENSNPCIDLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_CITIZENSNPCIDLORE", file,
			"en_US", Utils.asList("&7Id of Citizens NPC"),
			"fr_FR", Utils.asList("&7Id du NPC Citizens"),
			"it_IT", Utils.asList("&7Id delle Citizens NPC"),
			"pt_BR", Utils.asList("&7Id of Citizens NPC"),
			"zh_CN", Utils.asList("&7Citizens NPC的id"),
			"es_ES", Utils.asList("&7Id del NPC de Citizens")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_ITEMERRORMESSAGELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_ITEMERRORMESSAGELORE", file,
			"en_US", Utils.asList("&7An error message displayed when", "&7 the player hasn't the items"),
			"fr_FR", Utils.asList("&7Un message d'erreur affiché quand", "&7 le joueur n'a pas les items"),
			"es_ES", Utils.asList("&7Un mensaje de error mostrado", "&7 cuando el jugador no tiene items")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_NPCIDLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_NPCIDLORE", file,
			"en_US", Utils.asList("&7Id of NPC"),
			"fr_FR", Utils.asList("&7Id du NPC"),
			"it_IT", Utils.asList("&7Id dell'NPC"),
			"pt_BR", Utils.asList("&7Id of NPC"),
			"zh_CN", Utils.asList("&7NPC的id"),
			"es_ES", Utils.asList("&7Id del NPC")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_TARGETLOCATIONLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_TARGETLOCATIONLORE", file,
			"en_US", Utils.asList("&7Target location"),
			"fr_FR", Utils.asList("&7Location cible"),
			"pt_BR", Utils.asList("&7Target location"),
			"zh_CN", Utils.asList("&7目标位置"),
			"es_ES", Utils.asList("&7Localización del objetivo")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_PATHFINDINGSTEPLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_PATHFINDINGSTEPLORE", file,
			"en_US", Utils.asList("&7Path step (in blocks)"),
			"fr_FR", Utils.asList("&7Étape de chemin (en blocs)"),
			"pt_BR", Utils.asList("&7Path step (in blocks)"),
			"zh_CN", Utils.asList("&7路径距离 (方块数)"),
			"es_ES", Utils.asList("&7Número de paso del camino (en bloques)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_PATHFINDINGSPEEDLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_PATHFINDINGSPEEDLORE", file,
			"en_US", Utils.asList("&7Pathfinding speed (&edefault = 50&7)"),
			"fr_FR", Utils.asList("&7Vitesse du pathfinding (&edefault = 50&7)"),
			"pt_BR", Utils.asList("&7Pathfinding speed (&edefault = 50&7)"),
			"zh_CN", Utils.asList("&7寻路速度 (默认为50)"),
			"es_ES", Utils.asList("&7Velocidad para encontrar el camino")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_YTOLERANCEUPLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_YTOLERANCEUPLORE", file,
			"en_US", Utils.asList("&7Max blocks a NPC can jump (above)"),
			"fr_FR", Utils.asList("&7Blocs max qu'un NPC peut sauter (au-dessus)"),
			"pt_BR", Utils.asList("&7Max blocks a NPC can jump (above)"),
			"zh_CN", Utils.asList("&7NPC可以跳跃的最大方块数 (上方)"),
			"es_ES", Utils.asList("&7Número máximo de bloques que un NPC puede saltar para arriba")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_YTOLERANCEDOWNLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_YTOLERANCEDOWNLORE", file,
			"en_US", Utils.asList("&7Max blocks a NPC can jump (down)"),
			"fr_FR", Utils.asList("&7Blocs max qu'un NPC peut sauter (en-dessous)"),
			"pt_BR", Utils.asList("&7Max blocks a NPC can jump (down)"),
			"zh_CN", Utils.asList("&7NPC可以跳跃的最大方块数 (下方)"),
			"es_ES", Utils.asList("&7Número máximo de bloques que un NPC puede saltar para abajo ")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_TARGETDISTANCETOLERANCELORE = GUI_QUESTCREATOR_EDITOR_OBJECT_TARGETDISTANCETOLERANCELORE();
	private static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_TARGETDISTANCETOLERANCELORE() {
		return new Text(
				"GUI_QUESTCREATOR_EDITOR_OBJECT_TARGETDISTANCETOLERANCELORE", file,
				"en_US", Utils.asList("&7Distance from target when the path is", "&7 considered as found"),
				"fr_FR", Utils.asList("&7Distance de la destination à laquelle", "&7 le chemin est considéré comme trouvé"),
				"pt_BR", Utils.asList("&7Distância do alvo quando o caminho ", "&7é considerado encontrado"),
				"zh_CN", Utils.asList("&7当路径被视为已发现时离目标的距离"),
				"es_ES", Utils.asList("&7Distancia hasta el destino donde el camino", "&7Es considerado como encontrado")
				);
	}

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_TICKPERSTEPLORE = GUI_QUESTCREATOR_EDITOR_OBJECT_TICKPERSTEPLORE();
	private static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_TICKPERSTEPLORE() {
		return new Text(
				"GUI_QUESTCREATOR_EDITOR_OBJECT_TICKPERSTEPLORE", file,
				"en_US", Utils.asList("&7Ticks to wait after step block"),
				"fr_FR", Utils.asList("&7Ticks à attendre après un bloc d'étape"),
				"pt_BR", Utils.asList("&7Ticks para esperar após o bloco de etapas"),
				"zh_CN", Utils.asList("&7踩方块后的等待tick数"),
				"es_ES", Utils.asList("&7Ticks para esperar después del bloque de etapas")
				);
	}

}
