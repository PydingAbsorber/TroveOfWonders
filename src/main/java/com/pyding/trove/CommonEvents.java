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
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.BasicItemListing;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingConversionEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;
import net.neoforged.neoforge.event.village.WandererTradesEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.List;

@EventBusSubscriber(modid = TroveOfWonders.MODID)
public final class CommonEvents {
    private static void reload(MinecraftServer server) {
        LootManager.load(server.registryAccess());
        GuardianList.load();
    }

    private static SyncLootPayload syncPayload() {
        return new SyncLootPayload(LootManager.all(), TroveConfig.BULK_MULTIPLIER.get());
    }

    @SubscribeEvent
    static void onServerStarted(ServerStartedEvent event) {
        reload(event.getServer());
    }

    @SubscribeEvent
    static void onDatapackSync(OnDatapackSyncEvent event) {
        if (event.getPlayer() == null) reload(event.getPlayerList().getServer());
        event.getRelevantPlayers().forEach(player -> PacketDistributor.sendToPlayer(player, syncPayload()));
    }

    @SubscribeEvent
    static void onCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("trove").requires(s -> s.hasPermission(2)).then(Commands.literal("reload").executes(context -> {
            reload(context.getSource().getServer());
            PacketDistributor.sendToAllPlayers(syncPayload());
            context.getSource().sendSuccess(() -> Component.translatable("message.trove_of_wonders.reloaded"), true);
            return 1;
        })));
    }

    @Nullable
    private static GuardianEncounter encounterOf(LivingEntity entity) {
        if (entity.level().isClientSide || !entity.getPersistentData().contains(GuardianEncounter.GUARD_TAG)) return null;
        return NbtUtils.readBlockPos(entity.getPersistentData(), GuardianEncounter.GUARD_TAG)
                .filter(pos -> entity.level().isLoaded(pos))
                .map(pos -> entity.level().getBlockEntity(pos) instanceof TroveChestBlockEntity be ? be.guardians() : null).orElse(null);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    static void onDeath(LivingDeathEvent event) {
        GuardianEncounter encounter = encounterOf(event.getEntity());
        if (encounter != null) encounter.onGuardianDeath(event.getEntity());
    }

    @SubscribeEvent
    static void onConversion(LivingConversionEvent.Post event) {
        GuardianEncounter encounter = encounterOf(event.getEntity());
        if (encounter != null) encounter.onGuardianConverted(event.getEntity(), event.getOutcome());
    }

    @SubscribeEvent
    static void onVillagerTrades(VillagerTradesEvent event) {
        if (event.getType() == VillagerProfession.CLERIC) sell(event.getTrades().get(5), ChestType.MAGIC, 56);
        if (event.getType() == VillagerProfession.FISHERMAN) sell(event.getTrades().get(5), ChestType.WATER, 48);
        if (event.getType() == VillagerProfession.CARTOGRAPHER) sell(event.getTrades().get(5), ChestType.DESERT, 48);
        if (event.getType() == VillagerProfession.WEAPONSMITH) sell(event.getTrades().get(5), ChestType.WEAPON, 48);
    }

    @SubscribeEvent
    static void onWandererTrades(WandererTradesEvent event) {
        sell(event.getRareTrades(), ChestType.TYCOON, 40);
    }

    private static void sell(List<VillagerTrades.ItemListing> trades, ChestType type, int emeralds) {
        VillagerTrades.ItemListing offer = new BasicItemListing(new net.minecraft.world.item.ItemStack(Items.EMERALD, emeralds), ModRegistry.key(type), 1, 30, 0.05F);
        trades.add((trader, random) -> TroveConfig.KEYS_OBTAINABLE.get() && TroveConfig.KEY_TRADES.get() ? offer.getOffer(trader, random) : null);
    }

    private CommonEvents() {}
}
