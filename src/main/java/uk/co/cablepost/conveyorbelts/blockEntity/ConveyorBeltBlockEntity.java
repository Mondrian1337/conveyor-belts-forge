package uk.co.cablepost.conveyorbelts.blockEntity;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventories;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SidedInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;
import uk.co.cablepost.conveyorbelts.ConveyorBelts;
import uk.co.cablepost.conveyorbelts.block.ConveyorBelt;
import uk.co.cablepost.conveyorbelts.screenHandler.ConveyorBeltScreenHandler;

import java.util.Objects;

public class ConveyorBeltBlockEntity extends BlockEntity implements NamedScreenHandlerFactory, SidedInventory, Inventory {

    public DefaultedList<ItemStack> items = DefaultedList.ofSize(3, ItemStack.EMPTY);

    public final int transferCooldown = 30;
    public int[] transferCooldownCounter = new int[size()];
    public int[] transferSidewaysOffset = new int[size()];
    public int[] slotActuallyHasItem = new int[size()];

    public int[] sideTransferAttempts = new int[2];
    public long[] sideTransferLatestAttempt = new long[3];

    public ConveyorBeltBlockEntity(BlockPos pos, BlockState state) {
        this(pos, state, ConveyorBelts.CONVEYOR_BELT_BLOCK_ENTITY);
    }

    public ConveyorBeltBlockEntity(BlockPos pos, BlockState state, BlockEntityType blockEntityType) {
        super(blockEntityType, pos, state);
    }

    @Override
    public void writeNbt(NbtCompound tag) {
        super.writeNbt(tag);

        Inventories.writeNbt(tag, items);
        tag.putIntArray("TransferCooldownCounter", transferCooldownCounter);
        tag.putIntArray("TransferSidewaysOffset", transferSidewaysOffset);
        tag.putIntArray("SlotActuallyHasItem", slotActuallyHasItem);

        tag.putIntArray("SideTransferAttempts", sideTransferAttempts);
        tag.putLongArray("SideTransferLatestAttempt", sideTransferLatestAttempt);

        //return tag;
    }

    @Override
    public void readNbt(NbtCompound tag) {
        super.readNbt(tag);

        Inventories.readNbt(tag, items);
        transferCooldownCounter = tag.getIntArray("TransferCooldownCounter");
        transferSidewaysOffset = tag.getIntArray("TransferSidewaysOffset");
        slotActuallyHasItem = tag.getIntArray("SlotActuallyHasItem");

        sideTransferAttempts = tag.getIntArray("SideTransferAttempts");
        sideTransferLatestAttempt = tag.getLongArray("SideTransferLatestAttempt");
    }

    @Nullable
    @Override
    public Packet<ClientPlayPacketListener> toUpdatePacket() {
        return BlockEntityUpdateS2CPacket.create(this);
    }

    @Override
    public NbtCompound toInitialChunkDataNbt() {
        return createNbt();
    }

    @Override
    public Text getDisplayName() {
        return new TranslatableText(getCachedState().getBlock().getTranslationKey());
    }

    @Override
    public ScreenHandler createMenu(int syncId, PlayerInventory inv, PlayerEntity player) {
        //We provide *this* to the screenHandler as our class Implements Inventory
        //Only the Server has the Inventory at the start, this will be synced to the client in the ScreenHandler
        return new ConveyorBeltScreenHandler(syncId, inv, this);
    }

    public boolean canMoveToSlot(int slot){
        if(slot == 4 || slot == 5){
            return false;//for filter
        }
        return getStack(slot).isEmpty() && (slot == 0 || getStack(slot -1 ).isEmpty()) && (transferCooldownCounter[slot] > (transferCooldown / 2));
    }

    public boolean canMoveHereFromSide(World world, int sideIndex){
        sideTransferAttempts[sideIndex] += 1;
        sideTransferLatestAttempt[sideIndex] = world.getTime();

        if(sideTransferLatestAttempt[1 - sideIndex] < (world.getTime() - 1)){
            sideTransferAttempts[1 - sideIndex] = 0;
        }

        if(!(sideTransferLatestAttempt[2] < (world.getTime() - 1))){
            return false;//hopper above trying to get in
        }

        if(!canMoveToSlot(1)){
            return false;//slot behind target belt trying to get in
        }

        return sideTransferAttempts[sideIndex] > sideTransferAttempts[1 - sideIndex];
    }

