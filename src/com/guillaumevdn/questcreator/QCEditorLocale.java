package com.guillaumevdn.questcreator;

import com.guillaumevdn.gcore.lib.messenger.Text;
import com.guillaumevdn.gcore.lib.util.Utils;

public class QCEditorLocale {

	// ----------------------------------------------------------------------
	// Editor texts
	// ----------------------------------------------------------------------

	// editor : control items
	public static final Text GUI_QUESTCREATOR_EDITORACTIVEQUESTSNAME = new Text(
			"GUI_QUESTCREATOR_EDITORACTIVEQUESTSNAME", QCLocale.file,
			"en_US", "Active quests",
			"fr_FR", "Quêtes actives",
			"it_IT", Utils.asList("Attiva quest"),
			"pt_BR", Utils.asList("Missões ativadas"),
			"zh_CN", Utils.asList("进行中的任务"),
			"es_ES", Utils.asList("Misiones activas"),
			"lt_LT", Utils.asList("Aktyvios misijos"),
			"zh_TW", Utils.asList("進行中的任務")
			);

	public static final Text GUI_QUESTCREATOR_EDITORQUESTS = new Text(
			"GUI_QUESTCREATOR_EDITORQUESTS", QCLocale.file,
			"en_US", "&6Quest models",
			"fr_FR", "&6Modèles de quête",
			"it_IT", Utils.asList("&6Modello della quest"),
			"pt_BR", Utils.asList("&6Modelo de missões"),
			"zh_CN", Utils.asList("&6任务模型"),
			"es_ES", Utils.asList("&6Modelos de misiones"),
			"lt_LT", Utils.asList("&6Misijų modėlis"),
			"zh_TW", Utils.asList("&6任務模型")
			);

	public static final Text GUI_QUESTCREATOR_EDITORQUESTSLORE = new Text(
			"GUI_QUESTCREATOR_EDITORQUESTSLORE", QCLocale.file,
			"en_US", Utils.asList("&7Create new quest models and start", "&7 creating your adventures"),
			"fr_FR", Utils.asList("&7Créer de nouveaux modèles de quête", "&7 et commencez à créer vos aventures"),
			"it_IT", Utils.asList("&7Crea nuovi modelli delle quest", "&7 e inizia a creare le tue avventure"),
			"pt_BR", Utils.asList("&7Crie novos modelos de missões e comece", "&7a criar suas aventuras"),
			"zh_CN", Utils.asList("&7创建新的任务模型并", "&7创建你的冒险旅程"),
			"es_ES", Utils.asList("&7Crear nuevos modelos de misión y comience", "&7 a crear sus aventuras"),
			"lt_LT", Utils.asList("&7Sukurti naują misiją modelį ir pradžią", "&7 kurdamas savo nuotykius"),
			"zh_TW", Utils.asList("&7創建新的任務模型", "&7開啟你的冒險")
			);

	public static final Text GUI_QUESTCREATOR_EDITORGLOBALVARIABLES = new Text(
			"GUI_QUESTCREATOR_EDITORGLOBALVARIABLES", QCLocale.file,
			"en_US", "&6Global variables",
			"fr_FR", "&6Variables globales",
			"it_IT", Utils.asList("&6Variabili globali"),
			"pt_BR", Utils.asList("&6Variáveis globais"),
			"zh_CN", Utils.asList("&6全局变量"),
			"es_ES", Utils.asList("&6Variables globales"),
			"lt_LT", Utils.asList("&6Visuotiniai kintamieji"),
			"zh_TW", Utils.asList("&6全域參數")
			);

	public static final Text GUI_QUESTCREATOR_EDITORGLOBALVARIABLESLORE = new Text(
			"GUI_QUESTCREATOR_EDITORGLOBALVARIABLESLORE", QCLocale.file,
			"en_US", Utils.asList("&7Create and edit the global variables"),
			"fr_FR", Utils.asList("&7Créez et éditez les variables globales"),
			"it_IT", Utils.asList("&7Crea e modifica le variabili globali"),
			"pt_BR", Utils.asList("&7Crie e edite as variáveis globais"),
			"zh_CN", Utils.asList("&7创建和编辑全局变量"),
			"es_ES", Utils.asList("&7Cree y edite las variables globales"),
			"lt_LT", Utils.asList("&7Sukurkite ir redaguokite globalius kintamuosius"),
			"zh_TW", Utils.asList("&7創建和編輯全域參數")
			);

	public static final Text GUI_QUESTCREATOR_EDITORCONDITIONS = new Text(
			"GUI_QUESTCREATOR_EDITORCONDITIONS", QCLocale.file,
			"en_US", "&6Conditions",
			"es_ES", Utils.asList("&6Condiciones"),
			"lt_LT", Utils.asList("&6Sąlygos"),
			"zh_TW", Utils.asList("&6條件")
			);

	public static final Text GUI_QUESTCREATOR_EDITORCONDITIONSLORE = new Text(
			"GUI_QUESTCREATOR_EDITORCONDITIONSLORE", QCLocale.file,
			"en_US", Utils.asList("&7Create and edit the global conditions"),
			"fr_FR", Utils.asList("&7Créez et éditez les conditions globales"),
			"es_ES", Utils.asList("&7Cree y edite las condiciones globales"),
			"lt_LT", Utils.asList("&7Sukurkite ir redaguokite pasaulines sąlygas"),
			"zh_TW", Utils.asList("&7創建和編輯全域條件(權限、餘額等...)")
			);

	public static final Text GUI_QUESTCREATOR_EDITORREGISTRATION = new Text(
			"GUI_QUESTCREATOR_EDITORREGISTRATION", QCLocale.file,
			"en_US", "&6Registration and activators",
			"fr_FR", "&6Enregistrement et activateurs",
			"pt_BR", Utils.asList("&6Registro e ativadores"),
			"zh_CN", Utils.asList("&6注册和激活器。"),
			"es_ES", Utils.asList("&6Registros y activadores"),
			"lt_LT", Utils.asList("&6Registracijos ir aktyvacijos"),
			"zh_TW", Utils.asList("&6指派任務模組和任務觸發點")
			);

	public static final Text GUI_QUESTCREATOR_EDITORREGISTRATIONLORE = new Text(
			"GUI_QUESTCREATOR_EDITORREGISTRATIONLORE", QCLocale.file,
			"en_US", Utils.asList("&7Register your quest models and define under", "&7 which conditions they can be started"),
			"fr_FR", Utils.asList("&7Enregistrez vos modèles de quête et définissez", "&7 sous quelles conditions elles peuvent démarrer"),
			"pt_BR", Utils.asList("&7Registre seus modelos de missão e defina sob", "&7quais condições eles podem ser iniciados."),
			"zh_CN", Utils.asList("&7注册你的任务模型", "&7并且指定任务应该在什么条件下开始"),
			"es_ES", Utils.asList("&7Registre sus modelos de misión y defina", "&7 bajo que condiciones pueden ser empezadas"),
			"lt_LT", Utils.asList("&7Užregistruokite savo misijų modelius ir apibrėžkite skyriuje", "&7kokiomis sąlygomis jie gali būti pradėti"),
			"zh_TW", Utils.asList("&7指派你的任務模型", "&7到設定的任務觸發點")
			);

	public static final Text GUI_QUESTCREATOR_EDITORREGISTRATION_MODELS = new Text(
			"GUI_QUESTCREATOR_EDITORREGISTRATION_MODELS", QCLocale.file,
			"en_US", "&6Register models",
			"fr_FR", "&6Enregistrement des modèles",
			"pt_BR", Utils.asList("&6Registre modelos."),
			"zh_CN", Utils.asList("&6注册模型"),
			"es_ES", Utils.asList("&6Registre modelos"),
			"lt_LT", Utils.asList("&6Registruoti modėlį"),
			"zh_TW", Utils.asList("&6指派任務模型")
			);

	public static final Text GUI_QUESTCREATOR_EDITORREGISTRATION_MODELSLORE = new Text(
			"GUI_QUESTCREATOR_EDITORREGISTRATION_MODELSLORE", QCLocale.file,
			"en_US", Utils.asList("&7Register your quest models"),
			"fr_FR", Utils.asList("&7Enregistrez vos modèles de quête"),
			"pt_BR", Utils.asList("&7Registre seus modelos de missões."),
			"zh_CN", Utils.asList("&7注册你的任务模型"),
			"es_ES", Utils.asList("&7Registre sus modelos de misión"),
			"lt_LT", Utils.asList("&7Registruoti jūsų misijos modėlį"),
			"zh_TW", Utils.asList("&7指派你的任務模型到設定的任務觸發點")
			);

	public static final Text GUI_QUESTCREATOR_EDITORREGISTRATION_ACTIVATORS = new Text(
			"GUI_QUESTCREATOR_EDITORREGISTRATION_ACTIVATORS", QCLocale.file,
			"en_US", "&6Quest activators",
			"fr_FR", "&6Activateurs de quête",
			"pt_BR", Utils.asList("&6Ativadores de missões."),
			"zh_CN", Utils.asList("&6任务激活器"),
			"es_ES", Utils.asList("&6Activadores de misión"),
			"lt_LT", Utils.asList("&6Misijos aktyvatorius"),
			"zh_TW", Utils.asList("&6任務觸發點")
			);

	public static final Text GUI_QUESTCREATOR_EDITORREGISTRATION_ACTIVATORSLORE = new Text(
			"GUI_QUESTCREATOR_EDITORREGISTRATION_ACTIVATORSLORE", QCLocale.file,
			"en_US", Utils.asList("&7Create activators for your quests"),
			"fr_FR", Utils.asList("&7Créez des activateurs pour vos quêtes"),
			"pt_BR", Utils.asList("&7Crie ativadores para suas missões."),
			"zh_CN", Utils.asList("&7为你的任务创建激活器"),
			"es_ES", Utils.asList("&7Cree activadores para sus misiones"),
			"lt_LT", Utils.asList("&7Sukurti aktyvatorių jūsų misijoms"),
			"zh_TW", Utils.asList("&7創建一個任務的開始方式")
			);

	public static final Text GUI_QUESTCREATOR_EDITORREGISTRATION_GROUPS = new Text(
			"GUI_QUESTCREATOR_EDITORREGISTRATION_GROUPS", QCLocale.file,
			"en_US", "&6Quest groups",
			"fr_FR", "&6Groupes de quête",
			"pt_BR", Utils.asList("&6Grupos de busca"),
			"zh_CN", Utils.asList("&6任务组"),
			"es_ES", Utils.asList("&6Grupos de misiones"),
			"lt_LT", Utils.asList("&6Misijų grupės"),
			"zh_TW", Utils.asList("&6任務群組")
			);

	public static final Text GUI_QUESTCREATOR_EDITORREGISTRATION_GROUPSLORE = new Text(
			"GUI_QUESTCREATOR_EDITORREGISTRATION_GROUPSLORE", QCLocale.file,
			"en_US", Utils.asList("&7Group your quests"),
			"fr_FR", Utils.asList("&7Groupez vos quêtes"),
			"pt_BR", Utils.asList("&7Agrupe suas missões"),
			"zh_CN", Utils.asList("&7为你的任务指定组。"),
			"es_ES", Utils.asList("&7Agrupe sus misiones"),
			"lt_LT", Utils.asList("&7Grupė jūsų misijos"),
			"zh_TW", Utils.asList("&7將你的任務放在同一個組別")
			);

	public static final Text GUI_QUESTCREATOR_EDITORQUESTPOOLS = new Text(
			"GUI_QUESTCREATOR_EDITORQUESTPOOLS", QCLocale.file,
			"en_US", "&6Quest pools",
			"fr_FR", "&6Pools de quêtes",
			"pt_BR", Utils.asList("&6Pools de busca"),
			"zh_CN", Utils.asList("&6任务池"),
			"es_ES", Utils.asList("&6Grupos de misiones"),
			"lt_LT", Utils.asList("&6Misijų [ POOL-Baseinų ]"),
			"zh_TW", Utils.asList("&6任務池")
			);

	public static final Text GUI_QUESTCREATOR_EDITORQUESTPOOLSLORE = new Text(
			"GUI_QUESTCREATOR_EDITORQUESTPOOLSLORE", QCLocale.file,
			"en_US", Utils.asList("&7Create daily/weekly/monthly actions", "&7 for your quests"),
			"fr_FR", Utils.asList("&7Créer des actions journalières/hebdomadaires", "&7 /mensuelles pour vos quêtes"),
			"pt_BR", Utils.asList("&7Crie ações diárias/semanais/mensais", "&7para suas missões"),
			"zh_CN", Utils.asList("&7为你的任务", "&7创建日/周/月常动作"),
			"es_ES", Utils.asList("&7Cree acciones diarias/semanales/mensuales", "&7 para sus misiones"),
			"lt_LT", Utils.asList("&7Sukurti dienines/savaitinės/mienesinės užklausos", "&7 jūsų misijoms"),
			"zh_TW", Utils.asList("&7為你的任務", "&7創建 每日/每周/每月 的重複動作")
			);

	public static final Text GUI_QUESTCREATOR_EDITORGUIS = new Text(
			"GUI_QUESTCREATOR_EDITORGUIS", QCLocale.file,
			"en_US", "&6GUI menus",
			"fr_FR", "&6Menus GUI",
			"pt_BR", Utils.asList("&6GUI menus"),
			"zh_CN", Utils.asList("&6图形菜单"),
			"es_ES", Utils.asList("&6Menús GUI"),
			"lt_LT", Utils.asList("&6GUI meniu"),
			"zh_TW", Utils.asList("&6GUI設定")
			);

	public static final Text GUI_QUESTCREATOR_EDITORGUISLORE = new Text(
			"GUI_QUESTCREATOR_EDITORGUISLORE", QCLocale.file,
			"en_US", Utils.asList("&7Customize GUI menus"),
			"fr_FR", Utils.asList("&7Personnalisez les menus GUI"),
			"pt_BR", Utils.asList("&7Customize GUI menus"),
			"zh_CN", Utils.asList("&7自定义图形菜单"),
			"es_ES", Utils.asList("&7Personalice sus menús GUI"),
			"lt_LT", Utils.asList("&7Pritaikyti GUI meniu"),
			"zh_TW", Utils.asList("&7自訂任務GUI")
			);

