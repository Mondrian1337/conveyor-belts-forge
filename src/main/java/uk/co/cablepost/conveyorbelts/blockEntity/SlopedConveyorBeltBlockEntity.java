package uk.co.cablepost.conveyorbelts.blockEntity;

import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import uk.co.cablepost.conveyorbelts.ConveyorBelts;
import uk.co.cablepost.conveyorbelts.block.ConveyorBelt;
import uk.co.cablepost.conveyorbelts.block.SlopedConveyorBelt;

public class SlopedConveyorBeltBlockEntity extends ConveyorBeltBlockEntity {
    public SlopedConveyorBeltBlockEntity(BlockPos pos, BlockState state) {
        super(pos, state, ConveyorBelts.SLOPED_CONVEYOR_BELT_BLOCK_ENTITY);
    }

    public static void serverTick(World world, BlockPos pos, BlockState state, SlopedConveyorBeltBlockEntity blockEntity) {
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
                    blockEntity.moveToNextBeltSloped(direction, i, !state.get(SlopedConveyorBelt.DOWN));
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
