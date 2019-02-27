package be.pyrrh4.questcreator.model.object.type.player;

public class ObjectPlayerWalkDistanceTimer {}/*extends AbstractTimerQuestObject {

	// base
	public ObjectPlayerWalkDistanceTimer(Parseable<?> parent, String id) {
		super(parent, id, QObjectType.PLAYER_WALK_DISTANCE);
		registerSetting(new SettingDouble("distance", "1.0", false, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_DISTANCELORE.getLines()));
	}

	// methods
	private transient Map<Player, Location> locations = new HashMap<Player, Location>();

	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		progress.setGoal(getSettingDouble("distance").getParsed(quest.getLeader().getPlayer()));
		if (locations == null) {
			locations = new HashMap<Player, Location>();
		}
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		// check added distance
		LocationSetting locSetting = getLoadSetting("location");
		double added = 0D;
		for (Player pl : PCUser.getOnlinePlayers(quest.getUsers())) {
			Location loc = pl.getLocation();
			if (locations.containsKey(pl) && locSetting.isValid(pl, loc)) {
				double dist = Utils.distance(loc, locations.get(pl));
				if (dist > 0D) added += dist;
			}
			locations.put(pl, loc);
		}
		// progress
		if (added > 0D) {
			progress.alterCurrent(added);
			return progress.isComplete() ? CallResult.COMPLETE : CallResult.PROGRESS;
		}
		return CallResult.NONE;
	}

}*/