    public boolean canMoveHereFromTop(World world){
        sideTransferLatestAttempt[2] = world.getTime();
        return canMoveToSlot(1);
    }

    public static void serverTick(World world, BlockPos pos, BlockState state, ConveyorBeltBlockEntity blockEntity) {
        for(int i = 0; i < blockEntity.size(); i++) {
            if(blockEntity.getStack(i).isEmpty()){
                blockEntity.transferCooldownCounter[i] = blockEntity.transferCooldown;
                blockEntity.transferSidewaysOffset[i] = 0;
            } else {
                if(state.get(ConveyorBelt.ENABLED)){
                    blockEntity.transferCooldownCounter[i] -= 1;

                    if(blockEntity.transferSidewaysOffset[i] > 0){
                        blockEntity.transferSidewaysOffset[i] -= 2;
                    }
                    else if(blockEntity.transferSidewaysOffset[i] < 0){
                        blockEntity.transferSidewaysOffset[i] += 2;
                    }
                }

                if (blockEntity.transferCooldownCounter[i] <= 0) {
                    blockEntity.transferCooldownCounter[i] = 0;
                    boolean moved = false;

                    if(i == blockEntity.size() - 1){
                        Direction direction = state.get(ConveyorBelt.FACING);
                        ConveyorBeltBlockEntity conveyorBlockEntityInfront = getConveyorBlockEntityAt(world, pos.offset(direction));
                        Inventory invInfront = conveyorBlockEntityInfront;
                        if(invInfront != null){
                            Direction infrontDirection = conveyorBlockEntityInfront.world.getBlockState(conveyorBlockEntityInfront.pos).get(ConveyorBelt.FACING);

                            if(infrontDirection.getOpposite() != direction){
                                int newOffset = blockEntity.transferSidewaysOffset[i];
                                int newSlot = 0;
                                int sideIndex = -1;
                                boolean canMove = true;

                                if(direction.rotateClockwise(Direction.Axis.Y) == infrontDirection){
                                    newOffset = 50;
                                    newSlot = 1;
                                    sideIndex = 0;
                                }

                                if(direction.rotateCounterclockwise(Direction.Axis.Y) == infrontDirection){
                                    newOffset = -50;
                                    newSlot = 1;
                                    sideIndex = 1;
                                }

                                if(sideIndex != -1){
                                    if(!conveyorBlockEntityInfront.canMoveHereFromSide(world, sideIndex)){
                                        canMove = false;
                                    }
                                }

                                if(canMove){
                                    //move first item there
                                    moved = transferToEmpty(blockEntity, blockEntity.size() - 1, invInfront, newSlot);

                                    if(moved){
                                        if(sideIndex == 0 || sideIndex == 1){
                                            conveyorBlockEntityInfront.transferCooldownCounter[newSlot] = (int)((float)conveyorBlockEntityInfront.transferCooldown * 0.5);
                                        }
                                        else{
                                            conveyorBlockEntityInfront.transferCooldownCounter[newSlot] = conveyorBlockEntityInfront.transferCooldown;
                                        }
                                        conveyorBlockEntityInfront.transferSidewaysOffset[newSlot] = newOffset;
                                        invInfront.markDirty();
                                    }
                                }
                            }
                        }
                    }
                    else {
                        moved = transferToEmpty(blockEntity, i, blockEntity, i + 1);
                        if(moved){
                            blockEntity.transferCooldownCounter[i + 1] = blockEntity.transferCooldown;
                            blockEntity.transferSidewaysOffset[i + 1] = blockEntity.transferSidewaysOffset[i];
                        }
                    }

                    if(moved){
                        blockEntity.markDirty();
                    }
                }
            }
        }

        blockEntity.updateSlotActuallyEmptyHack();
    }

    public static boolean transferToEmpty(Inventory from, int fromSlot, Inventory to, int toSlot) {
        if (!from.getStack(fromSlot).isEmpty() && to.getStack(toSlot).isEmpty()) {

            ItemStack toMove = from.removeStack(fromSlot);
            to.setStack(toSlot, toMove);


            /*
            to.markDirty();
            if(from != to) {
                from.markDirty();
            }
            */

            return true;
        }

        return false;
    }

