package com.example.headmobs.client;

import com.example.headmobs.HeadMobsMod;
import com.example.headmobs.morph.MorphRegistry;
import com.example.headmobs.morph.MorphState;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Lado cliente do morph: guarda quem esta transformado em que e, na hora de desenhar o jogador,
 * troca o modelo dele por uma "entidade fantasma" do mob (nunca adicionada ao mundo), que copia
 * posicao/rotacao do jogador. O GeckoLib cuida das animacoes (idle/walk).
 */
@Mod.EventBusSubscriber(modid = HeadMobsMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class ClientMorphs {
    private static final Map<UUID, String> MORPHS = MorphState.CLIENT;
    private static final Map<UUID, Mob> DUMMIES = new HashMap<>();

    private ClientMorphs() {}

    public static void set(UUID player, String morphId) {
        DUMMIES.remove(player);
        if (morphId == null || morphId.isEmpty()) {
            MORPHS.remove(player);
        } else {
            MORPHS.put(player, morphId);
        }
        refreshSize(player);
    }

    private static void refreshSize(UUID uuid) {
        if (Minecraft.getInstance().level == null) return;
        Player p = Minecraft.getInstance().level.getPlayerByUUID(uuid);
        if (p != null) p.refreshDimensions();
    }

    private static Mob getDummy(Player player) {
        String id = MORPHS.get(player.getUUID());
        if (id == null) return null;

        Mob dummy = DUMMIES.get(player.getUUID());
        if (dummy != null && dummy.level() == player.level()) return dummy;

        EntityType<? extends Mob> type = MorphRegistry.get(id);
        if (type == null) return null;
        dummy = type.create(player.level());
        if (dummy != null) DUMMIES.put(player.getUUID(), dummy);
        return dummy;
    }

    /** Mantem a animacao de andar do fantasma igual a do jogador (o GeckoLib usa isso p/ "walk"). */
    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || Minecraft.getInstance().level == null) return;
        for (UUID uuid : MORPHS.keySet()) {
            Player player = Minecraft.getInstance().level.getPlayerByUUID(uuid);
            if (player == null) continue;
            Mob dummy = getDummy(player);
            if (dummy == null) continue;
            dummy.walkAnimation.update(player.walkAnimation.speed(), 1.0F);
            // O GeckoLib pode decidir walk/idle pelo deslocamento da entidade (isMoving): copia o movimento
            // real do jogador (posicao atual - posicao do tick anterior; funciona tambem p/ jogadores remotos).
            dummy.setDeltaMovement(player.getX() - player.xo, player.getY() - player.yo, player.getZ() - player.zo);
            dummy.setOnGround(player.onGround());
            // jogador pode ter aparecido depois do pacote (ex.: acabou de entrar na area): aplica a hitbox
            if (player.getBbWidth() != dummy.getType().getDimensions().width) player.refreshDimensions();
        }
    }

    @SubscribeEvent
    public static void onRenderPlayer(RenderPlayerEvent.Pre event) {
        Player player = event.getEntity();
        Mob dummy = getDummy(player);
        if (dummy == null) return;

        float partial = event.getPartialTick();

        dummy.setPos(player.getX(), player.getY(), player.getZ());
        dummy.xo = player.xo;
        dummy.yo = player.yo;
        dummy.zo = player.zo;
        dummy.xOld = player.xOld;
        dummy.yOld = player.yOld;
        dummy.zOld = player.zOld;
        dummy.setYRot(player.getYRot());
        dummy.yRotO = player.yRotO;
        dummy.setXRot(player.getXRot());
        dummy.xRotO = player.xRotO;
        dummy.yBodyRot = player.yBodyRot;
        dummy.yBodyRotO = player.yBodyRotO;
        dummy.yHeadRot = player.yHeadRot;
        dummy.yHeadRotO = player.yHeadRotO;
        dummy.tickCount = player.tickCount;
        dummy.hurtTime = player.hurtTime;
        dummy.deathTime = player.deathTime;

        event.setCanceled(true); // nao desenha o jogador normal

        Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(dummy).render(
                dummy, Mth.lerp(partial, player.yRotO, player.getYRot()), partial,
                event.getPoseStack(), event.getMultiBufferSource(), event.getPackedLight());
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        MORPHS.clear();
        DUMMIES.clear();
    }
}
