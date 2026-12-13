package com.ametrinstudios.ametrin.commands;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

import java.util.concurrent.CompletableFuture;

public final class NamespaceSuggestion {
    private NamespaceSuggestion() {}

    public static SuggestionProvider<CommandSourceStack> provider() {
        return NamespaceSuggestion::suggest;
    }

    private static CompletableFuture<Suggestions> suggest(CommandContext<CommandSourceStack> context, SuggestionsBuilder builder) {
        // the block registry exists on both sides, so this needs no client check
        return SharedSuggestionProvider.suggest(
                BuiltInRegistries.BLOCK.keySet().stream().map(Identifier::getNamespace).distinct(),
                builder
        );
    }
}