    @Nullable
    public static ConveyorBeltBlockEntity getConveyorBlockEntityAt(World world, BlockPos pos) {
        double x = pos.getX() + 0.5D;
        double y = pos.getY() + 0.5D;
        double z = pos.getZ() + 0.5D;

        ConveyorBeltBlockEntity inventory = null;
        BlockPos blockPos = new BlockPos(x, y, z);
        BlockState blockState = world.getBlockState(blockPos);
        if(blockState.hasBlockEntity()){
            Block block = blockState.getBlock();
            if (/*block instanceof InventoryProvider && */block instanceof ConveyorBelt) {
                BlockEntity blockEntity = world.getBlockEntity(blockPos);
                inventory = (ConveyorBeltBlockEntity)blockEntity;
            }
        }

        return inventory;
    }

    @Override
    public int size() {
        return items.size();
    }

    @Override
    public boolean isEmpty() {
        for(int i = 0; i < items.size(); i++){
            if(!items.get(i).isEmpty()){
                return false;
            }
        }

        return true;
    }

    @Override
    public ItemStack getStack(int slot) {
        return items.get(slot);
    }

    @Override
    public ItemStack removeStack(int slot, int amount) {
        if(amount == 0){
            return ItemStack.EMPTY;
        }

        if(amount == items.get(slot).getCount()){
            return removeStack(slot);
        }

        ItemStack toRet = items.get(slot).copy();
        items.get(slot).decrement(amount);
        toRet.setCount(amount);

        //updateSlotActuallyEmptyHack();
        return toRet;
    }

    @Override
    public ItemStack removeStack(int slot) {
        ItemStack toRet = items.get(slot).copy();
        items.set(slot, ItemStack.EMPTY);

        //updateSlotActuallyEmptyHack();
        return toRet;
    }

    @Override
    public void setStack(int slot, ItemStack stack) {
        items.set(slot, stack);

        //updateSlotActuallyEmptyHack();
    }

    public void updateSlotActuallyEmptyHack(){
        for(int i = 0; i < size(); i++){
            slotActuallyHasItem[i] = getStack(i).isEmpty() ? slotActuallyHasItem[i] - 1 : 2;
            if(slotActuallyHasItem[i] < 0){
                slotActuallyHasItem[i] = 0;
            }
        }
    }

    @Override
    public void markDirty() {
        //updateSlotActuallyEmptyHack();

        super.markDirty();

        if (this.hasWorld() && !this.getWorld().isClient()) {
            ((ServerWorld) world).getChunkManager().markForUpdate(getPos());//new
        }
    }

    @Override
    public boolean canPlayerUse(PlayerEntity player) {
        return true;
    }

    @Override
    public int[] getAvailableSlots(Direction side) {
        // Just return an array of all slots
        int[] result = new int[items.size()];
        for (int i = 0; i < result.length; i++) {
            result[i] = i;
        }

        return result;
    }

    @Override
    public boolean canInsert(int slot, ItemStack stack, @Nullable Direction dir) {
        Direction facing = getCachedState().get(ConveyorBelt.FACING);

        if(facing.getOpposite() == dir){
            return slot == 0 && canMoveToSlot(0);
        }

        if(slot != 1){
            return false;
        }

        if(dir == Direction.UP){
            return slot == 1 && canMoveHereFromTop(Objects.requireNonNull(getWorld()));
        }

        int sideIndex = -1;

        if(facing.rotateCounterclockwise(Direction.Axis.Y) == dir){
            sideIndex = 0;
        }

        if(facing.rotateClockwise(Direction.Axis.Y) == dir){
            sideIndex = 1;
        }

        if(sideIndex != -1){
            return slot == 1 && canMoveHereFromSide(Objects.requireNonNull(getWorld()), sideIndex);
        }

        return false;
    }

    @Override
    public boolean canExtract(int slot, ItemStack stack, Direction dir) {
        return true;
    }

    public BlockPos getPos(){
        return this.pos;
    }

    @Override
    public void clear() {
        items.clear();
    }
}
