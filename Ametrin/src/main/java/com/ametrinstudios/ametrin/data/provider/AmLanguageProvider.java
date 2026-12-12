package com.ametrinstudios.ametrin.data.provider;

import com.ametrinstudios.ametrin.registry.AmetrinTags;
import net.minecraft.data.PackOutput;

public final class AmLanguageProvider extends ExtendedLanguageProvider{
    public AmLanguageProvider(PackOutput output) {
        super(output, "en_us");
    }

    @Override
    protected void addTranslations() {
        add(AmetrinTags.BlockItems.WOODEN_WALLS, "Wooden Walls");
    }
}
