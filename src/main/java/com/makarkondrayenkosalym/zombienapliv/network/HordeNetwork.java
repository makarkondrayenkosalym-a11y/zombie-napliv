package com.makarkondrayenkosalym.zombienapliv.network;

import com.makarkondrayenkosalym.zombienapliv.ZombieNapliv;
import com.makarkondrayenkosalym.zombienapliv.data.HordeSavedData;
import com.makarkondrayenkosalym.zombienapliv.logic.CoinEconomy;
import com.makarkondrayenkosalym.zombienapliv.trade.SupplyExchange;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.function.Supplier;

public final class HordeNetwork {
    private static final String PROTOCOL = "6";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(ZombieNapliv.MOD_ID, "main"),
            () -> PROTOCOL,
            PROTOCOL::equals,
            PROTOCOL::equals
    );

    public static void register() {
        int id = 0;
        CHANNEL.registerMessage(id++, TradeRequestC2S.class, TradeRequestC2S::encode, TradeRequestC2S::decode, TradeRequestC2S::handle);
        CHANNEL.registerMessage(id++, CoinsRequestC2S.class, CoinsRequestC2S::encode, CoinsRequestC2S::decode, CoinsRequestC2S::handle);
        CHANNEL.registerMessage(id++, CoinsSyncS2C.class, CoinsSyncS2C::encode, CoinsSyncS2C::decode, CoinsSyncS2C::handle);
        CHANNEL.registerMessage(id++, SettingsRequestC2S.class, SettingsRequestC2S::encode, SettingsRequestC2S::decode, SettingsRequestC2S::handle);
        CHANNEL.registerMessage(id++, SettingsUpdateC2S.class, SettingsUpdateC2S::encode, SettingsUpdateC2S::decode, SettingsUpdateC2S::handle);
        CHANNEL.registerMessage(id++, SettingsSyncS2C.class, SettingsSyncS2C::encode, SettingsSyncS2C::decode, SettingsSyncS2C::handle);
    }

    public static void syncSettings(ServerPlayer player) {
        HordeSavedData data = HordeSavedData.get(player.serverLevel().getServer().overworld());
        SettingsSyncS2C packet = new SettingsSyncS2C(
                data.isEnabled(), data.getDifficulty(), data.getSizeOverride(),
                data.isBlockBreakingEnabled(), data.isBlockBuildingEnabled(),
                data.isStoneBreachEnabled(), data.isNoiseEnabled(),
                data.getCurrentNight(), data.getLastHordeSize(),
                data.getPowerOverride(), data.getEffectivePowerLevel()
        );
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
    }

    public static final class TradeRequestC2S {
        private final int category;
        private final int offerId;
        public TradeRequestC2S(int category, int offerId) {
            this.category = category;
            this.offerId = offerId;
        }
        public void encode(FriendlyByteBuf buf) {
            buf.writeVarInt(category);
            buf.writeVarInt(offerId);
        }
        public static TradeRequestC2S decode(FriendlyByteBuf buf) {
            return new TradeRequestC2S(buf.readVarInt(), buf.readVarInt());
        }
        public static void handle(TradeRequestC2S message, Supplier<NetworkEvent.Context> context) {
            NetworkEvent.Context ctx = context.get();
            ctx.enqueueWork(() -> {
                ServerPlayer sender = ctx.getSender();
                if (sender != null) {
                    SupplyExchange.execute(sender, message.category, message.offerId);
                }
            });
            ctx.setPacketHandled(true);
        }
    }

    public static void syncCoins(ServerPlayer player) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                new CoinsSyncS2C(CoinEconomy.getBalance(player)));
    }

    public static final class CoinsRequestC2S {
        public void encode(FriendlyByteBuf buf) { }
        public static CoinsRequestC2S decode(FriendlyByteBuf buf) { return new CoinsRequestC2S(); }
        public static void handle(CoinsRequestC2S message, Supplier<NetworkEvent.Context> context) {
            NetworkEvent.Context ctx = context.get();
            ctx.enqueueWork(() -> {
                ServerPlayer sender = ctx.getSender();
                if (sender != null) syncCoins(sender);
            });
            ctx.setPacketHandled(true);
        }
    }

    public static final class CoinsSyncS2C {
        private final int balance;
        public CoinsSyncS2C(int balance) { this.balance = Math.max(0, balance); }
        public void encode(FriendlyByteBuf buf) { buf.writeVarInt(balance); }
        public static CoinsSyncS2C decode(FriendlyByteBuf buf) {
            return new CoinsSyncS2C(buf.readVarInt());
        }
        public static void handle(CoinsSyncS2C message, Supplier<NetworkEvent.Context> context) {
            NetworkEvent.Context ctx = context.get();
            ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> com.makarkondrayenkosalym.zombienapliv.client.HordeClientPacketHandler.applyCoins(message.balance)));
            ctx.setPacketHandled(true);
        }
    }

    public static final class SettingsRequestC2S {
        public void encode(FriendlyByteBuf buf) { }
        public static SettingsRequestC2S decode(FriendlyByteBuf buf) { return new SettingsRequestC2S(); }
        public static void handle(SettingsRequestC2S message, Supplier<NetworkEvent.Context> context) {
            NetworkEvent.Context ctx = context.get();
            ctx.enqueueWork(() -> {
                ServerPlayer sender = ctx.getSender();
                if (sender != null) {
                    syncSettings(sender);
                }
            });
            ctx.setPacketHandled(true);
        }
    }

    public static final class SettingsUpdateC2S {
        private final int action;
        private final int value;

        public SettingsUpdateC2S(int action) {
            this(action, 0);
        }

        public SettingsUpdateC2S(int action, int value) {
            this.action = action;
            this.value = value;
        }

        public void encode(FriendlyByteBuf buf) {
            buf.writeVarInt(action);
            buf.writeVarInt(value);
        }

        public static SettingsUpdateC2S decode(FriendlyByteBuf buf) {
            return new SettingsUpdateC2S(buf.readVarInt(), buf.readVarInt());
        }
        public static void handle(SettingsUpdateC2S message, Supplier<NetworkEvent.Context> context) {
            NetworkEvent.Context ctx = context.get();
            ctx.enqueueWork(() -> {
                ServerPlayer sender = ctx.getSender();
                if (sender == null) {
                    return;
                }
                boolean creative = sender.getAbilities().instabuild;
                boolean operator = sender.hasPermissions(2);
                boolean singleplayerOwner = sender.getServer().isSingleplayerOwner(sender.getGameProfile());
                if (!creative || (!operator && !singleplayerOwner)) {
                    sender.sendSystemMessage(Component.literal(
                            "Настройки доступны владельцу одиночного мира или оператору сервера в творческом режиме."
                    ));
                    return;
                }

                HordeSavedData data = HordeSavedData.get(sender.serverLevel().getServer().overworld());
                switch (message.action) {
                    case 0 -> data.toggleEnabled();
                    case 1 -> data.cycleDifficulty();
                    case 2 -> data.cycleSizeOverride();
                    case 3 -> data.toggleBlockBreaking();
                    case 4 -> data.toggleBlockBuilding();
                    case 5 -> data.toggleStoneBreach();
                    case 6 -> data.toggleNoise();
                    case 7 -> {
                        if (message.value < 1 || message.value > 300) {
                            sender.sendSystemMessage(Component.literal("Сила орды должна быть от 1 до 300."));
                            return;
                        }
                        data.setPowerOverride(message.value);
                    }
                    case 8 -> data.resetPowerOverride();
                    case 9 -> {
                        if (message.value < 0 || message.value > 60) {
                            sender.sendSystemMessage(Component.literal("Число зомби должно быть от 0 до 60 (0 — авто)."));
                            return;
                        }
                        data.setSizeOverride(message.value);
                    }
                    default -> {
                        sender.sendSystemMessage(Component.literal("Неизвестная настройка."));
                        return;
                    }
                }
                syncSettings(sender);
                if (message.action == 7) {
                    sender.sendSystemMessage(Component.literal("Сила орды установлена на уровень "
                            + data.getPowerOverride() + ". Уровень разблокировки магазина: "
                            + data.getEffectiveUnlockLevel() + " (ручная сила)."));
                } else if (message.action == 8) {
                    sender.sendSystemMessage(Component.literal("Сила орды снова меняется автоматически по ночам. "
                            + "Магазин теперь следует реальной ночи мира: " + data.getEffectiveUnlockLevel() + "."));
                } else {
                    sender.sendSystemMessage(Component.literal("Настройки орды сохранены в мире."));
                }
            });
            ctx.setPacketHandled(true);
        }
    }

    public static final class SettingsSyncS2C {
        private final boolean enabled;
        private final String difficulty;
        private final int sizeOverride;
        private final boolean blockBreaking;
        private final boolean blockBuilding;
        private final boolean stoneBreach;
        private final boolean noise;
        private final int night;
        private final int lastHordeSize;
        private final int powerOverride;
        private final int effectivePowerLevel;

        public SettingsSyncS2C(boolean enabled, String difficulty, int sizeOverride,
                               boolean blockBreaking, boolean blockBuilding,
                               boolean stoneBreach, boolean noise, int night, int lastHordeSize,
                               int powerOverride, int effectivePowerLevel) {
            this.enabled = enabled;
            this.difficulty = difficulty;
            this.sizeOverride = sizeOverride;
            this.blockBreaking = blockBreaking;
            this.blockBuilding = blockBuilding;
            this.stoneBreach = stoneBreach;
            this.noise = noise;
            this.night = night;
            this.lastHordeSize = lastHordeSize;
            this.powerOverride = powerOverride;
            this.effectivePowerLevel = effectivePowerLevel;
        }

        public void encode(FriendlyByteBuf buf) {
            buf.writeBoolean(enabled);
            buf.writeUtf(difficulty, 16);
            buf.writeVarInt(sizeOverride);
            buf.writeBoolean(blockBreaking);
            buf.writeBoolean(blockBuilding);
            buf.writeBoolean(stoneBreach);
            buf.writeBoolean(noise);
            buf.writeVarInt(night);
            buf.writeVarInt(lastHordeSize);
            buf.writeVarInt(powerOverride);
            buf.writeVarInt(effectivePowerLevel);
        }

        public static SettingsSyncS2C decode(FriendlyByteBuf buf) {
            return new SettingsSyncS2C(buf.readBoolean(), buf.readUtf(16), buf.readVarInt(),
                    buf.readBoolean(), buf.readBoolean(), buf.readBoolean(),
                    buf.readBoolean(), buf.readVarInt(), buf.readVarInt(),
                    buf.readVarInt(), buf.readVarInt());
        }

        public static void handle(SettingsSyncS2C message, Supplier<NetworkEvent.Context> context) {
            NetworkEvent.Context ctx = context.get();
            ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> com.makarkondrayenkosalym.zombienapliv.client.HordeClientPacketHandler.applySettings(
                            message.enabled, message.difficulty, message.sizeOverride,
                            message.blockBreaking, message.blockBuilding, message.stoneBreach,
                            message.noise, message.night, message.lastHordeSize,
                            message.powerOverride, message.effectivePowerLevel
                    )));
            ctx.setPacketHandled(true);
        }
    }

    private HordeNetwork() {
    }
}