	// editor : generic settings
	public static final Text GUI_QUESTCREATOR_EDITOR_GENERIC_SETTINGLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_GENERIC_SETTINGLORE", QCLocale.file,
			"en_US", "&6Setting (if applicable)",
			"fr_FR", "&6Paramètre (si applicable)",
			"pt_BR", Utils.asList("&6Configuração (se aplicável)"),
			"zh_CN", Utils.asList("&6设置(如果可用)"),
			"es_ES", Utils.asList("&6Parámetro (si es aplicable)"),
			"lt_LT", Utils.asList("&6Nustatymai (jei taikoma)"),
			"zh_TW", Utils.asList("&6設置(如果可用)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_GENERIC_OPERATIONLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_GENERIC_OPERATIONLORE", QCLocale.file,
			"en_US", Utils.asList("&7Operation to perform/check"),
			"fr_FR", Utils.asList("&7Opération à effectuer/vérifier"),
			"it_IT", Utils.asList("&7Operazione da effettuale/verificare"),
			"pt_BR", Utils.asList("&7Operação para executar / verificark"),
			"zh_CN", Utils.asList("&7执行/检测的操作"),
			"es_ES", Utils.asList("&7Operación para realizar/corroborar"),
			"lt_LT", Utils.asList("&7Operacija iki atlikti / patikrinti"),
			"zh_TW", Utils.asList("&7進行/檢測的動作")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_GENERIC_ACTIONLEADERONLYLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_GENERIC_ACTIONLEADERONLYLORE", QCLocale.file,
			"en_US", Utils.asList("&7Should the action be performed only for", "&7 the quest leader"),
			"fr_FR", Utils.asList("&7Est-ce que l'action doit être exécutée", "&7 uniquement pour le leader de la quête"),
			"it_IT", Utils.asList("&7L'azione può essere eseguita solo dal", "&7 leader delle quest"),
			"pt_BR", Utils.asList("&7A ação deve ser executada apenas para", "&7o líder da missão"),
			"zh_CN", Utils.asList("&7任务是否由", "&7队长执行"),
			"es_ES", Utils.asList("&7Debería ser la acción solo para", "&7 el líder de la misión"),
			"lt_LT", Utils.asList("&7Ar veiksmas turėtų būti atliekamas tik", "&7 misijos lyderio"),
			"zh_TW", Utils.asList("&7任務是否只能由", "&7隊長進行")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_GENERIC_TYPELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_GENERIC_TYPELORE", QCLocale.file,
			"en_US", Utils.asList("&7Type of action"),
			"fr_FR", Utils.asList("&7Type d'action"),
			"it_IT", Utils.asList("&7Tipo di azione"),
			"pt_BR", Utils.asList("&7Tipo de ação"),
			"zh_CN", Utils.asList("&7行为类型"),
			"es_ES", Utils.asList("&7Tipo de acción"),
			"lt_LT", Utils.asList("&7Veiksmo tipas"),
			"zh_TW", Utils.asList("&7行為類型")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_GENERIC_EFFECTLISTLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_GENERIC_EFFECTLISTLORE", QCLocale.file,
			"en_US", Utils.asList("&7Effects settings"),
			"fr_FR", Utils.asList("&7Paramètres d'effets"),
			"it_IT", Utils.asList("&7Parametri degli effetti"),
			"pt_BR", Utils.asList("&7Configurações de efeitos"),
			"zh_CN", Utils.asList("&7效果设置"),
			"es_ES", Utils.asList("&7Parámetros de los efectos"),
			"lt_LT", Utils.asList("&7Efektų nustatymai"),
			"zh_TW", Utils.asList("&7藥水效果設置")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_GENERIC_ITEMLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_GENERIC_ITEMLORE", QCLocale.file,
			"en_US", Utils.asList("&7Item settings"),
			"fr_FR", Utils.asList("&7Paramètres d'item"),
			"it_IT", Utils.asList("&7Parametri degli oggetti"),
			"pt_BR", Utils.asList("&7Configurações de itens"),
			"zh_CN", Utils.asList("&7物品设置"),
			"es_ES", Utils.asList("&7Parámetros de los items"),
			"lt_LT", Utils.asList("&7Daiktų nustatymai"),
			"zh_TW", Utils.asList("&7物品設置")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_GENERIC_ITEMSLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_GENERIC_ITEMLORE", QCLocale.file,
			"en_US", Utils.asList("&7Items settings"),
			"fr_FR", Utils.asList("&7Paramètres d'items")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_GENERIC_MOBLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_GENERIC_MOBLORE", QCLocale.file,
			"en_US", Utils.asList("&7Mob settings"),
			"fr_FR", Utils.asList("&7Paramètres de mob"),
			"it_IT", Utils.asList("&7Parametri dei mob"),
			"pt_BR", Utils.asList("&7Configurações de mob"),
			"zh_CN", Utils.asList("&7怪物设置"),
			"es_ES", Utils.asList("&7Parámetros del mob"),
			"lt_LT", Utils.asList("&7Monstrų nustatymai"),
			"zh_TW", Utils.asList("&7怪物設置")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_GENERIC_BLOCKLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_GENERIC_BLOCKLORE", QCLocale.file,
			"en_US", Utils.asList("&7Block settings"),
			"fr_FR", Utils.asList("&7Paramètres de bloc"),
			"it_IT", Utils.asList("&7Parametri dei blocchi"),
			"pt_BR", Utils.asList("&7Configurações de blocos"),
			"zh_CN", Utils.asList("&7方块设置"),
			"es_ES", Utils.asList("&7Parámetros de los bloques"),
			"lt_LT", Utils.asList("&7Blokų nustatymai"),
			"zh_TW", Utils.asList("&7方塊設置")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE", QCLocale.file,
			"en_US", Utils.asList("&7Amount / amount of times the action", "&7 has to be repeated"),
			"fr_FR", Utils.asList("&7Montant / nombre de fois que l'action", "7 doit être répétée"),
			"it_IT", Utils.asList("&7Quantità / quantità di volte che l'azione", "&7 deve essere ripetuta"),
			"pt_BR", Utils.asList("&7Quantas / quantas vezes a ação", "&7tem que ser repetida"),
			"zh_CN", Utils.asList("&7需重复", "&7的行为的次数"),
			"es_ES", Utils.asList("&7Número de veces que la acción", "&7 debe ser repetida"),
			"lt_LT", Utils.asList("&7Suma / veiksmo kartų skaičius", "&7 turi būti pakartotas"),
			"zh_TW", Utils.asList("&7玩家必須要重複幾次這個動作")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_GENERIC_ITEMAMOUNTLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_GENERIC_ITEMAMOUNTLORE", QCLocale.file,
			"en_US", Utils.asList("&7Item amount"),
			"fr_FR", Utils.asList("&7Montant de l'itme"),
			"pt_BR", Utils.asList("&7Quantidade do item"),
			"zh_CN", Utils.asList("&7物品数量"),
			"es_ES", Utils.asList("&7Cantidad del Item"),
			"lt_LT", Utils.asList("&7Daiktų suma"),
			"zh_TW", Utils.asList("&7物品數量")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_GENERIC_ITEMSNEEDEDLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_GENERIC_ITEMSNEEDEDLORE", QCLocale.file,
			"en_US", Utils.asList("&7Amount of different items required (in the &6items &7list)"),
			"fr_FR", Utils.asList("&7Nombre d'items différents requis (dans la liste &6items&7)"),
			"es_ES", Utils.asList("&7Cantidad de los diferentes items requeridos (de la &7list de &6items)"),
			"lt_LT", Utils.asList("&7Skirtingų daiktų kiekis (viduje konors &6daiktai &7sąrašą)"),
			"zh_TW", Utils.asList("&7在 &6items &7設置的物品中有幾樣是必要的")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_GENERIC_VALUELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_GENERIC_VALUELORE", QCLocale.file,
			"en_US", Utils.asList("&7Value modifier"),
			"fr_FR", Utils.asList("&7Valeur modifiante"),
			"it_IT", Utils.asList("&7Modificatore di valore"),
			"pt_BR", Utils.asList("&7Modificador de valor"),
			"zh_CN", Utils.asList("&7调节器数值"),
			"es_ES", Utils.asList("&7Modificador de valor"),
			"lt_LT", Utils.asList("&7Vertės modifikatorius"),
			"zh_TW", Utils.asList("&7調整數值")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_GENERIC_XPLEVELLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_GENERIC_XPLEVELLORE", QCLocale.file,
			"en_US", Utils.asList("&7Player XP level"),
			"fr_FR", Utils.asList("&7Niveau du joueur"),
			"it_IT", Utils.asList("&7Livello di XP del giocatore"),
			"pt_BR", Utils.asList("&7Nível de XP do jogador"),
			"zh_CN", Utils.asList("&7玩家经验等级"),
			"es_ES", Utils.asList("&7Nivel de XP del jugador"),
			"lt_LT", Utils.asList("&7Žaidėjo XP levelis"),
			"zh_TW", Utils.asList("&7玩家經驗等級")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_GENERIC_PERMISSIONLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_GENERIC_PERMISSIONLORE", QCLocale.file,
			"en_US", Utils.asList("&7Permission"),
			"it_IT", Utils.asList("&7Permessi"),
			"pt_BR", Utils.asList("&7Permissão"),
			"zh_CN", Utils.asList("&7权限"),
			"es_ES", Utils.asList("&7Permisos"),
			"lt_LT", Utils.asList("&7Leidimas"),
			"zh_TW", Utils.asList("&7權限")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_GENERIC_MODELLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_GENERIC_MODELLORE", QCLocale.file,
			"en_US", Utils.asList("&7Quest model id"),
			"fr_FR", Utils.asList("&7Id du modèle de quête"),
			"it_IT", Utils.asList("&7Id del modello delle quest"),
			"pt_BR", Utils.asList("&7ID do modelo da missão"),
			"zh_CN", Utils.asList("&7任务模型id"),
			"es_ES", Utils.asList("&7Id del modelo de misión"),
			"lt_LT", Utils.asList("&7Misijos modėlio ID"),
			"zh_TW", Utils.asList("&7任務模型ID")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_GENERIC_BRANCHLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_GENERIC_BRANCHLORE", QCLocale.file,
			"en_US", Utils.asList("&7Quest branch id"),
			"fr_FR", Utils.asList("&7Id de la branche de quête"),
			"it_IT", Utils.asList("&7Id del ramo delle quest"),
			"pt_BR", Utils.asList("&7ID do ramo de missão"),
			"zh_CN", Utils.asList("&7任务分支id"),
			"es_ES", Utils.asList("&7Id de la rama de misión"),
			"lt_LT", Utils.asList("&7Misijos šaknies ID"),
			"zh_TW", Utils.asList("&7任務分支ID&8(BRANCH)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_GENERIC_OBJECTLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_GENERIC_OBJECTLORE", QCLocale.file,
			"en_US", Utils.asList("&7Quest object id"),
			"fr_FR", Utils.asList("&7Id de l'objet de quête"),
			"it_IT", Utils.asList("&7Quest object id"),
			"pt_BR", Utils.asList("&7ID do objeto da missão"),
			"zh_CN", Utils.asList("&7任务目标id"),
			"es_ES", Utils.asList("&7Id del objeto de misión"),
			"lt_LT", Utils.asList("&7Misijos objekto ID"),
			"zh_TW", Utils.asList("&7任務目標ID&8(OBJECT)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_GENERIC_QUESTLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_GENERIC_QUESTLORE", QCLocale.file,
			"en_US", Utils.asList("&7Quest model id"),
			"fr_FR", Utils.asList("&7Id du modèle de quête"),
			"it_IT", Utils.asList("&7Id del modello delle quest"),
			"pt_BR", Utils.asList("&7ID do modelo da missão"),
			"zh_CN", Utils.asList("&7任务模型id"),
			"es_ES", Utils.asList("&7Id del modelo de quest"),
			"lt_LT", Utils.asList("&7Misijos modėlio ID"),
			"zh_TW", Utils.asList("&7任務模型ID")
			);

	// editor : location setting
	public static final Text GUI_QUESTCREATOR_EDITOR_LOCATION_BASELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_LOCATION_BASELORE", QCLocale.file,
			"en_US", Utils.asList("&7Base location, use this to specify", "&7 a block or a single place for example"),
			"fr_FR", Utils.asList("&7Location de base, utilisez ceci pour", "&7 pour spécifier un bloc ou un simple", "&7 endroit par exemple"),
			"it_IT", Utils.asList("&7Posizione di base, utilizzare questo", "&7 per specificare un blocco o un' ", "&7 singolo posto, ad esempio"),
			"pt_BR", Utils.asList("&7Base de localização, use isso para especificar", "&7um bloco ou um único lugar por exemplo"),
			"zh_CN", Utils.asList("&7基础地点, 比如可用这个来", "&7指定一个方块或一个地点"),
			"es_ES", Utils.asList("&7Localización base, use esto para especificar", "&7 un bloque o un único lugar por ejemplo"),
			"lt_LT", Utils.asList("&7Pagrindinė vieta, naudokite tai norėdami nurodyti", "&7 pvz., blokas ar viena vieta"),
			"zh_TW", Utils.asList("&7基礎點, 可用這個來指定", "&7一個方塊或一個地點")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_LOCATION_NEARLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_LOCATION_NEARLORE", QCLocale.file,
			"en_US", Utils.asList("&7Near circle radius, combine this with &6base"),
			"fr_FR", Utils.asList("&7Rayon du cerle de proximité, combinez ceci avec &6base"),
			"it_IT", Utils.asList("&7Vicino al raggio del cerchio, combinare questo con &6base"),
			"pt_BR", Utils.asList("&7Próximo ao raio do círculo, combine isso com a &6base"),
			"zh_CN", Utils.asList("&7内圆半径, 与&6base &7结合使用"),
			"es_ES", Utils.asList("&7Círculo de proximidad, combinarlo con &6base"),
			"lt_LT", Utils.asList("&7Netoli apskritimo spindulio, derinkite tai su &6baze"),
			"zh_TW", Utils.asList("&7內圓半徑, 與&6base &7結合使用")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_LOCATION_AWAYLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_LOCATION_AWAYLORE", QCLocale.file,
			"en_US", Utils.asList("&7Away circle radius, combine this with &6base"),
			"fr_FR", Utils.asList("&7Rayon du cerle d'éloignement, combinez ceci avec &6base"),
			"it_IT", Utils.asList("&7Lontano dal raggio del cerchio, combina questo con &6base"),
			"pt_BR", Utils.asList("&7Raio do círculo afastado, combinar isso com a &6base"),
			"zh_CN", Utils.asList("&7外圆半径 combine this with &6base"),
			"es_ES", Utils.asList("&7Circulo de lejanía, combinelo con &6base"),
			"lt_LT", Utils.asList("&7Apskritimo spindulys, derinkite tai su &6baze"),
			"zh_TW", Utils.asList("&7外圓半徑 與&6Base &7結合使用")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_LOCATION_BOUNDLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_LOCATION_BOUNDLORE", QCLocale.file,
			"en_US", Utils.asList("&7Bound location, use this to create", "&7 zones, combined with &6base"),
			"fr_FR", Utils.asList("&7Location de limite, utilisez ceci pour", "&7 créer des zones, combiné avec &6base"),
			"it_IT", Utils.asList("&7Posizione rilegata, utilizzare questa", "&7 opzione per creare zone, combinate' ", "&7 con la &6base"),
			"pt_BR", Utils.asList("&7Local vinculado, use isso para criar", "&7zonas, combinadas com a &6base"),
			"zh_CN", Utils.asList("&7绑定地点, 用这个来", "&7创建区域, 与&6base &7结合使用"),
			"es_ES", Utils.asList("&7Localizaciones ligadas, use esto para crear", "&7 zonas, combinadas con &6base"),
			"lt_LT", Utils.asList("&7Apribota vieta, naudokite tai kurdami", "&7 zonos, kartu su &6baze"),
			"zh_TW", Utils.asList("&7創建區域, 與&6Base &7結合使用")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_LOCATION_WORLDLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_LOCATION_WORLDLORE", QCLocale.file,
			"en_US", Utils.asList("&7An entire world"),
			"fr_FR", Utils.asList("&7Un monde entier"),
			"it_IT", Utils.asList("&7Un mondo intero"),
			"pt_BR", Utils.asList("&7Um mundo inteiro"),
			"zh_CN", Utils.asList("&7整个世界"),
			"es_ES", Utils.asList("&7Un mundo entero"),
			"lt_LT", Utils.asList("&7Visas pasaulis"),
			"zh_TW", Utils.asList("&7整個世界")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_LOCATION_WORLDGUARDREGIONLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_LOCATION_WORLDGUARDREGIONLORE", QCLocale.file,
			"en_US", Utils.asList("&7WorldGuard region id, combine this with &6world"),
			"fr_FR", Utils.asList("&7Id de région WorldGuard, combinez ceci avec &6world"),
			"it_IT", Utils.asList("&7Id della region di WorldGuard, combinate con il &6mondo"),
			"pt_BR", Utils.asList("&7WorldGuard id da região, combine isso com &6mundo"),
			"zh_CN", Utils.asList("&7WorldGuard 区域 id, 与&6world &7结合使用"),
			"es_ES", Utils.asList("&7Id de la región de WorldGuard, combine con &6world"),
			"lt_LT", Utils.asList("&7WorldGuard regiono ID, derinkite tai su &6pasauliu"),
			"zh_TW", Utils.asList("&7WorldGuard 領地 ID &c(注意:必須要設定 &6WORLD選項 &c否則會出錯)")
			);

	// editor : player relative location
	public static final Text GUI_QUESTCREATOR_EDITOR_PLAYERRELATIVELOCATION_HORIZONTALANGLELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_PLAYERRELATIVELOCATION_HORIZONTALANGLELORE", QCLocale.file,
			"en_US", Utils.asList("&7Horizontal angle (around player)"),
			"fr_FR", Utils.asList("&7Angle horizontal (autour du joueur)"),
			"it_IT", Utils.asList("&7Angolo orizzontale (Attorno al giocatore)"),
			"pt_BR", Utils.asList("&7Ângulo horizontal (em torno do jogador)"),
			"zh_CN", Utils.asList("&7水平角 (玩家周围)"),
			"es_ES", Utils.asList("&7Ángulo horizontal (alrededor del jugador)"),
			"lt_LT", Utils.asList("&7Horizontalus kampas (aplink žaidėją)"),
			"zh_TW", Utils.asList("&7水平角 (玩家周圍)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_PLAYERRELATIVELOCATION_VERTICALOFFSETLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_PLAYERRELATIVELOCATION_VERTICALOFFSETLORE", QCLocale.file,
			"en_US", Utils.asList("&7Y axis offset"),
			"fr_FR", Utils.asList("&7Différence verticale sur l'axe Y"),
			"it_IT", Utils.asList("&7Differenza verticale sull'asse Y"),
			"pt_BR", Utils.asList("&7Deslocamento do eixo Y"),
			"zh_CN", Utils.asList("&7Y 轴偏移"),
			"es_ES", Utils.asList("&7Diferencia en el eje Y"),
			"lt_LT", Utils.asList("&7Y ašies poslinkis"),
			"zh_TW", Utils.asList("&7Y 軸偏移")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_PLAYERRELATIVELOCATION_DISTANCELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_PLAYERRELATIVELOCATION_DISTANCELORE", QCLocale.file,
			"en_US", Utils.asList("&7Distance (to player)"),
			"fr_FR", Utils.asList("&7Distance (au joueur)"),
			"it_IT", Utils.asList("&7Distanza (dal giocatore)"),
			"pt_BR", Utils.asList("&7Distância (para o jogador)"),
			"zh_CN", Utils.asList("&7距离 (离玩家)"),
			"es_ES", Utils.asList("&7Distancia (al jugador)"),
			"lt_LT", Utils.asList("&7Atstumas (viršutinis sluoksnis)"),
			"zh_TW", Utils.asList("&7距離 (離玩家)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_PLAYERRELATIVELOCATION_RANDOMPLAYERLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_PLAYERRELATIVELOCATION_RANDOMPLAYERLORE", QCLocale.file,
			"en_US", Utils.asList("&7Should a random player be selected", "&7 instead of the quest leader"),
			"fr_FR", Utils.asList("&7Est-ce qu'un joueur aléatoire doit", "&7 être sélectionné au lieu du leader", "&7 de la quête"),
			"it_IT", Utils.asList("&7Un giocatore random potrebbe essere", "&7 scelto invece del leader delle quest"),
			"pt_BR", Utils.asList("&7Se um jogador aleatório for selecionado"),
			"zh_CN", Utils.asList("&7是否随机选择玩家", "&7 而不是只选择队长"),
			"es_ES", Utils.asList("&7Debería seleccionarse un jugador al azar", "&7 en vez del líder de la misión"),
			"lt_LT", Utils.asList("&7Ar turėtų būti pasirinktas atsitiktinis žaidėjas", "&7 vietoje ieškojimo vadovo"),
			"zh_TW", Utils.asList("&7是否隨機選擇玩家", "&7而不是只選擇隊長")
			);

	// editor : quest pool
	public static final Text GUI_QUESTCREATOR_EDITOR_QUESTPOOL_QUESTFORCESTOPLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_QUESTPOOL_QUESTFORCESTOPLORE", QCLocale.file,
			"en_US", Utils.asList("&7Before the pool starts a processing, should this", "&7 quest be stopped first if active for the player"),
			"fr_FR", Utils.asList("&7Avant que le pool commence son processing, est-ce que", "&7 cette quête doit être arrêtée si active pour le joueur"),
			"es_ES", Utils.asList("&7Antes de que empiece a procesarse el grupo de misiones", "&7 debería frenar esta misión si está activa para el jugador"),
			"lt_LT", Utils.asList("&7Ar tai turėtų būti dar prieš pradedant tvarkyti pool?", "&7 Misija pirmiausia turi būti sustabdytas, jei jis aktyvus žaidėjui"),
			"zh_TW", Utils.asList("&7在這個任務池開始執行之前", "&7是否要先停止這個(如果玩家可以進行這個任務)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_QUESTPOOL_QUESTFORCERESETLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_QUESTPOOL_QUESTFORCERESETLORE", QCLocale.file,
			"en_US", Utils.asList("&7Before the pool starts a processing, should the", "&7 history of this quest be reset for the player"),
			"fr_FR", Utils.asList("&7Avant que le pool commence son processing, est-ce que", "&7 l'historique de cette quête doit être", "&7 réinitialisé pour le joueur"),
			"es_ES", Utils.asList("&7Antes de que comienze el procesamiento debería", "&7 resetearse la historial de la misión para el jugador"),
			"lt_LT", Utils.asList("&7Prieš pradedant tvarkyti baseiną, ar turėtų:", "&7Žaidėjo misijų istorija, privalo būti atstatyta iš naujo"),
			"zh_TW", Utils.asList("&7在任務池開始執行之前", "&7是否要先重置玩家在這個任務上的紀錄")
			);
	public static final Text GUI_QUESTCREATOR_EDITOR_QUESTPOOL_QUESTSTOPLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_QUESTPOOL_QUESTSTOPLORE", QCLocale.file,
			"en_US", Utils.asList("&7When this quest is selected by the pool,", "&7 should it be stopped if active for the player"),
			"fr_FR", Utils.asList("&7Lorsque la quête est sélectionnée par le pool", "&7 est-ce qu'elle doit être arrêtée", "&7 si active pour le joueur"),
			"pt_BR", Utils.asList("&7Quando esta missão é selecionada pelo pool,", "&7deve ser parada se estiver ativo para o jogador"),
			"zh_CN", Utils.asList("&7当玩家的进行中任务被任务池选中", "&7 是否停止该任务"),
			"es_ES", Utils.asList("&7Cuándo la misión sea seleccionada del grupo,", "&7 debería frenarse si está activa para el jugador"),
			"lt_LT", Utils.asList("&7šią misiją pasirenka [POOL - BASEINĄ],", "&7 ar jis turėtų būti sustabdytas, jei aktyvus žaidėjui"),
			"zh_TW", Utils.asList("&7當這個任務被任務池選中時，是否要停止這個任務")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_QUESTPOOL_QUESTRESETLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_QUESTPOOL_QUESTRESETLORE", QCLocale.file,
			"en_US", Utils.asList("&7When this quest is selected by the pool,", "&7 should its history be reset for the player"),
			"fr_FR", Utils.asList("&7Lorsque la quête est sélectionnée par le pool", "&7 est-ce son historique doit être", "&7 réinitialisé pour le joueur"),
			"pt_BR", Utils.asList("&7Quando esta quest é selecionada pelo pool,", "&7seu histórico deve ser redefinido para o jogador."),
			"zh_CN", Utils.asList("&7当该任务被任务池选中时", "&7 是否重置玩家的该任务的记录"),
			"es_ES", Utils.asList("&7Cuándo la misión es seleccionada del grupo,", "&7 su historial debería reiniciarse para el jugador"),
			"lt_LT", Utils.asList("&7Kai užduotis pasirenka užduočių fondas,", "&7 Ar atkurti žaidėjo užduoties įrašą")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_QUESTPOOL_QUESTTOKENSLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_QUESTPOOL_QUESTTOKENSLORE", QCLocale.file,
			"en_US", Utils.asList("&7When this quest is selected by the pool,", "&7 how many start tokens should it receive"),
			"fr_FR", Utils.asList("&7Lorsque la quête est sélectionnée par le pool", "&7 combien de tokens de démarrage doit-elle reçevoir"),
			"pt_BR", Utils.asList("&7Quando esta quest é selecionada pelo pool,", "&7quantos tokens de início deve receber."),
			"zh_CN", Utils.asList("&7当该任务被任务池选中时", "&7 需要传递多少个token"),
			"es_ES", Utils.asList("&7Cuándo la misión es seleccionada del grupo,", "&7 cuantos tokens de comienzo se deberían recibir"),
			"lt_LT", Utils.asList("&7When this quest is selected by the pool,", "&7 Kiek žetonų reikia perduoti?"),
			"zh_TW", Utils.asList("&7當這個任務被任務池選中時，需要傳送多少開始代幣")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_QUESTPOOL_TIMEFRAMESLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_QUESTPOOL_TIMEFRAMESLORE", QCLocale.file,
			"en_US", Utils.asList("&7Time frames during which the quests", "&7 attempt to start"),
			"fr_FR", Utils.asList("&7Périodes durant lesquelles les quêtes", "&7 essaient de démarrer"),
			"pt_BR", Utils.asList("&7Cronogramas durante os quais as", "&7missões tentam começar"),
			"zh_CN", Utils.asList("&7任务尝试开始的时间范围"),
			"es_ES", Utils.asList("&7Rangos del tiempo durante el cual", "&7 las misiones intentan comenzar"),
			"lt_LT", Utils.asList("&7Laiko intervalas, nuo kurio prasideda", "&7 bandymas atlikti užduotį")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_QUESTPOOL_STARTTYPELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_QUESTPOOL_STARTTYPELORE", QCLocale.file,
			"en_US", Utils.asList("&7In what order should the quest attempt to start", "&7 (random or in list order)"),
			"fr_FR", Utils.asList("&7Dans quel ordre est-ce que les quêtes doivent", "&7 essayer de démarrer (aléatoirement ou dans l'ordre de la liste)"),
			"pt_BR", Utils.asList("&7Em que ordem a tentativa deve começar", "&7(aleatória ou em ordem de lista)"),
			"zh_CN", Utils.asList("&7任务应该以什么顺序尝试开始", "&7 (随机或按列表顺序)"),
			"es_ES", Utils.asList("&7En qué orden deberían intentar comenzar las misiones", "&7 (al azar o en el orden de lista)"),
			"lt_LT", Utils.asList("&7Kokia tvarka turėtų būti bandoma pradėti užduotį?", "&7 (atsitiktine tvarka arba sąrašo tvarka)"),
			"zh_TW", Utils.asList("&7任務應該以什麼方式開始(照順序或是隨機)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_QUESTPOOL_ACTIVEAMOUNTLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_QUESTPOOL_ACTIVEAMOUNTLORE", QCLocale.file,
			"en_US", Utils.asList("&7Keep attempting to start a new quest as long ", "&7 as there're still available quests in the list", "&7 and until X quests in the list are active", "&7 or completed. A quest that is already active when attempting", "&7 will be counted - if you wish the quest to", "&7 restart, then put it in &estop_quests &7first."),
			"fr_FR", Utils.asList("&7Continuer d'essayer de démarrer une nouvelle", "&7 quête tant qu'il y en a toujours de disponibles", "&7 dans la liste et jusqu'à ce que X quêtes dans", "&7 la liste soivnet actives ou complétées. Une quête qui est", "&7 déjà active lors de la tentative sera comptée - si", "&7 vous voulez que la quête soit redémarrée, mettez-là", "&7 dans &estop_quests &7d'abord."),
			"pt_BR", Utils.asList("&7Continue tentando iniciar uma nova missão", "&7desde que ainda haja missões disponíveis na", "&7lista e até que as missões X na lista estejam", "&7ativas ou concluídas. Uma missão que já está", "&7ativa ao tentar será contada - se você deseja que", "&7a missão reinicie, coloque-a &estop_quests &7primeiro."),
			"zh_CN", Utils.asList("&7只要列表中还有可接受任务", "&7 就持续尝试开始一个新的任务", "&7 直到列表中只剩下X个任务可接受或已完成", "&7 在尝试过程中就已经是进行中的任务会被算进X中", "&7 如果你想重新开始这个任务，先将其放进&estop_quests&7."),
			"es_ES", Utils.asList("&7Siga intentando empezar una misión ", "&7 mientras haya misiones disponibles en la lista", "&7 y hasta que X misiones en la lista estén activas", "&7 o completadas. Una misión ya activa, será ", "&7 contada. si deseas que la misión reinicie", "&7 entonces coloca &estop_quests &7primero."),
			"lt_LT", Utils.asList("&7Kol sąraše yra priimtinų užduočių", "&7 Tiesiog stenkitės pradėti naują užduotį", "&7 Kol sąraše bus priimtinos arba atliktos tik X užduotys", "&7 Bandymo metu jau vykdoma užduotis bus įskaičiuota į X.", "&7 Jei norite vėl pradėti šią užduotį, įdėkite ją pirmiausia &estop_quests&7."),
			"zh_TW", Utils.asList("&7只要列表中還有可接受的任務", "&7就不斷的嘗試開始一個新任務", "&7直到列表中只剩下 X 個任務可進行或已完成", "&7在嘗試的過程中正在進行的任務也會被算進 X 中", "&7如果你想重新開始這個任務，先將他放進&eSTOP_QUESTS")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_QUESTPOOL_QUESTSLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_QUESTPOOL_QUESTSLORE", QCLocale.file,
			"en_US", Utils.asList("&7Quests of this pool"),
			"fr_FR", Utils.asList("&7Quêtes de ce pool"),
			"pt_BR", Utils.asList("&7Missões desta pool"),
			"zh_CN", Utils.asList("&7该任务池中的任务"),
			"es_ES", Utils.asList("&7Misiones de este grupo"),
			"lt_LT", Utils.asList("&7Užduotys užduočių fonde"),
			"zh_TW", Utils.asList("&7這個任務池中的任務")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_QUESTPOOL_STARTDATELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_QUESTPOOL_STARTDATELORE", QCLocale.file,
			"en_US", Utils.asList("&7Start date"),
			"fr_FR", Utils.asList("&7Date de début"),
			"pt_BR", Utils.asList("&7Data de início"),
			"zh_CN", Utils.asList("&7开始日期"),
			"es_ES", Utils.asList("&7Fecha de comienzo"),
			"lt_LT", Utils.asList("&7Pradžios data"),
			"zh_TW", Utils.asList("&7開始日期")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_QUESTPOOL_ENDDATELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_QUESTPOOL_ENDDATELORE", QCLocale.file,
			"en_US", Utils.asList("&7End date"),
			"fr_FR", Utils.asList("&7Date de fin"),
			"pt_BR", Utils.asList("&7Data final"),
			"zh_CN", Utils.asList("&7结束日期"),
			"es_ES", Utils.asList("&7Fecha de finalización"),
			"lt_LT", Utils.asList("&7Pabaigos data"),
			"zh_TW", Utils.asList("&7结束日期")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_QUESTPOOL_PERIODLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_QUESTPOOL_PERIODLORE", QCLocale.file,
			"en_US", Utils.asList("&7Period (&ein minutes&7)"),
			"fr_FR", Utils.asList("&7Période (&een minutes&7)"),
			"pt_BR", Utils.asList("&7Período (&eem minutos&7)"),
			"zh_CN", Utils.asList("&7周期 (&e分钟)"),
			"es_ES", Utils.asList("&7Período(&een minutos&7)"),
			"lt_LT", Utils.asList("&7Periodas (&eminutėmis&7)"),
			"zh_TW", Utils.asList("&7周期 (&e分鐘)")
			);

	// editor : quest group
	public static final Text GUI_QUESTCREATOR_EDITOR_QUESTGROUP_MAXCONCURRENTLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_QUESTGROUP_MAXCONCURRENTLORE", QCLocale.file,
			"en_US", Utils.asList("&7Max concurrent running quests", "&7 for this group"),
			"fr_FR", Utils.asList("&7Quêtes actives maximales en même", "&7 temps pour ce groupe"),
			"it_IT", Utils.asList("&7Numero massimo di missioni simultanee", "&7 in esecuzione per questa groupa"),
			"pt_BR", Utils.asList("&7Máximo de missões de corrida simultâneas", "&7para esse grupo."),
			"zh_CN", Utils.asList("&7该任务组的最大同时进行任务数"),
			"es_ES", Utils.asList("&7Máximas misiones ejecutándose de manera concurrente", "&7 para este grupo"),
			"lt_LT", Utils.asList("&7Maksimalus vienu metu atliekamų šios", "&7užduočių grupės užduočių skaičius"),
			"zh_TW", Utils.asList("&7這個任務群組中可同時進行的最大任務數")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_QUESTGROUP_EXECUTIONORDERLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_QUESTGROUP_EXECUTIONORDERLORE", QCLocale.file,
			"en_US", Utils.asList("&7Should the quests be done in the", " &7order of registration (requires the previous", "&7 quest to be done every time)"),
			"fr_FR", Utils.asList("&7Est-ce que les quêtes doivent être", "&7 faites dans l'ordre d'enregistrement (requière", "&7 que la quête précédente soit faite", "&7 à chaque fois)"),
			"pt_BR", Utils.asList("&7Como as missões devem ser feitas sem ordem ", "&7de inscrição (requer que a missão anterior seja", "&7feita sempre)"),
			"zh_CN", Utils.asList("&7任务是否需要按照注册顺序来完成", "&7 (每次都需要先完成前置任务)"),
			"es_ES", Utils.asList("&7Deberían realizarse las misiones en el", "&7 orden de registro (requiere que la misión previa", "&7 sea realizada cada vez)"),
			"lt_LT", Utils.asList("&7Ar užduotį reikia atlikti registracijos tvarka", "&7 (Kiekvieną kartą reikia atlikti ankstesnę užduotį)"),
			"zh_TW", Utils.asList("&7任務是否需要按照創建順序來完成", "&7 (每次都必須要先完成前一個任務)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_QUESTGROUP_GUILORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_QUESTGROUP_GUILORE", QCLocale.file,
			"en_US", Utils.asList("&7To what GUI should the quest be linked"),
			"fr_FR", Utils.asList("&7À quel GUI doit être liée la quête"),
			"pt_BR", Utils.asList("&7Para qual GUI a missão deve estar vinculada"),
			"zh_CN", Utils.asList("&7该任务应该关联到哪个图形菜单"),
			"es_ES", Utils.asList("&7A que GUI se debería anclar la misión"),
			"lt_LT", Utils.asList("&7Su kokiu grafiniu meniu turėtų būti susieta užduotis?"),
			"zh_TW", Utils.asList("&7這個任務應該要和哪個GUI連結")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_REGISTEREDMODEL_ACTIVATORSLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_REGISTEREDMODEL_ACTIVATORSLORE", QCLocale.file,
			"en_US", Utils.asList("&7List of activators for this quest"),
			"fr_FR", Utils.asList("&7Liste d'activateurs pour cette quête"),
			"pt_BR", Utils.asList("&7Lista de ativadores para esta missão"),
			"zh_CN", Utils.asList("&7该任务的激活器的列表"),
			"es_ES", Utils.asList("&7Lista de activadores de esta misión"),
			"lt_LT", Utils.asList("&7Šios užduoties aktyvatorių sąrašas"),
			"zh_TW", Utils.asList("&7這個任務的開始觸發點列表")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_REGISTEREDMODEL_GROUPLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_REGISTEREDMODEL_GROUPLORE", QCLocale.file,
			"en_US", Utils.asList("&7In what group should the quest be"),
			"fr_FR", Utils.asList("&7Dans quel groupe est-ce que la quête doit être"),
			"pt_BR", Utils.asList("&7Em que grupo a missão deve ser"),
			"zh_CN", Utils.asList("&7任务应该在哪个任务组"),
			"es_ES", Utils.asList("&7En que grupo debería encontrarse la misión"),
			"lt_LT", Utils.asList("&7Kurioje užduočių grupėje turėtų būti užduotis?"),
			"zh_TW", Utils.asList("&7這個任務應該要在哪個任務群組")
			);

	// editor : gui
	public static final Text GUI_QUESTCREATOR_EDITOR_GUI_NAMELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_GUI_NAMELORE", QCLocale.file,
			"en_US", Utils.asList("&7The name of the GUI"),
			"fr_FR", Utils.asList("&7Le nom du GUI"),
			"pt_BR", Utils.asList("&7Tamanho do menu GUI"),
			"zh_CN", Utils.asList("&7图形界面的大小"),
			"es_ES", Utils.asList("&7El tamaño de la GUI"),
			"lt_LT", Utils.asList("&7Grafinės sąsajos dydis"),
			"zh_TW", Utils.asList("&7GUI介面大小")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_GUI_SIZELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_GUI_NAMELORE", QCLocale.file,
			"en_US", Utils.asList("&7The size of the GUI"),
			"fr_FR", Utils.asList("&7La taille du GUI")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_GUI_CONTENTLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_GUI_CONTENTLORE", QCLocale.file,
			"en_US", Utils.asList("&7The content of the GUI"),
			"fr_FR", Utils.asList("&7Le contenu du GUI"),
			"pt_BR", Utils.asList("&7O conteúdo do GUI"),
			"zh_CN", Utils.asList("&7图形界面的内容"),
			"es_ES", Utils.asList("&7El contenido de la GUI"),
			"lt_LT", Utils.asList("&7Grafinės sąsajos turinys"),
			"zh_TW", Utils.asList("&7GUI介面的選項")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_GUI_CONTENT_TYPELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_GUI_CONTENT_TYPELORE", QCLocale.file,
			"en_US", Utils.asList("&7The type of content"),
			"fr_FR", Utils.asList("&7Le type de contenu"),
			"pt_BR", Utils.asList("&7O tipo de conteúdo"),
			"zh_CN", Utils.asList("&7内容的类型"),
			"es_ES", Utils.asList("&7El tipo de contenido"),
			"lt_LT", Utils.asList("&7Turinio tipas"),
			"zh_TW", Utils.asList("&7内容的類型")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_GUI_CONTENT_ITEMLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_GUI_CONTENT_ITEMLORE", QCLocale.file,
			"en_US", Utils.asList("&7The item"),
			"fr_FR", Utils.asList("&7L'item"),
			"pt_BR", Utils.asList("&7O item"),
			"zh_CN", Utils.asList("&7物品"),
			"es_ES", Utils.asList("&7El item"),
			"lt_LT", Utils.asList("&7Punktas"),
			"zh_TW", Utils.asList("&7物品")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_GUI_CONTENT_COMMANDSLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_GUI_CONTENT_COMMANDSLORE", QCLocale.file,
			"en_US", Utils.asList("&7The commands performed on click"),
			"fr_FR", Utils.asList("&7Les commandes exécutées au click"),
			"pt_BR", Utils.asList("&7Os comandos executados no clique"),
			"zh_CN", Utils.asList("&7点击时运行命令"),
			"es_ES", Utils.asList("&7Los comandos realizados ante un click"),
			"lt_LT", Utils.asList("&7Vykdykite komandą spustelėję"),
			"zh_TW", Utils.asList("&7點擊時執行指令")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_GUI_QUESTSLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_GUI_QUESTSLORE", QCLocale.file,
			"en_US", Utils.asList("&7The additionnal quests of the GUI", "&7 (added after &6content&7)", "&7 (use &egroup:ID &7for groups)"),
			"fr_FR", Utils.asList("&7Les quêtes additionnelles du GUI", "&7 (ajoutées après &6content&7)", "&7 (utilisez &egroup:ID &7pour les groupes)"),
			"pt_BR", Utils.asList("&7As missões adicionais do GUI", "&7 (adicionadas depois de &6content&7)", "&7 (use &egroup:ID &7para os grupos)"),
			"zh_CN", Utils.asList("&7图形菜单的额外任务", "&7 (添加在&6content&7后)", "&7 (使用 &egroup:ID &7指定任务组)"),
			"es_ES", Utils.asList("&7El grupo adicional de misiones de un GUI", "&7 (necesario después de &6content&7)", "&7 (usando &egroup:ID para los grupos)"),
			"lt_LT", Utils.asList("&7Papildomos grafinio meniu užduotys", "&7 (Pridėta &6content&7 Po)", "&7 (Naudokite &egroup:ID &7Priskirkite užduočių grupę)"),
			"zh_TW", Utils.asList("&7GUI介面的額外任務", "&7 (新增在&6Content&7後)", "&7 (使用 &egroup:ID &7指定任務群組)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_GUI_CLICKTYPEINFOLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_GUI_CLICKTYPEINFOLORE", QCLocale.file,
			"en_US", Utils.asList("&7Click type to display quest informations"),
			"fr_FR", Utils.asList("&7Type de clic pour afficher les informations de quête"),
			"pt_BR", Utils.asList("&7Clique em tipo para exibir informações da missão"),
			"zh_CN", Utils.asList("&7显示任务信息的点击类型"),
			"es_ES", Utils.asList("&7Haga click para mostrar información de la misión"),
			"lt_LT", Utils.asList("&7Parodykite užduoties informacijos paspaudimo tipą"),
			"zh_TW", Utils.asList("&7顯示任務介紹的點擊方式")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_GUI_CLICKTYPESTARTLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_GUI_CLICKTYPESTARTLORE", QCLocale.file,
			"en_US", Utils.asList("&7Click type to start a quest"),
			"fr_FR", Utils.asList("&7Type de clic pour démarrer une quête"),
			"pt_BR", Utils.asList("&7Clique no tipo para iniciar uma missão"),
			"zh_CN", Utils.asList("&7开始任务的点击类型"),
			"es_ES", Utils.asList("&7Haga click para comenzar la misión"),
			"lt_LT", Utils.asList("&7Pradėti spustelėkite užduoties tipą"),
			"zh_TW", Utils.asList("&7開始任務的點擊方式")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_GUI_CLICKTYPESTOPLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_GUI_CLICKTYPESTOPLORE", QCLocale.file,
			"en_US", Utils.asList("&7Click type to stop a quest"),
			"fr_FR", Utils.asList("&7Type de clic pour arrêter une quête"),
			"pt_BR", Utils.asList("&7Clique no tipo para parar uma missão"),
			"zh_CN", Utils.asList("&7中止任务的点击类型"),
			"es_ES", Utils.asList("&7Haga click para frenar la misión"),
			"lt_LT", Utils.asList("&7Spustelkite tipą norint sustabdyti misiją"),
			"zh_TW", Utils.asList("&7取消任務的點擊方式")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_GUI_SHOWQUESTAVAILABLELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_GUI_SHOWQUESTAVAILABLELORE", QCLocale.file,
			"en_US", Utils.asList("&7Should those quests be visible"),
			"fr_FR", Utils.asList("&7Est-ce que ces quêtes doivent être visibles"),
			"pt_BR", Utils.asList("&7Essas buscas devem ser visíveis."),
			"zh_CN", Utils.asList("&7任务是否应该可见"),
			"es_ES", Utils.asList("&7Deberían ser visibles esas misiones"),
			"lt_LT", Utils.asList("&7Ar užduotis turėtų būti matoma"),
			"zh_TW", Utils.asList("&7是否顯示任務可進行的圖示(如果你有設定)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_GUI_SHOWQUESTPROGRESSLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_GUI_SHOWQUESTPROGRESSLORE", QCLocale.file,
			"en_US", Utils.asList("&7Should those quests be visible"),
			"fr_FR", Utils.asList("&7Est-ce que ces quêtes doivent être visibles"),
			"pt_BR", Utils.asList("&7Essas buscas devem ser visíveis."),
			"zh_CN", Utils.asList("&7任务是否应该可见"),
			"es_ES", Utils.asList("&7Deberían ser visibles esas misiones"),
			"lt_LT", Utils.asList("&7Ar užduotis turėtų būti matoma"),
			"zh_TW", Utils.asList("&7是否顯示任務進行中的圖示(如果你有設定)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_GUI_SHOWQUESTCOOLDOWNLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_GUI_SHOWQUESTCOOLDOWNLORE", QCLocale.file,
			"en_US", Utils.asList("&7Should those quests be visible"),
			"fr_FR", Utils.asList("&7Est-ce que ces quêtes doivent être visibles"),
			"pt_BR", Utils.asList("&7Essas buscas devem ser visíveis."),
			"zh_CN", Utils.asList("&7任务是否应该可见"),
			"es_ES", Utils.asList("&7Deberían ser visibles esas misiones"),
			"lt_LT", Utils.asList("&7Ar užduotis turėtų būti matoma"),
			"zh_TW", Utils.asList("&7是否顯示任務冷卻中的圖示(如果你有設定)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_GUI_SHOWQUESTCOMPLETEDLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_GUI_SHOWQUESTCOMPLETEDLORE", QCLocale.file,
			"en_US", Utils.asList("&7Should those quests be visible"),
			"fr_FR", Utils.asList("&7Est-ce que ces quêtes doivent être visibles"),
			"pt_BR", Utils.asList("&7Essas buscas devem ser visíveis."),
			"zh_CN", Utils.asList("&7任务是否应该可见"),
			"es_ES", Utils.asList("&7Deberían ser visibles esas misiones"),
			"lt_LT", Utils.asList("&7Ar užduotis turėtų būti matoma"),
			"zh_TW", Utils.asList("&7是否顯示任務已完成的圖示(如果你有設定)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_GUI_SHOWQUESTUNAVAILABLELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_GUI_SHOWQUESTUNAVAILABLELORE", QCLocale.file,
			"en_US", Utils.asList("&7Should those quests be visible"),
			"fr_FR", Utils.asList("&7Est-ce que ces quêtes doivent être visibles"),
			"pt_BR", Utils.asList("&7Essas buscas devem ser visíveis."),
			"zh_CN", Utils.asList("&7任务是否应该可见"),
			"es_ES", Utils.asList("&7Deberían ser visibles esas misiones"),
			"lt_LT", Utils.asList("&7Ar užduotis turėtų būti matoma"),
			"zh_TW", Utils.asList("&7是否顯示任務無法執行的圖示(如果你有設定)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_GUI_ACTIVATORCUSTOMGUILORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_GUI_ACTIVATORCUSTOMGUILORE", QCLocale.file,
			"en_US", Utils.asList("&7What custom GUI should be linked to this activator"),
			"fr_FR", Utils.asList("&7Quel GUI personnalisé doit être lié à cet activateur"),
			"es_ES", Utils.asList("&7Cuál GUI personalizada debería ser enlazada a este activador"),
			"lt_LT", Utils.asList("&7Koks išskirtinis GUI vartotojo sąsaja turėtų būti susieta su šiuo aktyvatoriu"),
			"zh_TW", Utils.asList("&7這個任務開始觸發點要連結到哪個GUI")
			);

	// editor : condition
	public static final Text GUI_QUESTCREATOR_EDITORT_CONDITION_NEXTLINELORE = new Text(
			"GUI_QUESTCREATOR_EDITORT_CONDITION_NEXTLINELORE", QCLocale.file,
			"en_US", Utils.asList("&e{current}", "", "&7Edit the id", "", "&a&lLeft-click to edit", "&a&lRight-click to delete"),
			"fr_FR", Utils.asList("&e{current}", "", "&7Éditer l'ID", "", "&a&lClic gauche pour éditer", "&a&lClic droit pour supprimer"),
			"it_IT", Utils.asList("&e{current}", "", "&7Modifica il ID valore", "", "&a&lTasto sinistro per modificare", "&a&lTasto destro per eliminare"),
			"es_ES", Utils.asList("&e{current}", "", "&7Edite la id", "", "&a&lClick izquierdo para editar", "&a&lClick derecho para borrar"),
			"lt_LT", Utils.asList("&e{current}", "", "&7Redaguoti šį id", "", "&a&lPirmas-Pelės-klavišas redagavimas", "&a&lAntras-Pelės-klavišas ištrynimas"),
			"zh_TW", Utils.asList("&e{current}", "", "&7編輯ID", "", "&a&l左鍵 &6編輯", "&a&l右鍵 &c刪除")
			);

	public static final Text GUI_QUESTCREATOR_EDITORT_CONDITION_TOGGLEMODE = new Text(
			"GUI_QUESTCREATOR_EDITORT_CONDITION_TOGGLEMODE", QCLocale.file,
			"en_US", Utils.asList("&6Change mode"),
			"fr_FR", Utils.asList("&6Changer de mode"),
			"es_ES", Utils.asList("&6Cambio de modo"),
			"lt_LT", Utils.asList("&6Keisti režimą"),
			"zh_TW", Utils.asList("&6更改模式")
			);

	public static final Text GUI_QUESTCREATOR_EDITORT_CONDITION_TOGGLETOLOCALLORE = new Text(
			"GUI_QUESTCREATOR_EDITORT_CONDITION_TOGGLETOLOCALLORE", QCLocale.file,
			"en_US", Utils.asList("&7Current mode : &ereferenced IDs (conditions are registered in", "&e conditions.yml and only referenced here)", "", "&c&lThis action is irreversible", "&cClick to switch to local elements (conditions configuration will", "&c be in this QCLocale.file)", "&cAny referenced condition here will be copy/pasted locally"),
			"fr_FR", Utils.asList("&7Mode actuel : &eIDs référencés (les conditions sont enregistrées", "&e dans conditions.yml et seulement référencées ici)", "", "&c&lCette action est irréversible", "&cClic pour passer aux éléments locaux (la configuration des conditions", "&c sera dans ce fichier)", "&cLes conditions référencées ici seront copié/collées localement"),
			"es_ES", Utils.asList("&7Modo actual: &ereferenced Ids (las condiciones son registradas en", "&e conditions.yml y solo son referenciadas aquí", "", "&c&lEsta acción es irreversible!", "&cClick para cambiar a elementos locales (la configuración de condiciones", "&c estará en este archivo)", "&cCualquier referencia a una condición será copiada y pegada localmente."),
			"lt_LT", Utils.asList("&7Dabartinis režimas : &enurodytas IDs (sąlygos registruotos", "&e conditions.yml ir tik čia paminėta)", "", "&c&lŠis veiksmas yra negrįžtamas", "&cSpustelėkite, jei norite pereiti prie vietinių elementų", "&c (sąlygų konfigūracija bus šioje byloje)", "&cBet kuri minima sąlyga čia bus kopijuojama/įklijuojama lokaliai"),
			"zh_TW", Utils.asList("&7目前模式 : &6Rreferenced IDs", "&e (開始條件資料位於 conditionsl.yml)", "", "&c&l這個動作是無法復原的", "&c點擊切換至 Local Elements", "(開始條件設定方式只能在這個介面", "&c所有已設定的條件會在這被複製/貼上")
			);

	public static final Text GUI_QUESTCREATOR_EDITORT_CONDITION_TOGGLETOREFERENCELORE = new Text(
			"GUI_QUESTCREATOR_EDITORT_CONDITION_TOGGLETOREFERENCELORE", QCLocale.file,
			"en_US", Utils.asList("&7Current mode : &elocal (conditions configuration is in this QCLocale.file)", "", "&c&lThis action is irreversible", "&cClick to switch to referenced IDs (conditions will be registered", "&c in conditions.yml and only references here)", "&cAny local condition here will be copy/pasted in", "&c conditions.yml and referenced here"),
			"fr_FR", Utils.asList("&7Mode actuel : &elocal (la configuration des conditions", "&e se trouve dans ce fichier", "", "&c&lCette action est irréversible", "&cClic pour passer aux IDs référencés (les conditions seront enregistrées", "&c dans conditions.yml et seulement référencées ici)", "&cLes conditions locales ici seront copié/collées dans", "&c conditions.yml et référencées ici"),
			"es_ES", Utils.asList("&7Modo actual: &elocal (las condiciones son registradas en este archivo)", "", "&c&lEsta acción es irreversible!", "&cClick para cambiar las Ids referenciadas (las condiciones serán registradas", "&c en conditions.yml, y referenciadas aquí))", "&c Cualquier condición local será copiada y pegada en conditions.yml", "&c y referenciada aquí."),
			"lt_LT", Utils.asList("&7Dabartinis režimas : &evietiniai (sąlygų konfigūracija yra šiame faile)", "", "&c&lŠis veiksmas yra negrįžtamas", "&cSpustelėkite, jei norite perjungti į nurodytą IDs", "&c (sąlygos bus registruojamos conditions.yml ir čia tik nuorodos)", "&cBet kokios vietinės sąlygos čia bus kopijuoti/įklijuoti į", "&c conditions.yml ir nurodytas čia"),
			"zh_TW", Utils.asList("&7目前模式 : &6Local Elements", "&e (開始條件資料位於 conditionsl.yml)", "", "&c&l這個動作是無法復原的", "&c點擊切換至 Referenced IDs", "&c所有已設定的條件會在這被複製/貼上")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_TYPELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_TYPELORE", QCLocale.file,
			"en_US", Utils.asList("&7Type of condition"),
			"fr_FR", Utils.asList("&7Type de condition"),
			"it_IT", Utils.asList("&7Tipo di condizione"),
			"pt_BR", Utils.asList("&7Tipo de condição"),
			"zh_CN", Utils.asList("&7条件类型"),
			"es_ES", Utils.asList("&7Tipo de condición"),
			"lt_LT", Utils.asList("&7Sąlygos tipas"),
			"zh_TW", Utils.asList("&7條件類型")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_ONLYFORROLELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_ONLYFORROLELORE", QCLocale.file,
			"en_US", Utils.asList("&7Should the condition be checked only for", "&7 a specific role (&eempty = disabled&7)"),
			"fr_FR", Utils.asList("&7Est-ce que la condition doit être vérifiée", "&7 uniquement pour un rôle spécifique (&evide = désactivé&7)"),
			"pt_BR", Utils.asList("&7Se a condição for verificada apenas para", "&7uma função específica (&eempty = disabled&7)"),
			"zh_CN", Utils.asList("&7是否只检查一个特定成员的执行条件", "&7 (为空则不检查)"),
			"es_ES", Utils.asList("&7Debería verificarse la condición", "&7 solo para un rol específico? (&evació = inhabilitado&7)"),
			"lt_LT", Utils.asList("&7Ar tikrinti tik konkretaus nario vykdymo sąlygas", "&7 (Jei jis tuščias, jis nebus patikrintas)"),
			"zh_TW", Utils.asList("&7開始條件要對哪一個特定目標檢查", "&7 (&e未設置 = 全體&7)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_TAKEAFTERCOMPLETIONLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_TAKEAFTERCOMPLETIONLORE", QCLocale.file,
			"en_US", Utils.asList("&7Should the condition be taken", "&7 after completion (if applicable)"),
			"fr_FR", Utils.asList("&7Est-ce que la condition doit être", "&7 retirée après complétion (si applicable)"),
			"it_IT", Utils.asList("&7La condizione dovrebbe essere rimossa", "&7 dopo la completazione (se applicato)"),
			"pt_BR", Utils.asList("&7Se a condição for tomada", "&7após a conclusão (se aplicável)"),
			"zh_CN", Utils.asList("&7是否在完成后", "&7取消条件 (如果可用)"),
			"es_ES", Utils.asList("&7Si la condición es tomada", "&7 después de la completición (en caso de ser aplicable)"),
			"lt_LT", Utils.asList("&7Ar jis baigtas?", "&7Atšaukimo sąlyga (jei yra)"),
			"zh_TW", Utils.asList("&7是否在完成後", "&7取消條件 (如果可用)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_ERRORMESSAGELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_ERRORMESSAGELORE", QCLocale.file,
			"en_US", Utils.asList("&7An error message displayed when", "&7 the condition isn't completed"),
			"fr_FR", Utils.asList("&7Un message d'erreur affiché quand", "&7 la condition n'est pas complétée"),
			"it_IT", Utils.asList("&7Un messaggio di errore mostrato quando", "&7 la condizione non è completata"),
			"pt_BR", Utils.asList("&7Uma mensagem de erro exibida quando", "&7a condição não está concluída"),
			"zh_CN", Utils.asList("&7未符合条件时", "&7发送的错误消息"),
			"es_ES", Utils.asList("&7Un mensaje de error mostrado cuando", "&7 la condición no está completa."),
			"lt_LT", Utils.asList("&7Kai netenkinamos sąlygos", "&7Klaidos pranešimas išsiųstas"),
			"zh_TW", Utils.asList("&7未符合條件時", "&7顯示的錯誤訊息")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_ERRORMESSAGETYPELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_ERRORMESSAGETYPELORE", QCLocale.file,
			"en_US", Utils.asList("&7Should the error message be a list of messages sent, or ", "&7 should a random message of the list be sent"),
			"fr_FR", Utils.asList("&7Est-ce que le message d'erreur doit être une liste de", "&7 messages envoyés, ou bien est-ce qu'un message aléatoire", "&7 de la liste doit être envoyé"),
			"es_ES", Utils.asList("&7¿Debería el mensaje de error estar en una lista de mensajes enviados, o ", "&7 debería un mensaje de la lista ser enviado de manera aleatoria?"),
			"zh_TW", Utils.asList("&7錯誤訊息要以列表的方式顯示或是隨機列表顯示")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_ITEMSLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_ITEMSLORE", QCLocale.file,
			"en_US", Utils.asList("&7List of items needed"),
			"fr_FR", Utils.asList("&7Liste d'items requis"),
			"it_IT", Utils.asList("&7Lista degli oggetti necessari"),
			"pt_BR", Utils.asList("&7Lista de itens necessários"),
			"zh_CN", Utils.asList("&7所需物品列表"),
			"es_ES", Utils.asList("&7Lista de items requeridos"),
			"lt_LT", Utils.asList("&7Reikalingų daiktų sąrašas"),
			"zh_TW", Utils.asList("&7所需物品列表")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_PLACEHOLDERAPILORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_PLACEHOLDERAPILORE", QCLocale.file,
			"en_US", Utils.asList("&7Should PlaceholderAPI be used"),
			"fr_FR", Utils.asList("&7Est-ce que PlaceholderAPI doit être utilisé"),
			"it_IT", Utils.asList("&7PlaceholderAPI potrebbe essere usato"),
			"pt_BR", Utils.asList("&7Deve ser usado o PlaceholderAPI"),
			"zh_CN", Utils.asList("&7是否使用PlaceholderAPI"),
			"es_ES", Utils.asList("&7Debería usarse PlaceholderAPI"),
			"lt_LT", Utils.asList("&7Ar naudoti PlaceholderAPI"),
			"zh_TW", Utils.asList("&7是否使用PlaceholderAPI")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_VARIABLELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_VARIABLELORE", QCLocale.file,
			"en_US", Utils.asList("&7Name of variable"),
			"fr_FR", Utils.asList("&7Nom de la variable"),
			"it_IT", Utils.asList("&7Nome della variabile"),
			"pt_BR", Utils.asList("&7Nome da variável"),
			"zh_CN", Utils.asList("&7变量名"),
			"es_ES", Utils.asList("&7Nombre de la variable"),
			"lt_LT", Utils.asList("&7Kintamasis vardas"),
			"zh_TW", Utils.asList("&7參數名")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_SCOREBOARDTAGNAMELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_SCOREBOARDTAGNAMELORE", QCLocale.file,
			"en_US", Utils.asList("&7Name of scoreboard tag"),
			"fr_FR", Utils.asList("&7Nom du tag de scoreboard")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_SCOREBOARDOBJECTIVENAMELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_SCOREBOARDOBJECTIVENAMELORE", QCLocale.file,
			"en_US", Utils.asList("&7Name of scoreboard objective"),
			"fr_FR", Utils.asList("&7Nom de l'objectif du scoreboard")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_SCOREBOARDOBJECTIVESCORENAMELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_SCOREBOARDOBJECTIVESCORENAMELORE", QCLocale.file,
			"en_US", Utils.asList("&7Name of scoreboard objective score"),
			"fr_FR", Utils.asList("&7Nom du score de l'objectif du scoreboard")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_VALUELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_VALUELORE", QCLocale.file,
			"en_US", Utils.asList("&7Value of variable"),
			"fr_FR", Utils.asList("&7Valeur de la variable"),
			"it_IT", Utils.asList("&7Valore della variabile"),
			"pt_BR", Utils.asList("&7Valor da variável"),
			"zh_CN", Utils.asList("&7变量数值"),
			"es_ES", Utils.asList("&7Valor de la variable"),
			"lt_LT", Utils.asList("&7Kintama vertė"),
			"zh_TW", Utils.asList("&7變數參數")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_CHECKLASTCOMPLETIONONLYLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_CHECKLASTCOMPLETIONONLYLORE", QCLocale.file,
			"en_US", Utils.asList("&7Restricts checks to the latest completion"),
			"fr_FR", Utils.asList("&7Restreindre les vérifications à la dernière completion"),
			"it_IT", Utils.asList("&7Limita i controlli al completamento più recente"),
			"pt_BR", Utils.asList("&7Restringe as verificações para a conclusão mais recente"),
			"zh_CN", Utils.asList("&7将检测限制为最后完成"),
			"es_ES", Utils.asList("&7Restringe las verificaciones a la última completición"),
			"lt_LT", Utils.asList("&7Apriboti aptikimą iki galutinio baigimo"),
			"zh_TW", Utils.asList("&7將檢測限制為最後完成")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_MAXDELAYLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_MAXDELAYLORE", QCLocale.file,
			"en_US", Utils.asList("&7Maximum authorized completion delay"),
			"fr_FR", Utils.asList("&7Délai de complétion maximum autorisé"),
			"it_IT", Utils.asList("&7Ritardo massimo di completamento autorizzato"),
			"pt_BR", Utils.asList("&7Atraso de conclusão autorizado máximo"),
			"zh_CN", Utils.asList("&7最大授权完成延迟"),
			"es_ES", Utils.asList("&7Máximo retraso autorizado para la completición"),
			"lt_LT", Utils.asList("&7Maksimalus autorizacijos pildymo atidėjimas"),
			"zh_TW", Utils.asList("&7最大授權完成延遲")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_WORLDLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_WORLDLORE", QCLocale.file,
			"en_US", Utils.asList("&7Name of world"),
			"fr_FR", Utils.asList("&7Nom du monde"),
			"it_IT", Utils.asList("&7Nome del mondo"),
			"pt_BR", Utils.asList("&7Nome do Mundo"),
			"zh_CN", Utils.asList("&7世界名"),
			"es_ES", Utils.asList("&7Nombre del mundo"),
			"lt_LT", Utils.asList("&7Pasaulio pavadinimas"),
			"zh_TW", Utils.asList("&7世界名稱")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_REGIONLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_REGIONLORE", QCLocale.file,
			"en_US", Utils.asList("&7Id of WorldGuard region"),
			"fr_FR", Utils.asList("&7Id de la région WorldGuard"),
			"it_IT", Utils.asList("&7Id della region di WorldGuard"),
			"pt_BR", Utils.asList("&7Id da regiao do worldguard"),
			"zh_CN", Utils.asList("&7WorldGuard区域id"),
			"es_ES", Utils.asList("&7Id de la región de WorldGuard"),
			"lt_LT", Utils.asList("&7WorldGuard regiono ID"),
			"zh_TW", Utils.asList("&7WorldGuard領地ID")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_CITIZENSNPCIDLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_CITIZENSNPCIDLORE", QCLocale.file,
			"en_US", Utils.asList("&7Id of Citizens NPS"),
			"fr_FR", Utils.asList("&7Id du NPC Citizens"),
			"it_IT", Utils.asList("&7Id dell'NPS di Citizens"),
			"pt_BR", Utils.asList("&7Id do Citizens NPC"),
			"zh_CN", Utils.asList("&7Citizens的NPC的id"),
			"es_ES", Utils.asList("&7Id del NPC de Citizens"),
			"lt_LT", Utils.asList("&7Citizens NPC ID")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_MINQUESTSFORGUILORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_MINQUESTSFORGUILORE", QCLocale.file,
			"en_US", Utils.asList("&7Starting at how many quests shoud the selection", "&7 gui be opened"),
			"fr_FR", Utils.asList("&7À partir de combien de quêtes est-ce que le GUI de", "&7 de sélection doit être ouvert"),
			"pt_BR", Utils.asList("&7Começando em quantas missões a interface de seleção", "&7deve ser aberta"),
			"es_ES", Utils.asList("&7Comenzando cuantas quests debería abrirse", "&7 el gui de selección"),
			"lt_LT", Utils.asList("&7Pradėkite nuo to, kiek svečių turėtų atsidaryti", "&7 gui būti atidarytas"),
			"zh_TW", Utils.asList("&7至少要有幾個設定的任務才會啟用GUI")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_ALLOWGUICLICKSTARTLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_ALLOWGUICLICKSTARTLORE", QCLocale.file,
			"en_US", Utils.asList("&7Should the quest be started when", "&7 right-clicked in a regular GUI"),
			"fr_FR", Utils.asList("&7Est-ce que la quête doit être démarrée", "&7 lors du clic-droit dans un GUI normal"),
			"it_IT", Utils.asList("&7La missione dovrebbe essere iniziata quando", "&7 si clicca col tasto destro in una GUI regolare"),
			"pt_BR", Utils.asList("&7A quest deve ser iniciada quando", "&7clicada com o botão direito do mouse em um GUI normal"),
			"zh_CN", Utils.asList("&7是否在右击普通菜单时", "&7开始任务"),
			"es_ES", Utils.asList("&7Debería comenzarse la misión cuando", "&7 se realiza click derecho en un GUI normal"),
			"lt_LT", Utils.asList("&7Nesvarbu, ar dešiniuoju pelės mygtuku", "&7spustelėkite įprastą meniu pradėti užduotį"),
			"zh_TW", Utils.asList("&7是否在右鍵點擊圖示時開始任務")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_TIMESTARTTICKSLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_TIMESTARTTICKSLORE", QCLocale.file,
			"en_US", Utils.asList("&7Time frame start ticks"),
			"fr_FR", Utils.asList("&7Ticks de début de période"),
			"pt_BR", Utils.asList("&7Tempo em tick que ira iniciar"),
			"es_ES", Utils.asList("&7Ticks para el comienzo del período"),
			"lt_LT", Utils.asList("&7Laikas nuo, kada prasidės")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_TIMEENDTICKSLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_TIMEENDTICKSLORE", QCLocale.file,
			"en_US", Utils.asList("&7Time frame end ticks"),
			"fr_FR", Utils.asList("&7Ticks de fin de la période"),
			"pt_BR", Utils.asList("&7Tempo em tick que ira finalizar"),
			"es_ES", Utils.asList("&7Ticks para finalizar el período"),
			"lt_LT", Utils.asList("&7Laikas nuo, kada baigsis")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_TIMESTARTDAYLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_TIMESTARTDAYLORE", QCLocale.file,
			"en_US", Utils.asList("&7Time frame start day"),
			"fr_FR", Utils.asList("&7Jour de début de la période"),
			"pt_BR", Utils.asList("&7Dia de início do período de tempo."),
			"es_ES", Utils.asList("&7Dia de inicio del período"),
			"lt_LT", Utils.asList("&7Laikotarpio pradžios diena")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_TIMEENDDAYLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_TIMEENDDAYLORE", QCLocale.file,
			"en_US", Utils.asList("&7Time frame end day"),
			"fr_FR", Utils.asList("&7Jour de fin de la période"),
			"pt_BR", Utils.asList("&7Dia final do prazo"),
			"es_ES", Utils.asList("&7Dia de finalización del período"),
			"lt_LT", Utils.asList("&7Laikotarpio pabaigos diena")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_TIMESTARTHOURLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_TIMESTARTHOURLORE", QCLocale.file,
			"en_US", Utils.asList("&7Time frame start hour"),
			"fr_FR", Utils.asList("&7Heure de début de la période"),
			"pt_BR", Utils.asList("&7Hora de início do período de tempo"),
			"es_ES", Utils.asList("&7Hora de comienzo del período"),
			"lt_LT", Utils.asList("&7Laikotarpio pradžios valanda")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_TIMESTARTMINUTELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_TIMESTARTMINUTELORE", QCLocale.file,
			"en_US", Utils.asList("&7Time frame start minute"),
			"fr_FR", Utils.asList("&7Minute de début de la période"),
			"pt_BR", Utils.asList("&7Minuto de início do período de tempo"),
			"es_ES", Utils.asList("&7Minuto de comienzo del período"),
			"lt_LT", Utils.asList("&7Laikotarpio pradžios minutė")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_TIMEENDHOURLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_TIMEENDHOURLORE", QCLocale.file,
			"en_US", Utils.asList("&7Time frame end hour"),
			"fr_FR", Utils.asList("&7Heure de fin de la période"),
			"pt_BR", Utils.asList("&7Hora final do período de tempo"),
			"es_ES", Utils.asList("&7Hora final del período del tiempo"),
			"lt_LT", Utils.asList("&7Laikotarpio pabaigos valanda")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_TIMEENDMINUTELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_TIMEENDMINUTELORE", QCLocale.file,
			"en_US", Utils.asList("&7Time frame end minute"),
			"fr_FR", Utils.asList("&7Minute de fin de la période"),
			"pt_BR", Utils.asList("&7Minuto final do período de tempo"),
			"es_ES", Utils.asList("&7Minuto de finalización del período"),
			"lt_LT", Utils.asList("&7Laikotarpio pradžios minutė")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_INTERACTIONCLICKTYPELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_INTERACTIONCLICKTYPELORE", QCLocale.file,
			"en_US", Utils.asList("&7Type of click that starts/stop a quest or", "&7 opens the quest model selection GUI"),
			"fr_FR", Utils.asList("&7Type de clic qui démarre/arrête une quête ou", "&7 qui ouvre le GUI de sélection de", "&7 modèle de quête"),
			"it_IT", Utils.asList("&7Tipo di clic che avvia una missione o", "&7 apre la GUI di selezione del modello di ricerca"),
			"pt_BR", Utils.asList("&7Tipo de clique que inicia/interrompe uma missão ou", "&7abre o GUI de seleção de modelo de missão"),
			"zh_CN", Utils.asList("&7开始任务或打开任务模型选择菜单", "&7的点击类型"),
			"es_ES", Utils.asList("&7Tipo de click para empezar/frenar una misión o", "&7 abrir el GUI de selección de modelo de misión"),
			"lt_LT", Utils.asList("&7Paleiskite užduotį arba atidarykite užduoties", "&7modelio pasirinkimo meniu pasirinkite tipą"),
			"zh_TW", Utils.asList("&7開始任務/取消任務 或是 開啟GUI的點擊類型")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_SNEAKCLICKCANCELLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_SNEAKCLICKCANCELLORE", QCLocale.file,
			"en_US", Utils.asList("&7Should the cancel quest GUI be opened", "&7 on sneak-click"),
			"fr_FR", Utils.asList("&7Est-ce que le GUI d'annulation de quête", "&7 au clic-accroupi"),
			"it_IT", Utils.asList("&7Dovrebbe essere aperta la GUI della richiesta di cancellazione", "&7 allo sneak-click"),
			"pt_BR", Utils.asList("&7Caso a GUI cancelar a missão seja", "&7aberta com um clique."),
			"zh_CN", Utils.asList("&7是否打开取消任务菜单", "&7 on sneak-click"),
			"es_ES", Utils.asList("&7Debería abrirse el GUI de cancelación de misiones", "&7 al agacharse y clickear"),
			"lt_LT", Utils.asList("&7Ar atidaryti atšaukimo užduoties meniu", "&7 pritūpus-paspausti"),
			"zh_TW", Utils.asList("&7是否要在按著SHIFT點擊時開啟取消任務的GUI")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_PARTICLEAVAILABLELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_PARTICLEAVAILABLELORE", QCLocale.file,
			"en_US", Utils.asList("&7Particle displayed when a quest", "&7 is available"),
			"fr_FR", Utils.asList("&7Particule affichée lorsqu'une quête", "&7 est disponible"),
			"it_IT", Utils.asList("&7Particelle mostrate quando una quest", "&7 è disponibile"),
			"pt_BR", Utils.asList("&7Partícula exibida quando uma missão", "&7está disponível."),
			"zh_CN", Utils.asList("&7有可接受任务时", "&7显示的粒子效果"),
			"es_ES", Utils.asList("&7Particula mostrada cuándo una misión", "&7 está disponible"),
			"lt_LT", Utils.asList("&7Kai yra priimtina užduotis", "&7Parodytas dalelių efektas"),
			"zh_TW", Utils.asList("&7有可接受任務時", "&7顯示的粒子效果")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_PARTICLEPROGRESSLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_PARTICLEPROGRESSLORE", QCLocale.file,
			"en_US", Utils.asList("&7Particle displayed when a quest", "&7 is in progress"),
			"fr_FR", Utils.asList("&7Particule affichée lorsqu'une quête", "&7 est en progression"),
			"it_IT", Utils.asList("&7Particelle mostrate quando una quest", "&7 è in progresso"),
			"pt_BR", Utils.asList("&7Partícula exibida quando uma missão", "&7está em progresso."),
			"zh_CN", Utils.asList("&7任务进行时", "&7显示的粒子效果"),
			"es_ES", Utils.asList("&7Partícula mostrada cuándo una misión", "&7 está en progreso"),
			"lt_LT", Utils.asList("&7Kai vykdoma užduotis", "&7Parodytas dalelių efektas"),
			"zh_TW", Utils.asList("&7任務進行時", "&7顯示的粒子效果")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_PARTICLECOOLDOWNLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_PARTICLECOOLDOWNLORE", QCLocale.file,
			"en_US", Utils.asList("&7Particle displayed when a quest", "&7 is in cooldown"),
			"fr_FR", Utils.asList("&7Particule affichée lorsqu'une quête", "&7 est en cooldown"),
			"it_IT", Utils.asList("&7Particelle mostrate quando una quest", "&7 è in cooldown"),
			"pt_BR", Utils.asList("&7Partícula exibida quando uma missão", "&7está em cooldown."),
			"zh_CN", Utils.asList("&7任务冷却中", "&7显示的粒子效果"),
			"es_ES", Utils.asList("&7Partícula mostrada cuándo una misión", "&7 está en enfriamiento"),
			"lt_LT", Utils.asList("&7Užduoties laukimas", "&7 Parodytas dalelių efektas"),
			"zh_TW", Utils.asList("&7任務冷卻中", "&7顯示的粒子效果")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_PARTICLECOMPLETEDLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_PARTICLECOMPLETEDLORE", QCLocale.file,
			"en_US", Utils.asList("&7Particle displayed when a quest", "&7 is completed"),
			"fr_FR", Utils.asList("&7Particule affichée lorsqu'une quête", "&7 est complétée"),
			"it_IT", Utils.asList("&7Particelle mostrate quando una quest", "&7 è completa"),
			"pt_BR", Utils.asList("&7Partícula exibida quando uma missão", "&7 está completa."),
			"zh_CN", Utils.asList("&7任务完成时", "&7显示的粒子效果"),
			"es_ES", Utils.asList("&7Partícula mostrada cuándo una misión", "&7 ha sido completada "),
			"lt_LT", Utils.asList("&7Kai užduotis bus atlikta", "&7Parodytas dalelių efektas"),
			"zh_TW", Utils.asList("&7任務完成時", "&7顯示的粒子效果")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_PARTICLEUNAVAILABLELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_PARTICLEUNAVAILABLELORE", QCLocale.file,
			"en_US", Utils.asList("&7Particle displayed when a quest", "&7 is not available"),
			"fr_FR", Utils.asList("&7Particule affichée lorsqu'une quête", "&7 n'est pas disponible"),
			"pt_BR", Utils.asList("&7Partícula exibida quando uma missão", "&7não está disponível."),
			"zh_CN", Utils.asList("&7任务不可用时", "&7显示的粒子效果"),
			"es_ES", Utils.asList("&7Partícula mostrada cuándo una misión", "&7 no está disponible"),
			"lt_LT", Utils.asList("&7Kai užduoties nėra", "&7Parodytas dalelių efektas")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_BLOCKLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_BLOCKLORE", QCLocale.file,
			"en_US", Utils.asList("&7Location of block"),
			"fr_FR", Utils.asList("&7Emplacement du bloc"),
			"it_IT", Utils.asList("&7Posizione del blocco"),
			"pt_BR", Utils.asList("&7Localização do bloco"),
			"zh_CN", Utils.asList("&7方块的地点"),
			"es_ES", Utils.asList("&7Localización del bloque"),
			"lt_LT", Utils.asList("&7Bloko lokacija/vieta"),
			"zh_TW", Utils.asList("&7方塊地點")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_OFFYLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_OFFYLORE", QCLocale.file,
			"en_US", Utils.asList("&7Y axis particle offset"),
			"fr_FR", Utils.asList("&7Différence de particule sur l'axe Y"),
			"it_IT", Utils.asList("&7Offset delle particelle sull'asse Y."),
			"pt_BR", Utils.asList("&7Deslocamento da partícula do eixo Y"),
			"zh_CN", Utils.asList("&7Y 轴粒子偏移"),
			"es_ES", Utils.asList("&7Desplazamiento en el eje Y del efecto de las partículas"),
			"lt_LT", Utils.asList("&7Y Koordinatės"),
			"zh_TW", Utils.asList("&7Y 軸粒子偏移")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_OFFXLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_OFFXLORE", QCLocale.file,
			"en_US", Utils.asList("&7X axis particle offset"),
			"fr_FR", Utils.asList("&7Différence de particule sur l'axe X"),
			"zh_CN", Utils.asList("&7X 轴粒子偏移"),
			"it_IT", Utils.asList("&7Offset delle particelle sull'asse X."),
			"es_ES", Utils.asList("&7Desplazamiento en el eje X del efecto de las partículas"),
			"lt_LT", Utils.asList("&7X Koordinatės"),
			"zh_TW", Utils.asList("&7X 轴粒子偏移")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_OFFZLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_OFFZLORE", QCLocale.file,
			"en_US", Utils.asList("&7Z axis particle offset"),
			"fr_FR", Utils.asList("&7Différence de particule sur l'axe Z"),
			"zh_CN", Utils.asList("&7Z 轴粒子偏移"),
			"it_IT", Utils.asList("&7Offset delle particelle sull'asse Z."),
			"es_ES", Utils.asList("&7Desplazamiento en el eje Z del efecto de las partículas"),
			"lt_LT", Utils.asList("&7Z Koordinatės"),
			"zh_TW", Utils.asList("&7Z 轴粒子偏移")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_ENTITYNAMELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_ENTITYNAMELORE", QCLocale.file,
			"en_US", Utils.asList("&7Name of entity (can be secret)"),
			"fr_FR", Utils.asList("&7Nom de l'entité (peut être secret)"),
			"it_IT", Utils.asList("&7Nome dell'entità (Può essere segreto)"),
			"pt_BR", Utils.asList("&7Nome da entidade (pode ser secreto)"),
			"zh_CN", Utils.asList("&7实体名 (可隐藏)"),
			"es_ES", Utils.asList("&7Nombre de la entidad (puede ser secreto)"),
			"lt_LT", Utils.asList("&7Subjekto pavadinimas (Galima paslėpti)"),
			"zh_TW", Utils.asList("&7實體名 (可隱藏)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_ENTITYUUIDLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_ENTITYUUIDLORE", QCLocale.file,
			"en_US", Utils.asList("&7UUID of entity"),
			"fr_FR", Utils.asList("&7UUID de l'entité"),
			"it_IT", Utils.asList("&7UUID dell'entità"),
			"pt_BR", Utils.asList("&7UUID de entidade"),
			"zh_CN", Utils.asList("&7实体的UUID"),
			"es_ES", Utils.asList("&7UUID de la entidad"),
			"lt_LT", Utils.asList("&7Subjekto UUID"),
			"zh_TW", Utils.asList("&7實體的UUID")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_DELAYLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_DELAYLORE", QCLocale.file,
			"en_US", Utils.asList("&7Delay (in minutes)"),
			"fr_FR", Utils.asList("&7Délai (en minutes)"),
			"it_IT", Utils.asList("&7Ritardo (in minuti)"),
			"pt_BR", Utils.asList("&7Tempo (em minutos)"),
			"zh_CN", Utils.asList("&7延迟 (单位为分钟)"),
			"es_ES", Utils.asList("&7Retraso (en minutos)"),
			"lt_LT", Utils.asList("&7Delsimas (minutėmis)"),
			"zh_TW", Utils.asList("&7延遲 (單位為分鐘)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_CONDITION_HOUROFDAYLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_CONDITION_HOUROFDAYLORE", QCLocale.file,
			"en_US", Utils.asList("&7Hour of day (24h format)"),
			"fr_FR", Utils.asList("&7Heure de la journée (format 24h)"),
			"it_IT", Utils.asList("&7Ore del giorno (Formato 24h )"),
			"pt_BR", Utils.asList("&7Hora do dia (24h formato)"),
			"zh_CN", Utils.asList("&7一天的时间 (24h 时间格式)"),
			"es_ES", Utils.asList("&7Hora del día (en formato 24h)"),
			"lt_LT", Utils.asList("&7Vieną dieną (24h Laiko formatas)"),
			"zh_TW", Utils.asList("&7一天的時間 (24h 時間格式)")
			);

	// editor : model
	public static final Text GUI_QUESTCREATOR_EDITOR_MODEL_NAMELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_MODEL_NAMELORE", QCLocale.file,
			"en_US", Utils.asList("&7How should this quest be named"),
			"fr_FR", Utils.asList("&7Comment cette quête doit être appelée"),
			"it_IT", Utils.asList("&7Come dovrebbe essere chiamata questa ricerca"),
			"pt_BR", Utils.asList("&7Como essa quest deve ser nomeada"),
			"zh_CN", Utils.asList("&7如何命名这个任务"),
			"es_ES", Utils.asList("&7Cómo debería llamarse esta misión"),
			"lt_LT", Utils.asList("&7Kaip pavadinti šią užduotį"),
			"zh_TW", Utils.asList("&7如何命名這個任務")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_MODEL_DESCRIPTIONLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_MODEL_DESCRIPTIONLORE", QCLocale.file,
			"en_US", Utils.asList("&7A quick description of this quest"),
			"fr_FR", Utils.asList("&7Une description rapide de cette quête"),
			"it_IT", Utils.asList("&7Una breve descrizione di questa ricerca"),
			"pt_BR", Utils.asList("&7Uma descrição rápida dessa missão"),
			"zh_CN", Utils.asList("&7任务简介"),
			"es_ES", Utils.asList("&7Una descripción rápida de esta misión"),
			"lt_LT", Utils.asList("&7Užduoties įvadas/aprašymas"),
			"zh_TW", Utils.asList("&7任務介紹")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_MODEL_MAXCONCURRENTINSTANCESLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_MODEL_MAXCONCURRENTINSTANCESLORE", QCLocale.file,
			"en_US", Utils.asList("&7Maximum amount of running quests with", "&7 this quest model"),
			"fr_FR", Utils.asList("&7Nombre maximum de quêtes actives avec", "&7 ce modèle de quête"),
			"it_IT", Utils.asList("&7Numero massimo di missioni in esecuzione", "&7 con questo modello di ricerca"),
			"pt_BR", Utils.asList("&7Quantidade máxima de missões em execução", "&7com este modelo de missão"),
			"zh_CN", Utils.asList("&7这个任务模型的", "&7最大可接受任务数"),
			"es_ES", Utils.asList("&7Cantidad máxima de misiones activas en", "&7 este modelo de misión"),
			"lt_LT", Utils.asList("&7Maksimali vykdomos misijų suma", "&7su šiuo misijos modėliu"),
			"zh_TW", Utils.asList("&7這個任務可同時", "&7有多少玩家進行")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_MODEL_MAXCONCURRENTINSTANCESQUEUELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_MODEL_MAXCONCURRENTINSTANCESQUEUELORE", QCLocale.file,
			"en_US", Utils.asList("&7Should there be an automatic queue when", "&6 max_concurrent_instances &7is reached"),
			"fr_FR", Utils.asList("&7Est-ce qu'il doit y avoir une queue automatique", "&7 lorsque &6max_concurrent_instances &7est atteint"),
			"it_IT", Utils.asList("&7Dovrebbe esserci una coda automatica quando", "&6 max_concurrent_instances &7è raggiunto"),
			"pt_BR", Utils.asList("&7Deve haver uma fila automática", "&6max_concurrent_instances &7é atingida"),
			"zh_CN", Utils.asList("&7是否在达到max_concurrent_instances后", "&6使用自动任务排队"),
			"es_ES", Utils.asList("&7Debería haber una cola automática cuándo", "&7 se llega al &6número máximo concurrente &7 de instancias?"),
			"lt_LT", Utils.asList("&7Ar turėtų būti automatinė eilė, kada", "&6 max_concurrent_instances &7yra pasiektas"),
			"zh_TW", Utils.asList("&7是否在達到&c最大玩家進行數&7後", "&6啟用自動任務排隊")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_MODEL_MINPLAYERSLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_MODEL_MINPLAYERSLORE", QCLocale.file,
			"en_US", Utils.asList("&7Minimum amount of players for this quest"),
			"fr_FR", Utils.asList("&7Nombre de joueurs minimum pour cette quête"),
			"it_IT", Utils.asList("&7Quantità minima di giocatori per questa quest"),
			"pt_BR", Utils.asList("&7Quantidade mínima de jogadores para esta missão"),
			"zh_CN", Utils.asList("&7接受任务所需最小玩家数"),
			"es_ES", Utils.asList("&7Cantidad mínima de jugadores para esta misión"),
			"lt_LT", Utils.asList("&7Mažiausias žaidėjų skaičius, reikalingas norint įvykdyti užduotį"),
			"zh_TW", Utils.asList("&7進行任務所需最小玩家數")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_MODEL_MAXPLAYERSLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_MODEL_MAXPLAYERSLORE", QCLocale.file,
			"en_US", Utils.asList("&7Maximum amount of players for this quest"),
			"fr_FR", Utils.asList("&7Nombre de joueurs maximum pour cette quête"),
			"it_IT", Utils.asList("&7Numero massimo di giocatori per questa quest"),
			"pt_BR", Utils.asList("&7Quantidade máxima de jogadores para esta missão"),
			"zh_CN", Utils.asList("&7接受任务所需最大玩家数"),
			"es_ES", Utils.asList("&7Cantidad máxima de jugadores para esta misión"),
			"lt_LT", Utils.asList("&7Maksimalus žaidėjų skaičius, reikalingas priimti užduotį"),
			"zh_TW", Utils.asList("&7進行任務所需最大玩家數")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_MODEL_MAXCOMPLETIONSLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_MODEL_MAXCOMPLETIONSLORE", QCLocale.file,
			"en_US", Utils.asList("&7Maximum amount of completions for this quest"),
			"fr_FR", Utils.asList("&7Nombre de complétions maximum pour cette quête"),
			"it_IT", Utils.asList("&7Numero massimo di competizioni per questa quest"),
			"pt_BR", Utils.asList("&7Quantidade máxima de conclusões para esta missão"),
			"zh_CN", Utils.asList("&7这个任务可完成的最大次数"),
			"es_ES", Utils.asList("&7Cantidad máxima de completiciones para esta misión"),
			"lt_LT", Utils.asList("&7Maksimalus kartų skaičius, per kurį ši užduotis gali būti atlikta"),
			"zh_TW", Utils.asList("&7這個任務玩家可重複進行幾次")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_MODEL_COOLDOWNLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_MODEL_COOLDOWNLORE", QCLocale.file,
			"en_US", Utils.asList("&7Configure the cooldown options for this quest", "&7 if &6max_completions &7is more than 1"),
			"fr_FR", Utils.asList("&7Configurez les options de cooldown pour cette quête", "&7 si &6max_completions &7est plus de 1"),
			"it_IT", Utils.asList("&7Configura le opzioni del cooldown per la quest", "&7 se &6max_completions &7è più di 1"),
			"pt_BR", Utils.asList("&7Configure as opções de cooldown para essa missão", "&7 e se &6max_completions &7é mais que 1"),
			"zh_CN", Utils.asList("&7如果&6max_completions &7大于1'  ", "&7则设置这个任务的冷却"),
			"es_ES", Utils.asList("&7Configure las opciones de enfriamiento para esta misión", "&7 si &6max_complitions &7es mayor que 1"),
			"lt_LT", Utils.asList("&7Jei &6max_completions &7Didesnis nei 1'  ", "&7Tada nustatykite šios užduoties laikmatį/cooldowną"),
			"zh_TW", Utils.asList("&7如果&6max_completions &7大於1", "&7則可以選擇設置任務冷卻")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_MODEL_TIMELIMITLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_MODEL_TIMELIMITLORE", QCLocale.file,
			"en_US", Utils.asList("&7Limit of time before the quest", "&7 is failed (in minutes)"),
			"fr_FR", Utils.asList("&7Limite de temps avant que la quête", "&7 échoue (en minutes)"),
			"it_IT", Utils.asList("&7Limite del tempo prima che la quest", "&7 fallisca (in minuti)"),
			"pt_BR", Utils.asList("&7Limite de tempo antes que a missão", "&7falhe (em minutos)"),
			"zh_CN", Utils.asList("&7任务失败后的", "&7时间限制(单位为分钟)"),
			"es_ES", Utils.asList("&7Tiempo límite antes de que la misión", "&7 falle (en minutos)"),
			"lt_LT", Utils.asList("&7Jei &6max_completions &7Didesnis nei 1'  ", "&7Tada nustatykite šios užduoties laikmatį/cooldowną"),
			"zh_TW", Utils.asList("&7時間限制(單位為分鐘)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_MODEL_ACTIONBARLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_MODEL_ACTIONBARLORE", QCLocale.file,
			"en_US", Utils.asList("&7Action bar displayed when this quest is running"),
			"fr_FR", Utils.asList("&7Action bar affichée quand cette quête est active"),
			"it_IT", Utils.asList("&7Barra delle azioni visualizzata quando questa missione è in esecuzione"),
			"pt_BR", Utils.asList("&7Action bar exibida quando esta missão está sendo executada"),
			"zh_CN", Utils.asList("&7进行任务中显示的消息条"),
			"es_ES", Utils.asList("&7Barra de acciones mostrada cuándo la misión está en ejecución"),
			"lt_LT", Utils.asList("&7Pranešimo juosta, rodoma užduotyje"),
			"zh_TW", Utils.asList("&7任務進行中顯示的提示訊息")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_MODEL_BOSSBARLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_MODEL_BOSSBARLORE", QCLocale.file,
			"en_US", Utils.asList("&7Boss bar displayed when this quest is running"),
			"fr_FR", Utils.asList("&7Boss bar affichée quand cette quête est active"),
			"pt_BR", Utils.asList("&7Boss bar exibido quando esta missão está sendo executada"),
			"zh_CN", Utils.asList("&7进行任务中显示的BOSS信息条"),
			"es_ES", Utils.asList("&7Boss bar se mostrará cuándo la misión está en ejecución"),
			"lt_LT", Utils.asList("&7Atlikite užduotyje rodomą „BOSS“ informacijos juostą"),
			"zh_TW", Utils.asList("&7任務進行中顯示的BOSS血量提示訊息")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_MODEL_SENDSTATUSMESSAGELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_MODEL_SENDSTATUSMESSAGELORE", QCLocale.file,
			"en_US", Utils.asList("&7Should the default status message", "&7 be sent (on quest stop for example)"),
			"fr_FR", Utils.asList("&7Est-ce que les messages de status", "&7 par défaut doivent être envoyés (à", "&7 l'arrêt de la quête par exemple)"),
			"it_IT", Utils.asList("&7Dovrebbe essere inviato il messaggio predefinito", "&7 (ad esempio, allo stop)"),
			"pt_BR", Utils.asList("&7A mensagem de status padrão deve ", "&7ser enviada (por exemplo, no ponto de parada)"),
			"zh_CN", Utils.asList("&7是否发送默认状态消息", "&7(比如在任务停止时发送)"),
			"es_ES", Utils.asList("&7Debería enviarse el mensaje de estado", "&7 por defecto (por ejemplo al finalizar la misión)"),
			"lt_LT", Utils.asList("&7Ar siųsti numatytąjį būsenos pranešimą", "&7(Pavyzdžiui, siuntimas, kai užduotis sustoja)"),
			"zh_TW", Utils.asList("&7是否發送默認狀態訊息", "&7(例如:在任務停止時發送)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_MODEL_COOLDOWNONLYFORROLELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_MODEL_COOLDOWNONLYFORROLELORE", QCLocale.file,
			"en_US", Utils.asList("&7Should only a specific role receive the", "&7 (&eempty = disabled&7)"),
			"fr_FR", Utils.asList("&7Est-ce qu'un rôle spécifique uniquement", "&7 doit recevoir le cooldown (&evide = désactivé&7)"),
			"pt_BR", Utils.asList("&7Deve apenas uma função específica receber o", "&7 (&eempty = disabled&7)"),
			"es_ES", Utils.asList("&7Debería recibirlo el unicamente de un rol específico", "&7 (&evació = inhabilitado&7)"),
			"lt_LT", Utils.asList("&7Ar turėtų vaidinti tik tam tikras vaidmuo/rolė ? ", "&7(Tuščia = nevykdoma)"),
			"zh_TW", Utils.asList("&7是否只有特定目標在任務結束後會設置為冷卻中", "&7 (&e未設置 = 全體&7)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_COMPLETEONLYFORROLELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_COMPLETEONLYFORROLELORE", QCLocale.file,
			"en_US", Utils.asList("&7Should only a specific role get the quest", "&7 marked as completed (&eempty = disabled&7)"),
			"fr_FR", Utils.asList("&7Est-ce qu'un rôle spécifique uniquement", "&7 doit avoir la quête marquée comme complétée", "&7 (&evide = désactivé&7)"),
			"pt_BR", Utils.asList("&7Apenas uma função específica deve", "&7marcar a missão como concluída (&eempty = disabled&7)"),
			"zh_CN", Utils.asList("&7是否只让特定的角色的该任务设为已完成", "&7(为空则不执行)"),
			"es_ES", Utils.asList("&7Solamente un rol específico", "&7 debería obtener la quest marcada como completa", "&7(&evació = inhabilitado&7)"),
			"lt_LT", Utils.asList("&7Ar atlikti šią užduotį, kad būtų atliktas konkretus vaidmuo/rolė? ", "&7(Tuščia = nevykdoma)"),
			"zh_TW", Utils.asList("&7是否只讓指定的目標的該任務設置為已完成", "&7(&e未設置 = 全體&7)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_MODEL_SENDOBJECTUPDATELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_MODEL_SENDOBJECTUPDATELORE", QCLocale.file,
			"en_US", Utils.asList("&7Should the object completion message be sent", "&7 when one of the objects of a &6GROUP &7object", "&7 is completed"),
			"fr_FR", Utils.asList("&7Est-ce que le message de complétion d'objet", "&7 doit être envoyé lorsque l'un des objets d'un", "&7 objet &6GROUP &7est complété"),
			"it_IT", Utils.asList("&7Dovrebbe essere inviato il messaggio di completamento dell'oggetto", "&7 quando uno degli obbiettivi di un &6GRUPPO &7di obbiettivi", "&7 è completo"),
			"pt_BR", Utils.asList("&7A mensagem de conclusão do objeto deve ser enviada", "&7quando um dos objetos de um &6GRUPO &7objeto", "&7é concluído"),
			"zh_CN", Utils.asList("&7当&6一组任务目标&7完成时", "&7是否发送任务目标完成的消息"),
			"es_ES", Utils.asList("&7Debería el mensaje de objeto de misión ser enviado", "&7 cuando uno de los objetos del grupo &6GROUP &7objeto", "&7 es completado"),
			"lt_LT", Utils.asList("&7Kada &6Misijos tikslų rinkinys&7 Pabaigus", "&7Ar siųsti pranešimą, kad užduoties tikslas baigtas"),
			"zh_TW", Utils.asList("&7當&6一組任務目標&7完成時", "&7是否發送任務目標完成的消息")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_MODEL_ALLOWSTOPLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_MODEL_ALLOWSTOPLORE", QCLocale.file,
			"en_US", Utils.asList("&7Should the quest leader/players be allowed to stop", "&7 the quest (if no special permission)"),
			"fr_FR", Utils.asList("&7Est-ce le leader/les joueurs d'une quête sont autorisés", "&7 à l'arrêter (si pas de permission spéciale)"),
			"pt_BR", Utils.asList("&7Os jogadores/líderes da missão devem ser autorizados a parar a missão", "&7(se não houver permissão especial)"),
			"zh_CN", Utils.asList("&7任务队长/成员是否可以中止任务", "&7 (如果没有特殊的权限)"),
			"es_ES", Utils.asList("&7Deberían el líder de la misión/los jugadores", "&7 poder frenarla (sin permisos específicos)"),
			"lt_LT", Utils.asList("&7Ar užduoties kapitonas / narys gali sustabdyti užduotį?", "&7 (Jei nėra specialių leidimų)"),
			"zh_TW", Utils.asList("&7任務隊長/隊員是否可以取消任務", "&7 (如果没有管理員權限)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_MODEL_COOLDOWNIFLEAVE = new Text(
			"GUI_QUESTCREATOR_EDITOR_MODEL_COOLDOWNIFLEAVE", QCLocale.file,
			"en_US", Utils.asList("&7Should the cooldown be applied if a", "&7 coop user leaves it"),
			"fr_FR", Utils.asList("&7Est-ce que le cooldown doit être appliqué", "&7 si un joueur coop la quitte")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_MODEL_WORLDWHITELISTLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_MODEL_WORLDWHITELISTLORE", QCLocale.file,
			"en_US", Utils.asList("&7If not empty, this quest will only be started/progressed", "&7 in these worlds"),
			"fr_FR", Utils.asList("&7Si non vide, cette quête pourra uniquement être", "&7 démarrée/progressée dans ces mondes"),
			"it_IT", Utils.asList("&7Se non è pieno, la quest sarà solo iniziata/progredita", "&7 in queste parole"),
			"pt_BR", Utils.asList("&7Se não estiver vazia, esta missão só será iniciada/progredida", "&7nesses mundos"),
			"zh_CN", Utils.asList("&7如果未留空,这个任务", "&7只能在这些世界内接受或进行"),
			"es_ES", Utils.asList("&7Si no se encuentra vacío, la misión podrá ser comenzada/avanzada", "&7 unicamente en estos mundos"),
			"lt_LT", Utils.asList("&7Jei neliks, tai ši užduotis ", "&7Gali būti priimtas ar vykdomas tik šiuose pasauliuose"),
			"zh_TW", Utils.asList("&7任務只能在這些世界內進行")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_MODEL_WORLDBLACKLISTLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_MODEL_WORLDBLACKLISTLORE", QCLocale.file,
			"en_US", Utils.asList("&7If not empty, this quest won't be started/progressed", "&7 in these worlds"),
			"fr_FR", Utils.asList("&7Si non vide, cette quête ne sera pas", "&7 démarrée/progressée dans ces mondes"),
			"pt_BR", Utils.asList("&7Se não estiver vazio, esta missão não será iniciada/progredida", "&7nesses mundos"),
			"zh_CN", Utils.asList("&7如果未留空,这个任务", "&7不能在这些世界内接受或进行"),
			"es_ES", Utils.asList("&7Si no se encuentra vació, la misión no podrá ser comenzada/avanzada", "&7 en estos mundos"),
			"lt_LT", Utils.asList("&7Jei neliks, tai ši užduotis", "&7Negalima priimti ar vykdyti šiuose pasauliuose"),
			"zh_TW", Utils.asList("&7任務無法在這些世界內進行")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_MODEL_DISABLEDCOMMANDSLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_MODEL_DISABLEDCOMMANDSLORE", QCLocale.file,
			"en_US", Utils.asList("&7If not empty, these commands won't be available during the quest"),
			"fr_FR", Utils.asList("&7Si non vide, ces commandes ne seront pas disponibles durant la quête"),
			"es_ES", Utils.asList("&7Si no está vació, esos comandos no podrán ser usados durante la misión"),
			"zh_TW", Utils.asList("&7任務進行中將無法使用這些指令")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_MODEL_PERMISSIONLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_MODEL_PERMISSIONLORE", QCLocale.file,
			"en_US", Utils.asList("&7Permission required to start this quest"),
			"fr_FR", Utils.asList("&7Permission requise pour commencer la quête"),
			"it_IT", Utils.asList("&7È richiesta l'autorizzazione per iniziare questa ricerca"),
			"pt_BR", Utils.asList("&7Permissão necessária para iniciar esta missão"),
			"zh_CN", Utils.asList("&7开始任务所需权限"),
			"es_ES", Utils.asList("&7Permiso requerido para comenzar la misión"),
			"lt_LT", Utils.asList("&7Leidimai, reikalingi užduočiai pradėti"),
			"zh_TW", Utils.asList("&7開始任務所需的權限碼")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_MODEL_ITEMAVAILABLELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_MODEL_ITEMAVAILABLELORE", QCLocale.file,
			"en_US", Utils.asList("&7Item displayed in GUIs when the quest", "&7 is available"),
			"fr_FR", Utils.asList("&7Item affiché dans les GUIs lorsque la", "&7 quête est disponible"),
			"it_IT", Utils.asList("&7Oggetto mostrato nella GUI quando la quest", "&7 è disponibile"),
			"pt_BR", Utils.asList("&7Item exibido nos GUIs quando a missão", "&7está disponível"),
			"zh_CN", Utils.asList("&7当有可接受任务时", "&7在菜单内显示的图标"),
			"es_ES", Utils.asList("&7Item mostrado en los GUI cuando la quest", "&7 está disponible"),
			"lt_LT", Utils.asList("&7Kai yra priimtina užduotis", "&7Piktograma rodys virš meniu"),
			"zh_TW", Utils.asList("&7當任務可進行時", "&7GUI內顯示的圖示")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_MODEL_ITEMPROGRESSLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_MODEL_ITEMPROGRESSLORE", QCLocale.file,
			"en_US", Utils.asList("&7Item displayed in GUIs when the quest", "&7 is in progress"),
			"fr_FR", Utils.asList("&7Item affiché dans les GUIs lorsque la", "&7 quête est en progression"),
			"it_IT", Utils.asList("&7Oggetto mostrato nella GUI quando la quest", "&7 in progresso"),
			"pt_BR", Utils.asList("&7Item exibido nos GUIs quando a missão", "&7está em progresso"),
			"zh_CN", Utils.asList("&7在任务进行时", "&7在菜单内显示的图标"),
			"es_ES", Utils.asList("&7Item mostrado en los GUI cuando la quest", "&7 está en progreso"),
			"lt_LT", Utils.asList("&7Kol užduotis vykdoma", "&7Piktograma rodys virš meniu"),
			"zh_TW", Utils.asList("&7當任務進行時", "&7GUI內顯示的圖示")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_MODEL_ITEMCOOLDOWNLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_MODEL_ITEMCOOLDOWNLORE", QCLocale.file,
			"en_US", Utils.asList("&7Item displayed in GUIs when the quest", "&7 is in cooldown"),
			"fr_FR", Utils.asList("&7Item affiché dans les GUIs lorsque la", "&7 quête est en cooldown"),
			"it_IT", Utils.asList("&7Oggetto mostrato nella GUI quando la quest", "&7 è in cooldown"),
			"pt_BR", Utils.asList("&7Item exibido nos GUIs quando a missão", "&7está em cooldown"),
			"zh_CN", Utils.asList("&7当任务冷却时", "&7在菜单内显示的图标"),
			"es_ES", Utils.asList("&7Item mostrado en los GUI cuando la quest", "&7 está en enfriamiento"),
			"lt_LT", Utils.asList("&7Kai užduotis turi cooldowną (nesibaigusį laiką)", "&7Piktograma rodys virš meniu"),
			"zh_TW", Utils.asList("&7當任務冷卻時", "&7GUI內顯示的圖示")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_MODEL_ITEMCOOLDOWNPOOLLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_MODEL_ITEMCOOLDOWNPOOLLORE", QCLocale.file,
			"en_US", Utils.asList("&7Item displayed in GUIs when the quest", "&7 is in pool cooldown"),
			"fr_FR", Utils.asList("&7Item affiché dans les GUIs lorsque la", "&7 quête est en cooldown de pool"),
			"pt_BR", Utils.asList("&7Item exibido nos GUIs quando a missão", "&7está no cooldown da pool"),
			"zh_CN", Utils.asList("&7当任务在任务池内冷却时", "&7在菜单内显示的图标"),
			"es_ES", Utils.asList("&7Item mostrado en los GUI cuando la quest", "&7 está en enfriamiento grupal"),
			"lt_LT", Utils.asList("&7Kai užduotis turi cooldowną-laikmatį užduočių fonde", "&7在菜单内显示的图标"),
			"zh_TW", Utils.asList("&7當任務池冷卻中時", "&7GUI內顯示的圖示")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_MODEL_ITEMCOMPLETEDLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_MODEL_ITEMCOMPLETEDLORE", QCLocale.file,
			"en_US", Utils.asList("&7Item displayed in GUIs when the quest", "&7 has been completed"),
			"fr_FR", Utils.asList("&7Item affiché dans les GUIs lorsque la", "&7 quête a été complétée"),
			"it_IT", Utils.asList("&7Oggetto mostrato nella GUI quando la quest", "&7 è completo"),
			"pt_BR", Utils.asList("&7Item exibido nos GUIs quando a missão", "&7está completa"),
			"zh_CN", Utils.asList("&7当任务完成时", "&7在菜单内显示的图标"),
			"es_ES", Utils.asList("&7Item mostrado en los GUI cuando la quest", "&7 ha sido completada "),
			"lt_LT", Utils.asList("&7Kai užduotis bus atlikta", "&7Piktograma rodys virš meniu"),
			"zh_TW", Utils.asList("&7當任務完成時", "&7GUI內顯示的圖示")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_MODEL_ITEMUNAVAILABLELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_MODEL_ITEMUNAVAILABLELORE", QCLocale.file,
			"en_US", Utils.asList("&7Item displayed in GUIs when the quest", "&7 is unavailable"),
			"fr_FR", Utils.asList("&7Item affiché dans les GUIs lorsque la", "&7 quête n'est pas disponible"),
			"it_IT", Utils.asList("&7Oggetto mostrato nella GUI quando la quest", "&7 non è disponibile"),
			"pt_BR", Utils.asList("&7Item exibido nos GUIs quando a missão", "&7está indisponível"),
			"zh_CN", Utils.asList("&7当任务无法接受时", "&7在菜单内显示的图标"),
			"es_ES", Utils.asList("&7Item mostrado en los GUI cuando la quest", "&7 no está disponible "),
			"lt_LT", Utils.asList("&7Kai užduotis yra nepriimama", "&7Piktograma rodys virš meniu"),
			"zh_TW", Utils.asList("&7當任務無法進行時", "&7GUI內顯示的圖示")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_MODEL_SCOREBOARDENABLELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_MODEL_SCOREBOARDENABLELORE", QCLocale.file,
			"en_US", Utils.asList("&7Should the progression of this quest", "&7 be displayed on a scoreboard"),
			"fr_FR", Utils.asList("&7Est-ce que la progression de cette quête", "&7 doit être affichée sur un scoreboard"),
			"pt_BR", Utils.asList("&7A progressão desta missão deve ser", "&7exibida na scoreboard"),
			"zh_CN", Utils.asList("&7是否在计分版", "&7显示任务进度"),
			"es_ES", Utils.asList("&7Debería mostrarse la progresión", "&7 de la misión en el tablero de puntajes"),
			"lt_LT", Utils.asList("&7Ar tai yra rezultatų suvestinėje?", "&7Parodykite užduoties eigą"),
			"zh_TW", Utils.asList("&7是否在計分版", "&7顯示任務進度")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_MODEL_GPSENABLELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_MODEL_GPSENABLELORE", QCLocale.file,
			"en_US", Utils.asList("&7Should the arrow of the &6GPS &7plugin point", "&7 towards objectives (when applicable)"),
			"fr_FR", Utils.asList("&7Est-ce que la flèche du plugin &6GPS &7doit", "&7 pointer vers les objectifs (si applicable)"),
			"it_IT", Utils.asList("&7La freccia del plugin &6GPS &7deve puntare", "&7 verso gli obiettivi (quando applicabile)"),
			"pt_BR", Utils.asList("&7Se a seta do plugin &6GPS &7apontar para", "&7objetivos (quando aplicável) "),
			"zh_CN", Utils.asList("&7&6GPS &7的箭头是否指向", "&7 任务目标 (如果可用)"),
			"es_ES", Utils.asList("&7Debería la flecha GPS apuntar", "&7 a los objetivos(cuándo es aplicable)"),
			"lt_LT", Utils.asList("&7&6GPS &7Rodyklė nurodo", "&7Piktograma rodys virš meniu"),
			"zh_TW", Utils.asList("&7&6GPS &7的箭頭是否指向", "&7 任務目標 &c(必須要安裝相關插件)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_MODEL_DYNMAPMARKERLOCATIONLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_MODEL_DYNMAPMARKERLOCATIONLORE", QCLocale.file,
			"en_US", Utils.asList("&7If specified, a marker will be displayed at", "&7 the specified location on the &6dynmap"),
			"fr_FR", Utils.asList("&7Si spécifié, un marqueur sera affiché à l'endroit", "&7 spécifié sur la &6dynmap"),
			"it_IT", Utils.asList("&7Se specificato, un mercato verrà mostrato", "&7 alla posizione specifica su &6dynmap"),
			"pt_BR", Utils.asList("&7Se especificado, um marcador será exibido no ", "&7local especificado no &6dynmap"),
			"zh_CN", Utils.asList("&7如果设置,则会在&6dynmap上", "&7显示指定地点的标志"),
			"es_ES", Utils.asList("&7Si está especificado, un marcador se mostrará", "&7 en la localización específica de &6DynMap"),
			"lt_LT", Utils.asList("&7Jei bus nustatytas, taip ir bus &6dynmap Įjungta", "&7Parodykite nurodytos vietos logotipą"),
			"zh_TW", Utils.asList("&7如果設置,則會在&6Dynmap上", "&7顯示指定地點的標誌 &c(必須要安裝相關插件)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_MODEL_SAVINGLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_MODEL_SAVINGLORE", QCLocale.file,
			"en_US", Utils.asList("&7Type of saving for this quest", "&7- &6ENABLED &7will save data on disk/database", "&7- &6SERVER_EPHEMERIAL &7will save data until reload/restart", "&7- &6PLAYER_EPHEMERIAL &7will save data until player disconnects"),
			"fr_FR", Utils.asList("&7Type de sauvegarde pour cette quête", "&7- &6ENABLED &7sauvera les données sur le disque/base de données", "&7- &6SERVER_EPHEMERIAL &7sauvera les données jusqu'au reload/redémarrage", "&7- &6PLAYER_EPHEMERIAL &7sauvera les données jusqu'à déconnexion du joueur"),
			"it_IT", Utils.asList("&7Tipo di salvataggio per questa ricerca", "&7- &6ABILITATO &7salverà i dati su disco / database", "&7- &6SERVER_EPHEMERIAL &7salverà i dati fino al ricaricamento / riavvio", "&7- &6PLAYER_EPHEMERIAL &7salverà i dati fino a quando il giocatore si disconnette"),
			"pt_BR", Utils.asList("&7Tipo de salvamento para esta missão", "&7- &6ATIVADO &7irá salvar dados em disco/banco de dados", "&7- &6SERVER_EPHEMERIAL &7irá salvar os dados até recarregar/reiniciar", "&7- &6PLAYER_EPHEMERIAL &7salvará os dados até que o jogador desconecte"),
			"zh_CN", Utils.asList("&7保存任务的列席", "&7- &6ENABLED &7将会保存数据到硬盘/数据库内", "&7- &6SERVER_EPHEMERIAL &7会到重载/重启时才保存", "&7- &6PLAYER_EPHEMERIAL &7会在玩家离开服务器时保存"),
			"es_ES", Utils.asList("&7Tipo de guardado para esta misión", "&7- &6ENABLED &7guardará los datos en disco/base de datos", "&7- &6SERVER_EPHEMERIAL &7guardará los datos hasta recargar/reiniciar", "&7- &6PLAYER_EPHEMERIAL &7guardará los datos hasta que se desconecte el jugador"),
			"lt_LT", Utils.asList("&7Išsaugokite užduotį", "&7- &6ENABLED &7Išsaugos duomenis kietajame diske / duomenų bazėje", "&7- &6SERVER_EPHEMERIAL &7Bus išsaugotas, kai jis bus įkeltas iš naujo / paleistas"),
			"zh_TW", Utils.asList("&7保存任務的方式", "&7- &6ENABLED &7將會保存資料到硬碟/資料庫內", "&7- &6SERVER_EPHEMERIAL &7會到重載/重啟時才保存", "&7- &6PLAYER_EPHEMERIAL &7會在玩家離開伺服器時保存")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_MODEL_STARTCONDITIONSLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_MODEL_STARTCONDITIONSLORE", QCLocale.file,
			"en_US", Utils.asList("&7List of conditions needed to start this quest"),
			"fr_FR", Utils.asList("&7Liste de conditions nécessaire pour commencer cette quête"),
			"it_IT", Utils.asList("&7Elenco delle condizioni necessarie per iniziare questa ricerca"),
			"pt_BR", Utils.asList("&7Lista de condições necessárias para iniciar esta missão"),
			"zh_CN", Utils.asList("&7开始任务所需的条件列表"),
			"es_ES", Utils.asList("&7Lista de condiciones necesarias para comenzar la misión"),
			"lt_LT", Utils.asList("&7Sąlygų, reikalingų užduočiai pradėti, sąrašas"),
			"zh_TW", Utils.asList("&7開始任務所需的條件列表")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_MODEL_BRANCHESLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_MODEL_BRANCHESLORE", QCLocale.file,
			"en_US", Utils.asList("&7List of branches for this quest"),
			"fr_FR", Utils.asList("&7Liste des branches pour cette quête"),
			"it_IT", Utils.asList("&7Elenco di rami per questa ricerca"),
			"pt_BR", Utils.asList("&7Lista de objetivos para essa missão"),
			"zh_CN", Utils.asList("&7任务分支列表"),
			"es_ES", Utils.asList("&7Lista de ramas para esta misión"),
			"lt_LT", Utils.asList("&7Užduočių šakų sąrašas"),
			"zh_TW", Utils.asList("&7任務分支列表")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_MODEL_SUCCESSOBJECTSLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_MODEL_SUCCESSOBJECTSLORE", QCLocale.file,
			"en_US", Utils.asList("&7Objects performed when the quest", "&7 is succeded (only SERVER objects allowed)"),
			"fr_FR", Utils.asList("&7Objets exécutés lorsque la quête", "&7 est réussie (uniquement des objets SERVER)"),
			"it_IT", Utils.asList("&7Oggetti eseguiti quando la ricerca", "&7 è riuscita (sono ammessi solo oggetti SERVER)"),
			"pt_BR", Utils.asList("&7Objetos executados quando a missão", "&7é obtida (somente objetos SERVER permitidos)"),
			"zh_CN", Utils.asList("&7任务完成时执行的", "&7任务目标(只允许使用服务器任务目标)"),
			"es_ES", Utils.asList("&7Objetos ejecutados por la misión es exitosa", "&7 de ser exitosa (solo objetos del servidor permitidos)"),
			"lt_LT", Utils.asList("&7Vykdoma užbaigus užduotį", "&7Misijos tikslas (Leisti tik serverio užduočių objektus)"),
			"zh_TW", Utils.asList("&7任務完成時進行的", "&7任務目標(只允許使用SERVER任務目標)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_MODEL_FAILOBJECTSLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_MODEL_FAILOBJECTSLORE", QCLocale.file,
			"en_US", Utils.asList("&7Objects performed when the quest", "&7 is failed (only SERVER objects allowed)"),
			"fr_FR", Utils.asList("&7Objets exécutés lorsque la quête", "&7 est échouée (uniquement des objets SERVER)"),
			"it_IT", Utils.asList("&7Oggetti eseguiti quando la ricerca", "&7 fallisce (sono ammessi solo oggetti SERVER)"),
			"pt_BR", Utils.asList("&7Objetos executados quando a missão", "&7falha (somente são permitidos objetos SERVER)"),
			"zh_CN", Utils.asList("&7任务失败时执行的", "&7任务目标(只允许使用服务器任务目标)"),
			"es_ES", Utils.asList("&7Objetos ejecutados por la misión", "&7 de ser fallida (solo objetos del servidor permitidos)"),
			"lt_LT", Utils.asList("&7Vykdoma, kai užduotis nepavyksta", "&7Misijos tikslas (Leisti tik serverio užduočių objektus)"),
			"zh_TW", Utils.asList("&7任務失敗時進行的", "&7任務目標(只允許使用SERVER任務目標)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_MODEL_CANCELOBJECTSLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_MODEL_CANCELOBJECTSLORE", QCLocale.file,
			"en_US", Utils.asList("&7Objects performed when the quest", "&7 is cancelled (only SERVER objects allowed)"),
			"fr_FR", Utils.asList("&7Objets exécutés lorsque la quête", "&7 est annulée (uniquement des objets SERVER)"),
			"it_IT", Utils.asList("&7Oggetti eseguiti quando la ricerca", "&7 è cancellata (sono ammessi solo oggetti SERVER)"),
			"pt_BR", Utils.asList("&7Objetos executados quando a missão", "&7é cancelada (somente objetos SERVER permitidos)"),
			"zh_CN", Utils.asList("&7任务取消时执行的", "&7任务目标(只允许使用服务器任务目标)"),
			"es_ES", Utils.asList("&7Objetos ejecutados por el servidor", "&7 de ser cancelada (solo objetos del servidor permitidos)"),
			"lt_LT", Utils.asList("&7Vykdoma atšaukus užduotį", "&7Misijos tikslas (Leisti tik serverio užduočių objektus)"),
			"zh_TW", Utils.asList("&7任務取消時進行的", "&7任務目標(只允許使用SERVER任務目標)")
			);

	// editor : branch
	public static final Text GUI_QUESTCREATOR_EDITOR_BRANCH_NAMELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_BRANCH_NAMELORE", QCLocale.file,
			"en_US", Utils.asList("&7Name of branch"),
			"fr_FR", Utils.asList("&7Nom de la branche"),
			"it_IT", Utils.asList("&7Nome del ramo"),
			"pt_BR", Utils.asList("&7Name of branch"),
			"zh_CN", Utils.asList("&7任务分支名称"),
			"es_ES", Utils.asList("&7Nombre de la rama"),
			"lt_LT", Utils.asList("&7Užduoties filialo pavadinimas"),
			"zh_TW", Utils.asList("&7任務分支名稱")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_BRANCH_AUTOSTARTLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_BRANCH_AUTOSTARTLORE", QCLocale.file,
			"en_US", Utils.asList("&7Should the branch start automatically", "&7 when the quest starts"),
			"fr_FR", Utils.asList("&7Est-ce que la branche doit démarrer", "&7 automatiquement lorsque la quête commence"),
			"it_IT", Utils.asList("&7Il ramo dovrebbe iniziare automaticamente", "&7 quando inizia la missione"),
			"pt_BR", Utils.asList("&7Should the branch start automatically", "&7 when the quest starts"),
			"zh_CN", Utils.asList("&7是否在任务开始时", "&7自动开始任务分支"),
			"es_ES", Utils.asList("&7Debería comenzar automáticamente la rama", "&7 cuando comienza la misión"),
			"lt_LT", Utils.asList("&7Ar užduoties pradžioje", "&7Automatiškai paleiskite užduoties šaką"),
			"zh_TW", Utils.asList("&7是否在任務開始時", "&7自動開始任務分支")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_BRANCH_STARTSATLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_BRANCH_STARTSATLORE", QCLocale.file,
			"en_US", Utils.asList("&7At which object does the branch start"),
			"fr_FR", Utils.asList("&7A quel objet est-ce que la branche commence"),
			"it_IT", Utils.asList("&7A quale oggetto inizia il ramo"),
			"pt_BR", Utils.asList("&7At which object does the branch start"),
			"zh_CN", Utils.asList("&7任务分支在哪个任务目标时开始"),
			"es_ES", Utils.asList("&7En que objeto comienza la rama"),
			"lt_LT", Utils.asList("&7Iš kurio objekto prasideda šaka"),
			"zh_TW", Utils.asList("&7任務分支要在哪個任務目標開始")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_BRANCH_OBJECTSLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_BRANCH_OBJECTSLORE", QCLocale.file,
			"en_US", Utils.asList("&7The objects of this branch"),
			"fr_FR", Utils.asList("&7Les objets de cette branche"),
			"it_IT", Utils.asList("&7Gli oggetti di questo ramo"),
			"pt_BR", Utils.asList("&7The objects of this branch"),
			"zh_CN", Utils.asList("&7这一分支的任务目标"),
			"es_ES", Utils.asList("&7Objetos de esta rama"),
			"lt_LT", Utils.asList("&7Šios šakos misijos tikslas/objektas"),
			"zh_TW", Utils.asList("&7這個分支的所有任務目標")
			);

	// editor : object
	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_TYPELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_TYPELORE", QCLocale.file,
			"en_US", Utils.asList("&7Type of object"),
			"fr_FR", Utils.asList("&7Type d'objet"),
			"it_IT", Utils.asList("&7Tipo di oggetto"),
			"pt_BR", Utils.asList("&7Tipo do Objeto"),
			"zh_CN", Utils.asList("&7任务目标类型"),
			"es_ES", Utils.asList("&7Tipo de objeto"),
			"lt_LT", Utils.asList("&7Užduoties tikslo/objekto tipas"),
			"zh_TW", Utils.asList("&7任務目標類型")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_NAMELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_NAMELORE", QCLocale.file,
			"en_US", Utils.asList("&7Name of object"),
			"fr_FR", Utils.asList("&7Nom de l'objet"),
			"it_IT", Utils.asList("&7Nome dell'oggetto"),
			"pt_BR", Utils.asList("&7Nome do Objeto"),
			"zh_CN", Utils.asList("&7任务目标名"),
			"es_ES", Utils.asList("&7Nombre del objeto"),
			"lt_LT", Utils.asList("&7Užduoties tikslo/objekto pavadinimas"),
			"zh_TW", Utils.asList("&7命名這個任務目標")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_PROGRESSNAMELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_PROGRESSNAMELORE", QCLocale.file,
			"en_US", Utils.asList("&7Progress name of object, used for", "&7 actionbar, GUIs and /qc progress"),
			"fr_FR", Utils.asList("&7Nom de progression de l'objet, utilisé", "&7 pour l'actionbar, les GUIs et /qc progress"),
			"it_IT", Utils.asList("&7Nome progressivo dell'oggetto, utilizzato per", "&7 barra delle azioni, GUI e /qc progresso"),
			"pt_BR", Utils.asList("&7Nome de progresso do objeto, usado para", "&7 actionbar, GUIs e /qc progress"),
			"zh_CN", Utils.asList("&7任务目标的进度名,", "&7 用于消息条、菜单和/qc progress"),
			"es_ES", Utils.asList("&7Nombre de la barra de progreso del objeto utilizada para", "&7 la barra de acciones, las GUI, y /qc progress"),
			"lt_LT", Utils.asList("&7Užduoties tikslo progresinis pavadinimas,", "&7 Pranešimų juostoms, meniu ir /qc progress"),
			"zh_TW", Utils.asList("&7玩家進行到這個任務目標時", "&7在快捷欄標題、計分表的提示訊息")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_TIMELIMITACTIONBARLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_TIMELIMITACTIONBARLORE", QCLocale.file,
			"en_US", Utils.asList("&7If &6time_limit &7is specified and it has reached a value", "&7 contained in the config.yml list, this will be displayed", "&7Use {time} to display the remaining time"),
			"fr_FR", Utils.asList("&7Si &6time_limit &7est spécifié et qu'elle a atteint une valeur", "&7 contenue dans la liste du config.yml, ceci s'affichera", "&7Utilisez {time} pour afficher le temps restant"),
			"es_ES", Utils.asList("&7Si &6time_limit &7esta especificado y ha alcanzado un valor", "&7 contenido en la lista del config.yml, esto se mostrará", "&7Utilice {time} para mostrar el tiempo restante"),
			"zh_TW", Utils.asList("&7如果你有在 &6config.yml &6設定任務倒數提醒的時間點", "&7你可以在這設置一個訊息 當任務進行到設定的剩餘時間點", "&7系統會在 &6快捷標題欄 &7提醒玩家(使用&6{time}&7顯示剩餘的時間)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_TIMELIMITBOSSBARLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_TIMELIMITBOSSBARLORE", QCLocale.file,
			"en_US", Utils.asList("&7If &6time_limit &7is specified and it has reached a value", "&7 contained in the config.yml list, this will be displayed", "&7Use {time} to display the remaining time"),
			"fr_FR", Utils.asList("&7Si &6time_limit &7est spécifié et qu'elle a atteint une valeur", "&7 contenue dans la liste du config.yml, ceci s'affichera", "&7Utilisez {time} pour afficher le temps restant"),
			"es_ES", Utils.asList("&7Si &6time_limit &7esta especificado y ha alcanzado un valor", "&7 contenido en la lista del config.yml, esto se mostrará", "&7Utilice {time} para mostrar el tiempo restante"),
			"zh_TW", Utils.asList("&7如果你有在 &6config.yml &6設定任務倒數提醒的時間點", "&7你可以在這設置一個訊息 當任務進行到設定的剩餘時間點", "&7系統會在 &6怪物血量條 &7提醒玩家(使用&6{time}&7顯示剩餘的時間)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_TIMELIMITTITLELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_TIMELIMITTITLELORE", QCLocale.file,
			"en_US", Utils.asList("&7If &6time_limit &7is specified and it has reached a value", "&7 contained in the config.yml list, this will be displayed", "&7Use {time} to display the remaining time", "&7Use ,, to separate title and subtitle"),
			"fr_FR", Utils.asList("&7Si &6time_limit &7est spécifié et qu'elle a atteint une valeur", "&7 contenue dans la liste du config.yml, ceci s'affichera", "&7Utilisez {time} pour afficher le temps restant", "&7Utilisez ,, pour séparer le titre et le sous-titre"),
			"es_ES", Utils.asList("&7Si &6time_limit &7esta especificado y ha alcanzado un valor", "&7 contenido en la lista del config.yml, esto se mostrará", "&7Utilice {time} para mostrar el tiempo restante", "&7Utilice ,, para separar el título y el subtítulo"),
			"zh_TW", Utils.asList("&7如果你有在 &6config.yml &6設定任務倒數提醒的時間點", "&7你可以在這設置一個訊息 當任務進行到設定的剩餘時間點", "&7系統會在 &6標題 &7提醒玩家", "&7(使用&6{time}&7顯示剩餘的時間 &7使用 &6&l,, &7分開標題和子標題)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_TIMELIMITCHATLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_TIMELIMITCHATLORE", QCLocale.file,
			"en_US", Utils.asList("&7If &6time_limit &7is specified and it has reached a value", "&7 contained in the config.yml list, this will be displayed", "&7Use {time} to display the remaining time"),
			"fr_FR", Utils.asList("&7Si &6time_limit &7est spécifié et qu'elle a atteint une valeur", "&7 contenue dans la liste du config.yml, ceci s'affichera", "&7Utilisez {time} pour afficher le temps restant"),
			"es_ES", Utils.asList("&7Si &6time_limit &7esta especificado y ha alcanzado un valor", "&7 contenido en la lista del config.yml, esto se mostrará", "&7Utilice {time} para mostrar el tiempo restante"),
			"zh_TW", Utils.asList("&7如果你有在 &6config.yml &6設定任務倒數提醒的時間點", "&7你可以在這設置一個訊息 當任務進行到設定的剩餘時間點", "&7系統會在 &6聊天頻道 &7提醒玩家(使用&6{time}&7顯示剩餘的時間)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_GOTOLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_GOTOLORE", QCLocale.file,
			"en_US", Utils.asList("&7When this object is over, where should", "&7 we go, what should be done next"),
			"fr_FR", Utils.asList("&7Quand cet objet est terminé, où va-t-on,", "&7 que fait-on ensuite"),
			"it_IT", Utils.asList("&7Quando questo oggetto è finito", "&7 cosa dovrebbe essere fatto"),
			"pt_BR", Utils.asList("&7Quando esse objeto acabar, para onde", "&7devemos ir, o que deve ser feito a seguir"),
			"zh_CN", Utils.asList("&7当这个任务目标结束时, ", "&7玩家该去哪里,该做什么"),
			"es_ES", Utils.asList("&7Cuando el objeto es terminado, donde", "&7 deberíamos ir, que deberíamos hacer"),
			"lt_LT", Utils.asList("&7Kai baigiasi šios misijos tikslas, ", "&7Kur žaidėjas turėtų eiti? Ką daryti"),
			"zh_TW", Utils.asList("&7當這個任務目標結束時", "&7下一個動作是什麼(任務目標、任務成功、任務失敗等...)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_GOTOSTARTBRANCHESLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_GOTOSTARTBRANCHESLORE", QCLocale.file,
			"en_US", Utils.asList("&7When this object is over, what branches should", "&7 be started in addition to the regular goto"),
			"fr_FR", Utils.asList("&7Lorsque cet objet est terminé, quelles branches", "&7 devrait être démarrées en plus du goto normal"),
			"es_ES", Utils.asList("&7Cuándo el objetivo esta terminado, ¿Cuál rama debería", "&7 ser empezada en adición al regular goto?")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_GOTOSTARTINDIVIDUALBRANCHESLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_GOTOSTARTINDIVIDUALBRANCHESLORE", QCLocale.file,
			"en_US", Utils.asList("&7When this object is over, what branches should", "&7 be started for this player individually (for the last", "&7 player who completed the object)"),
			"fr_FR", Utils.asList("&7Lorsque cet objet est terminé, quelles branches", "&7 devrait être démarrées pour le joueur individuellement", "&7 (pour le dernier joueur qui a complété l'objet)"),
			"es_ES", Utils.asList("&7Cuándo el objetivo esta terminado, ¿Cuál rama debería", "&7 ser empezada para este jugador individial? (para el último", "&7 quien haya completado el objetivo)"),
			"zh_TW", Utils.asList("&7當這個任務目標結束時", "&7要開始哪一個任務分支", "&7(最後一個完成這個任務目標的玩家)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_MESSAGELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_MESSAGELORE", QCLocale.file,
			"en_US", Utils.asList("&7Message sent when this object starts"),
			"fr_FR", Utils.asList("&7Message envoyé lorsque cet objet commence"),
			"it_IT", Utils.asList("&7Messaggio inviato all'avvio di questo oggetto"),
			"pt_BR", Utils.asList("&7Mensagem enviada quando este objeto é iniciado"),
			"zh_CN", Utils.asList("&7开始任务目标时发送的消息"),
			"es_ES", Utils.asList("&7Mensaje enviado por cuando este objeto comienza"),
			"lt_LT", Utils.asList("&7Pranešimas išsiųstas paleidžiant misijos tikslą"),
			"zh_TW", Utils.asList("&7當這個任務目標開始時在聊天頻道發送的訊息")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_SOUNDLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_SOUNDLORE", QCLocale.file,
			"en_US", Utils.asList("&7Sound played when this object starts"),
			"fr_FR", Utils.asList("&7Son joué lorsque cet objet commence"),
			"it_IT", Utils.asList("&7Suono riprodotto all'avvio di questo oggetto"),
			"pt_BR", Utils.asList("&7Som tocado quando este objeto começa"),
			"zh_CN", Utils.asList("&7开始任务目标时播放的音效"),
			"es_ES", Utils.asList("&7Sonido ejecutado cuando este objeto comienza"),
			"lt_LT", Utils.asList("&7Garsas žaidėjui paleidžiant misijos tikslą"),
			"zh_TW", Utils.asList("&7當這個任務目標開始時播放的音效")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_POSTMESSAGELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_POSTMESSAGELORE", QCLocale.file,
			"en_US", Utils.asList("&7Message sent when this object is over"),
			"fr_FR", Utils.asList("&7Message envoyé lorsque cet objet est terminé"),
			"it_IT", Utils.asList("&7Messaggio inviato quando questo oggetto è finito"),
			"pt_BR", Utils.asList("&7Mensagem enviada quando este objeto acabar"),
			"zh_CN", Utils.asList("&7结束任务目标时发送的消息"),
			"es_ES", Utils.asList("&7Mensaje enviado cuando este objeto comienza"),
			"zh_TW", Utils.asList("&7當這個任務目標結束時在聊天頻道發送的訊息")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_POSTSOUNDLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_POSTSOUNDLORE", QCLocale.file,
			"en_US", Utils.asList("&7Sound played when this object is over"),
			"fr_FR", Utils.asList("&7Son joué lorsque cet objet est terminé"),
			"it_IT", Utils.asList("&7Suono riprodotto quando questo oggetto è finito"),
			"pt_BR", Utils.asList("&7Som tocado quando este objeto acabar"),
			"zh_CN", Utils.asList("&7结束任务目标时播放的音效"),
			"es_ES", Utils.asList("&7Sonido ejecutado cuando este objeto finaliza"),
			"zh_TW", Utils.asList("&7當這個任務目標結束時撥放的音效")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_HIDECHATLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_HIDECHATLORE", QCLocale.file,
			"en_US", Utils.asList("&7Should incoming chat messages from players", "&7 be hidden during this object"),
			"fr_FR", Utils.asList("&7Est-ce que les messages de chat d'autres", "&7 joueurs doivent être bloqués durant cet object")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_WAITINGTIMELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_WAITINGTIMELORE", QCLocale.file,
			"en_US", Utils.asList("&7Time to wait before this object", "&7 starts (in seconds)"),
			"fr_FR", Utils.asList("&7Temps à attendre avant que cet", "&7 objet commence (en secondes)"),
			"it_IT", Utils.asList("&7Tempo da aspettare prima che l'obbiettivo", "&7 inizi (in secondi)"),
			"pt_BR", Utils.asList("&7Hora de esperar antes que este", "&7objeto comece (em segundos)"),
			"zh_CN", Utils.asList("&7在这个任务目标卡死前", "&7玩家需等待的时间(单位为秒)"),
			"es_ES", Utils.asList("&7Tiempo hasta que el objeto", "&7 comience (en segundos)"),
			"lt_LT", Utils.asList("&7Laikas, laukti prieš šį objektą", "&7prasideda (sekundėmis)"),
			"zh_TW", Utils.asList("&7在這個任務目標開始前", "&7玩家需等待的時間(單位:秒)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_ONLYFORROLELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_ONLYFORROLELORE", QCLocale.file,
			"en_US", Utils.asList("&7Should only a specific role be able to", "&7 progress that object (&eempty = disabled&7)"),
			"fr_FR", Utils.asList("&7Est-ce qu'un rôle spécifique uniquement", "&7 doit être autorisé à progresser cet objet", "&7 (&evide = désactivé&7)"),
			"pt_BR", Utils.asList("&7Deve apenas um papel específico ser capaz", "&7de progredir esse objeto (&eempty = disabled&7)"),
			"zh_CN", Utils.asList("&7是否只让特定的角色完成那个目标", "&7 (留空则不指定)"),
			"es_ES", Utils.asList("&7 Debería poder progresar el objeto", "&7(&evació = inhabilitado&7) unicamente un rol específico"),
			"lt_LT", Utils.asList("&7Ar leisti tą tikslą pasiekti tik konkrečiam vaidmeniui/rolei", "&7 (Palikite tuščią, kad nenurodytumėte)"),
			"zh_TW", Utils.asList("&7是否只讓特定的角色進行這個任務目標", "&7(&e未設置 = 全體&7)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_TIMELIMITLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_TIMELIMITLORE", QCLocale.file,
			"en_US", Utils.asList("&7Limit of time before &etime_limit_fail_goto", "&7 is called (in seconds) (&e-1 = disabled&7)"),
			"fr_FR", Utils.asList("&7Limite de temps avant que &etime_limit_fail_goto", "&7 soit appelé (en secondes) (&e-1 = désactivé&7)"),
			"pt_BR", Utils.asList("&7Limite de tempo antes &etime_limit_fail_goto", "&7é chamado (em segundos) (&e-1 = disabled&7)"),
			"zh_CN", Utils.asList("&etime_limit_fail_goto&7前的时间限制的描述", "&7 (&e-1=disabled&7)"),
			"es_ES", Utils.asList("&7Límite de tiempo antes de que &etime_limit_fail_goto", "&7 sea llamado (en segundos) (&e-1 = inhabilitado&7)"),
			"lt_LT", Utils.asList("&7Laiko apribojimas anksčiau &etime_limit_fail_goto", "&7 vadinamas (sekundėmis) (&e-1 = išjungta&7)"),
			"zh_TW", Utils.asList("&7在&6time_limit_fail_goto&7前的時間限制的描述", "&7(單位:秒)(&e-1 = 關閉&7)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_TIMELIMITFAILGOTOLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_TIMELIMITFAILGOTOLORE", QCLocale.file,
			"en_US", Utils.asList("&7Goto called if the &etime_limit &7is passed"),
			"fr_FR", Utils.asList("&7Goto appelé lorsque la &etime_limit &7est dépassée"),
			"pt_BR", Utils.asList("&7Vá para chamado se o &etime_limit &7é passado"),
			"zh_CN", Utils.asList("&7当&etime_limit &7超时后，goto到:"),
			"es_ES", Utils.asList("&7Goto(ir a) llamado cuando el &etime_limit &7ha pasado"),
			"lt_LT", Utils.asList("&7Kada &etime_limit &7Pasibaigus laikui, eiti kur? "),
			"zh_TW", Utils.asList("&7當超過設定的&etime_limit &6GOTO&7到:")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_CHANCELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_CHANCELORE", QCLocale.file,
			"en_US", Utils.asList("&7Chance percentage for this object to be", "&7 started (otherwise &6goto &7is directly", "&7 called) (0.0-100.0)"),
			"fr_FR", Utils.asList("&7Pourcentage de chance pour cet objet d'être", "&7 commencé (sinon &6goto &7est directement", "&7 appelé) (0.0-100.0)"),
			"it_IT", Utils.asList("&7Chance in percentuale per questo obbiettivo ", "&7 per essere inziato (altrimenti &6goto &7viene", "&7 chiamato direttamente) (0.0-100.0)"),
			"pt_BR", Utils.asList("&7Percentual de chance para este objeto ser", "&7iniciado (caso contrário &6vá para &7é chamado", "&7 diretamente) (0.0-100.0)"),
			"zh_CN", Utils.asList("&7开始这个任务目标的几率", "&7)未开始则直接执行&6goto &7", "&7 called) (0.0-100.0)"),
			"es_ES", Utils.asList("&7Chances(porcentaje) de que este objeto sea", "&7 iniciado (si no, &6goto &7 es directamente", "&7 llamado) (0.0-100.0)"),
			"lt_LT", Utils.asList("&7Galimybė pradėti šį misijos tikslą", "&7(Tiesioginis vykdymas nepradėjus &6eiti / goto &7", "&7 called) (0.0-100.0)"),
			"zh_TW", Utils.asList("&7開始這個任務目標的機率", "&7如果未開始則直接觸發", "&7設定的&6GOTO&7(單位:0.0~100.0)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_PROGRESSCHANCELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_PROGRESSCHANCELORE", QCLocale.file,
			"en_US", Utils.asList("&7Chance percentage for this object to be", "&7 progressed (when the progression could be", "&7 added) (0.0-100.0)"),
			"fr_FR", Utils.asList("&7Pourcentage de chance pour cet objet d'être", "&7 progressé (lorsque la progression pourrait", "&7 être augmentée) (0.0-100.0)"),
			"es_ES", Utils.asList("&7Porcentaje de chances de que este objeto", "&7 sea progresado (cuando la progresión", "&7 pueda ser añadida) (0.0-100.0)"),
			"lt_LT", Utils.asList("&7Šio objekto tikimybės procentas", "&7 daro pažangą (kai progresavimo gali būti", "&7 pridėtas) (0.0-100.0)"),
			"zh_TW", Utils.asList("&7觸發這個任務目標內容的機率", "&7例:當你使用PLAYER_BLOCK_BREAK時", "&7要求玩家破壞64個石頭 那麼玩家", "&7每破壞一次石頭有幾%的機率會被計算", "&7(單位:0.0~100.0)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_PROGRESSCHANCEFAILCANCELEVENTLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_PROGRESSCHANCEFAILCANCELEVENTLORE", QCLocale.file,
			"en_US", Utils.asList("&7If the object isn't progressed due to &6progress_chance&7,", "&7 should the event be cancelled"),
			"fr_FR", Utils.asList("&7Si l'objet n'est pas progressé du à &6progress_chance&7,", "&7 est-ce que l'event doit être annulé")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_FORBIDDENLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_FORBIDDENLORE", QCLocale.file,
			"en_US", Utils.asList("&7Actions forbidden when this object is running"),
			"fr_FR", Utils.asList("&7Actions interdites quand cet objet est actif"),
			"it_IT", Utils.asList("&7Azioni vietate quando questo oggetto è in esecuzione"),
			"pt_BR", Utils.asList("&7Ações proibidas quando este objeto está em execução"),
			"zh_CN", Utils.asList("&7进行这个任务目标时禁止的行为"),
			"es_ES", Utils.asList("&7Acciones prohibidas cuando este objeto se esta ejecutando"),
			"zh_TW", Utils.asList("&7進行這個任務目標時 禁止玩家的某些行為")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_LOCATIONLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_LOCATIONLORE", QCLocale.file,
			"en_US", Utils.asList("&7Miscallenous settings about where the object", "&7 should be done"),
			"fr_FR", Utils.asList("&7Divers paramètres à propos d'où cet objet", "&7 doit être exécuté"),
			"it_IT", Utils.asList("&7Impostazioni varie su dove ", "&7 l'obbiettivo dovrebbe essere fatto"),
			"pt_BR", Utils.asList("&7Configurações diversas sobre onde o objeto", "&7deve ser feito"),
			"zh_CN", Utils.asList("&7完成任务目标的", "&7杂项设置"),
			"es_ES", Utils.asList("&7Otras configuraciones sobre el objeto", "&7 debe ser realizado"),
			"lt_LT", Utils.asList("&7Užpildykite misijos tikslus", "&7Įvairūs nustatymai"),
			"zh_TW", Utils.asList("&7進行這個任務目標時", "&7玩家必須要在哪個地點")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_CANCELEVENTLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_CANCELEVENTLORE", QCLocale.file,
			"en_US", Utils.asList("&7Should the event be cancelled"),
			"fr_FR", Utils.asList("&7Est-ce que l'event doit être annulé"),
			"it_IT", Utils.asList("&7L'evento dovrebbe essere cancellato"),
			"pt_BR", Utils.asList("&7O evento deve ser cancelado"),
			"zh_CN", Utils.asList("&7是否取消事件"),
			"es_ES", Utils.asList("&7Debería cancelarse el evento"),
			"lt_LT", Utils.asList("&7Veiksmas tūrėtų būti atšauktas"),
			"zh_TW", Utils.asList("&7是否要取消事件")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_CONDITIONSLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_CONDITIONSLORE", QCLocale.file,
			"en_US", Utils.asList("&7List of conditions"),
			"fr_FR", Utils.asList("&7Liste de conditions"),
			"it_IT", Utils.asList("&7Lista delle condizioni"),
			"pt_BR", Utils.asList("&7Lista de condições"),
			"zh_CN", Utils.asList("&7条件列表"),
			"es_ES", Utils.asList("&7Lista de condiciones"),
			"lt_LT", Utils.asList("&7Sąlygų sąrašas"),
			"zh_TW", Utils.asList("&7條件列表")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_PROGRESSCONDITIONSLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_PROGRESSCONDITIONSLORE", QCLocale.file,
			"en_US", Utils.asList("&7List of conditions required to progress the object"),
			"fr_FR", Utils.asList("&7Liste de conditions requises pour progresser l'objet"),
			"es_ES", Utils.asList("&7Lista de condiciones requeridas para progresar el objeto"),
			"lt_LT", Utils.asList("&7Sąrašas pradžios progresų reikalavimai prieš objektus"),
			"zh_TW", Utils.asList("&7進行這個任務目標時所需要的條件")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_CONDITIONSREQUIREDVALIDLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_CONDITIONSREQUIREDVALIDLORE", QCLocale.file,
			"en_US", Utils.asList("&7How many conditions needs to be valid"),
			"fr_FR", Utils.asList("&7Combien de conditions doivent être valides"),
			"pt_BR", Utils.asList("&7Quantas condições precisam ser válidas"),
			"zh_CN", Utils.asList("&7多少个条件需要被满足"),
			"es_ES", Utils.asList("&7Cuantas condiciones deben ser válidas"),
			"lt_LT", Utils.asList("&7Kiek sąlygų/conditions reikia įvykdyti"),
			"zh_TW", Utils.asList("&7必須要滿足多少個設定的條件")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_CONDITIONSREQUIREDNOTVALIDLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_CONDITIONSREQUIREDNOTVALIDLORE", QCLocale.file,
			"en_US", Utils.asList("&7How many conditions needs to be NOT valid"),
			"fr_FR", Utils.asList("&7Combien de conditions doivent être NON valides"),
			"pt_BR", Utils.asList("&7Quantas condições precisam NÃO ser válidas"),
			"zh_CN", Utils.asList("&7多少个条件需要不满足"),
			"es_ES", Utils.asList("&7Cuantas condiciones deben ser inválidas"),
			"lt_LT", Utils.asList("&7Kiek sąlygų reikia įvykdyti"),
			"zh_TW", Utils.asList("&7必須不滿足多少個設定的條件")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_CONDITIONSGOTOIFNOTVALIDLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_CONDITIONSGOTOIFNOTVALIDLORE", QCLocale.file,
			"en_US", Utils.asList("&7If specified, and if the conditions are", "&7 not completed, this goto will be called"),
			"fr_FR", Utils.asList("&7Si spécifié, et si les conditions ne sont", "&7 pas complétées, ce goto sera appelé"),
			"it_IT", Utils.asList("&7Se specificato, e se le condizioni non sono", "&7 complete, il goto sarà chiamato"),
			"pt_BR", Utils.asList("&7Se especificado, e se as condições", "&7não forem completadas, isso irá se chamar"),
			"zh_CN", Utils.asList("&7如果设置了这项, 如条件未完成,", "&7将执行这个goto"),
			"es_ES", Utils.asList("&7Si está especificado y las condiciones", "&7 no están completas, el goto será cancelado"),
			"lt_LT", Utils.asList("&7Jei tai nustatyta, jei sąlyga nėra įvykdyta,", "&7Ar tai įvykdys goto/ėjimas"),
			"zh_TW", Utils.asList("&7如果設置了條件，條件未完成時", "&7將執行設定的&6GOTO")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_CONDITIONSGENERALERRORMESSAGELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_CONDITIONSGENERALERRORMESSAGELORE", QCLocale.file,
			"en_US", Utils.asList("&7If this is specified, then this message will be", "&7 sent if the conditions are not completed", "&7 instead of all the conditions error messages"),
			"fr_FR", Utils.asList("&7Si ceci est spécifié, alors ce message sera", "&7 envoyé si les conditions ne sont pas complétées", "&7 au lieu de tous les messages d'erreurs des conditions"),
			"es_ES", Utils.asList("&7Si esto es especificado, entonces este mensaje será", "&7 enviado si las condiciones no están completas", "&7 en vez de los mensajes de error de todas las condiciones"),
			"lt_LT", Utils.asList("&7Jei tai bus nurodyta, tada šis pranešimas bus", "&7 išsiunčiamas, jei sąlygos nėra įvykdytos", "&7 vietoj visų sąlygų klaidų pranešimai"),
			"zh_TW", Utils.asList("&7如果設置了條件，條件未完成時", "&7將顯示設定的訊息")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_CHOICETEXTLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_CHOICETEXTLORE", QCLocale.file,
			"en_US", Utils.asList("&7Clickeable text for this divergence"),
			"fr_FR", Utils.asList("&7Texte clickable pour cette divergence"),
			"it_IT", Utils.asList("&7Testo cliccabile per questa divergenza"),
			"pt_BR", Utils.asList("&7Texto clicável para essa divergência"),
			"zh_CN", Utils.asList("&7这个分支的可点击文本信息"),
			"es_ES", Utils.asList("&7Texto clickeable para esta divergencia"),
			"lt_LT", Utils.asList("&7Spustelkite šios šakos tekstinė informacija"),
			"zh_TW", Utils.asList("&7這個分歧點可點擊的訊息")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_CHOICEREDOTEXTLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_CHOICEREDOTEXTLORE", QCLocale.file,
			"en_US", Utils.asList("&7Clickeable text for this divergence, displayed when", "&7 the player already clicked it once before"),
			"fr_FR", Utils.asList("&7Texte clickable pour cette divergence, affiché lorsque", "&7 le joueur l'a déjà cliqué une fois auparavant"),
			"it_IT", Utils.asList("&7Testo cliccabile per questa divergenza, visualizzato quando", "&7 il giocatore l'ha già fatto una volta"),
			"pt_BR", Utils.asList("&7Texto clicável para essa divergência, exibido quando", "&7o jogador já clicou uma vez antes"),
			"zh_CN", Utils.asList("&7这个分支的可点击文本信息,", "&7在玩家已点击一次后显示的信息"),
			"es_ES", Utils.asList("&7Texto clickeable para esta divergencia", "&7 cuando el jugador ya lo ha clickeado antes"),
			"lt_LT", Utils.asList("&7Spustelkite šios šakos tekstinė informacija,", "&7Informacija, rodoma žaidėjui spustelėjus vieną kartą"),
			"zh_TW", Utils.asList("&7在玩家點擊這個分歧點後", "&7顯示在聊天頻道上的訊息")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_CHOICEGOTOLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_CHOICEGOTOLORE", QCLocale.file,
			"en_US", Utils.asList("&7Where should we go when this choice is clicked"),
			"fr_FR", Utils.asList("&7Où doit-on aller lorsque ce choix est cliqué"),
			"it_IT", Utils.asList("&7Dove dovremmo andare quando viene cliccata questa scelta"),
			"pt_BR", Utils.asList("&7Para onde devemos ir quando esta escolha é clicada"),
			"zh_CN", Utils.asList("&7如果点击这一抉择则执行什么"),
			"es_ES", Utils.asList("&7A donde debería ir cuando la opción es elegida?"),
			"lt_LT", Utils.asList("&7Ką daryti spustelėjus šį pasirinkimą"),
			"zh_TW", Utils.asList("&7選擇這個選項後要&6GOTO&7到哪")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_CHOICECONDITIONSLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_CHOICECONDITIONSLORE", QCLocale.file,
			"en_US", Utils.asList("&7List of conditions for the choice to appear"),
			"fr_FR", Utils.asList("&7Liste de conditions pour que le choix apparaisse"),
			"it_IT", Utils.asList("&7Elenco delle condizioni per la scelta di apparire"),
			"pt_BR", Utils.asList("&7Lista de condições para a escolha aparecer"),
			"zh_CN", Utils.asList("&7出现抉择的条件列表"),
			"es_ES", Utils.asList("&7Lista de condiciones para que aparezca la opción"),
			"lt_LT", Utils.asList("&7Atrankos sąlygų sąrašas"),
			"zh_TW", Utils.asList("&7玩家必需要要滿足這個條件後才能看到這個選項")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_PHYSICALCHOICEOBJECTLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_PHYSICALCHOICEOBJECTLORE", QCLocale.file,
			"en_US", Utils.asList("&7Action to do for this divergence"),
			"fr_FR", Utils.asList("&7Action à faire pour cette divergence"),
			"pt_BR", Utils.asList("&7Ação a fazer por esta divergência"),
			"es_ES", Utils.asList("&7La acción para realizar para esta divergencia"),
			"lt_LT", Utils.asList("&7Veiksmai, kuriuos reikia padaryti dėl šio pasirinkimo"),
			"zh_TW", Utils.asList("&7這個任務分期點要做的動作")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_PHYSICALCHOICECONDITIONSLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_PHYSICALCHOICECONDITIONSLORE", QCLocale.file,
			"en_US", Utils.asList("&7List of conditions for the choice to appear"),
			"fr_FR", Utils.asList("&7Liste de conditions pour que le choix apparaisse"),
			"it_IT", Utils.asList("&7Elenco delle condizioni per la scelta di apparire"),
			"pt_BR", Utils.asList("&7Lista de condições para a escolha aparecer"),
			"zh_CN", Utils.asList("&7出现抉择的条件列表"),
			"es_ES", Utils.asList("&7Lista de condiciones para que aparezca la opción"),
			"lt_LT", Utils.asList("&7Atrankos sąlygų sąrašas"),
			"zh_TW", Utils.asList("&7玩家必需要要滿足這個條件後才能看到這個選項")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_PHYSICALCHOICEGOTOLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_PHYSICALCHOICEGOTOLORE", QCLocale.file,
			"en_US", Utils.asList("&7Where should we go when this choice is done"),
			"fr_FR", Utils.asList("&7Où doit-on aller lorsque ce choix est effectué"),
			"pt_BR", Utils.asList("&7Para onde devemos ir quando esta escolha é feita"),
			"zh_CN", Utils.asList("&7当这个选择完成时，我们应该去哪"),
			"es_ES", Utils.asList("&7A donde deberíamos ir cuando la elección haya sido hecha"),
			"lt_LT", Utils.asList("&7Kai šis pasirinkimas bus baigtas, kur turėtume eiti?"),
			"zh_TW", Utils.asList("&7選擇這個選項後要&6GOTO&7到哪")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_REPEATDELAYLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_REPEATDELAYLORE", QCLocale.file,
			"en_US", Utils.asList("&7The choice will resend itself in the chat", "&7 every X seconds"),
			"fr_FR", Utils.asList("&7Le choix sera renvoyé dans le chat toutes", "&7 les X secondes"),
			"it_IT", Utils.asList("&7La scelta sarà rinviata nella chat", "&7 ogni X secondi"),
			"pt_BR", Utils.asList("&7A escolha será reenviada no chat", "&7a cada X segundos"),
			"zh_CN", Utils.asList("&7抉择信息会在每 X 秒后", "&7发送到聊天框内"),
			"es_ES", Utils.asList("&7La elección sera reenviada al chat", "&7 cada X segundos"),
			"lt_LT", Utils.asList("&7Informacija apie pasirinkimą bus kiekviename", "&7X Po sekundžių siųsti į pokalbių langą."),
			"zh_TW", Utils.asList("&7選項會在每 X 秒重複發送一次")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_DIVERGENCESLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_DIVERGENCESLORE", QCLocale.file,
			"en_US", Utils.asList("&7List of choices that the player can click"),
			"fr_FR", Utils.asList("&7Liste de choix que ce joueur peut cliquer"),
			"it_IT", Utils.asList("&7Elenco delle scelte a cui il giocatore può fare click"),
			"pt_BR", Utils.asList("&7Lista de opções que o jogador pode clicar"),
			"zh_CN", Utils.asList("&7玩家可点击的抉择列表"),
			"es_ES", Utils.asList("&7Lista de opciones que el jugador puede clickear"),
			"lt_LT", Utils.asList("&7Žaidėjų pasirenkamas pasirinkimų sąrašas"),
			"zh_TW", Utils.asList("&7分歧點(玩家可選擇的選項)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_DIVERGENCESPHYSICALLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_DIVERGENCESPHYSICALLORE", QCLocale.file,
			"en_US", Utils.asList("&7List of actions that the player can choose"),
			"fr_FR", Utils.asList("&7Liste d'actions que le joueur peut choisir"),
			"pt_BR", Utils.asList("&7Lista de ações que o jogador pode escolher"),
			"zh_CN", Utils.asList("&7玩家可以执行的动作列表"),
			"es_ES", Utils.asList("&7Lista de acciones que el jugador puede elegir"),
			"lt_LT", Utils.asList("&7Veiksmų, kuriuos žaidėjai gali atlikti, sąrašas"),
			"zh_TW", Utils.asList("&7玩家可以執行的動作列表")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_GROUPREQUIREDOBJECTSLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_GROUPREQUIREDOBJECTSLORE", QCLocale.file,
			"en_US", Utils.asList("&7How many objects should be completed for this object", "&7 to be completed"),
			"fr_FR", Utils.asList("&7Combien d'objets doivent être complétés pour que cet", "&7 objet soit complété"),
			"it_IT", Utils.asList("&7Quanti obbiettivi dovrebbero essere completati ", "&7 per completare questo obbiettivo"),
			"pt_BR", Utils.asList("&7Quantos objetos devem ser preenchidos para este objeto", "&7ser completado"),
			"zh_CN", Utils.asList("&7完成这个任务目标所需的", "&7任务目标数"),
			"es_ES", Utils.asList("&7Cuantos objetos pueden ser completados para que este objeto", "&7 se considere completado"),
			"lt_LT", Utils.asList("&7Kiek objektų reikia užpildyti šiam objektui", "&7job būtų pilnai užbaigta misija"),
			"zh_TW", Utils.asList("&7完成這個任務目標所需的任務目標數")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_GROUPOBJECTSLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_GROUPOBJECTSLORE", QCLocale.file,
			"en_US", Utils.asList("&7The objects for this group"),
			"fr_FR", Utils.asList("&7Les objets pour ce groupe"),
			"it_IT", Utils.asList("&7Gli oggetti per questo gruppo"),
			"pt_BR", Utils.asList("&7Os objetos para este grupo"),
			"zh_CN", Utils.asList("&7这一组的任务目标"),
			"es_ES", Utils.asList("&7Los objetos para este grupo"),
			"lt_LT", Utils.asList("&7Šios grupės misijos tikslas"),
			"zh_TW", Utils.asList("&7這一個任務組別的任務目標")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_EXECUTIONORDERLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_EXECUTIONORDERLORE", QCLocale.file,
			"en_US", Utils.asList("&7Should the objects be completed in the specified", "&7 order, or freely"),
			"fr_FR", Utils.asList("&7Est-ce que les objets doivent être complétés dans", "&7 l'ordre spécifié, ou bien librement"),
			"it_IT", Utils.asList("&7Gli obbiettivi devono essere completati nell'ordine", "&7 specificato, o liberamente"),
			"pt_BR", Utils.asList("&7Os objetos devem ser preenchidos na ordem", "&7especificada ou livremente"),
			"zh_CN", Utils.asList("&7任务目标是否需", "&7按顺序完成"),
			"es_ES", Utils.asList("&7Deberían ser los objetos completados en un", "&7 orden específico o libremente?"),
			"lt_LT", Utils.asList("&7Ar reikia misijos tikslo", "&7Užpildykite, kad"),
			"zh_TW", Utils.asList("&7任務目標是否要按照順序完成")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_RANDOMOBJECTSLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_RANDOMOBJECTSLORE", QCLocale.file,
			"en_US", Utils.asList("&7List of things that can randomly selected", "&7Format is the same way as a &6goto &7setting"),
			"fr_FR", Utils.asList("&7Liste de choses qui peuvent être sélectionnées aléatoirement", "&7Formattez le de la même manière qu'un paramètre &6goto"),
			"it_IT", Utils.asList("&7Lista di cose che possono essere selezionate random", "&7Il formato è lo stesso di un &6goto"),
			"pt_BR", Utils.asList("&7Lista de coisas que podem ser selecionadas aleatoriamente", "&7O formato é o mesmo que &6ir para a &7configuração"),
			"zh_CN", Utils.asList("&7可随机选择的列表", "&7格式和&6goto &7设置一样"),
			"es_ES", Utils.asList("&7Lista de cosas que pueden ser seleccionadas al azar", "&7Posee el mismo formato que la configuración &6goto"),
			"lt_LT", Utils.asList("&7Atsitiktinai pasirenkamų sąrašas", "&7Formatas ir &6goto/ėjimas &7Nustatykite tą patį"),
			"zh_TW", Utils.asList("&7隨機選擇的列表", "&7和&6GOTO&7一樣只不過是隨機的")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_RANDOMALLDONEGOTOLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_RANDOMALLDONEGOTOLORE", QCLocale.file,
			"en_US", Utils.asList("&7If this setting is specified, the plugin will", "&7 not select a random OBJECT/BRANCH that was already", "&7 completed once. If there are no more options", "&7 available, this goto will be called."),
			"fr_FR", Utils.asList("&7Si ce paramètre est spécifié, le plugin ne", "&7 sélectionnera pas un OBJECT/BRANCH aléatoire qui a", "&7 déjà été complété une fois. S'il n'y a plus", "&7 d'options disponibles, ce goto sera appelé."),
			"it_IT", Utils.asList("&7Se questa impostazione è specificata, il plugin lo farà", "&7 non selezionare un OGGETTO / RAMO casuale che era già", "&7 completato una volta. Se non ci sono più opzioni", "&7 disponibile, questo goto sarà chiamato."),
			"pt_BR", Utils.asList("&7Se esta configuração for especificada, o plugin ", "&7não selecionará um OBJECT / BRANCH aleatório", "&7que já tenha sido concluído uma vez. Se não ", "&7houver mais opções disponíveis, isso vai ser chamado."),
			"zh_CN", Utils.asList("&7如果设置了这项, 插件", "&7不会随机选择", "&7已完成的任务目标/任务分支. 如果没有更多可用选项", "&7则执行这个goto."),
			"es_ES", Utils.asList("&7Si esta configuración es especificada, el plugin", "&7 no seleccionara al azar a un objeto/rama, que", "&7 ya hayan sido completados una vez. Si no hay mas opciones", "&7 el goto será cancelado."),
			"lt_LT", Utils.asList("&7Jei tai nustatyta, papildinys", "&7Nebus pasirinkta atsitiktine tvarka", "&7Užbaigtas užduoties tikslas / užduoties šaka. Jei daugiau", "&7galimybių nėra tada vykdykite tai goto/ėjimą.")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_INVENTORYTYPELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_INVENTORYTYPELORE", QCLocale.file,
			"en_US", Utils.asList("&7Type of inventory"),
			"fr_FR", Utils.asList("&7Type d'inventaire"),
			"it_IT", Utils.asList("&7Tipo di inventario"),
			"pt_BR", Utils.asList("&7Tipo de inventário"),
			"zh_CN", Utils.asList("&7背包类型"),
			"es_ES", Utils.asList("&7Tipo de inventario"),
			"lt_LT", Utils.asList("&7Inventoriaus tipas/rūšis"),
			"zh_TW", Utils.asList("&7背包類型")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_MANIPULATIONTYPELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_MANIPULATIONTYPELORE", QCLocale.file,
			"en_US", Utils.asList("&7Type of manipulation"),
			"fr_FR", Utils.asList("&7Type de manipulation"),
			"it_IT", Utils.asList("&7Tipo di manipulazione"),
			"pt_BR", Utils.asList("&7Tipo de manipulação"),
			"zh_CN", Utils.asList("&7操作类型"),
			"es_ES", Utils.asList("&7Tipo de manipulación"),
			"lt_LT", Utils.asList("&7Manipuliacijos tipas"),
			"zh_TW", Utils.asList("&7操作類型")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_CHATMESSAGELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_CHATMESSAGELORE", QCLocale.file,
			"en_US", Utils.asList("&7Text the chat message must contains"),
			"fr_FR", Utils.asList("&7Text que le message dans le chat doit contenir"),
			"it_IT", Utils.asList("&7Testo che il messaggio di chat deve contenere"),
			"pt_BR", Utils.asList("&7Texto que a mensagem de bate-papo deve conter"),
			"zh_CN", Utils.asList("&7聊天信息必须包含的内容"),
			"es_ES", Utils.asList("&7Texto que debe contener el mensaje(de chat)"),
			"lt_LT", Utils.asList("&7Tekstiniame pokalbio pranešime turi būti"),
			"zh_TW", Utils.asList("&7必須要包含的聊天訊息內容")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_CHATVARIABLELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_CHATVARIABLELORE", QCLocale.file,
			"en_US", Utils.asList("&7Variable in which the message will be stocked"),
			"fr_FR", Utils.asList("&7Variable dans laquelle le message sera stocké"),
			"it_IT", Utils.asList("&7Variabile in cui il messaggio sarà immagazzinato"),
			"pt_BR", Utils.asList("&7Variável na qual a mensagem será armazenada"),
			"zh_CN", Utils.asList("&7存储消息的变量"),
			"es_ES", Utils.asList("&7Variable en la cual el mensaje(de chat) sera contenido"),
			"lt_LT", Utils.asList("&7Kintamasis, kuris saugo pranešimą"),
			"zh_TW", Utils.asList("&6玩家輸入的數值要儲存為哪個參數")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_CHATMINLENGTHLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_CHATMINLENGTHLORE", QCLocale.file,
			"en_US", Utils.asList("&7Minimum size for the chat message"),
			"fr_FR", Utils.asList("&7Longueur minimum pour le message dans le chat"),
			"it_IT", Utils.asList("&7Dimensione minima per il messaggio di chat"),
			"pt_BR", Utils.asList("&7Tamanho mínimo da mensagem de bate-papo"),
			"zh_CN", Utils.asList("&7最短聊天消息"),
			"es_ES", Utils.asList("&7Tamaño mínimo para el mensaje(de chat)"),
			"lt_LT", Utils.asList("&7Trumpiausia pokalbio žinutė"),
			"zh_TW", Utils.asList("&7可輸入的最小字數")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_CHATMAXLENGTHLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_CHATMAXLENGTHLORE", QCLocale.file,
			"en_US", Utils.asList("&7Size limit for the chat message"),
			"fr_FR", Utils.asList("&7Limite de longueur pour le message dans le chat"),
			"it_IT", Utils.asList("&7Limite di dimensioni per il messaggio di chat"),
			"pt_BR", Utils.asList("&7Limite de tamanho da mensagem de bate-papo"),
			"zh_CN", Utils.asList("&7聊天消息限制"),
			"es_ES", Utils.asList("&7Límite de tamaño para el mensaje(de chat)"),
			"lt_LT", Utils.asList("&7Pokalbių pranešimų limitas"),
			"zh_TW", Utils.asList("&7可輸入的最大字數")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_CHATDISALLOWEDWORDSLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_CHATDISALLOWEDWORDSLORE", QCLocale.file,
			"en_US", Utils.asList("&7List of words that the player can't write"),
			"fr_FR", Utils.asList("&7Liste de mots que le joueur ne peut pas écrire"),
			"it_IT", Utils.asList("&7Elenco di parole che il giocatore non può scrivere"),
			"pt_BR", Utils.asList("&7Lista de palavras que o jogador não pode escrever"),
			"zh_CN", Utils.asList("&7玩家无法说的话"),
			"es_ES", Utils.asList("&7Lista de palabras que el jugador no puede escribir"),
			"lt_LT", Utils.asList("&7Ko žaidėjas negali pasakyti"),
			"zh_TW", Utils.asList("&7禁止玩家輸入的數值")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_VOTESITELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_VOTESITELORE", QCLocale.file,
			"en_US", Utils.asList("&7List of sites that are allowed"),
			"fr_FR", Utils.asList("&7Liste de sites qui sont autorisés"),
			"es_ES", Utils.asList("&7Lista de sitios cuales está permitida"),
			"zh_TW", Utils.asList("&7列出允許的 Sites")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_BUCKETTYPELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_BUCKETTYPELORE", QCLocale.file,
			"en_US", Utils.asList("&7Type of bucket"),
			"fr_FR", Utils.asList("&7Type de seau"),
			"it_IT", Utils.asList("&7Tipo di secchio"),
			"pt_BR", Utils.asList("&7Tipo de balde"),
			"zh_CN", Utils.asList("&7桶类型"),
			"es_ES", Utils.asList("&7Tipo de balde"),
			"lt_LT", Utils.asList("&7Kibiro tipas"),
			"zh_TW", Utils.asList("&7Bucket的類型")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_CLICKTYPELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_CLICKTYPELORE", QCLocale.file,
			"en_US", Utils.asList("&7Type of click"),
			"fr_FR", Utils.asList("&7Type de clic"),
			"it_IT", Utils.asList("&7Tipo di click"),
			"pt_BR", Utils.asList("&7Tipo de clique"),
			"zh_CN", Utils.asList("&7点击类型"),
			"es_ES", Utils.asList("&7Tipo de click"),
			"lt_LT", Utils.asList("&7Paspaudimo tipas"),
			"zh_TW", Utils.asList("&7點擊類型")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_IGNORESILKTOUCHLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_IGNORESILKTOUCHLORE", QCLocale.file,
			"en_US", Utils.asList("&7Should blocks breaked with a silk touch pickaxe", "&7 be ignored"),
			"fr_FR", Utils.asList("&7Est-ce que les blocs cassés avec une pioche silk", "&7 touch doivent être ignorés"),
			"it_IT", Utils.asList("&7Se i blocchi si rompono con il tocco di velluto", "&7 sarà ignorato"),
			"pt_BR", Utils.asList("&7Se os blocos quebrados com uma picareta de toque de seda", "&7forem ignorados"),
			"zh_CN", Utils.asList("&7是否忽略", "&7用精准采集破坏的方块"),
			"es_ES", Utils.asList("&7Deberían ignorarse los bloques rotos con", "&7 un pico con el encantamiento SilkTouch"),
			"lt_LT", Utils.asList("&7Jei blokai lūžta naudojanti šilko prisilietimo kirtiklį", "&7būtų ignoruojami"),
			"zh_TW", Utils.asList("&7是否要忽略", "&7使用&6絲綢之處&7挖掘的方塊")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_IGNORESAMEBLOCKDELAYLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_IGNORESAMEBLOCKDELAYLORE", QCLocale.file,
			"en_US", Utils.asList("&7Should this block be ignored if the action", "&7 is repeated on it under that delay"),
			"fr_FR", Utils.asList("&7Est-ce que ce bloc doit être ignoré si l'action", "&7 est répétée dessus sous ce delay"),
			"es_ES", Utils.asList("&7Debería ignorarse el bloque si la acción", "&7 es repetida debajo del retraso"),
			"lt_LT", Utils.asList("&7Šis blokas būtų ignoruojamas, jei veiksmas", "&7 pakartojama tuo laiku"),
			"zh_TW", Utils.asList("&7當你已經設定好Delay後", "&7對方塊的動作是否要忽略")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_IGNORESAMEBPLAYERDELAYLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_IGNORESAMEBPLAYERDELAYLORE", QCLocale.file,
			"en_US", Utils.asList("&7Should this player be ignored if the action", "&7 is repeated on it under that delay"),
			"fr_FR", Utils.asList("&7Est-ce que ce joueur doit être ignoré si l'action", "&7 est répétée dessus sous ce delay"),
			"es_ES", Utils.asList("&7Debería ignorarse el jugador si la acción", " es repetida debajo del retraso"),
			"lt_LT", Utils.asList("&7Ar šio žaidėjo nereikėtų ignoruoti, jei veiksmas", "&7 kartojasi [is repeated on it under that delay]"),
			"zh_TW", Utils.asList("&7當你已經設定好Delay後", "&7對玩家的動作是否要忽略")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_VILLAGERGIVENITEMSLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_VILLAGERGIVENITEMSLORE", QCLocale.file,
			"en_US", Utils.asList("&7What items should be given in the trade", "&7 (set no items for any trade)"),
			"fr_FR", Utils.asList("&7Quels items devraient être donnés dans l'échange", "&7 (ne mettez aucun item pour tous les échanges)"),
			"es_ES", Utils.asList("&7Que items deberían darse en el trade", "&7 (no coloque ningun item para cualquier trade)"),
			"lt_LT", Utils.asList("&7Kokie daiktai turėtų būti teikiami prekyboje/mainuose", "&7 (nenustatykite prekių/daiktų jokiai prekybai/mainams)"),
			"zh_TW", Utils.asList("&7什麼物品在交易時會被拿走", "&7(在每個交易中設定沒有物品)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_VILLAGERRECEIVEDITEMSLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_VILLAGERRECEIVEDITEMSLORE", QCLocale.file,
			"en_US", Utils.asList("&7What items should be received in the trade", "&7 (set no items for any trade)"),
			"fr_FR", Utils.asList("&7Quels items devraient être reçus dans l'échange", "&7 (ne mettez aucun item pour tous les échanges)"),
			"es_ES", Utils.asList("&7Que items deberían recibirse", "&7 (no coloque ningun item para cualquier trade)"),
			"lt_LT", Utils.asList("&7Kokias prekes reikėtų gauti prekybos/mainų [trade]", "&7 (nenustatykite prekių/daiktų jokiai prekybai/mainams)"),
			"zh_TW", Utils.asList("&7什麼物品可以在交易時獲得", "&7(在每個交易中設定沒有物品)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_CAUGHTTOLERANCELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_CAUGHTTOLERANCELORE", QCLocale.file,
			"en_US", Utils.asList("&7What can the player grab (fish and/or", "&7 entity (including dropped items))"),
			"fr_FR", Utils.asList("&7Qu'est-ce que le joueur peut attrabber", "&7 (poisson ou entités (y compris les items droppés))"),
			"es_ES", Utils.asList("&7Que puede agarrar el jugador (pescando o", "&7 a partir de entidades (incluyendo items tirados))"),
			"lt_LT", Utils.asList("&7Ką žaidėjas gali patraukti (žuvis ir/arba subjektus", "&7 (įskaitant išmetamus daiktus))"),
			"zh_TW", Utils.asList("&7玩家能抓什麼", "&7釣魚或是生物 (包含投擲物品)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_ENDHEALTHLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_ENDHEALTHLORE", QCLocale.file,
			"en_US", Utils.asList("&7Health that the player must have at the end"),
			"fr_FR", Utils.asList("&7Vie que le joueur doit avoir à la fin"),
			"it_IT", Utils.asList("&7Salute che il giocatore deve avere alla fine"),
			"pt_BR", Utils.asList("&7Saúde que o jogador deve ter no final"),
			"zh_CN", Utils.asList("&7在最后玩家所需的生命值"),
			"es_ES", Utils.asList("&7Vida que el jugador debe poseer en el final"),
			"lt_LT", Utils.asList("&7Gyvybių vertė, kurios pabaigoje privalo tūrėti žaidėjas"),
			"zh_TW", Utils.asList("&7在最後玩家所需的生命值")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_WALKDISTANCELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_WALKDISTANCELORE", QCLocale.file,
			"en_US", Utils.asList("&7Distance to walk"),
			"fr_FR", Utils.asList("&7Distance à marcher"),
			"it_IT", Utils.asList("&7Distanza da percorrere"),
			"pt_BR", Utils.asList("&7Distância para caminhar"),
			"zh_CN", Utils.asList("&7移动距离"),
			"es_ES", Utils.asList("&7Distancia a caminar"),
			"lt_LT", Utils.asList("&7Judantis atstumas"),
			"zh_TW", Utils.asList("&7移動距離")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_SPRINTDISTANCELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_SPRINTDISTANCELORE", QCLocale.file,
			"en_US", Utils.asList("&7Distance to sprint"),
			"fr_FR", Utils.asList("&7Distance à courir"),
			"it_IT", Utils.asList("&7Distanza dallo sprint"),
			"pt_BR", Utils.asList("&7Distância para sprint"),
			"zh_CN", Utils.asList("&7冲刺距离"),
			"es_ES", Utils.asList("&7Distancia a correr"),
			"lt_LT", Utils.asList("&7Sprinto nuotolis"),
			"zh_TW", Utils.asList("&7衝刺距離")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_VEHICLEDISTANCELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_VEHICLEDISTANCELORE", QCLocale.file,
			"en_US", Utils.asList("&7Distance to travel within a vehicle"),
			"fr_FR", Utils.asList("&7Distance à parcourir en véhicule"),
			"it_IT", Utils.asList("&7Distanza da percorrere all'interno di un veicolo"),
			"pt_BR", Utils.asList("&7Distância para viajar dentro de um veículo"),
			"zh_CN", Utils.asList("&7载具航程"),
			"es_ES", Utils.asList("&7Distancia a viajar en vehículo"),
			"lt_LT", Utils.asList("&7Transporto priemonės kelionė"),
			"zh_TW", Utils.asList("&7交通工具航行距離")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_WALKTYPELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_WALKTYPELORE", QCLocale.file,
			"en_US", Utils.asList("&7Type of walk (related to &6location&7)"),
			"fr_FR", Utils.asList("&7Type de marche (par rapport à &6location&7)"),
			"it_IT", Utils.asList("&7Tipo di camminata (relazionata alla &6posizione&7)"),
			"pt_BR", Utils.asList("&7Tipo de caminhada (relacionado ao &6local&7)"),
			"zh_CN", Utils.asList("&7移动类型 (与 &6地点&7有关)"),
			"es_ES", Utils.asList("&7Tipo de caminata (relacionada con &6localización&7)"),
			"lt_LT", Utils.asList("&7Judėjimo tipas (Su &6ieta &7Susiję)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_TIMELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_TIMELORE", QCLocale.file,
			"en_US", Utils.asList("&7Amount of time to wait (in seconds)"),
			"fr_FR", Utils.asList("&7Temps à attendre (en seconds)"),
			"it_IT", Utils.asList("&7Quantità di tempo di attesa (in secondi)"),
			"pt_BR", Utils.asList("&7Quantidade de tempo a esperar (em segundos)"),
			"zh_CN", Utils.asList("&7等待时间 (单位为秒)"),
			"es_ES", Utils.asList("&7Cantidad del tiempo a esperar(en segundos)"),
			"lt_LT", Utils.asList("&7Laukimo laikas (Per kelias sekundes)"),
			"zh_TW", Utils.asList("&7等待的時間 (單位:秒)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_TIMESNEAKLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_TIMESNEAKLORE", QCLocale.file,
			"en_US", Utils.asList("&7Amount of time to sneak (in seconds)"),
			"fr_FR", Utils.asList("&7Temps à s'accroupir (en seconds)"),
			"it_IT", Utils.asList("&7Quantità di tempo per intrufolarsi (in secondi)"),
			"pt_BR", Utils.asList("&7Quantidade de tempo para esgueirar-se (em segundos)"),
			"zh_CN", Utils.asList("&7潜行时间 (单位为秒)"),
			"es_ES", Utils.asList("&7Cantidad de tiempo a agacharse (en segundos)"),
			"lt_LT", Utils.asList("&7Laikas (Per kelias sekundes)"),
			"zh_TW", Utils.asList("&7半蹲時間 (單位:秒)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_VEHICELTYPELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_VEHICLETYPELORE", QCLocale.file,
			"en_US", Utils.asList("&7Type of vehicle"),
			"fr_FR", Utils.asList("&7Type de véhicule")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_PROJECTILETYPELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_PROJECTILETYPELORE", QCLocale.file,
			"en_US", Utils.asList("&7Type of projectile"),
			"fr_FR", Utils.asList("&7Type de projectile"),
			"it_IT", Utils.asList("&7Tipo di proiettile"),
			"pt_BR", Utils.asList("&7Tipo de projétil"),
			"zh_CN", Utils.asList("&7抛射物类型"),
			"es_ES", Utils.asList("&7Tipo de proyectil"),
			"lt_LT", Utils.asList("&7Sviedinio tipas"),
			"zh_TW", Utils.asList("&7投擲物類型")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_TREETYPELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_TREETYPELORE", QCLocale.file,
			"en_US", Utils.asList("&7Type of tree"),
			"fr_FR", Utils.asList("&7Type d'arbre"),
			"pt_BR", Utils.asList("&7Tipo de árvore"),
			"zh_CN", Utils.asList("&7树的类型"),
			"es_ES", Utils.asList("&7Tipo de árbol"),
			"lt_LT", Utils.asList("&7Medžio tipas/rūšis"),
			"zh_TW", Utils.asList("&7樹木的類型")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_EFFECTTYPELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_EFFECTTYPELORE", QCLocale.file,
			"en_US", Utils.asList("&7Type of potion effect"),
			"fr_FR", Utils.asList("&7Type d'effet de potion"),
			"it_IT", Utils.asList("&7Tipo di effetto della pozione"),
			"pt_BR", Utils.asList("&7Tipo de efeito de poção"),
			"zh_CN", Utils.asList("&7药水效果类型"),
			"es_ES", Utils.asList("&7Tipo de efecto de poción"),
			"lt_LT", Utils.asList("&7Eleksyro efekto tipas"),
			"zh_TW", Utils.asList("&7藥水效果類型")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_FAILGOTOPRESSUREPLATELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_FAILGOTOPRESSUREPLATELORE", QCLocale.file,
			"en_US", Utils.asList("&7If the player doesn't press the right", "&7 pressure plate, this goto will be called"),
			"fr_FR", Utils.asList("&7Si le joueur n'appuie pas sur la bonne", "&7 plaque de pression, ce goto sera appelé"),
			"it_IT", Utils.asList("&7Se il giocatore non preme la piastra di pressione giusta,", "&7 verrà chiamato questo goto"),
			"pt_BR", Utils.asList("&7Se o jogador não apertar a placa de pressão", "&7certa, isso vai ser chamado"),
			"zh_CN", Utils.asList("&7如果玩家没有", "&7踩上正确的压力版, 将执行这个goto"),
			"es_ES", Utils.asList("&7Si el jugador no presiona la placa de presión correcta", "&7 este goto será cancelado"),
			"lt_LT", Utils.asList("&7Jei žaidėjas nespaudžia dešinės", "&7slėgio plokštės, tai bus tiesioginis įjimas į atšaukimą")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_PLAYERNAMELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_PLAYERNAMELORE", QCLocale.file,
			"en_US", Utils.asList("&7Name of player to kill"),
			"fr_FR", Utils.asList("&7Nom du joueur à tuer"),
			"it_IT", Utils.asList("&7Nome del giocatore da uccidere"),
			"pt_BR", Utils.asList("&7Nome do jogador a matar"),
			"zh_CN", Utils.asList("&7需击杀的玩家的名字"),
			"es_ES", Utils.asList("&7Nombre del jugador a matar"),
			"lt_LT", Utils.asList("&7Žudomo žaidėjo vardas"),
			"zh_TW", Utils.asList("&7需擊殺的玩家名")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_POINTSCATEGORYLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_POINTSCATEGORYLORE", QCLocale.file,
			"en_US", Utils.asList("&7The points category to modify (like a variable)"),
			"fr_FR", Utils.asList("&7La catégorie de points à modifier (comme une variable)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_VARIABLELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_VARIABLELORE", QCLocale.file,
			"en_US", Utils.asList("&7The variable to modify"),
			"fr_FR", Utils.asList("&7La variable à modifier"),
			"it_IT", Utils.asList("&7La variabile da modificare"),
			"pt_BR", Utils.asList("&7A variável a modificar"),
			"zh_CN", Utils.asList("&7调节的变量"),
			"es_ES", Utils.asList("&7Nombre de la variable a modificar"),
			"lt_LT", Utils.asList("&7Reguliuojamas kintamasis"),
			"zh_TW", Utils.asList("&7要調整的變量")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_VALUELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_VALUELORE", QCLocale.file,
			"en_US", Utils.asList("&7The modifier value"),
			"fr_FR", Utils.asList("&7La valeur modifiante"),
			"it_IT", Utils.asList("&7Il valore del modificatore"),
			"pt_BR", Utils.asList("&7O valor do modificador"),
			"zh_CN", Utils.asList("&7调节器数值"),
			"es_ES", Utils.asList("&7Valor del modificador"),
			"lt_LT", Utils.asList("&7Reguliatoriaus vertė"),
			"zh_TW", Utils.asList("&7要調節的參數")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_LEADERONLYLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_LEADERONLYLORE", QCLocale.file,
			"en_US", Utils.asList("&7Should the action be performed only for", "&7 the quest leader"),
			"fr_FR", Utils.asList("&7Est-ce que l'action doit être exécutée", "&7 uniquement pour le leader de la quête"),
			"it_IT", Utils.asList("&7L'azione deve essere eseguita solo per", "&7 il leader della missione"),
			"pt_BR", Utils.asList("&7A ação deve ser executada apenas para", "&7o líder da missão"),
			"zh_CN", Utils.asList("&7是否只有任务队长", "&7才能执行这个行为"),
			"es_ES", Utils.asList("&7Debería realizarse esta acción", "&7 unicamente para el líder de misión"),
			"lt_LT", Utils.asList("&7Ar tai tik užduočių kapitonas?", "&7Norėdami atlikti šį elgesį gali tai padaryti"),
			"zh_TW", Utils.asList("&7是否只有任務隊長", "&7才能進行這個動作")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_PARTICLETYPELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_PARTICLETYPELORE", QCLocale.file,
			"en_US", Utils.asList("&7Type of particle"),
			"fr_FR", Utils.asList("&7Type de particule"),
			"it_IT", Utils.asList("&7Tipo di particelle"),
			"pt_BR", Utils.asList("&7Tipo de partícula"),
			"zh_CN", Utils.asList("&7粒子效果乐西"),
			"es_ES", Utils.asList("&7Tipo de partícula"),
			"lt_LT", Utils.asList("&7Dalelių/particle poveikis"),
			"zh_TW", Utils.asList("&7粒子效果的種類")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_PARTICLEQUESTPLAYERSONLYLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_PARTICLEQUESTPLAYERONLYLORE", QCLocale.file,
			"en_US", Utils.asList("&7Should the particles be seen only by the", "&7 quest players"),
			"fr_FR", Utils.asList("&7Est-ce que les particules doivent être", "&7 visibles uniquement pour les joueurs de la quête")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_MOBTELEPORTTOLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_MOBTELEPORTTOLORE", QCLocale.file,
			"en_US", Utils.asList("&7Where should the mobs be teleported"),
			"fr_FR", Utils.asList("&7Où est-ce que les mobs doivent être téléportés"),
			"it_IT", Utils.asList("&7Dove dovrebbero essere teletrasportati i mob"),
			"pt_BR", Utils.asList("&7Onde os mobs deveriam ser teleportadas"),
			"zh_CN", Utils.asList("&7怪物应该被传送到哪里"),
			"es_ES", Utils.asList("&7Donde deberían tele-transportarse los mobs"),
			"lt_LT", Utils.asList("&7Kur reikia siųsti monstrą?"),
			"zh_TW", Utils.asList("&7怪物應該要被傳送至哪")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_QUESTLIMITEDMOBLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_QUESTLIMITEDMOBLORE", QCLocale.file,
			"en_US", Utils.asList("&7Should the PvE be restricted to the quest", "&7 players for the spawned mobs"),
			"fr_FR", Utils.asList("&7Est-ce que le PvE doit être restreint aux", "&7 joueurs de la quête pour les mobs spawnés"),
			"it_IT", Utils.asList("&7Il PvE dovrebbe essere limitato ai giocatori della quest", "&7 per i mob spawnati"),
			"pt_BR", Utils.asList("&7O PvE deve ser restrito aos jogadores da missão", "&7para os mobs gerados"),
			"zh_CN", Utils.asList("&7是否在这个任务中限制", "&7生成的怪物和玩家间的PvE"),
			"es_ES", Utils.asList("&7Debería restringirse el PVE de los mobs generados", "&7durante la misión a los jugadores que la están realizando"),
			"lt_LT", Utils.asList("&7Ar apriboti atliekant šią užduotį", "&7Tarp sugeneruoto monstro ir žaidėjo PvE"),
			"zh_TW", Utils.asList("&7是否限制玩家在這個任務中", "&7對自然生成怪物的PvE")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_QUESTLIMITEDMOBMUSTBELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_QUESTLIMITEDMOBMUSTBELORE", QCLocale.file,
			"en_US", Utils.asList("&7Should the mob must be linked to this quest"),
			"fr_FR", Utils.asList("&7Est-ce que le mob doit être lié à cette quête")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_LIGHTNINGDAMAGELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_LIGHTNINGDAMAGELORE", QCLocale.file,
			"en_US", Utils.asList("&7Should the lightning strike deal damage", "&7 to players"),
			"fr_FR", Utils.asList("&7Est-ce que la foudre doit faire des dégâts", "&7 aux joueurs"),
			"it_IT", Utils.asList("&7Se il colpo di fulmine infligge danni ai giocatori"),
			"pt_BR", Utils.asList("&7O raio deve causar dano", "&7para jogadores"),
			"zh_CN", Utils.asList("&7雷击是否", "&7对玩家造成伤害"),
			"es_ES", Utils.asList("&7Deberían dañar los truenos", "&7 a los jugadores?"),
			"lt_LT", Utils.asList("&7Kai žaibas trenkė", "&7Padaro žalą žaidėjams"),
			"zh_TW", Utils.asList("&7雷擊是否會", "&7對玩家造成傷害")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_ENTRYIDLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_ENTRYIDLORE", QCLocale.file,
			"en_US", Utils.asList("&7Id of entry"),
			"fr_FR", Utils.asList("&7Id de l'entrée"),
			"it_IT", Utils.asList("&7Id dell'entrata"),
			"pt_BR", Utils.asList("&7Id de entrada"),
			"zh_CN", Utils.asList("&7入口Id"),
			"es_ES", Utils.asList("&7Id de la entrada"),
			"lt_LT", Utils.asList("&7Įėjimo ID"),
			"zh_TW", Utils.asList("&7入口ID")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_ENTRYTITLELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_ENTRYTITLELORE", QCLocale.file,
			"en_US", Utils.asList("&7Title of entry"),
			"fr_FR", Utils.asList("&7Titre de l'entrée"),
			"it_IT", Utils.asList("&7Titolo di entrata"),
			"pt_BR", Utils.asList("&7Titulo de entrada"),
			"zh_CN", Utils.asList("&7入口标题"),
			"es_ES", Utils.asList("&7Id de la entrada"),
			"lt_LT", Utils.asList("&7Įėjimo TITLE pavadinimas"),
			"zh_TW", Utils.asList("&7入口標題")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_ENTRYDETAILLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_ENTRYDETAILLORE", QCLocale.file,
			"en_US", Utils.asList("&7Details of entry"),
			"fr_FR", Utils.asList("&7Détails de l'entrée"),
			"it_IT", Utils.asList("&7Dettagli dell'entrata"),
			"pt_BR", Utils.asList("&7Detalhes da entrada"),
			"zh_CN", Utils.asList("&7入口详细设置"),
			"es_ES", Utils.asList("&7Detalles de la entrada"),
			"lt_LT", Utils.asList("&7Įėjimo detalių/particle nustatymas"),
			"zh_TW", Utils.asList("&7入口詳細設置")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_PREVENTABANDONMENTLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_PREVENTABANDONMENTLORE", QCLocale.file,
			"en_US", Utils.asList("&7Should the players be prevented to drop", "&7 or move the item to a container"),
			"fr_FR", Utils.asList("&7Est-ce que les joueurs doivent être empêchés", "&7 d'abandonner ou de bouger l'item vers", "&7 un conteneur"),
			"it_IT", Utils.asList("&7Dovrebbe essere impedito ai giocatori di lasciare cadere", "&7 o spostare l'oggetto in un contenitore"),
			"pt_BR", Utils.asList("&7Os jogadores devem ser impedidos de dropar", "&7ou mover o item para um contêiner"),
			"zh_CN", Utils.asList("&7玩家是否", "&7无法移动容器内的物品"),
			"es_ES", Utils.asList("&7Debería evitarse que los jugadores tiren", "&7 o muevan items a un container"),
			"lt_LT", Utils.asList("&7Ar žaidėjui", "&7Neįmanoma perkelti daiktus į konteinerį/srkynią t.t."),
			"zh_TW", Utils.asList("&7玩家是否無法移動/丟棄", "&7容器的物品(箱子、熔爐等...)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_FIREWORKPOWERLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_FIREWORKPOWERLORE", QCLocale.file,
			"en_US", Utils.asList("&7Power of firework"),
			"fr_FR", Utils.asList("&7Puissance du feu d'artifice"),
			"it_IT", Utils.asList("&7Potenza del razzetto"),
			"pt_BR", Utils.asList("&7Power of firework"),
			"zh_CN", Utils.asList("&7烟花强度"),
			"es_ES", Utils.asList("&7Poder de los fuegos artificiales"),
			"lt_LT", Utils.asList("&7Fejerverkų intensyvumas"),
			"zh_TW", Utils.asList("&7煙火強度")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_FIREWORKTYPELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_FIREWORKTYPELORE", QCLocale.file,
			"en_US", Utils.asList("&7Type of firework"),
			"fr_FR", Utils.asList("&7Type du feu d'artifice"),
			"it_IT", Utils.asList("&7Tipo di razzetto"),
			"pt_BR", Utils.asList("&7Tipo de firework"),
			"zh_CN", Utils.asList("&7烟花类型"),
			"es_ES", Utils.asList("&7Tipo de fuego artificial"),
			"lt_LT", Utils.asList("&7Fejerverkų rūšis"),
			"zh_TW", Utils.asList("&7煙火類型")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_COLORLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_COLORLORE", QCLocale.file,
			"en_US", Utils.asList("&7Color of firework"),
			"fr_FR", Utils.asList("&7Couleur du feu d'artifice"),
			"it_IT", Utils.asList("&7Colore del razzetto"),
			"pt_BR", Utils.asList("&7Color of firework"),
			"zh_CN", Utils.asList("&7烟花类型"),
			"es_ES", Utils.asList("&7Color del fuego artificial"),
			"lt_LT", Utils.asList("&7Fejerverkų spalva"),
			"zh_TW", Utils.asList("&7煙火顏色")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_FADECOLORLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_FADECOLORLORE", QCLocale.file,
			"en_US", Utils.asList("&7Fade color of firework"),
			"fr_FR", Utils.asList("&7Couleur d'effacement du feu d'artifice"),
			"it_IT", Utils.asList("&7Dissolvenza del razzetto"),
			"pt_BR", Utils.asList("&7Fade color of firework"),
			"zh_CN", Utils.asList("&7烟花淡出类型"),
			"es_ES", Utils.asList("&7Desvanecimiento del color del fuego artificial"),
			"lt_LT", Utils.asList("&7Išblukusi fejerverkų spalva"),
			"zh_TW", Utils.asList("&7煙火淡出顏色")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_FLICKERLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_FLICKERLORE", QCLocale.file,
			"en_US", Utils.asList("&7Should the firework flicker"),
			"fr_FR", Utils.asList("&7Est-ce que le feu d'artifice doit flicker"),
			"it_IT", Utils.asList("&7Dovrebbe sfarfallare il fuoco d'artificio"),
			"pt_BR", Utils.asList("&7Should the firework flicker"),
			"zh_CN", Utils.asList("&7烟花是否闪烁"),
			"es_ES", Utils.asList("&7Debería titilar el fuego artificial"),
			"lt_LT", Utils.asList("&7Ar fejerverkas turėtų mirgėti"),
			"zh_TW", Utils.asList("&7煙火是否閃爍")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_TRAILLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_TRAILLORE", QCLocale.file,
			"en_US", Utils.asList("&7Should the firework leave a trail"),
			"fr_FR", Utils.asList("&7Est-ce que "),
			"it_IT", Utils.asList("&7I fuochi d'artificio dovrebbero lasciare una scia"),
			"pt_BR", Utils.asList("&7Should the firework leave a trail"),
			"zh_CN", Utils.asList("&7烟花是否留下痕迹"),
			"es_ES", Utils.asList("&7Debería dejar un sendero el fuego artificial"),
			"lt_LT", Utils.asList("&7Jei fejerverkas turėtų palikti pėdsakus"),
			"zh_TW", Utils.asList("&7煙火是否留下痕跡")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_EXPLOSIONPOWERLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_EXPLOSIONPOWERLORE", QCLocale.file,
			"en_US", Utils.asList("&7Power of explosion"),
			"fr_FR", Utils.asList("&7Puissance de l'explosion"),
			"it_IT", Utils.asList("&7Potenza dell'esplosione"),
			"pt_BR", Utils.asList("&7Power of explosion"),
			"zh_CN", Utils.asList("&7爆炸强度"),
			"es_ES", Utils.asList("&7Poder de la explosión"),
			"lt_LT", Utils.asList("&7Sprogimo intensyvumas"),
			"zh_TW", Utils.asList("&7爆炸煬度")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_COMMANDSLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_COMMANDSLORE", QCLocale.file,
			"en_US", Utils.asList("&7List of commands to be performed"),
			"fr_FR", Utils.asList("&7Liste de commandes qui seront exécutées"),
			"it_IT", Utils.asList("&7Elenco dei comandi da eseguire"),
			"pt_BR", Utils.asList("&7Lista de comandos a serem executados"),
			"zh_CN", Utils.asList("&7执行的指令列表"),
			"es_ES", Utils.asList("&7Lista de comandos que serán realizados"),
			"lt_LT", Utils.asList("&7Vykdytų instrukcijų sąrašas"),
			"zh_TW", Utils.asList("&7要執行的指令列表(&8{player}可指定玩家)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_EXECUTIONTYPELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_EXECUTIONTYPELORE", QCLocale.file,
			"en_US", Utils.asList("&7Under which context should the commands", "&7 be performed"),
			"fr_FR", Utils.asList("&7Sous quel contexte est-ce que les commandes", "&7 doivent être exécutées"),
			"it_IT", Utils.asList("&7Sotto quale contesto devono essere", "&7 eseguiti i comandi"),
			"pt_BR", Utils.asList("&7Em que contexto os comandos", "&7devem ser executados"),
			"zh_CN", Utils.asList("&7在哪种情况下", "&7执行指令"),
			"es_ES", Utils.asList("&7En que contexto se realizarán", "&7 los comandos"),
			"lt_LT", Utils.asList("&7Tokiu atveju", "&7Vykdymo instrukcija"),
			"zh_TW", Utils.asList("&7以哪個身分執行指令", "&7玩家或是伺服器")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_CHECKPOINTBRANCHLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_CHECKPOINTBRANCHLORE", QCLocale.file,
			"en_US", Utils.asList("&7In which branch should we restart to", "&7 the latest checkpoint"),
			"fr_FR", Utils.asList("&7Dans quelle branche doit-on redémarrer", "&7 au dernier checkpoint"),
			"it_IT", Utils.asList("&7In quale ramo dovremmo riavviare", "&7 all'ultimo checkpoint"),
			"pt_BR", Utils.asList("&7Em qual branch devemos recomeçar", "&7para o último checkpoint"),
			"zh_CN", Utils.asList("&7选择在哪个分支内", "&7使玩家在最后的任务记录点重新开始任务"),
			"es_ES", Utils.asList("&7En que rama se debe reiniciar al", "&7 último punto de control"),
			"lt_LT", Utils.asList("&7Pasirinkite kurią šaką/brancha priverskite žaidėją iš ", "&7naujo paleisti užduotį paskutiniame misijos įrašymo taške"),
			"zh_TW", Utils.asList("&7要再哪個任務分支", "&7使玩家在最後的紀錄點重新開始")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_RANDOMMAXAMOUNT = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_RANDOMMAXAMOUNT", QCLocale.file,
			"en_US", Utils.asList("&7If specified, this object will place random blocks in the", "&7 specified &6location &7until it reaches that amount"),
			"fr_FR", Utils.asList("&7Si spécifié, cet objet placera des blocs aléatoires dans la", "&7 &6location &7spécifiée jusqu'à ce qu'il atteigne ce montant"),
			"es_ES", Utils.asList("&7Si esta especificado, este objetivo colocará bloques aleatorios en el", "&7 la &6location &7especificada hasta que alcance esa cantidad"),
			"lt_LT", Utils.asList("&7Jei jis nurodytas, šis objektas įtrauks atsitiktinius blokus", "&7 Nurodyta &6vietoje/lokacijoje &7kol ji nepasieks tos sumos"),
			"zh_TW", Utils.asList("&7如果可用,這個任務目標會放隨機的方塊", "&7位於設定的 &6location &7直到他達到設定的數量為止")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_RESTARTGOTOLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_RESTARTGOTOLORE", QCLocale.file,
			"en_US", Utils.asList("&7Where should we go when this checkpoint is called"),
			"fr_FR", Utils.asList("&7Où doit-on aller lorsque ce checkpoint est appelé"),
			"it_IT", Utils.asList("&7Dove dovremmo andare quando viene chiamato questo checkpoint"),
			"pt_BR", Utils.asList("&7Para onde devemos ir quando esse ponto de verificação é chamado"),
			"zh_CN", Utils.asList("&7触发这个任务记录点时执行什么"),
			"es_ES", Utils.asList("&7Donde deberíamos ir cuando el punto de control es llamado"),
			"lt_LT", Utils.asList("&7Kas vykdoma, kai ši užduotis yra atliekama norint suaktyvinti tašką"),
			"zh_TW", Utils.asList("&7觸發這個任務紀錄點時&6GOTO&7到哪")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_CAMERATOGGLELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_CAMERATOGGLELORE", QCLocale.file,
			"en_US", Utils.asList("&7Should the camera mode be enabled or disabled"),
			"fr_FR", Utils.asList("&7Est-ce que le mode caméra doit être activé ou désactivé"),
			"it_IT", Utils.asList("&7Dovrebbe essere abilitata o disabilitata la modalità fotocamera"),
			"pt_BR", Utils.asList("&7O modo de câmera deve estar ativado ou desativado"),
			"zh_CN", Utils.asList("&7是否启用电影模式"),
			"es_ES", Utils.asList("&7Debería activarse el modo cámara o no"),
			"lt_LT", Utils.asList("&7Ar įjungti filmo režimą"),
			"zh_TW", Utils.asList("&7是否啟用Camera mode")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_BRANCHACTIONSLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_BRANCHACTIONSLORE", QCLocale.file,
			"en_US", Utils.asList("&7What actions should be performed", "&7- &6START my_branch_id &7to start a branch", "&7 &6STOP my_branch_id &7to stop a branch"),
			"fr_FR", Utils.asList("&7Quelles actions doivent être exécutées", "&7- &6START my_branch_id &7pour démarrer une branche", "&7 &6STOP my_branch_id &7pour arrêter une branche"),
			"it_IT", Utils.asList("&7Quali azioni dovrebbero essere eseguite", "&7- &6START my_branch_id &7per inizare un ramo", "&7 &6STOP my_branch_id &7per finire un ramo"),
			"pt_BR", Utils.asList("&7Quais ações devem ser executadas", "&7- &6START my_branch_id &7para iniciar um branch", "&7 &6STOP my_branch_id &7para parar o branch"),
			"zh_CN", Utils.asList("&7执行的行为", "&7- &6START 分支id &7 来开始分支", "&7 &6STOP 分支id &7 来停止分支"),
			"es_ES", Utils.asList("&7Que acciones deberían ser realizadas", "&7- &6START my_branch_id &7para comenzar la rama", "&7 &6STOP my_branch_id &7para finalizar la rama"),
			"lt_LT", Utils.asList("&7Kokius veiksmus reikia atlikti", "&7- &6START [my_branch_id] id &7 Oradinė šaka/branchas", "&7 &6STOP [my_branch_id] &7 Paskutinė šaka/branchas"),
			"zh_TW", Utils.asList("&7執行的行為:", "&6START　任務分支ID &7開始任務分支", "&6STOP　任務分支ID &7停止任務分支")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_ACTIONSLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_ACTIONSLORE", QCLocale.file,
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
			"es_ES", Utils.asList("&7Que acciones se deberían realizar", "&7- &6WAIT [seconds] &7para esperar", "&7- &6MESSAGE [message] &7para enviar un mensaje", "&7- &6COMMAND [execution_type] [leader_only] [command]", "&7 para ejecutar un comando", "&7- &6TITLE [fadein] [duration] [fadeout] [title],[subtitle]", "&7  para enviar un título", "&7- &6SOUND [type] [volume] [pitch] &7para reproducir un sonido", "&7- &6PARTICLES [type] [amount] [quest players only] [world,x,y,z]", "&7  para mostrar unas particulas", "&7- &6EFFECT [type] [level] [ticks] &7para dar un efecto de poción", "&7- &6OBJECT [branch id] [object id] &7para realizar", "&7  un objeto (solo objetos de servidor permitidos)"),
			"lt_LT", Utils.asList("&7Kokius veiksmus reikia atlikti", "&7- &6WAIT [seconds] &7laukimas", "&7- &6MESSAGE [message] &7siunčiamas pranešimas", "&7- &6COMMAND [execution_type] [leader_only] [command]", "&7 atlikti komandą", "&7- &6TITLE [fadein] [duration] [fadeout] [title],[subtitle]", "&7  išsiųsti pavadinimą [title vidurį ekrano]", "&7- &6SOUND [type] [volume] [pitch] &7paleidžia garsą", "&7- &6PARTICLES [type] [amount] [quest players only] [world,x,y,z]", "&7  rodo įvairius efektus dalelytes/particles", "&7- &6EFFECT [type] [level] [ticks] &7duoda eleksyrų efektus", "&7- &6OBJECT [branch id] [object id] &7tai navigacijos, nuo kurio tikslo iki"),
			"zh_TW", Utils.asList("&7可使用的動作:", "&7- &6WAIT [秒數] &7等待設定的秒數後進行下一個動作", "&7- &6MESSAGE [訊息] &7發送在聊天頻道上的訊息", "&7- &6COMMAND [執行身分玩家/伺服器] [是否只有任務隊長] [指令] 執行指令", "&7- &6TITLE [淡入時間] [持續時間] [淡出時間] [標題],[子標題] 發送標題訊息", "&7- &6SOUND [類型] [音量] [音高] &7撥放一個音效", "&7- &6PARTICLES [類型] [數量] [是否只能任務玩家] [座標:world,x,y,z] 顯示粒子效果", "&7- &6EFFECT [類型] [等級] [持續時間] &7給予藥水效果", "&7- &6OBJECT [分支ID] [目標ID] &7執行到指定的&c伺服器&7任務目標", "&7- &6STARTBRANCH [分支ID] &7開始一個分支", "&7- &6STOPBRANCH [分支ID] &7停止一個分支")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_ACTIONBARLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_ACTIONBARLORE", QCLocale.file,
			"en_US", Utils.asList("&7The actionbar to be sent"),
			"fr_FR", Utils.asList("&7L'actionbar à envoyer"),
			"it_IT", Utils.asList("&7La actionbar da inviare"),
			"pt_BR", Utils.asList("&7A barra de ação a ser enviada"),
			"zh_CN", Utils.asList("&7发送的消息条"),
			"es_ES", Utils.asList("&7La barra de acciones para enviar"),
			"lt_LT", Utils.asList("&7Žinutė išsiųsta"),
			"zh_TW", Utils.asList("&7快捷欄標題發送的訊息格式")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_ACHIEVEMENTLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_ACHIEVEMENTLORE", QCLocale.file,
			"en_US", Utils.asList("&7Type of achievement"),
			"fr_FR", Utils.asList("&7Type de succès"),
			"it_IT", Utils.asList("&7Tipo di achievement"),
			"pt_BR", Utils.asList("&7Tipo de achievement"),
			"zh_CN", Utils.asList("&7成就类型"),
			"es_ES", Utils.asList("&7Tipo de encantamiento"),
			"lt_LT", Utils.asList("&7Pasiekimo tipas"),
			"zh_TW", Utils.asList("&7成就類型")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_TITLELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_TITLELORE", QCLocale.file,
			"en_US", Utils.asList("&7The title to be sent"),
			"fr_FR", Utils.asList("&7Le titre à envoyer"),
			"it_IT", Utils.asList("&7Il titolo da inviare"),
			"pt_BR", Utils.asList("&7O título a ser enviado"),
			"zh_CN", Utils.asList("&7发送的标题"),
			"es_ES", Utils.asList("&7El título para enviar"),
			"lt_LT", Utils.asList("&7Išsiųstas pavadinimas/title"),
			"zh_TW", Utils.asList("&7發送的標題")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_TABLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_TABLORE", QCLocale.file,
			"en_US", Utils.asList("&7The tab to be sent"),
			"fr_FR", Utils.asList("&7Le tab à envoyer"),
			"it_IT", Utils.asList("&7La tab da inviare"),
			"pt_BR", Utils.asList("&7The tab to be sent"),
			"zh_CN", Utils.asList("&7发送的tab"),
			"es_ES", Utils.asList("&7La tab para enviar"),
			"lt_LT", Utils.asList("&7Siųstas skirtukas"),
			"zh_TW", Utils.asList("&7發送的TAB")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_SCHEMATICFILELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_SCHEMATICFILELORE", QCLocale.file,
			"en_US", Utils.asList("&7Schematic QCLocale.file name (for example 'castle.schematic')"),
			"fr_FR", Utils.asList("&7Nom du fichier schematic (par exemple 'castle.schematic')"),
			"it_IT", Utils.asList("&7Nome della schematica (per esempio 'castle.schematic')"),
			"pt_BR", Utils.asList("&7Schematic QCLocale.file name (for example 'castle.schematic')"),
			"zh_CN", Utils.asList("&7Schematic文件名(比如 ''castle.schematic'')"),
			"es_ES", Utils.asList("&7El nombre del archivo schematic (por ejemplo 'castle.schematic')"),
			"lt_LT", Utils.asList("&7Schematic failo pavadinimas (pavyzdžiui 'pilis.schematic')"),
			"zh_TW", Utils.asList("&7Schematic的文件名稱(例如: castle.schematic)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_SKILLAPICLASSLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_SKILLAPICLASSLORE", QCLocale.file,
			"en_US", Utils.asList("&7Name of SkillAPI class"),
			"fr_FR", Utils.asList("&7Nom de la classe SkillAPI"),
			"it_IT", Utils.asList("&7Nome della classe di SkillAPI"),
			"pt_BR", Utils.asList("&7Name of SkillAPI class"),
			"zh_CN", Utils.asList("&7SkillAPI职业名"),
			"es_ES", Utils.asList("&7Nombre de la clase de SkillAPI"),
			"lt_LT", Utils.asList("&7Pavadinimas SkillAPI klasės"),
			"zh_TW", Utils.asList("&7SkillAPI職業名稱")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_SKILLAPISKILLLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_SKILLAPISKILLLORE", QCLocale.file,
			"en_US", Utils.asList("&7Name of SkillAPI skill"),
			"fr_FR", Utils.asList("&7Nom du skill SkillAPI"),
			"it_IT", Utils.asList("&7Nomi delle skill di SkillAPI"),
			"pt_BR", Utils.asList("&7Name of SkillAPI skill"),
			"zh_CN", Utils.asList("&7SkillAPI技能名"),
			"es_ES", Utils.asList("&7Nombre del skill de SkillAPI"),
			"lt_LT", Utils.asList("&7Pavadinimas SkillAPI galios"),
			"zh_TW", Utils.asList("&7SkillAPI技能名稱")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_SKILLAPIGROUPLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_SKILLAPIGROUPLORE", QCLocale.file,
			"en_US", Utils.asList("&7Name of SkillAPI group"),
			"fr_FR", Utils.asList("&7Nom du groupe SkillAPI"),
			"it_IT", Utils.asList("&7Nome del gruppo di SkillAPI"),
			"pt_BR", Utils.asList("&7Name of SkillAPI group"),
			"zh_CN", Utils.asList("&7SkillAPI组名"),
			"es_ES", Utils.asList("&7Nombre del grupo de SkillAPI"),
			"lt_LT", Utils.asList("&7Pavadinimas SkillAPI grupės"),
			"zh_TW", Utils.asList("&7SkillAPI群組名稱")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_RACENAMELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_RACENAMELORE", QCLocale.file,
			"en_US", Utils.asList("&7Name of RacesOfThana race"),
			"fr_FR", Utils.asList("&7Nom de la race RacesOfThana"),
			"it_IT", Utils.asList("&7Nome della corsa di RacesOfThana"),
			"pt_BR", Utils.asList("&7Name of RacesOfThana race"),
			"zh_CN", Utils.asList("&7RacesOfThana种族名"),
			"es_ES", Utils.asList("&7Nombre de la raza de RacesOfThana"),
			"lt_LT", Utils.asList("&7Pavadinimas RacesOfThana rasės"),
			"zh_TW", Utils.asList("&7RacesOfThana種族名稱")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_QUANTUMRPGITEMLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_QUANTUMRPGITEMLORE", QCLocale.file,
			"en_US", Utils.asList("&7Name of QuantumRPG item"),
			"fr_FR", Utils.asList("&7Nom de l'item QuantumRPG"),
			"it_IT", Utils.asList("&7Livello dell'oggetto"),
			"pt_BR", Utils.asList("&7Nível de item"),
			"zh_CN", Utils.asList("&7物品等级"),
			"es_ES", Utils.asList("&7Nivel del item"),
			"lt_LT", Utils.asList("&7Daikto lygis/levelis"),
			"zh_TW", Utils.asList("&7物品等擊")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_QUANTUMRPGITEMIDLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_QUANTUMRPGITEMIDLORE", QCLocale.file,
			"en_US", Utils.asList("&7Id of QuantumRPG item"),
			"fr_FR", Utils.asList("&7Id de l'item QuantumRPG"),
			"it_IT", Utils.asList("&7Id dell'oggetto di QuantumRPG"),
			"pt_BR", Utils.asList("&7Id of QuantumRPG item"),
			"zh_CN", Utils.asList("&7QuantumRPG物品id"),
			"es_ES", Utils.asList("&7Id del item de Quantum RPG"),
			"lt_LT", Utils.asList("&7ID/Pavadinimas QuantumRPG daikto"),
			"zh_TW", Utils.asList("&7QuantumRPG物品ID")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_QUANTUMRPGTOMEIDLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_QUANTUMRPGTOMEIDLORE", QCLocale.file,
			"en_US", Utils.asList("&7Id of QuantumRPG tome"),
			"fr_FR", Utils.asList("&7Id du tome QuantumRPG"),
			"pt_BR", Utils.asList("&7Id of QuantumRPG tome"),
			"es_ES", Utils.asList("&7Id del tomo de QuantumRPG"),
			"lt_LT", Utils.asList("&7ID/Pavadinimas QuantumRPG knygos"),
			"zh_TW", Utils.asList("&7QuantumRPG項目名稱")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_QUANTUMRPGITEMLEVELLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_QUANTUMRPGITEMLORE", QCLocale.file,
			"en_US", Utils.asList("&7Level of item"),
			"fr_FR", Utils.asList("&7Niveau de l'item")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_QUANTUMRPGITEMSUCCESSRATELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_QUANTUMRPGITEMSUCCESSRATELORE", QCLocale.file,
			"en_US", Utils.asList("&7Success rate (if applicable)"),
			"fr_FR", Utils.asList("&7Taux de réussite (si applicable)"),
			"it_IT", Utils.asList("&7Tassi di successo (se applicabile)"),
			"pt_BR", Utils.asList("&7Taxa de sucesso (se aplicável)"),
			"zh_CN", Utils.asList("&7成功几率 (如果可用)"),
			"es_ES", Utils.asList("&7Tasa de éxito (si es aplicable)"),
			"lt_LT", Utils.asList("&7Sėkmės šansas (jei taikoma)"),
			"zh_TW", Utils.asList("&7成功機率 (如果可用)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_QUANTUMRPGMODULELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_QUANTUMRPGMODULELORE", QCLocale.file,
			"en_US", Utils.asList("&7Name of QuantumRPG module"),
			"fr_FR", Utils.asList("&7Nom du module QuantumRPG"),
			"it_IT", Utils.asList("&7Nome del modulo di QuantumRPG"),
			"pt_BR", Utils.asList("&7Name of QuantumRPG module"),
			"zh_CN", Utils.asList("&7QuantumRPG模块名"),
			"es_ES", Utils.asList("&7Nombre del módulo de QuantumRPG"),
			"lt_LT", Utils.asList("&7Vardas QuantumRPG modulio"),
			"zh_TW", Utils.asList("&7QuantumRPG組件名稱")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_QUANTUMRPGSOCKETLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_QUANTUMRPGSOCKETLORE", QCLocale.file,
			"en_US", Utils.asList("&7Name of QuantumRPG socket"),
			"fr_FR", Utils.asList("&7Nom du socket QuantumRPG"),
			"pt_BR", Utils.asList("&7Name of QuantumRPG socket"),
			"zh_CN", Utils.asList("&7QuantumRPG接口名"),
			"es_ES", Utils.asList("&7Nombre de la ranura(socket) de QuantumRPG"),
			"lt_LT", Utils.asList("&7Vardas QuantumRPG lizdo"),
			"zh_TW", Utils.asList("&7QuantumRPG嵌孔名稱")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_MMOITEMTYPELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_MMOITEMTYPELORE", QCLocale.file,
			"en_US", Utils.asList("&7Type of MMOItems item"),
			"fr_FR", Utils.asList("&7Type de l'item MMOItems"),
			"pt_BR", Utils.asList("&7Tipo de MMOItems item"),
			"zh_CN", Utils.asList("&7MMOItems物品类型"),
			"es_ES", Utils.asList("&7Tipo de item de MMOItems"),
			"lt_LT", Utils.asList("&7Tipas MMOItems daikto"),
			"zh_TW", Utils.asList("&7MMOItems物品類型")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_MMOITEMIDLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_MMOITEMIDLORE", QCLocale.file,
			"en_US", Utils.asList("&7Id of MMOItems item"),
			"fr_FR", Utils.asList("&7Id de l'item MMOItems"),
			"pt_BR", Utils.asList("&7Id of MMOItems item"),
			"zh_CN", Utils.asList("&7MMOItems物品ID"),
			"es_ES", Utils.asList("&7Id del item de MMOItems"),
			"lt_LT", Utils.asList("&7ID/Pavadinimas MMOItems daikto"),
			"zh_TW", Utils.asList("&7MMOItems物品ID")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_DUNGEONSXLDUNGEONNAMELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_DUNGEONSXLDUNGEONNAMELORE", QCLocale.file,
			"en_US", Utils.asList("&7Name of DungeonsXL dungeon"),
			"fr_FR", Utils.asList("&7Nom du donjon DungeonsXL"),
			"pt_BR", Utils.asList("&7Name of DungeonsXL dungeon"),
			"zh_CN", Utils.asList("&7DungeonsXL副本名字"),
			"es_ES", Utils.asList("&7Nombre de la catacumba de DungeonsXL"),
			"lt_LT", Utils.asList("&7Pavadinimas DungeonsXL požėmio"),
			"zh_TW", Utils.asList("&7DungeonsXL副本名稱")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_ADVANCEDMOBARENAARENAIDLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_ADVANCEDMOBARENAARENAIDLORE", QCLocale.file,
			"en_US", Utils.asList("&7ID of AdvancedMobArena arena"),
			"fr_FR", Utils.asList("&7Id de l'arène AdvancedMobArena")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_ADVANCEDMOBARENAWAVEIDLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_ADVANCEDMOBARENAWAVEIDLORE", QCLocale.file,
			"en_US", Utils.asList("&7ID of AdvancedMobArena wave"),
			"fr_FR", Utils.asList("&7Id de la vague AdvancedMobArena")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_MYTHICMOBNAMELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_MYTHICMOBNAMELORE", QCLocale.file,
			"en_US", Utils.asList("&7Name of MythicMob mob"),
			"fr_FR", Utils.asList("&7Nom du mob MythicMob"),
			"it_IT", Utils.asList("&7Nome del mob di MythicMob"),
			"pt_BR", Utils.asList("&7Name of MythicMob mob"),
			"zh_CN", Utils.asList("&7MythicMob怪物名"),
			"es_ES", Utils.asList("&7Nombre del mob de MythicMobs"),
			"lt_LT", Utils.asList("&7Vardas MythicMob monstro"),
			"zh_TW", Utils.asList("&7MythicMob怪物名稱")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_MYTHICMOBIDLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_MYTHICMOBIDLORE", QCLocale.file,
			"en_US", Utils.asList("&7Id of MythicMob mob, depending on &6mob_id_method"),
			"fr_FR", Utils.asList("&7Id du mob MythicMob, en fonction de &6mob_id_method"),
			"it_IT", Utils.asList("&7Id del mob di MythicMob , in funzione di &6mob_id_method"),
			"pt_BR", Utils.asList("&7Id of MythicMob mob, depending on &6mob_id_method"),
			"zh_CN", Utils.asList("&7MythicMob怪物id名, 取决于 &6mob_id_method"),
			"es_ES", Utils.asList("&7Id del mob de MythicMobs, dependiendo de &6mob_id_method"),
			"lt_LT", Utils.asList("&7ID/Pavadinimas MythicMob monstro, priklausomai nuo &6mob_id_method"),
			"zh_TW", Utils.asList("&7Mythicmob怪物ID名稱，取決於 &6mob_id_method")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_MYTHICMOBSIGNALLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_MYTHICMOBSIGNALLORE", QCLocale.file,
			"en_US", Utils.asList("&7Signal to send"),
			"fr_FR", Utils.asList("&7Signal à envoyer")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_MAGICMOBIDLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_MAGICMOBIDLORE", QCLocale.file,
			"en_US", Utils.asList("&7Id of Magic mob"),
			"fr_FR", Utils.asList("&7Id du mob Magic"),
			"pt_BR", Utils.asList("&7Id of Magic mob"),
			"zh_CN", Utils.asList("&7Magic怪物id名"),
			"es_ES", Utils.asList("&7Id del mob de Magic"),
			"lt_LT", Utils.asList("&7ID/Pavadinimas Magic monstro"),
			"zh_TW", Utils.asList("&7Magic怪物ID")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_MAGICSPELLIDLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_MAGICSPELLIDLORE", QCLocale.file,
			"en_US", Utils.asList("&7Id of Magic spell"),
			"fr_FR", Utils.asList("&7Id du sort Magic"),
			"pt_BR", Utils.asList("&7Id of Magic spell"),
			"zh_CN", Utils.asList("&7Magic spell的ID"),
			"es_ES", Utils.asList("&7Id del hechizo de Magic"),
			"lt_LT", Utils.asList("&7ID/Pavadinimas Magic kerų"),
			"zh_TW", Utils.asList("&7Magic 技能的ID")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_MAGICWANDIDLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_MAGICWANDIDLORE", QCLocale.file,
			"en_US", Utils.asList("&7Id of Magic wand"),
			"fr_FR", Utils.asList("&7Id du baton Magic"),
			"pt_BR", Utils.asList("&7Id of Magic wand"),
			"zh_CN", Utils.asList("&7Magic wand的ID"),
			"es_ES", Utils.asList("&7Id de la Vara de Magic"),
			"lt_LT", Utils.asList("&7ID/Pavadinimas Magic ;azdos"),
			"zh_TW", Utils.asList("&7Magin 法杖的ID")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_MYTHICMOBIDMETHODLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_MYTHICMOBIDMETHODLORE", QCLocale.file,
			"en_US", Utils.asList("&7Mob identification method for &6id"),
			"fr_FR", Utils.asList("&7Méthode d'identification de mob pour &6id"),
			"it_IT", Utils.asList("&7Metodo d'inteficazione del mob per &6id"),
			"pt_BR", Utils.asList("&7Mob identification method for &6id"),
			"zh_CN", Utils.asList("&7怪物&6id &7的认证方式"),
			"es_ES", Utils.asList("&7Método de identificación de mob para &6id"),
			"lt_LT", Utils.asList("&7Monstro identifikavimo metodas pagal &6ID/Pavadinimą"),
			"zh_TW", Utils.asList("&7怪物 &6ID &7的認證方式")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_MCRPGABILITYLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_MCRPGABILITYLORE", QCLocale.file,
			"en_US", Utils.asList("&7McRPG ability"),
			"fr_FR", Utils.asList("&7Capacité McRPG"),
			"it_IT", Utils.asList("&7Abilità McRPG"),
			"pt_BR", Utils.asList("&7McRPG abilidade"),
			"zh_CN", Utils.asList("&7McRPG能力"),
			"es_ES", Utils.asList("&7Habilidad de McRPG"),
			"lt_LT", Utils.asList("&7McRPG sugebėjimas"),
			"zh_TW", Utils.asList("&7McRPG能力")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_MCMMOSKILLLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_MCMMOSKILLLORE", QCLocale.file,
			"en_US", Utils.asList("&7Name of McMMO skill"),
			"fr_FR", Utils.asList("&7Nom du skill McMMO"),
			"it_IT", Utils.asList("&7Nome delle skill McMMO"),
			"pt_BR", Utils.asList("&7Nome do McMMO skill"),
			"zh_CN", Utils.asList("&7McMMO技能名"),
			"es_ES", Utils.asList("&7Nombre del Skill de MCMMO"),
			"lt_LT", Utils.asList("&7Pavadinimas McMMO sugebėjimo"),
			"zh_TW", Utils.asList("&7McMMO技能名稱")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_JOBSJOBNAME = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_JOBSJOBNAME", QCLocale.file,
			"en_US", Utils.asList("&7Name of job"),
			"fr_FR", Utils.asList("&7Nom du job"),
			"it_IT", Utils.asList("&7Nome del lavoro"),
			"pt_BR", Utils.asList("&7Nome do trabalho"),
			"zh_CN", Utils.asList("&7工作名"),
			"es_ES", Utils.asList("&7Nombre del trabajo"),
			"lt_LT", Utils.asList("&7Darbo pavadinimas"),
			"zh_TW", Utils.asList("&7工作名稱")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_HEROESCLASSLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_HEROESCLASSLORE", QCLocale.file,
			"en_US", Utils.asList("&7Name of Heroes class"),
			"fr_FR", Utils.asList("&7Nom de la classe Heroes"),
			"it_IT", Utils.asList("&7Nome della classe Heroes"),
			"pt_BR", Utils.asList("&7Name of Heroes class"),
			"zh_CN", Utils.asList("&7Heroes职业名"),
			"es_ES", Utils.asList("&7Nombre de la clase de Heroes"),
			"lt_LT", Utils.asList("&7Pavadinimas Heroes klasės"),
			"zh_TW", Utils.asList("&7Heroes職業名稱")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_HEROESSKILLLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_HEROESSKILLLORE", QCLocale.file,
			"en_US", Utils.asList("&7Name of Heroes skill"),
			"fr_FR", Utils.asList("&7Nom du skill Heroes"),
			"it_IT", Utils.asList("&7Nome della skill Heroes"),
			"pt_BR", Utils.asList("&7Name of Heroes skill"),
			"zh_CN", Utils.asList("&7Heroes技能名"),
			"es_ES", Utils.asList("&7Nombre del skill de Heroes"),
			"lt_LT", Utils.asList("&7Pavadinimas Heroes sugebėjimo"),
			"zh_TW", Utils.asList("&7Heroes技能名稱")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_HEROESSKILLTYPELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_HEROESSKILLTYPELORE", QCLocale.file,
			"en_US", Utils.asList("&7Type of Heroes skill"),
			"fr_FR", Utils.asList("&7Type de skil Heroes"),
			"it_IT", Utils.asList("&7Tipo delle Heroes skill"),
			"pt_BR", Utils.asList("&7Tipo de Heroes skill"),
			"zh_CN", Utils.asList("&7Heroes技能名"),
			"es_ES", Utils.asList("&7Nombre del skill de heroes"),
			"lt_LT", Utils.asList("&7Tipas Heroes sugebėjimo"),
			"zh_TW", Utils.asList("&7Heroes技能種類")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_HEROESCLASSTYPELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_HEROESCLASSTYPELORE", QCLocale.file,
			"en_US", Utils.asList("&7Type of Heroes class"),
			"fr_FR", Utils.asList("&7Type de classe Heroes"),
			"it_IT", Utils.asList("&7Tipo di classe Heroes"),
			"pt_BR", Utils.asList("&7Tipo de Heroes class"),
			"zh_CN", Utils.asList("&7Heroes职业名"),
			"es_ES", Utils.asList("&7Tipo de clase de Heroes"),
			"lt_LT", Utils.asList("&7Tipas Heroes klasės"),
			"zh_TW", Utils.asList("&7Heroes職業名稱")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_CITIZENSNPCIDLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_CITIZENSNPCIDLORE", QCLocale.file,
			"en_US", Utils.asList("&7Id of Citizens NPC"),
			"fr_FR", Utils.asList("&7Id du NPC Citizens"),
			"it_IT", Utils.asList("&7Id delle Citizens NPC"),
			"pt_BR", Utils.asList("&7Id of Citizens NPC"),
			"zh_CN", Utils.asList("&7Citizens NPC的id"),
			"es_ES", Utils.asList("&7Id del NPC de Citizens"),
			"lt_LT", Utils.asList("&7ID Citizens NPC"),
			"zh_TW", Utils.asList("&7Citizens NPC的ID")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_ITEMERRORMESSAGELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_ITEMERRORMESSAGELORE", QCLocale.file,
			"en_US", Utils.asList("&7An error message displayed when", "&7 the player hasn't the items"),
			"fr_FR", Utils.asList("&7Un message d'erreur affiché quand", "&7 le joueur n'a pas les items"),
			"es_ES", Utils.asList("&7Un mensaje de error mostrado", "&7 cuando el jugador no tiene items"),
			"lt_LT", Utils.asList("&7Klaidos pranešimas rodomas, kai", "&7 kai žaidėjas neturi daiktų."),
			"zh_TW", Utils.asList("&7當玩家沒有這個物品時", "&7系統顯示的錯誤訊息")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_BLOCKSTATES = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_BLOCKSTATES", QCLocale.file,
			"en_US", Utils.asList("&7A list of states for this block"),
			"fr_FR", Utils.asList("&7Une liste d'états pour ce bloc")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_NPCIDLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_NPCIDLORE", QCLocale.file,
			"en_US", Utils.asList("&7Id of NPC"),
			"fr_FR", Utils.asList("&7Id du NPC"),
			"it_IT", Utils.asList("&7Id dell'NPC"),
			"pt_BR", Utils.asList("&7Id of NPC"),
			"zh_CN", Utils.asList("&7NPC的id"),
			"es_ES", Utils.asList("&7Id del NPC"),
			"lt_LT", Utils.asList("&7NPC ID patikrinti galite 1. /nps select 2. /npc"),
			"zh_TW", Utils.asList("&7Gcore NPC的ID")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_ENTITYNAMELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_ENTITYNAMELORE", QCLocale.file,
			"en_US", Utils.asList("&7Name of entity"),
			"fr_FR", Utils.asList("&7Nom de l'entité")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_TARGETLOCATIONLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_TARGETLOCATIONLORE", QCLocale.file,
			"en_US", Utils.asList("&7Target location"),
			"fr_FR", Utils.asList("&7Location cible"),
			"pt_BR", Utils.asList("&7Target location"),
			"zh_CN", Utils.asList("&7目标位置"),
			"es_ES", Utils.asList("&7Localización del objetivo"),
			"lt_LT", Utils.asList("&7Taikinio/daikto vieta/lokacija"),
			"zh_TW", Utils.asList("&7目標位置")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_PATHFINDINGSTEPLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_PATHFINDINGSTEPLORE", QCLocale.file,
			"en_US", Utils.asList("&7Path step (in blocks)"),
			"fr_FR", Utils.asList("&7Étape de chemin (en blocs)"),
			"pt_BR", Utils.asList("&7Path step (in blocks)"),
			"zh_CN", Utils.asList("&7路径距离 (方块数)"),
			"es_ES", Utils.asList("&7Número de paso del camino (en bloques)"),
			"lt_LT", Utils.asList("&7Kelias žingsniais (blokuais)"),
			"zh_TW", Utils.asList("&7路徑距離 (方快數量)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_PATHFINDINGSPEEDLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_PATHFINDINGSPEEDLORE", QCLocale.file,
			"en_US", Utils.asList("&7Pathfinding speed (&edefault = 50&7)"),
			"fr_FR", Utils.asList("&7Vitesse du pathfinding (&edefault = 50&7)"),
			"pt_BR", Utils.asList("&7Pathfinding speed (&edefault = 50&7)"),
			"zh_CN", Utils.asList("&7寻路速度 (默认为50)"),
			"es_ES", Utils.asList("&7Velocidad para encontrar el camino"),
			"zh_TW", Utils.asList("&7尋找路線速度 (&e預設 = 50&7)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_YTOLERANCEUPLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_YTOLERANCEUPLORE", QCLocale.file,
			"en_US", Utils.asList("&7Max blocks a NPC can jump (above)"),
			"fr_FR", Utils.asList("&7Blocs max qu'un NPC peut sauter (au-dessus)"),
			"pt_BR", Utils.asList("&7Max blocks a NPC can jump (above)"),
			"zh_CN", Utils.asList("&7NPC可以跳跃的最大方块数 (上方)"),
			"es_ES", Utils.asList("&7Número máximo de bloques que un NPC puede saltar para arriba"),
			"lt_LT", Utils.asList("&7Masimalus blokų aukštis kiek gali pašokti NPC (aukštyn)"),
			"zh_TW", Utils.asList("&7NPC可以跳躍的最大方塊數量 (上方)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_YTOLERANCEDOWNLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_YTOLERANCEDOWNLORE", QCLocale.file,
			"en_US", Utils.asList("&7Max blocks a NPC can jump (down)"),
			"fr_FR", Utils.asList("&7Blocs max qu'un NPC peut sauter (en-dessous)"),
			"pt_BR", Utils.asList("&7Max blocks a NPC can jump (down)"),
			"zh_CN", Utils.asList("&7NPC可以跳跃的最大方块数 (下方)"),
			"es_ES", Utils.asList("&7Número máximo de bloques que un NPC puede saltar para abajo "),
			"lt_LT", Utils.asList("&7Masimalus blokų aukštis kiek gali pašokti NPC (žemyn)"),
			"zh_TW", Utils.asList("&7NPC可以跳躍的最大方快數量 (下方)")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_TARGETDISTANCETOLERANCELORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_TARGETDISTANCETOLERANCELORE", QCLocale.file,
			"en_US", Utils.asList("&7Distance from target when the path is", "&7 considered as found"),
			"fr_FR", Utils.asList("&7Distance de la destination à laquelle", "&7 le chemin est considéré comme trouvé"),
			"pt_BR", Utils.asList("&7Distância do alvo quando o caminho ", "&7é considerado encontrado"),
			"zh_CN", Utils.asList("&7当路径被视为已发现时离目标的距离"),
			"es_ES", Utils.asList("&7Distancia hasta el destino donde el camino", "&7Es considerado como encontrado"),
			"lt_LT", Utils.asList("&7Atstumas nuo tikslo, kai kelias yra", "&7 laikoma rastu"),
			"zh_TW", Utils.asList("&7當路線被判定為已發現時離目標的距離")
			);

	public static final Text GUI_QUESTCREATOR_EDITOR_OBJECT_TICKPERSTEPLORE = new Text(
			"GUI_QUESTCREATOR_EDITOR_OBJECT_TICKPERSTEPLORE", QCLocale.file,
			"en_US", Utils.asList("&7Ticks to wait after step block"),
			"fr_FR", Utils.asList("&7Ticks à attendre après un bloc d'étape"),
			"pt_BR", Utils.asList("&7Ticks para esperar após o bloco de etapas"),
			"zh_CN", Utils.asList("&7踩方块后的等待tick数"),
			"es_ES", Utils.asList("&7Ticks para esperar después del bloque de etapas"),
			"lt_LT", Utils.asList("&7Reikalauja laukti po žingsnio bloko"),
			"zh_TW", Utils.asList("&7踩方塊後的等待 遊戲刻 (&e20 = 1秒&7)")
			);

}
