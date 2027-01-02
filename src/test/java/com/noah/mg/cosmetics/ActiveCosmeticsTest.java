package com.noah.mg.cosmetics;

import com.noah.mg.database.repository.CosmeticRepository;
import com.noah.mg.player.SlimePlayer;
import org.bukkit.Material;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ActiveCosmeticsTest {

    private final List<String> calls = new ArrayList<>();
    private final SlimePlayer player = new SlimePlayer(UUID.randomUUID());
    private final InMemoryCosmetics repository = new InMemoryCosmetics();
    private final CosmeticManager manager = new CosmeticManager(this.repository);

    @Test
    void choosingReplacesOnlyTheCosmeticOfTheSameType() {
        Cosmetic pet = cosmetic("Frog", Cosmetic.Type.PET);
        Cosmetic crown = cosmetic("Crown", Cosmetic.Type.HAT);
        Cosmetic cake = cosmetic("Cake", Cosmetic.Type.HAT);
        this.player.setActiveCosmetic(pet);
        this.player.setActiveCosmetic(crown);
        this.player.setActiveCosmetic(cake);

        assertEquals(List.of(cake, pet), List.copyOf(this.player.getActiveCosmetics()));
        assertEquals(List.of("spawn Frog", "spawn Crown", "destroy Crown", "spawn Cake"), this.calls);
    }

    @Test
    void destroyingActiveCosmeticsDestroysEachOnce() {
        this.player.setActiveCosmetic(cosmetic("Crown", Cosmetic.Type.HAT));
        this.calls.clear();

        this.player.destroyActiveCosmetics();
        this.player.destroyActiveCosmetics();

        assertEquals(List.of("destroy Crown"), this.calls);
        assertTrue(this.player.getActiveCosmetics().isEmpty());
    }

    @Test
    void aChoiceIsSavedAtOnceAndKeepsOtherStoredTypes() {
        // Stored but not loaded yet, or no longer loadable: choosing something else must not drop it.
        this.repository.active.put(Cosmetic.Type.PET, "Frog");

        this.manager.choose(this.player, cosmetic("Crown", Cosmetic.Type.HAT));

        assertEquals(Map.of(Cosmetic.Type.PET, "Frog", Cosmetic.Type.HAT, "Crown"), this.repository.active);
    }

    @Test
    void loadingAStoredChoiceWritesNothing() {
        this.repository.active.put(Cosmetic.Type.HAT, "Crown");

        this.manager.loadActive(this.player);
        this.player.setActiveCosmetic(cosmetic("Crown", Cosmetic.Type.HAT));

        assertEquals(0, this.repository.writes);
    }

    private Cosmetic cosmetic(String name, Cosmetic.Type type) {
        CosmeticAdapter adapter = new CosmeticAdapter() {
            @Override public void spawn(Cosmetic cosmetic, SlimePlayer player) { calls.add("spawn " + cosmetic.getName()); }
            @Override public void destroy(Cosmetic cosmetic, SlimePlayer player) { calls.add("destroy " + cosmetic.getName()); }
        };
        return new Cosmetic() {
            @Override public Material getMaterial() { return Material.STONE; }
            @Override public String getName() { return name; }
            @Override public String getDescription() { return ""; }
            @Override public String getCategory() { return ""; }
            @Override public Rarity getRarity() { return Rarity.COMMON; }
            @Override public Type getType() { return type; }
            @Override public CosmeticAdapter getAdapter() { return adapter; }
        };
    }

    private static class InMemoryCosmetics implements CosmeticRepository {

        private final Map<Cosmetic.Type, String> active = new EnumMap<>(Cosmetic.Type.class);
        private int writes;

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

        @Override public List<Cosmetic.Serialized> findOwned(UUID uuid) { return List.of(); }
        @Override public List<String> findOwnedNames(UUID uuid, Cosmetic.Type type) { return List.of(); }
        @Override public boolean owns(UUID uuid, Cosmetic cosmetic) { return false; }
        @Override public void addOwned(UUID uuid, Cosmetic cosmetic) { }
    }

}
