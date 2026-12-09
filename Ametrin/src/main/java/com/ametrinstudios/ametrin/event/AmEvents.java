package com.ametrinstudios.ametrin.event;

import com.ametrinstudios.ametrin.Ametrin;
import com.ametrinstudios.ametrin.commands.NamespaceSuggestion;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.RegisterEvent;

@SuppressWarnings("unused")
@EventBusSubscriber
public final class AmEvents {

    @SubscribeEvent
    public static void registerSuggestionTypes(RegisterEvent event) {
        event.register(Registries.COMMAND_SUGGESTION_TYPE, helper -> helper.register(
                Identifier.fromNamespaceAndPath(Ametrin.MOD_ID, "namespaces"), NamespaceSuggestion.TYPE));
    }
}
