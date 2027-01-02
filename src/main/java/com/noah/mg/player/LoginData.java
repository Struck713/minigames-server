package com.noah.mg.player;

import com.noah.mg.cosmetics.Cosmetic;
import com.noah.mg.player.punish.PunishmentData;
import com.noah.mg.player.statistics.StatisticsManager;

import java.util.List;

/** What has to be read from the database before a player can join. */
public record LoginData(SlimePlayer player,
                        StatisticsManager.TimeStatistics timeStatistics,
                        PunishmentData punishments,
                        List<Cosmetic.Serialized> cosmetics) { }
