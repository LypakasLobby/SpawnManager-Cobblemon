package com.lypaka.spawnmanager.Abilities;

import com.cobblemon.mod.common.Cobblemon;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.lypaka.spawnmanager.Abilities.Implementations.*;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class ExternalAbilityHandler {

    private static final Map<String, ExternalAbility> abilities = new HashMap<>();

    private static final ExternalAbility DEFAULT = new ExternalAbility() {};

    public static void init () {

        register("arenatrap", new ArenaTrap());
        register("compoundeyes", new CompoundEyes());
        register("cutecharm", new CuteCharm());
        register("flashfire", new FlashFire());
        register("harvest", new Harvest());
        register("hustle", new Hustle());
        register("illuminate", new Illuminate());
        register("infiltrator", new Infiltrator());
        register("intimidate", new Intimidate());
        register("keeneye", new KeenEye());
        register("lightningrod", new LightningRod());
        register("magnetpull", new MagnetPull());
        register("noguard", new NoGuard());
        register("pressure", new Pressure());
        register("quickfeet", new QuickFeet());
        register("static", new Static());
        register("stench", new Stench());
        register("stickyhold", new StickyHold());
        register("stormdrain", new StormDrain());
        register("suctioncups", new SuctionCups());
        register("superluck", new SuperLuck());
        register("synchronize", new Synchronize());
        register("vitalspirit", new VitalSpirit());
        register("whitesmoke", new WhiteSmoke());
        register("sandveil", new SandVeil());
        register("snowcloak", new SnowCloak());

    }

    public static void register (String name, ExternalAbility ability) {

        abilities.put(normalize(name), ability);

    }

    public static Pokemon getLeadPokemon (ServerPlayerEntity player) {

        return Cobblemon.INSTANCE.getStorage().getParty(player).get(0);

    }

    public static ExternalAbility getAbility (Pokemon pokemon) {

        if (pokemon == null) return DEFAULT;
        String name = normalize(pokemon.getAbility().getName());
        return abilities.getOrDefault(name, DEFAULT);

    }

    private static String normalize (String name) {

        return name.toLowerCase(Locale.ROOT)
                .replace(" ", "")
                .replace("_", "")
                .replace("-", "");

    }

}
