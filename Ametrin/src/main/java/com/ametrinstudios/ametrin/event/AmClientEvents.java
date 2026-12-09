package com.ametrinstudios.ametrin.event;

import com.ametrinstudios.ametrin.commands.NamespaceSuggestion;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;

import java.util.stream.Collectors;

@EventBusSubscriber(value = Dist.CLIENT)
public final class AmClientEvents {
    @SubscribeEvent
    public static void register(RegisterClientCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("ametrin")
                        .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
                        .then(Commands.literal("audit-tabs")
                                .then(Commands.argument("namespace", StringArgumentType.word())
                                        .suggests(NamespaceSuggestion.provider())
                                        .executes(ctx -> run(ctx.getSource(), StringArgumentType.getString(ctx, "namespace")))
                                )
                        )
        );
    }

    private static int run(CommandSourceStack source, String namespace) {
        var player = Minecraft.getInstance().player;
        if (player == null) return 0;

        var blocks = BuiltInRegistries.BLOCK.stream()
                .filter(block -> BuiltInRegistries.BLOCK.getKey(block).getNamespace().equals(namespace))
                .toList();

        if (blocks.isEmpty()) {
            source.sendFailure(Component.literal("No blocks registered under '" + namespace + "'"));
            return 0;
        }

        CreativeModeTabs.tryRebuildTabContents(player.connection.enabledFeatures(), true, player.level().registryAccess());

        var inTabs = BuiltInRegistries.CREATIVE_MODE_TAB.stream()
                .filter(tab -> tab.getType() == CreativeModeTab.Type.CATEGORY)
                .flatMap(tab -> tab.getDisplayItems().stream())
                .map(ItemStack::getItem)
                .collect(Collectors.toSet());

        var missing = blocks.stream()
                .map(Block::asItem)
                .filter(item -> item != Items.AIR && !inTabs.contains(item))
                .map(item -> BuiltInRegistries.ITEM.getKey(item).toString())
                .sorted()
                .toList();

        if (missing.isEmpty()) {
            source.sendSuccess(() -> Component.literal("All " + namespace + " blocks are in a creative tab").withStyle(ChatFormatting.GREEN), false);
        } else {
            source.sendSuccess(() -> Component.literal(missing.size() + " " + namespace + " block(s) not in any creative tab:").withStyle(ChatFormatting.YELLOW), false);
            missing.forEach(id -> source.sendSuccess(() -> Component.literal("  " + id), false));
            // LOGGER.info("Blocks not in any creative tab ({}):\n{}", namespace, String.join("\n", missing));
        }
        return missing.size();
    }
}
