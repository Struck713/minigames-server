package com.noah.mg.player.statistics;

import com.noah.mg.database.Serializable;
import com.noah.mg.game.kit.Kit;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

@Getter
@AllArgsConstructor
public class GameStatistics implements Serializable<GameStatistics> {

    private int played;
    private int won;
    private List<String> kits;

    public void add(boolean won) {
        if (won) this.won++;
        this.played++;
    }

    public boolean has(Kit kit) {
        if (kit.getPrice() == 0) return true;
        if (this.kits == null) return false;
        return this.kits.contains(kit.getName());
    }

    public void add(Kit kit) {
        if (this.kits == null) this.kits = new ArrayList<>();
        this.kits.add(kit.getName());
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
    public Class<GameStatistics> getType() {
        return GameStatistics.class;
    }

}
