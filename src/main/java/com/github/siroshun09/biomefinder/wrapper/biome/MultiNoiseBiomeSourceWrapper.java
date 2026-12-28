package com.github.siroshun09.biomefinder.wrapper.biome;

import com.github.siroshun09.biomefinder.wrapper.registry.RegistryAccessor;
import net.kyori.adventure.key.Key;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import net.minecraft.world.level.biome.MultiNoiseBiomeSourceParameterList;
import net.minecraft.world.level.biome.MultiNoiseBiomeSourceParameterLists;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.RandomState;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.util.Objects;
import java.util.stream.Stream;

@NullMarked
public record MultiNoiseBiomeSourceWrapper(MultiNoiseBiomeSource biomeSource, RandomState randomState) implements BiomeSource {

    public static MultiNoiseBiomeSourceWrapper overworld(long seed) {
        return create(MultiNoiseBiomeSourceParameterLists.OVERWORLD, NoiseGeneratorSettings.OVERWORLD, seed);
    }

    public static MultiNoiseBiomeSourceWrapper largeBiomes(long seed) {
        return create(MultiNoiseBiomeSourceParameterLists.OVERWORLD, NoiseGeneratorSettings.LARGE_BIOMES, seed);
    }

    public static MultiNoiseBiomeSourceWrapper nether(long seed) {
        return create(MultiNoiseBiomeSourceParameterLists.NETHER, NoiseGeneratorSettings.NETHER, seed);
    }

    private static MultiNoiseBiomeSourceWrapper create(ResourceKey<MultiNoiseBiomeSourceParameterList> parameterListKey, ResourceKey<NoiseGeneratorSettings> noiseGeneratorSettingsKey, long seed) {
        var registry = RegistryAccessor.registry();
        var biomeSource = MultiNoiseBiomeSource.createFromPreset(
            registry.lookupOrThrow(Registries.MULTI_NOISE_BIOME_SOURCE_PARAMETER_LIST).getOrThrow(parameterListKey)
        );
        var noiseGeneratorSettings = registry.lookupOrThrow(Registries.NOISE_SETTINGS).getOrThrow(noiseGeneratorSettingsKey);
        var noiseSettings = noiseGeneratorSettings.value().noiseSettings();
        return new MultiNoiseBiomeSourceWrapper(
            biomeSource,
            RandomState.createForGenerator(
                registry.lookupOrThrow(Registries.NOISE),
                seed,
                new NoiseBasedChunkGenerator(biomeSource, noiseGeneratorSettings),
                LevelHeightAccessor.create(noiseSettings.minY(), noiseSettings.height())
            )
        );
    }

    @Override
    public @Nullable Key getBiome(int x, int y, int z) {
        var biome = this.biomeSource.createUncachedResolver(this.randomState)
            .getNoiseBiome(QuartPos.fromBlock(x), QuartPos.fromBlock(y), QuartPos.fromBlock(z));
        return BiomeToKey.convert(biome.value());
    }

    @Override
    public Stream<Key> getPossibleBiomes() {
        return this.biomeSource.possibleBiomes().stream().map(Holder::value).map(BiomeToKey::convert).filter(Objects::nonNull);
    }
}
