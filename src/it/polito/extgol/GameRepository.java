package it.polito.extgol;

import java.util.HashMap;
import java.util.Map;

public class GameRepository extends GenericExtGOLRepository<Game, Long> {

    public GameRepository() {
        super(Game.class);
    }

    /**
     * Loads the map of scheduled events for the given Game instance,
     * retrieving each generation’s associated EventType.
     *
     * @param game the Game to load events for
     * @return a Map from generation index to EventType
     */
    public Map<Integer, EventType> loadEvents(Game game) {
        Map<Integer, EventType> eventMap = new HashMap<>();
        for (Generation g : game.getGenerations()) {
            EventType event = g.getEventType();
            if (event != null) {
                eventMap.put(g.getStep(), event);
            }
        }
        return eventMap;
    }
}