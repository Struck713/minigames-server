package com.noah.smg.player.statistics;

import com.noah.smg.database.Serializable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class TimeStats implements Serializable<TimeStats> {

    private long online;
    private long last;

    public void compute() {
        this.online = this.online + (System.currentTimeMillis() - this.last);
        this.last = System.currentTimeMillis();
    }

    @Override
    public Class<TimeStats> getType() {
        return TimeStats.class;
    }
}
