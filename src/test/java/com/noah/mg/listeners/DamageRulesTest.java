package com.noah.mg.listeners;

import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DamageRulesTest {

    @Test
    void asksTheAttackerHookWheneverAPlayerOfTheSameGameHit() {
        for (DamageCause cause : DamageCause.values()) {
            assertEquals(DamageRules.Hook.ATTACKED, DamageRules.hookFor(true, cause), cause.name());
        }
    }

    @Test
    void asksNoHookForContactOrMeleeWithoutAPlayerAttacker() {
        assertEquals(DamageRules.Hook.NONE, DamageRules.hookFor(false, DamageCause.CONTACT));
        assertEquals(DamageRules.Hook.NONE, DamageRules.hookFor(false, DamageCause.ENTITY_ATTACK));
    }

    @Test
    void asksThePlainHookForOtherCausesWithoutAPlayerAttacker() {
        assertEquals(DamageRules.Hook.UNATTACKED, DamageRules.hookFor(false, DamageCause.FALL));
        assertEquals(DamageRules.Hook.UNATTACKED, DamageRules.hookFor(false, DamageCause.PROJECTILE));
        assertEquals(DamageRules.Hook.UNATTACKED, DamageRules.hookFor(false, DamageCause.ENTITY_SWEEP_ATTACK));
    }

    @Test
    void aHitTheGameRefusesIsPreventedEvenWhenItWouldKill() {
        assertEquals(DamageRules.Outcome.PREVENT, DamageRules.resolve(true, 2.0, 20.0));
    }

    @Test
    void anAllowedHitKillsOnlyWhenTheFinalDamageReachesTheHealthLeft() {
        assertEquals(DamageRules.Outcome.KILL, DamageRules.resolve(false, 4.0, 4.0));
        assertEquals(DamageRules.Outcome.KILL, DamageRules.resolve(false, 4.0, 9.0));
        assertEquals(DamageRules.Outcome.ALLOW, DamageRules.resolve(false, 4.0, 3.9));
        assertEquals(DamageRules.Outcome.ALLOW, DamageRules.resolve(false, 4.0, 0.0));
    }
}
