package com.noah.mg.game;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/** One vote per player for the next map. */
public class MapVotes<P, M> {

    private final Map<P, M> choices = new HashMap<>();

    /** @return false if the player had already voted for that map */
    public boolean vote(P player, M map) {
        return !map.equals(this.choices.put(player, map));
    }

    public void remove(P player) { this.choices.remove(player); }
    public void clear() { this.choices.clear(); }

    public int count(M map) {
        return (int) this.choices.values().stream().filter(map::equals).count();
    }

    /** The maps that share the most votes. Every map, if nobody has voted. */
    public List<M> leading(List<M> maps) {
        int mostVotes = maps.stream().mapToInt(this::count).max().orElse(0);
        return maps.stream().filter(map -> this.count(map) == mostVotes).toList();
    }

    /** @return one of the leading maps at random, or null if there are no maps */
    public M winner(List<M> maps, Random random) {
        List<M> leading = this.leading(maps);
        return leading.isEmpty() ? null : leading.get(random.nextInt(leading.size()));
    }

}
