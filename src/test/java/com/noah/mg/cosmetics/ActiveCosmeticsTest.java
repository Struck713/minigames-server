package com.noah.mg.cosmetics;

import com.noah.mg.database.CosmeticRepository;
import com.noah.mg.database.DatabaseExecutor;
import com.noah.mg.player.SlimePlayer;
import org.bukkit.Material;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.*;

class ActiveCosmeticsTest {

    private final List<String> calls = new ArrayList<>();
    private final SlimePlayer player = new SlimePlayer(UUID.randomUUID());
    private final InMemoryCosmetics repository = new InMemoryCosmetics();
    private final DatabaseExecutor database = new DatabaseExecutor(Runnable::run, Logger.getAnonymousLogger());
    private final CosmeticManager manager = new CosmeticManager(this.repository, this.database);

    @Test
    void choosingReplacesOnlyTheCosmeticOfTheSameType() {
        Cosmetic pet = cosmetic("Frog", Cosmetic.Type.PET);
        Cosmetic crown = cosmetic("Crown", Cosmetic.Type.HAT);
        Cosmetic cake = cosmetic("Cake", Cosmetic.Type.HAT);
        this.player.setActiveCosmetic(pet);
        this.player.setActiveCosmetic(crown);
        this.player.setActiveCosmetic(cake);

        assertEquals(List.of(cake, pet), List.copyOf(this.player.getActiveCosmetics()));
        assertEquals(List.of("put on Frog", "put on Crown", "take off Crown", "put on Cake"), this.calls);
    }

    @Test
    void destroyingActiveCosmeticsDestroysEachOnce() {
        this.player.setActiveCosmetic(cosmetic("Crown", Cosmetic.Type.HAT));
        this.calls.clear();

        this.player.destroyActiveCosmetics();
        this.player.destroyActiveCosmetics();

        assertEquals(List.of("take off Crown"), this.calls);
        assertTrue(this.player.getActiveCosmetics().isEmpty());
    }

    @Test
    void aChoiceIsSavedAtOnceAndKeepsOtherStoredTypes() {
        // Stored but not loaded yet, or no longer loadable: choosing something else must not drop it.
        this.repository.active.put(Cosmetic.Type.PET, "Frog");

        this.manager.choose(this.player, cosmetic("Crown", Cosmetic.Type.HAT));
        this.database.shutdown();

        assertEquals(Map.of(Cosmetic.Type.PET, "Frog", Cosmetic.Type.HAT, "Crown"), this.repository.active);
    }

    @Test
    void loadingAStoredChoiceWritesNothing() {
        this.repository.active.put(Cosmetic.Type.HAT, "Crown");

        List<Cosmetic.Serialized> active = this.database.submit(() -> this.manager.findActive(this.player.getUUID()).now()).join();
        assertEquals(List.of("Crown"), active.stream().map(Cosmetic.Serialized::getName).toList());
        this.player.setActiveCosmetic(cosmetic("Crown", Cosmetic.Type.HAT));

        this.database.shutdown();
        assertEquals(0, this.repository.writes);
    }

    @Test
    void unlocksQueuedTogetherNeverGiveTheSameCosmeticTwice() {
        int available = this.manager.ofType(Cosmetic.Type.HAT).size();
        List<Optional<Cosmetic>> unlocked = new ArrayList<>();

        for (int i = 0; i <= available; i++) {
            this.manager.unlockRandom(this.player, new Random(i), unlocked::add, () -> fail("the unlock failed"));
        }
        this.database.shutdown();

        assertEquals(available, unlocked.stream().flatMap(Optional::stream).map(Cosmetic::getName).distinct().count());
        assertEquals(Optional.empty(), unlocked.getLast());
        assertEquals(available, this.repository.owned.size());
    }

    private Cosmetic cosmetic(String name, Cosmetic.Type type) {
        return new Cosmetic() {
            @Override public Material getMaterial() { return Material.STONE; }
            @Override public String getName() { return name; }
            @Override public String getDescription() { return ""; }
            @Override public String getCategory() { return ""; }
            @Override public Rarity getRarity() { return Rarity.COMMON; }
            @Override public Type getType() { return type; }
            @Override public void putOn(SlimePlayer player) { calls.add("put on " + name); }
            @Override public void takeOff(SlimePlayer player) { calls.add("take off " + name); }
        };
    }

    private static class InMemoryCosmetics extends CosmeticRepository {

        private final Map<Cosmetic.Type, String> active = new EnumMap<>(Cosmetic.Type.class);
        private final List<Cosmetic.Serialized> owned = new ArrayList<>();
        private int writes;

        InMemoryCosmetics() { super(null); }

        @Override public Map<Cosmetic.Type, String> findActive(UUID uuid) {
            Map<Cosmetic.Type, String> copy = new EnumMap<>(Cosmetic.Type.class);
            copy.putAll(this.active);
            return copy;
        }

        @Override public void saveActive(UUID uuid, Map<Cosmetic.Type, String> stored) {
            this.writes++;
            this.active.clear();
            this.active.putAll(stored);
        }

        @Override public List<Cosmetic.Serialized> findOwned(UUID uuid) { return List.copyOf(this.owned); }
        @Override public List<String> findOwnedNames(UUID uuid, Cosmetic.Type type) { return List.of(); }
        @Override public boolean owns(UUID uuid, Cosmetic cosmetic) { return false; }
        @Override public void addOwned(UUID uuid, Cosmetic cosmetic) { this.owned.add(new Cosmetic.Serialized(cosmetic.getName(), cosmetic.getType())); }
    }

}
