package com.example.headmobs.morph;

import com.example.headmobs.HeadMobsMod;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;

import java.util.Map;
import java.util.UUID;

/** Estado do morph no servidor + comando /morph <mob|reset>. Nao persiste entre reinicios (basico). */
@Mod.EventBusSubscriber(modid = HeadMobsMod.MOD_ID)
public final class ServerMorphs {
    private static final Map<UUID, String> MORPHS = MorphState.SERVER;

    private ServerMorphs() {}

    public static void set(ServerPlayer player, String morphId) {
        if (morphId == null || morphId.isEmpty()) {
            MORPHS.remove(player.getUUID());
            morphId = "";
        } else {
            MORPHS.put(player.getUUID(), morphId);
        }
        player.refreshDimensions(); // aplica a hitbox nova (ou volta ao normal)
        ModNetwork.CHANNEL.send(PacketDistributor.ALL.noArg(), new MorphPacket(player.getUUID(), morphId));
    }

    @SubscribeEvent
    public static void onCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("morph")
                .requires(src -> src.hasPermission(2))
                .then(Commands.literal("reset").executes(ctx -> {
                    ServerPlayer p = ctx.getSource().getPlayerOrException();
                    set(p, null);
                    ctx.getSource().sendSuccess(() -> Component.literal("Morph removido."), false);
                    return 1;
                }))
                .then(Commands.argument("mob", StringArgumentType.word())
                        .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(MorphRegistry.ids(), builder))
                        .executes(ctx -> {
                            CommandSourceStack src = ctx.getSource();
                            String id = StringArgumentType.getString(ctx, "mob");
                            if (!MorphRegistry.exists(id)) {
                                src.sendFailure(Component.literal("Mob desconhecido: " + id));
                                return 0;
                            }
                            set(src.getPlayerOrException(), id);
                            src.sendSuccess(() -> Component.literal("Voce virou " + id + "."), false);
                            return 1;
                        })));
    }

    /** Quem entra no servidor recebe os morphs de quem ja estava la. */
    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer joiner)) return;
        MORPHS.forEach((uuid, id) -> ModNetwork.CHANNEL.send(
                PacketDistributor.PLAYER.with(() -> joiner), new MorphPacket(uuid, id)));
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer p) {
            set(p, null);
        }
    }
}
