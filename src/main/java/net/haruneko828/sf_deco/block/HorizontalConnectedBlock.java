package net.haruneko828.sf_deco.block;

import com.mojang.serialization.MapCodec;
import net.haruneko828.sf_deco.SF_Deco;
import net.haruneko828.sf_deco.block.shape.ModShape;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.function.Supplier;

public class HorizontalConnectedBlock extends HorizontalDirectionalBlock {

    public static final BooleanProperty LEFT = BooleanProperty.create("left");
    public static final BooleanProperty RIGHT = BooleanProperty.create("right");

    private final ResourceLocation shapeId;
    private final ModShape.HorizontalConnectedShapeSet shapes;


    public HorizontalConnectedBlock(BlockBehaviour.Properties properties, ResourceLocation shapeId) {
        super(properties);

        this.shapeId = shapeId;
        this.shapes = ModShape.getHorizontalConnectedShape(shapeId);

        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(LEFT, false).setValue(RIGHT, false));
    }

    @Override
    public MapCodec<? extends HorizontalConnectedBlock> codec() {
        return ModBlockTypes.HORIZONTAL_CONNECTED.get();
    }

    public ResourceLocation getShapeId() {
        return this.shapeId;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, LEFT, RIGHT);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction facing = context.getHorizontalDirection().getOpposite();
        BlockState state = this.defaultBlockState().setValue(FACING, facing);
        return updateConnections(state, context.getLevel(), context.getClickedPos());
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        Direction facing = state.getValue(FACING);
        if (direction == facing.getCounterClockWise()) {
            return state.setValue(LEFT, isConnected(neighborState, facing));
        }

        if (direction == facing.getClockWise()) {
            return state.setValue(RIGHT, isConnected(neighborState, facing));
        }

        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }


    private BlockState updateConnections(BlockState state, LevelAccessor level, BlockPos pos) {
        Direction facing = state.getValue(FACING);

        Direction leftDirection = facing.getCounterClockWise();
        Direction rightDirection = facing.getClockWise();

        boolean leftConnected = isConnected(level.getBlockState(pos.relative(leftDirection)), facing);

        boolean rightConnected = isConnected(level.getBlockState(pos.relative(rightDirection)), facing);

        return state
                .setValue(LEFT, leftConnected)
                .setValue(RIGHT, rightConnected);
    }


    private boolean isConnected(BlockState neighborState, Direction facing) {
        return neighborState.is(this) && neighborState.getValue(FACING) == facing;
    }

    private VoxelShape getConnectedShape(BlockState state) {
        return this.shapes.get(state.getValue(LEFT), state.getValue(RIGHT), state.getValue(FACING));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return getConnectedShape(state);
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return getConnectedShape(state);
    }

    public static Supplier<HorizontalConnectedBlock> create(String name, BlockBehaviour.Properties properties, VoxelShape none, VoxelShape left, VoxelShape right, VoxelShape both) {
        ResourceLocation shapeId = ResourceLocation.fromNamespaceAndPath(SF_Deco.MOD_ID, "shape/" + name);

        ModShape.registerHorizontalConnected(shapeId, none, left, right, both);

        return () -> new HorizontalConnectedBlock(properties, shapeId);
    }
}
