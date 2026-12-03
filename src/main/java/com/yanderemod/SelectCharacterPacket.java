package com.yanderemod;

import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

/** Paquete cliente -> servidor: "quiero a este personaje". */
public class SelectCharacterPacket {
    private final int index;

    public SelectCharacterPacket(int index) {
        this.index = index;
    }

    public static void encode(SelectCharacterPacket packet, FriendlyByteBuf buf) {
        buf.writeVarInt(packet.index);
    }

    public static SelectCharacterPacket decode(FriendlyByteBuf buf) {
        return new SelectCharacterPacket(buf.readVarInt());
    }

    public static void handle(SelectCharacterPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player != null) {
                YandereMod.summonOrChange(player, YandereCharacter.byIndex(packet.index));
            }
        });
        context.setPacketHandled(true);
    }
}
