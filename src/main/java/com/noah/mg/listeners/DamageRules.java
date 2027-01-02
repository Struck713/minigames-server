package com.noah.mg.listeners;

import org.bukkit.event.entity.EntityDamageEvent.DamageCause;

/** How damage to a player in a running game is decided. */
public final class DamageRules {

    /** Which damage hook of the game has a say. */
    public enum Hook { ATTACKED, UNATTACKED, NONE }

    public enum Outcome { PREVENT, KILL, ALLOW }

    private DamageRules() {}

    public static Hook hookFor(boolean hitByPlayerOfSameGame, DamageCause cause) {
        if (hitByPlayerOfSameGame) return Hook.ATTACKED;
        // Mobs, cacti and berry bushes hurt in every game, including those whose plain hook refuses damage.
        if (cause == DamageCause.CONTACT || cause == DamageCause.ENTITY_ATTACK) return Hook.NONE;
        return Hook.UNATTACKED;
    }

    /** The game decides first, so a refused hit can never kill. */
    public static Outcome resolve(boolean preventedByGame, double health, double finalDamage) {
        if (preventedByGame) return Outcome.PREVENT;
        return finalDamage >= health ? Outcome.KILL : Outcome.ALLOW;
    }
}
