package com.ametrinstudios.ametrin.data.family;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import net.minecraft.data.BlockFamily;
import org.apache.commons.lang3.function.TriConsumer;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Stream;

public record BlockVariantSet<T>(T baseBlock, Map<BlockFamily.Variant, T> variants) {

    public static final List<BlockFamily.Variant> CREATIVE_TAB_ORDER = List.of(
            BlockFamily.Variant.STAIRS,
            BlockFamily.Variant.SLAB,
            BlockFamily.Variant.WALL,
            BlockFamily.Variant.FENCE,
            BlockFamily.Variant.FENCE_GATE,
            BlockFamily.Variant.DOOR,
            BlockFamily.Variant.TRAPDOOR,
            BlockFamily.Variant.PRESSURE_PLATE,
            BlockFamily.Variant.BUTTON
    );

    public BlockVariantSet {
        variants = Maps.immutableEnumMap(variants);
    }

    public Stream<T> stream() {
        return Stream.concat(Stream.of(baseBlock), variants.values().stream());
    }

    public void forEach(Consumer<T> consumer) {
        stream().forEach(consumer);
    }

    public T pick(BlockFamily.Variant variant) {
        return pickOrEmpty(variant).orElseThrow();
    }

    public Optional<T> pickOrEmpty(BlockFamily.Variant variant) {
        return Optional.ofNullable(variants.get(variant));
    }

    public <U> BlockVariantSet<U> map(Function<T, U> mapper) {
        var base = mapper.apply(baseBlock());
        var builder = ImmutableMap.<BlockFamily.Variant, U>builder();
        for (var entry : variants.entrySet()) {
            builder.put(entry.getKey(), mapper.apply(entry.getValue()));
        }
        return new BlockVariantSet<>(base, builder.build());
    }

    public static <T, U> void zipCommonApply(BlockVariantSet<T> first, BlockVariantSet<U> second, BiConsumer<T, U> consumer) {
        consumer.accept(first.baseBlock(), second.baseBlock());
        for (var key : Sets.intersection(first.variants.keySet(), second.variants.keySet())) {
            consumer.accept(first.variants.get(key), second.variants.get(key));
        }
    }

    public static <T, U> void zipCommonVariantsApply(BlockVariantSet<T> first, BlockVariantSet<U> second, TriConsumer<BlockFamily.Variant, T, U> consumer) {
        for (var key : Sets.intersection(first.variants.keySet(), second.variants.keySet())) {
            consumer.accept(key, first.variants.get(key), second.variants.get(key));
        }
    }

    public static <T, U, R> BlockVariantSet<R> zipCommonMap(BlockVariantSet<T> first, BlockVariantSet<U> second, BiFunction<T, U, R> operation) {
        var base = operation.apply(first.baseBlock(), second.baseBlock());
        var builder = ImmutableMap.<BlockFamily.Variant, R>builder();
        for (var key : Sets.intersection(first.variants.keySet(), second.variants.keySet())) {
            builder.put(key, operation.apply(first.variants.get(key), second.variants.get(key)));
        }
        return new BlockVariantSet<>(base, builder.build());
    }
}
