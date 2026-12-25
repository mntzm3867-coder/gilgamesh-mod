package com.example.gilgamesh;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

public class Hud implements ModInitializer {

	public static final String MOD_ID = "gilgamesh";

	public record StatsPayload(int mana, int thirst, int counter, int stamina, int heat) implements CustomPacketPayload {
		public static final CustomPacketPayload.Type<StatsPayload> TYPE =
			new CustomPacketPayload.Type<>(Hud.id("stats"));
		public static final StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, StatsPayload> CODEC =
			StreamCodec.composite(ByteBufCodecs.VAR_INT, StatsPayload::mana,
				ByteBufCodecs.VAR_INT, StatsPayload::thirst,
				ByteBufCodecs.VAR_INT, StatsPayload::counter,
				ByteBufCodecs.VAR_INT, StatsPayload::stamina,
				ByteBufCodecs.VAR_INT, StatsPayload::heat, StatsPayload::new);

		@Override
	public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
	}

	public static final Map<UUID, int[]> STATS = new HashMap<>();

	public static boolean tryConsumeMana(net.minecraft.world.entity.player.Player p, int amt) {
		int[] s = STATS.computeIfAbsent(p.getUUID(), u -> new int[] { 50, 100, 0, 100, 30 });
		if (s[0] < amt) return false;
		s[0] -= amt;
		return true;
	}
	private static final int MANA_RATE = 40;
	private static final int THIRST_RATE = 240;

	@Override
	public void onInitialize() {
		PayloadTypeRegistry.playS2C().register(StatsPayload.TYPE, StatsPayload.CODEC);

      /* [v16b] شرب من المصادر: يد فارغة + ماء = استرجاع عطش (UseBlockCallback حزمة fabric الرسمية) */
      UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
        if (hand == net.minecraft.world.InteractionHand.MAIN_HAND && player.getMainHandItem().isEmpty()) {
          BlockPos pos = hit.getBlockPos();
          if (world.getBlockState(pos).is(net.minecraft.world.level.block.Blocks.WATER)) {
            int[] s = STATS.computeIfAbsent(player.getUUID(), u -> new int[] { 50, 100, 0, 100, 30 });
            if (s[1] < 100) {
              s[1] = Math.min(100, s[1] + 30);
              world.playSound(null, pos, net.minecraft.sounds.SoundEvents.GENERIC_DRINK, net.minecraft.sounds.SoundSource.PLAYERS, 0.8F, 1.0F);
              player.sendSystemMessage(net.minecraft.network.chat.Component.literal("شربت من المصدر — عطشك تحسن"));
            }
          }
        }
        return net.minecraft.world.InteractionResultHolder.pass(stack);
      });

		ServerTickEvents.END_SERVER_TICK.register(server -> {
			for (ServerPlayer player : server.getPlayerList().getPlayers()) {
				int[] s = STATS.computeIfAbsent(player.getUUID(), u -> new int[] { 50, 100, 0, 100, 30 });
				if (player.tickCount % MANA_RATE == 0 && s[0] < 100) s[0]++;
				if (player.tickCount % THIRST_RATE == 0 && s[1] > 0) s[1]--;
				if (s[1] <= 0 && player.tickCount % 60 == 0 && player.getHealth() > 2.0F) {
					player.setHealth(player.getHealth() - 1.0F);
					player.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.CONFUSION, 160, 0));
				}
				if (player.tickCount % 30 == 0 && s[3] < 100) s[3]++;
				if (player.tickCount % 20 == 0) {
					if (player.isOnFire()) s[4] = Math.min(100, s[4] + 5);
					else if (player.tickCount % 100 == 0 && s[4] > 0) s[4]--;
					ServerPlayNetworking.send(player, new StatsPayload(s[0], s[1], s[2], s[3], s[4]));
				}
			}
		});

		ServerLivingEntityEvents.AFTER_DEATH.register((LivingEntity entity, net.minecraft.world.damagesource.DamageSource source) -> {
			if (source.getEntity() instanceof ServerPlayer player) {
				int[] s = STATS.computeIfAbsent(player.getUUID(), u -> new int[] { 50, 100, 0, 100, 30 });
				s[2]++;
			}
		});
	}

	public static void setMana(ServerPlayer player, int value) {
		int[] s = STATS.computeIfAbsent(player.getUUID(), u -> new int[] { 50, 100, 0, 100, 30 });
		s[0] = Math.max(0, Math.min(100, value));
		ServerPlayNetworking.send(player, new StatsPayload(s[0], s[1], s[2], s[3], s[4]));
	}

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}
}
