package uk.co.cablepost.conveyorbelts.blockEntity;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import uk.co.cablepost.conveyorbelts.ConveyorBelts;
import uk.co.cablepost.conveyorbelts.block.ConveyorBelt;
import uk.co.cablepost.conveyorbelts.block.SlopedConveyorBeltUp;

import java.util.Objects;

public class SlopedConveyorBeltUpBlockEntity extends ConveyorBeltBlockEntity {

    public Boolean copiedItemsFromBelowIfTop = false;

    public SlopedConveyorBeltUpBlockEntity(BlockPos pos, BlockState state) {
        super(pos, state, ConveyorBelts.SLOPED_CONVEYOR_BELT_UP_BLOCK_ENTITY);
    }

    public SlopedConveyorBeltUpBlockEntity(BlockPos pos, BlockState state, BlockEntityType blockEntityType) {
        super(pos, state, blockEntityType);
    }

    @Override
    public void writeNbt(NbtCompound tag) {
        super.writeNbt(tag);

        tag.putBoolean("CopiedItemsFromBelowIfTop", copiedItemsFromBelowIfTop);

        //return tag;
    }

    @Override
    public void readNbt(NbtCompound tag) {
        super.readNbt(tag);

        copiedItemsFromBelowIfTop = tag.getBoolean("CopiedItemsFromBelowIfTop");
    }

    public static void serverTick(World world, BlockPos pos, BlockState state, SlopedConveyorBeltUpBlockEntity blockEntity) {

        if(!blockEntity.copiedItemsFromBelowIfTop && state.get(SlopedConveyorBeltUp.HALF) == DoubleBlockHalf.UPPER) {
            blockEntity.items = ((SlopedConveyorBeltUpBlockEntity) Objects.requireNonNull(world.getBlockEntity(pos.add(0, -1, 0)))).items;
            blockEntity.copiedItemsFromBelowIfTop = true;
        }

        for(int i = 0; i < 3; i++) {
            if(blockEntity.getStack(i).isEmpty()){
                //if empty slot, reset cool-downs
                blockEntity.resetCooldowns(i);
                continue;
            }

            if(state.get(ConveyorBelt.ENABLED)){
                //if belt is enabled, update cool-downs
                blockEntity.updateCooldowns(i);
            }

            //if cool-down has run down, meaning item can goto next slot
            if (blockEntity.transferCooldownCounter[i] <= 0) {
                blockEntity.transferCooldownCounter[i] = 0;

                if(i == 2){
                    //if last slot in belt, will goto next belt
                    Direction direction = state.get(ConveyorBelt.FACING);
                    blockEntity.moveToNextBeltSloped(direction, i, true);
                }
                else {
                    //else, moving from one slot to another within this belt

                    if(transferToEmpty(blockEntity, i, blockEntity, i + 1)){
                        blockEntity.transferCooldownCounter[i + 1] = blockEntity.transferCooldown;
                        blockEntity.transferSidewaysOffset[i + 1] = blockEntity.transferSidewaysOffset[i];
                        blockEntity.markDirty();
                    }
                }
            }
        }

        blockEntity.updateSlotActuallyEmptyHack();
    }

    public boolean moveToNextBeltSloped(Direction direction, int fromSlot, boolean up){
        ConveyorBeltBlockEntity conveyorBlockEntityInfront = getConveyorBlockEntityAt(world, pos.offset(direction).add(0, (up ? 1 : 0), 0));
        return moveToNextBelt(direction, fromSlot, conveyorBlockEntityInfront);
    }

    @Override
    public boolean canMoveHereFromSide(World world, int sideIndex){
        return false;
    }
}
