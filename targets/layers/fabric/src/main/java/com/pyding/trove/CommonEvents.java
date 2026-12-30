package com.pyding.trove;

import com.pyding.trove.block.TroveChestBlockEntity;
import com.pyding.trove.guard.GuardianEncounter;
import com.pyding.trove.guard.GuardianList;
import com.pyding.trove.loot.LootManager;
import com.pyding.trove.network.SyncLootPayload;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.object.builder.v1.trade.TradeOfferHelper;
import net.minecraft.commands.Commands;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public final class CommonEvents {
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

    static void register() {
        ServerLifecycleEvents.SERVER_STARTED.register(CommonEvents::reload);
        ServerLifecycleEvents.END_DATA_PACK_RELOAD.register((server, resources, success) -> {
            reload(server);
            syncAll(server);
        });
        ServerLifecycleEvents.SYNC_DATA_PACK_CONTENTS.register((player, joined) -> {
            if (joined) Platform.send(player, syncPayload());
        });
        CommandRegistrationCallback.EVENT.register((dispatcher, access, environment) ->
                dispatcher.register(Commands.literal("trove").requires(s -> s.hasPermission(2)).then(Commands.literal("reload").executes(context -> {
                    reload(context.getSource().getServer());
                    syncAll(context.getSource().getServer());
                    context.getSource().sendSuccess(() -> Component.translatable("message.trove_of_wonders.reloaded"), true);
                    return 1;
                }))));
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            GuardianEncounter encounter = encounterOf(entity);
            if (encounter != null) encounter.onGuardianDeath(entity);
        });
        ServerLivingEntityEvents.MOB_CONVERSION.register((previous, converted, keepEquipment) -> {
            GuardianEncounter encounter = encounterOf(previous);
            if (encounter != null) encounter.onGuardianConverted(previous, converted);
        });
        TradeOfferHelper.registerVillagerOffers(VillagerProfession.CLERIC, 5, trades -> sell(trades, ChestType.MAGIC, 56));
        TradeOfferHelper.registerVillagerOffers(VillagerProfession.FISHERMAN, 5, trades -> sell(trades, ChestType.WATER, 48));
        TradeOfferHelper.registerVillagerOffers(VillagerProfession.CARTOGRAPHER, 5, trades -> sell(trades, ChestType.DESERT, 48));
        TradeOfferHelper.registerVillagerOffers(VillagerProfession.WEAPONSMITH, 5, trades -> sell(trades, ChestType.WEAPON, 48));
        TradeOfferHelper.registerWanderingTraderOffers(2, trades -> sell(trades, ChestType.TYCOON, 40));
    }

    @Nullable
    private static GuardianEncounter encounterOf(LivingEntity entity) {
        if (entity.level().isClientSide || !Platform.hasData(entity) || !Platform.data(entity).contains(GuardianEncounter.GUARD_TAG)) return null;
        return NbtUtils.readBlockPos(Platform.data(entity), GuardianEncounter.GUARD_TAG)
                .filter(pos -> entity.level().isLoaded(pos))
                .map(pos -> entity.level().getBlockEntity(pos) instanceof TroveChestBlockEntity be ? be.guardians() : null).orElse(null);
    }

    private static void sell(List<VillagerTrades.ItemListing> trades, ChestType type, int emeralds) {
        trades.add((trader, random) -> TroveConfig.KEYS_OBTAINABLE.get() && TroveConfig.KEY_TRADES.get()
                ? new MerchantOffer(new ItemCost(Items.EMERALD, emeralds), ModRegistry.key(type), 1, 30, 0.05F) : null);
    }

    private CommonEvents() {}
}
