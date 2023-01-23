package com.noah.smg.player.data;

import lombok.Data;
import lombok.NonNull;

@Data
public class StatisticData {

    @NonNull private long online;
    @NonNull private long last;

}