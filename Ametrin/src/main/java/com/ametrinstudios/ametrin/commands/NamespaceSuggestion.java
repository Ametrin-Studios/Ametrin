package com.ametrinstudios.ametrin.commands;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.suggestions.SerializableCustomSuggestion;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

import java.util.concurrent.CompletableFuture;

public final class NamespaceSuggestion implements SerializableCustomSuggestion {
    private static final NamespaceSuggestion INSTANCE = new NamespaceSuggestion();
    public static final SerializableCustomSuggestion.Type<NamespaceSuggestion> TYPE =
            SerializableCustomSuggestion.singletonType(INSTANCE);

    private NamespaceSuggestion() {}

    @Override
    public SerializableCustomSuggestion.Type<NamespaceSuggestion> type() {
        return TYPE;
    }

    @Override
    public CompletableFuture<Suggestions> generate(CommandContext<? extends SuggestionContext> context, SuggestionsBuilder builder) {
        // the block registry exists on both sides, so this needs no client check
        return SuggestionContext.suggest(BuiltInRegistries.BLOCK.keySet().stream().map(Identifier::getNamespace).distinct(), builder);
    }

    public static SuggestionProvider<CommandSourceStack> provider() {
        return INSTANCE.toBrigadier();
    }
}