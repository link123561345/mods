package dev.holyalt.pocketsun.mars;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

/** Свои причины смерти со своими сообщениями. */
public final class MarsDamage {
    public static final ResourceKey<DamageType> NO_AIR = key("no_air");
    public static final ResourceKey<DamageType> STAR = key("star");
    /** Осколок над раной Земли: от него не спасает и лучший скафандр. */
    public static final ResourceKey<DamageType> SHARD = key("shard");
    public static final ResourceKey<DamageType> METEOR = key("meteor");
    public static final ResourceKey<DamageType> STATIC = key("static");
    public static final ResourceKey<DamageType> RADIATION = key("radiation");
    public static final ResourceKey<DamageType> VENUS = key("venus"), CRUSH = key("crush"), COLD = key("cold");

    private static ResourceKey<DamageType> key(String name) {
        return ResourceKey.create(Registries.DAMAGE_TYPE, Mars.id(name));
    }

    public static DamageSource of(Level level, ResourceKey<DamageType> key, Entity cause) {
        return new DamageSource(level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(key), cause);
    }
}
