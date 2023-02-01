package com.noah.smg.player.statistics;

import com.noah.smg.database.Serializable;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class GameStats implements Serializable<GameStats> {

    private int played;
    private int won;

    public void add(boolean won) {
        if (won) this.won++;
        this.played++;
    }

    public int getLosses() {
        return this.played - this.won;
    }

    public double getWinPercentage() {
        if (this.played == 0) return 0;
        return (this.won / (double)(this.played)) * 100D;
    }

    public double getLosePercentage() {
        if (this.played == 0) return 0;
        return 100D - this.getWinPercentage();
    }

    @Override
    public Class<GameStats> getType() {
        return GameStats.class;
    }

}
