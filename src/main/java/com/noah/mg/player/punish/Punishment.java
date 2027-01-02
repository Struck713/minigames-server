package com.noah.mg.player.punish;

import com.noah.mg.ServerConstants;
import com.noah.mg.util.Lang;
import com.noah.mg.util.TimeUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.bukkit.ChatColor;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.UUID;

@Getter
@AllArgsConstructor
public class Punishment {

    private static final DateTimeFormatter EXPIRY_FORMAT =
            DateTimeFormatter.ofPattern("MM-dd-yyyy HH:mm z", ServerConstants.LOCALE);

    private static final String MESSAGE =
            Lang.DIVIDER
            + "\n "
            + "\n " + ServerConstants.PRIMARY_COLOR + ChatColor.BOLD + "%s"
            + "\n "
            + "\n" + ChatColor.GRAY + "You were %s by " + ChatColor.WHITE + "%s" + ChatColor.GRAY + " for"
            + "\n" + ChatColor.WHITE + "\"%s\""
            + "\n "
            + "\n" + ChatColor.GRAY + "This punishment " + ChatColor.WHITE + "%s" + ChatColor.GRAY + "."
            + "\n" + ChatColor.GRAY + "If you believe this punishment is unfair, you may"
            + "\n" + ChatColor.GRAY + "appeal it at " + ChatColor.WHITE + ServerConstants.SERVER_URL + ChatColor.GRAY + "."
            + "\n "
            + "\n" + Lang.DIVIDER;

    @Getter
    public enum Type {

        WARNING("Warning", "warned"),
        KICK("Kick", "kicked"),
        MUTED("Mute", "muted"),
        BAN("Ban", "banned");

        private final String name;
        private final String verb;

        Type(String name, String verb) {
            this.name = name;
            this.verb = verb;
        }

    }

    private UUID issuerUUID;
    private String issuerName;
    private Type punishmentType;
    private String reason;
    private Date expiration;
    private Date issued;

    /** Shown to a muted player who tries to talk. */
    public static String mutedNotice() {
        return Lang.get("Mute", "You are current muted. If you believe this is unfair, please appeal at %s.", ServerConstants.SERVER_URL);
    }

    /** A punishment without an expiry is permanent. */
    public boolean isActive(Instant now) {
        return this.expiration == null || now.isBefore(this.expiration.toInstant());
    }

    static String describeExpiry(Date expiration, Instant now, ZoneId zone) {
        if (expiration == null) return "does not expire";
        // Rounded up to whole seconds, so a fresh 7 day punishment does not read "6 days, 23 hours, ...".
        long secondsLeft = Duration.between(now, expiration.toInstant()).plusMillis(999).toSeconds();
        return "expires in " + TimeUtil.format(Duration.ofSeconds(secondsLeft).toMillis())
                + ", on " + EXPIRY_FORMAT.format(expiration.toInstant().atZone(zone));
    }

    /** What the punished player is shown. */
    @Override
    public String toString() {
        String expiry = describeExpiry(this.expiration, Instant.now(), ServerConstants.TIME_ZONE);
        return String.format(MESSAGE, this.punishmentType.getName().toUpperCase(), this.punishmentType.getVerb(),
                this.issuerName, this.reason, expiry);
    }
}
