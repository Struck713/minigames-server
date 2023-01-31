package com.noah.smg.player.statistics;

import com.noah.smg.database.Serializable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Getter
public class RewardsStats implements Serializable<RewardsStats> {

    private static final long DAY_IN_MILLIS = 86400000L;
    private static final long TWO_DAY_IN_MILLIS = 172800000L;

    private long nextDailyReward;
    private long lastDailyReward;
    private int streakDailyReward;

    public boolean canGetDailyReward() {
        return this.nextDailyReward <= System.currentTimeMillis();
    }

    public void setNextDailyReward() {
        long currentTime = System.currentTimeMillis();
        if (currentTime - this.lastDailyReward >= TWO_DAY_IN_MILLIS || this.lastDailyReward == 0) this.streakDailyReward++;
        else this.streakDailyReward = 0;

        this.lastDailyReward = currentTime;
        this.nextDailyReward = currentTime + DAY_IN_MILLIS;
    }


    @Override
    public Class<RewardsStats> getType() {
        return RewardsStats.class;
    }
}
