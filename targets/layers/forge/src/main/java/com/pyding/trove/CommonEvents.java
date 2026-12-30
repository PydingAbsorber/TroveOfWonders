package com.pyding.trove;

import com.pyding.trove.block.TroveChestBlockEntity;
import com.pyding.trove.guard.GuardianEncounter;
import com.pyding.trove.guard.GuardianList;
import com.pyding.trove.loot.LootManager;
import com.pyding.trove.network.SyncLootPayload;
import net.minecraft.commands.Commands;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.OnDatapackSyncEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.living.LivingConversionEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.village.VillagerTradesEvent;
import net.minecraftforge.event.village.WandererTradesEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public final class CommonEvents {
    static void register() {
        MinecraftForge.EVENT_BUS.register(CommonEvents.class);
    }

    private static void reload(MinecraftServer server) {
        LootManager.load(server.registryAccess());
        GuardianList.load();
    }

    private static SyncLootPayload syncPayload() {
        return new SyncLootPayload(LootManager.all(), TroveConfig.BULK_MULTIPLIER.get());
    }

    private static void syncAll(MinecraftServer server) {
        server.getPlayerList().getPlayers().forEach(player -> Platform.send(player, syncPayload()));
    }

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        reload(event.getServer());
    }

    @SubscribeEvent
    public static void onDatapackSync(OnDatapackSyncEvent event) {
        if (event.getPlayer() != null) {
            Platform.send(event.getPlayer(), syncPayload());
            return;
        }
        reload(event.getPlayerList().getServer());
        syncAll(event.getPlayerList().getServer());
    }

    @SubscribeEvent
    public static void onCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("trove").requires(s -> s.hasPermission(2)).then(Commands.literal("reload").executes(context -> {
            reload(context.getSource().getServer());
            syncAll(context.getSource().getServer());
            context.getSource().sendSuccess(() -> Component.translatable("message.trove_of_wonders.reloaded"), true);
            return 1;
        })));
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        if (event.getOriginal() instanceof ServerPlayer from && event.getEntity() instanceof ServerPlayer to) Platform.copy(from, to);
    }

    @Nullable
    private static GuardianEncounter encounterOf(LivingEntity entity) {
        if (entity.level().isClientSide || !entity.getPersistentData().contains(GuardianEncounter.GUARD_TAG)) return null;
        return java.util.Optional.of(NbtUtils.readBlockPos(entity.getPersistentData().getCompound(GuardianEncounter.GUARD_TAG)))
                .filter(pos -> entity.level().isLoaded(pos))
                .map(pos -> entity.level().getBlockEntity(pos) instanceof TroveChestBlockEntity be ? be.guardians() : null).orElse(null);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDeath(LivingDeathEvent event) {
        GuardianEncounter encounter = encounterOf(event.getEntity());
        if (encounter != null) encounter.onGuardianDeath(event.getEntity());
    }

    @SubscribeEvent
    public static void onConversion(LivingConversionEvent.Post event) {
        GuardianEncounter encounter = encounterOf(event.getEntity());
        if (encounter != null) encounter.onGuardianConverted(event.getEntity(), event.getOutcome());
    }

    @SubscribeEvent
    public static void onVillagerTrades(VillagerTradesEvent event) {
        if (event.getType() == VillagerProfession.CLERIC) sell(event.getTrades().get(5), ChestType.MAGIC, 56);
        if (event.getType() == VillagerProfession.FISHERMAN) sell(event.getTrades().get(5), ChestType.WATER, 48);
        if (event.getType() == VillagerProfession.CARTOGRAPHER) sell(event.getTrades().get(5), ChestType.DESERT, 48);
        if (event.getType() == VillagerProfession.WEAPONSMITH) sell(event.getTrades().get(5), ChestType.WEAPON, 48);
    }

    @SubscribeEvent
    public static void onWandererTrades(WandererTradesEvent event) {
        sell(event.getRareTrades(), ChestType.TYCOON, 40);
    }

    private static void sell(List<VillagerTrades.ItemListing> trades, ChestType type, int emeralds) {
        trades.add((trader, random) -> TroveConfig.KEYS_OBTAINABLE.get() && TroveConfig.KEY_TRADES.get()
                ? new MerchantOffer(new ItemStack(Items.EMERALD, emeralds), ModRegistry.key(type), 1, 30, 0.05F) : null);
    }

    private CommonEvents() {}
}
