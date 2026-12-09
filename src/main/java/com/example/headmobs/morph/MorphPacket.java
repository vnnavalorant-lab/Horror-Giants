package com.example.headmobs.morph;

import com.example.headmobs.client.ClientMorphs;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Supplier;

/** Servidor -> clientes: "este jogador esta transformado em X" (morph vazio = sem morph). */
public record MorphPacket(UUID player, String morph) {

    public static void encode(MorphPacket p, FriendlyByteBuf buf) {
        buf.writeUUID(p.player);
        buf.writeUtf(p.morph);
    }

    public static MorphPacket decode(FriendlyByteBuf buf) {
        return new MorphPacket(buf.readUUID(), buf.readUtf());
    }

    public static void handle(MorphPacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientMorphs.set(p.player, p.morph)));
        ctx.get().setPacketHandled(true);
    }
}
