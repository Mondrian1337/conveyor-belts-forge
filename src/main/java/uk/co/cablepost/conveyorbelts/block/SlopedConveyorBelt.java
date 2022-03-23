package uk.co.cablepost.conveyorbelts.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;
import uk.co.cablepost.conveyorbelts.ConveyorBelts;
import uk.co.cablepost.conveyorbelts.blockEntity.ConveyorBeltBlockEntity;
import uk.co.cablepost.conveyorbelts.blockEntity.SlopedConveyorBeltBlockEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class SlopedConveyorBelt extends ConveyorBelt {

    public static final BooleanProperty DOWN;

    static {
        DOWN = Properties.DOWN;
    }

    public SlopedConveyorBelt(Settings settings) {
        super(settings, true, "leather");//todo
        this.setDefaultState(
                this.stateManager.getDefaultState()
                        .with(ENABLED, true)
                        .with(FACING, Direction.NORTH)
                        .with(DOWN, false)
        );
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        super.appendProperties(builder);

        builder.add(
                DOWN
        );
    }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new SlopedConveyorBeltBlockEntity(pos, state);
    }

    @Override
    @Nullable
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
        return world.isClient ? null : checkType(type, ConveyorBelts.SLOPED_CONVEYOR_BELT_BLOCK_ENTITY, SlopedConveyorBeltBlockEntity::serverTick);
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        Direction direction = state.get(FACING);
        boolean down = state.get(DOWN);

        float gradientMul = 1f;

        VoxelShape shape = VoxelShapes.empty();

        if(
                (direction == Direction.NORTH && !down) ||
                (direction == Direction.SOUTH && down)
        ){
            for(float i = 0.0f; i < 1.0f; i += 0.1f){
                shape = VoxelShapes.union(shape, VoxelShapes.cuboid(
                        0.0f,
                        (1-i) * gradientMul,
                        i,
                        1.0f,
                        Math.min(((1-i) + 0.375f) * gradientMul, 1.0f),
                        i + 0.1f
                ));
            }
        }
        else if(
                (direction == Direction.SOUTH && !down) ||
                (direction == Direction.NORTH && down)
        ){
            for(float i = 0.0f; i < 1.0f; i += 0.1f){
                shape = VoxelShapes.union(shape, VoxelShapes.cuboid(
                        0.0f,
                        i * gradientMul,
                        i,
                        1.0f,
                        Math.min((i + 0.375f) * gradientMul, 1.0f),
                        i + 0.1f
                ));
            }
        }
        else if(
                (direction == Direction.EAST && !down) ||
                (direction == Direction.WEST && down)
        ){
            for(float i = 0.0f; i < 1.0f; i += 0.1f){
                shape = VoxelShapes.union(shape, VoxelShapes.cuboid(
                        i,
                        i * gradientMul,
                        0.0f,
                        i + 0.1f,
                        Math.min((i + 0.375f) * gradientMul, 1.0f),
                        1.0f
                ));
            }
        }
        else if(
                (direction == Direction.WEST && !down) ||
                (direction == Direction.EAST && down)
        ){
            for(float i = 0.0f; i < 1.0f; i += 0.1f){
                shape = VoxelShapes.union(shape, VoxelShapes.cuboid(
                        i,
                        (1-i) * gradientMul,
                        0.0f,
                        i + 0.1f,
                        Math.min(((1-i) + 0.375f) * gradientMul, 1.0f),
                        1.0f
                ));
            }
        }

        return shape;
    }
}