package com.pyding.trove.old;

import com.pyding.trove.ChestType;
import com.pyding.trove.mc.Component;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.BossInfo;
import net.minecraft.world.BossInfoServer;

import java.util.List;

public final class Bar {
    private final BossInfoServer bar;

    public Bar(ChestType type) {
        bar = new BossInfoServer(new TextComponentString(""), switch (type) {
            case DESERT, TYCOON -> BossInfo.Color.YELLOW;
            case WATER -> BossInfo.Color.BLUE;
            case MAGIC -> BossInfo.Color.PURPLE;
            case CASINO, WEAPON -> BossInfo.Color.RED;
        }, BossInfo.Overlay.PROGRESS);
    }

    public void update(Component title, float progress, List<EntityPlayerMP> near) {
        bar.setName(V.text(title));
        bar.setPercent(progress);
        for (EntityPlayerMP player : List.copyOf(bar.getPlayers())) if (!near.contains(player)) bar.removePlayer(player);
        near.forEach(bar::addPlayer);
    }

    public void stop() {
        for (EntityPlayerMP player : List.copyOf(bar.getPlayers())) bar.removePlayer(player);
    }
}
