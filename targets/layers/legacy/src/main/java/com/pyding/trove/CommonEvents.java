package com.pyding.trove;

import com.pyding.trove.block.TroveChestBlockEntity;
import com.pyding.trove.guard.GuardianEncounter;
import com.pyding.trove.guard.GuardianList;
import com.pyding.trove.loot.KeyDrops;
import com.pyding.trove.loot.LootManager;
import com.pyding.trove.mc.BlockPos;
import com.pyding.trove.network.SyncLootPayload;
import com.pyding.trove.old.V;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerLoggedInEvent;

public final class CommonEvents {
    static void register() {
        CommonEvents events = new CommonEvents();
        MinecraftForge.EVENT_BUS.register(events);
        if (FMLCommonHandler.instance().bus() != MinecraftForge.EVENT_BUS) FMLCommonHandler.instance().bus().register(events);
    }

    public static void reload() {
        LootManager.load(null);
        GuardianList.load();
    }

    private static SyncLootPayload payload() {
        return new SyncLootPayload(LootManager.all(), TroveConfig.BULK_MULTIPLIER.get());
    }

    public static void syncAll() {
        V.players().forEach(player -> Platform.send(player, payload()));
    }

    @SubscribeEvent
    public void onLogin(PlayerLoggedInEvent event) {
        if (event.player instanceof EntityPlayerMP player) Platform.send(player, payload());
    }

    @SubscribeEvent
    public void onClone(PlayerEvent.Clone event) {
        Platform.copy(event.getOriginal(), event.getEntityPlayer());
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onDeath(LivingDeathEvent event) {
        EntityLivingBase entity = event.getEntityLiving();
        World world = V.world(entity);
        if (world.isRemote || !Platform.data(entity).contains(GuardianEncounter.GUARD_TAG)) return;
        BlockPos pos = BlockPos.of(Platform.data(entity).getLong(GuardianEncounter.GUARD_TAG));
        if (V.loaded(world, pos) && V.tile(world, pos) instanceof TroveChestBlockEntity chest) chest.guardians().onGuardianDeath(entity);
    }

    @SubscribeEvent
    public void onDrops(LivingDropsEvent event) {
        EntityLivingBase entity = event.getEntityLiving();
        KeyDrops.fromMob(V.entityId(entity), entity.getRNG()).ifPresent(type -> event.getDrops().add(V.itemEntity(V.world(entity), entity.posX, entity.posY, entity.posZ, ModRegistry.key(type))));
    }

    private CommonEvents() {}
}
