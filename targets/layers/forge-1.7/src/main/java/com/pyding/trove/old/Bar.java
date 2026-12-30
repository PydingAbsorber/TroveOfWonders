package com.pyding.trove.old;

import com.pyding.trove.ChestType;
import com.pyding.trove.Platform;
import com.pyding.trove.mc.Component;
import com.pyding.trove.network.HudPayload;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.IChatComponent;

import java.util.ArrayList;
import java.util.List;

public final class Bar {
    private static final int REPEAT = 10;
    private List<EntityPlayerMP> shown = new ArrayList<>();
    private HudPayload last;
    private int age;

    public Bar(ChestType type) {}

    public void update(Component title, float progress, List<EntityPlayerMP> near) {
        HudPayload payload = new HudPayload(IChatComponent.Serializer.func_150696_a(V.text(title)), progress);
        boolean all = age++ % REPEAT == 0 || !payload.equals(last);
        last = payload;
        for (EntityPlayerMP player : near) if (all || !shown.contains(player)) Platform.send(player, payload);
        for (EntityPlayerMP player : shown) if (!near.contains(player)) hide(player);
        shown = new ArrayList<>(near);
    }

    private static void hide(EntityPlayerMP player) {
        Platform.send(player, new HudPayload("", -1));
    }

    public void stop() {
        shown.forEach(Bar::hide);
        shown = new ArrayList<>();
    }
}
