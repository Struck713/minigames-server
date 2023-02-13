package com.noah.mg.player.punish;

import com.noah.mg.ServerConstants;
import com.noah.mg.database.Serializable;
import com.noah.mg.util.Lang;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.apache.commons.lang3.tuple.Pair;
import org.bukkit.ChatColor;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.UUID;
import java.util.function.Function;

@Getter
@AllArgsConstructor
public class Punishment implements Serializable<Punishment> {

    private static final String MESSAGE =
            Lang.DIVIDER
            + "\n "
            + "\n " + ServerConstants.PRIMARY_COLOR + ChatColor.BOLD + "%s"
            + "\n "
            + "\n" + ChatColor.GRAY + "You were %s by " + ChatColor.WHITE + "%s" + ChatColor.GRAY + " for"
            + "\n" + ChatColor.WHITE + "\"%s\""
            + "\n "
            + "\n" + ChatColor.GRAY + "This punishment " + ChatColor.WHITE + "does not expire" + ChatColor.GRAY + "."
            + "\n" + ChatColor.GRAY + "If you believe this punishment is unfair, you may"
            + "\n" + ChatColor.GRAY + "appeal it at " + ChatColor.WHITE + ServerConstants.SERVER_URL + ChatColor.GRAY + "."
            + "\n "
            + "\n" + Lang.DIVIDER;

    @Getter
    public enum Type {

        WARNING("Warning", punishment -> String.format(MESSAGE, "WARNING", "warned", punishment.issuerName, punishment.reason)),
        KICK("Kick", punishment ->  String.format(MESSAGE, "KICK", "kicked", punishment.issuerName, punishment.reason)),
        MUTED("Mute", punishment -> String.format(MESSAGE, "MUTE", "muted", punishment.issuerName, punishment.reason)),
        BAN("Ban", punishment -> String.format(MESSAGE, "BAN", "banned", punishment.issuerName, punishment.reason));

        private String name;
        private Function<Punishment, String> notification;

        Type(String name, Function<Punishment, String> notification) {
            this.name = name;
            this.notification = notification;
        }

        public static Type from(String name) {
            for (Type type : values()) {
                if (type.getName().equalsIgnoreCase(name)) return type;
            }
            return null;
        }

        public String notify(Punishment punishment) {
            return this.notification.apply(punishment);
        }

    }

    private UUID issuerUUID;
    private String issuerName;
    private Type punishmentType;
    private String reason;
    private Date expiration;
    private Date issued;

    public boolean isKickableOffense() {
        return this.punishmentType == Type.BAN || this.punishmentType == Type.KICK;
    }

    @Override
    public String toString() {
        return this.punishmentType.notify(this);
    }

    @Override
    public Class<Punishment> getType() {
        return Punishment.class;
    }
}
