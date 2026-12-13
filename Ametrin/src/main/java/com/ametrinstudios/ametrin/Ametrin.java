package com.ametrinstudios.ametrin;

import com.ametrinstudios.ametrin.data.provider.AmBlockTagsProvider;
import com.ametrinstudios.ametrin.data.provider.AmItemTagsProvider;
import com.ametrinstudios.ametrin.data.provider.AmLanguageProvider;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import org.jetbrains.annotations.ApiStatus;

@Mod(Ametrin.MOD_ID)
public final class Ametrin {
    @ApiStatus.Internal
    public static final String MOD_ID = "ametrin";

    public Ametrin(IEventBus modBus) {
        modBus.addListener(Ametrin::gatherData);
    }

    public static void gatherData(GatherDataEvent.Client event) {
        event.createProvider(AmBlockTagsProvider::new);
        event.createProvider(AmItemTagsProvider::new);
        event.createProvider(AmLanguageProvider::new);
    }

    @ApiStatus.Internal
    public static Identifier locate(String key) {
        return Identifier.fromNamespaceAndPath(MOD_ID, key);
    }
}