package com.ametrinstudios.ametrin.world.inventory.slot;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.IndexModifier;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ResourceHandlerSlot;

public class LockedSlot extends ResourceHandlerSlot {
    public LockedSlot(ResourceHandler<ItemResource> handler, IndexModifier<ItemResource> slotModifier, int handlerSlot, int xPosition, int yPosition, Section section) {
        super(handler, slotModifier, handlerSlot, xPosition, yPosition, section);
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        return false;
    }
}