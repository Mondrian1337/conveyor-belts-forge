package uk.co.cablepost.conveyorbelts.network;

import net.minecraft.world.item.ItemStack;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import uk.co.cablepost.conveyorbelts.ConveyorBelts;
import uk.co.cablepost.conveyorbelts.block.ConveyorBelt;
import uk.co.cablepost.conveyorbelts.blockItem.ConveyorBeltBockItem;
import uk.co.cablepost.conveyorbelts.blockEntity.FilterConveyorBeltBlockEntity;
import uk.co.cablepost.conveyorbelts.robotic_arm.base.RoboticArmScreenHandler;
import uk.co.cablepost.conveyorbelts.screenHandler.FilterConveyorBeltScreenHandler;

import java.util.function.Supplier;

public final class ConveyorBeltsNetworking {
    private static final String PROTOCOL_VERSION = "1";

    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(ConveyorBelts.MOD_ID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    private ConveyorBeltsNetworking() {
    }

    public static void register() {
        int id = 0;
        CHANNEL.messageBuilder(UpdateInvertBeltPlacementPacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(UpdateInvertBeltPlacementPacket::encode)
                .decoder(UpdateInvertBeltPlacementPacket::decode)
                .consumerMainThread(UpdateInvertBeltPlacementPacket::handle)
                .add();
        CHANNEL.messageBuilder(CycleBeltElevationTypePacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(CycleBeltElevationTypePacket::encode)
                .decoder(CycleBeltElevationTypePacket::decode)
                .consumerMainThread(CycleBeltElevationTypePacket::handle)
                .add();
        CHANNEL.messageBuilder(UpdateRoboticArmInsertModePacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(UpdateRoboticArmInsertModePacket::encode)
                .decoder(UpdateRoboticArmInsertModePacket::decode)
                .consumerMainThread(UpdateRoboticArmInsertModePacket::handle)
                .add();
        CHANNEL.messageBuilder(UpdateFilterConveyorBeltOutputDirectionsModePacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(UpdateFilterConveyorBeltOutputDirectionsModePacket::encode)
                .decoder(UpdateFilterConveyorBeltOutputDirectionsModePacket::decode)
                .consumerMainThread(UpdateFilterConveyorBeltOutputDirectionsModePacket::handle)
                .add();
        CHANNEL.messageBuilder(SyncBeltDataPacket.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(SyncBeltDataPacket::encode)
                .decoder(SyncBeltDataPacket::decode)
                .consumerMainThread(SyncBeltDataPacket::handle)
                .add();
    }

    public static void sendInvertBeltPlacement(boolean invert, boolean sendChatMessage) {
        CHANNEL.send(PacketDistributor.SERVER.noArg(), new UpdateInvertBeltPlacementPacket(invert, sendChatMessage));
    }

    public static void sendCycleBeltElevationType() {
        CHANNEL.send(PacketDistributor.SERVER.noArg(), new CycleBeltElevationTypePacket());
    }

    public static void sendRoboticArmInsertMode(int insertMode) {
        CHANNEL.send(PacketDistributor.SERVER.noArg(), new UpdateRoboticArmInsertModePacket(insertMode));
    }

    public static void sendFilterConveyorBeltOutputDirectionsMode(int outputDirectionsMode) {
        CHANNEL.send(PacketDistributor.SERVER.noArg(), new UpdateFilterConveyorBeltOutputDirectionsModePacket(outputDirectionsMode));
    }

    public record UpdateInvertBeltPlacementPacket(boolean invert, boolean sendChatMessage) {
        public static void encode(UpdateInvertBeltPlacementPacket packet, FriendlyByteBuf buf) {
            buf.writeBoolean(packet.invert);
            buf.writeBoolean(packet.sendChatMessage);
        }

        public static UpdateInvertBeltPlacementPacket decode(FriendlyByteBuf buf) {
            return new UpdateInvertBeltPlacementPacket(buf.readBoolean(), buf.readBoolean());
        }

        public static void handle(UpdateInvertBeltPlacementPacket packet, Supplier<net.minecraftforge.network.NetworkEvent.Context> contextSupplier) {
            net.minecraftforge.network.NetworkEvent.Context context = contextSupplier.get();
            if (context.getSender() == null) {
                return;
            }

            ConveyorBelts.invertBeltPlacementOfPlayer.put(context.getSender().getUUID(), packet.invert);
            if (packet.sendChatMessage) {
                if (packet.invert) {
                    context.getSender().displayClientMessage(Component.translatable("Component.conveyorbelts.belt_will_place_away.message").withStyle(ChatFormatting.GRAY), false);
                } else {
                    context.getSender().displayClientMessage(Component.translatable("Component.conveyorbelts.belt_will_place_towards.message").withStyle(ChatFormatting.GRAY), false);
                }
            }
            context.setPacketHandled(true);
        }
    }

    public record CycleBeltElevationTypePacket() {
        public static void encode(CycleBeltElevationTypePacket packet, FriendlyByteBuf buf) {
        }

        public static CycleBeltElevationTypePacket decode(FriendlyByteBuf buf) {
            return new CycleBeltElevationTypePacket();
        }

        public static void handle(CycleBeltElevationTypePacket packet, Supplier<net.minecraftforge.network.NetworkEvent.Context> contextSupplier) {
            net.minecraftforge.network.NetworkEvent.Context context = contextSupplier.get();
            if (context.getSender() == null) {
                return;
            }

            ItemStack stack = context.getSender().getItemInHand(InteractionHand.MAIN_HAND);
            if (stack.getItem() instanceof ConveyorBeltBockItem item && item.getBlock() instanceof ConveyorBelt belt) {
                ResourceLocation next = belt.getNextCycleBeltType();
                if (next != null) {
                    context.getSender().setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(BuiltInRegistries.ITEM.get(next), stack.getCount()));
                }
            }
            context.setPacketHandled(true);
        }
    }

    public record UpdateRoboticArmInsertModePacket(int insertMode) {
        public static void encode(UpdateRoboticArmInsertModePacket packet, FriendlyByteBuf buf) {
            buf.writeVarInt(packet.insertMode);
        }

        public static UpdateRoboticArmInsertModePacket decode(FriendlyByteBuf buf) {
            return new UpdateRoboticArmInsertModePacket(buf.readVarInt());
        }

        public static void handle(UpdateRoboticArmInsertModePacket packet, Supplier<net.minecraftforge.network.NetworkEvent.Context> contextSupplier) {
            net.minecraftforge.network.NetworkEvent.Context context = contextSupplier.get();
            if (context.getSender() != null && !context.getSender().isSpectator() && context.getSender().containerMenu instanceof RoboticArmScreenHandler abstractContainerMenu) {
                abstractContainerMenu.setSelectedInsertMode(packet.insertMode);
            }
            context.setPacketHandled(true);
        }
    }

    public record UpdateFilterConveyorBeltOutputDirectionsModePacket(int outputDirectionsMode) {
        public static void encode(UpdateFilterConveyorBeltOutputDirectionsModePacket packet, FriendlyByteBuf buf) {
            buf.writeVarInt(packet.outputDirectionsMode);
        }

        public static UpdateFilterConveyorBeltOutputDirectionsModePacket decode(FriendlyByteBuf buf) {
            return new UpdateFilterConveyorBeltOutputDirectionsModePacket(buf.readVarInt());
        }

        public static void handle(UpdateFilterConveyorBeltOutputDirectionsModePacket packet, Supplier<net.minecraftforge.network.NetworkEvent.Context> contextSupplier) {
            net.minecraftforge.network.NetworkEvent.Context context = contextSupplier.get();
            if (context.getSender() != null && !context.getSender().isSpectator() && context.getSender().containerMenu instanceof FilterConveyorBeltScreenHandler abstractContainerMenu) {
                abstractContainerMenu.setOutputDirectionsMode(packet.outputDirectionsMode);
            }
            context.setPacketHandled(true);
        }
    }

    public static void sendBeltDataSync(ServerLevel level, BlockPos pos) {
        BlockEntity be = level.getBlockEntity(pos);
        if (be != null) {
            CHANNEL.send(PacketDistributor.TRACKING_CHUNK.with(() -> level.getChunkAt(pos)),
                new SyncBeltDataPacket(pos, be.getUpdateTag()));
        }
    }

    public record SyncBeltDataPacket(BlockPos pos, CompoundTag tag) {
        public static void encode(SyncBeltDataPacket packet, FriendlyByteBuf buf) {
            buf.writeBlockPos(packet.pos);
            buf.writeNbt(packet.tag);
        }

        public static SyncBeltDataPacket decode(FriendlyByteBuf buf) {
            return new SyncBeltDataPacket(buf.readBlockPos(), buf.readNbt());
        }

        public static void handle(SyncBeltDataPacket packet, Supplier<net.minecraftforge.network.NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
                BlockEntity be = mc.level.getBlockEntity(packet.pos);
                if (be != null) {
                    be.load(packet.tag);
                }
            });
            ctx.get().setPacketHandled(true);
        }
    }
}
