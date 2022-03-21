package uk.co.cablepost.conveyorbelts.blockEntity;

import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;
import uk.co.cablepost.conveyorbelts.ConveyorBelts;
import uk.co.cablepost.conveyorbelts.block.ConveyorBelt;
import uk.co.cablepost.conveyorbelts.screenHandler.FilterConveyorBeltScreenHandler;

import java.util.Objects;

public class FilterConveyorBeltBlockEntity extends ConveyorBeltBlockEntity {

    public int lastRoundRobinOutDir = 0;

    public FilterConveyorBeltBlockEntity(BlockPos pos, BlockState state) {
        super(pos, state, ConveyorBelts.FILTER_CONVEYOR_BELT_BLOCK_ENTITY);
        items = DefaultedList.ofSize(6, ItemStack.EMPTY);
        slotActuallyHasItem = new int[size()];

        transferCooldownCounter = new int[4];
        transferSidewaysOffset = new int[4];
    }

    @Override
    public void writeNbt(NbtCompound tag) {
        super.writeNbt(tag);

        tag.putInt("LastRoundRobinOutDir", lastRoundRobinOutDir);

        //return tag;
    }

    @Override
    public void readNbt(NbtCompound tag) {
        super.readNbt(tag);

        lastRoundRobinOutDir = tag.getInt("LastRoundRobinOutDir");
    }

    @Override
    public ScreenHandler createMenu(int syncId, PlayerInventory inv, PlayerEntity player) {
        //We provide *this* to the screenHandler as our class Implements Inventory
        //Only the Server has the Inventory at the start, this will be synced to the client in the ScreenHandler
        return new FilterConveyorBeltScreenHandler(syncId, inv, this);
    }

    @Override
    public boolean canMoveHereFromSide(World world, int sideIndex){
        return false;
    }

    public static void serverTick(World world, BlockPos pos, BlockState state, FilterConveyorBeltBlockEntity blockEntity) {
        for(int i = 0; i < 4; i++) {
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

                    if(i == 2 || i == 3){
                        Direction direction = state.get(ConveyorBelt.FACING);
                        if(i == 2){
                            direction = direction.rotateCounterclockwise(Direction.Axis.Y);
                        }
                        if(i == 3){
                            direction = direction.rotateClockwise(Direction.Axis.Y);
                        }

                        ConveyorBeltBlockEntity conveyorBlockEntityInfront = getConveyorBlockEntityAt(world, pos.offset(direction));
                        Inventory invInfront = conveyorBlockEntityInfront;
                        if(invInfront != null){
                            Direction infrontDirection = world.getBlockState(conveyorBlockEntityInfront.getPos()).get(ConveyorBelt.FACING);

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
                                    moved = blockEntity.transferToEmpty(blockEntity, i, invInfront, newSlot);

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
                        int toSlot = i + 1;
                        if(i == 1){
                            toSlot = blockEntity.getToSlotForFilter();
                        }

                        if(toSlot > -1){
                            moved = transferToEmpty(blockEntity, i, blockEntity, toSlot);
                            if(moved){
                                blockEntity.transferCooldownCounter[toSlot] = blockEntity.transferCooldown;
                                blockEntity.transferSidewaysOffset[toSlot] = blockEntity.transferSidewaysOffset[i];
                                if(toSlot > 1){
                                    blockEntity.lastRoundRobinOutDir = toSlot;
                                }
                            }
                        }
                        else if(toSlot == -1){
                            //can't go either way due to filters, is jammed
                            if(world.getTime() % 20 == 0){
                                world.playSound((PlayerEntity)null, pos.getX(), pos.getY(), pos.getZ(), SoundEvents.BLOCK_NOTE_BLOCK_DIDGERIDOO, SoundCategory.BLOCKS, 1.0F, 1.0F);
                            }
                        }
                    }

                    if(moved){
                        blockEntity.markDirty();
                    }
                }
            }
        }
    }

    public int getToSlotForFilter(){
        if(getStack(4).isEmpty() && getStack(5).isEmpty()) {
            if (getStack(2).isEmpty() && getStack(3).isEmpty()) {
                if (lastRoundRobinOutDir != 2) {
                    return 2;
                }
                return 3;
            }

            if (getStack(2).isEmpty()) {
                return 2;
            }

            if (getStack(3).isEmpty()) {
                return 3;
            }
        }

        if(getStack(4).isEmpty() || getStack(1).isItemEqual(getStack(4))){
            return 2;
        }

        if(getStack(5).isEmpty() ||getStack(1).isItemEqual(getStack(5))){
            return 3;
        }

        return -1;
    }

    @Override
    public boolean canInsert(int slot, ItemStack stack, @Nullable Direction dir) {
        Direction facing = getCachedState().get(ConveyorBelt.FACING);

        if(facing.getOpposite() == dir){
            return slot == 0 && canMoveToSlot(0);
        }

        if(dir == Direction.UP){
            return slot == 1 && canMoveHereFromTop(Objects.requireNonNull(getWorld()));
        }

        return false;
    }

    @Override
    public boolean canExtract(int slot, ItemStack stack, Direction dir) {
        if(slot == 4 || slot == 5){
            return false;
        }
        return true;
    }
}
