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

public class VerticalConnectedBlock extends HorizontalDirectionalBlock {
    public static final BooleanProperty UP = BooleanProperty.create("up");
    public static final BooleanProperty DOWN = BooleanProperty.create("down");

    private final ResourceLocation shapeId;
    private final ModShape.VerticalConnectedShapeSet shapes;

    public VerticalConnectedBlock(BlockBehaviour.Properties properties, ResourceLocation shapeId) {
        super(properties);
        this.shapeId = shapeId;
        this.shapes = ModShape.getVerticalConnectedShape(shapeId);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(UP, false).setValue(DOWN, false));
    }

    @Override
    public MapCodec<? extends VerticalConnectedBlock> codec() {
        return ModBlockTypes.VERTICAL_CONNECTED.get();
    }

    public ResourceLocation getShapeId() {
        return this.shapeId;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, UP, DOWN);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction facing = context.getHorizontalDirection().getOpposite();

        BlockState state = this.defaultBlockState()
                .setValue(FACING, facing);
        return updateConnections(state, context.getLevel(), context.getClickedPos());
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        Direction facing = state.getValue(FACING);

        if (direction == Direction.UP) {
            return state.setValue(UP, isConnected(neighborState, facing));
        }
        if (direction == Direction.DOWN) {return state.setValue(DOWN, isConnected(neighborState, facing));
        }
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    private BlockState updateConnections(BlockState state, LevelAccessor level, BlockPos pos) {

        Direction facing = state.getValue(FACING);

        boolean upConnected = isConnected(level.getBlockState(pos.above()), facing);
        boolean downConnected = isConnected(level.getBlockState(pos.below()), facing);

        return state.setValue(UP, upConnected).setValue(DOWN, downConnected);
    }

    private boolean isConnected(BlockState neighborState, Direction facing) {
        return neighborState.is(this) && neighborState.getValue(FACING) == facing;
    }

    private VoxelShape getConnectedShape(BlockState state) {
        return this.shapes.get(
                state.getValue(UP),
                state.getValue(DOWN),
                state.getValue(FACING)
        );
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return getConnectedShape(state);
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return getConnectedShape(state);
    }

    public static Supplier<VerticalConnectedBlock> create(String name, BlockBehaviour.Properties properties, VoxelShape none, VoxelShape up, VoxelShape down, VoxelShape both) {

        ResourceLocation shapeId = ResourceLocation.fromNamespaceAndPath(SF_Deco.MOD_ID, "shape/" + name);

        ModShape.registerVerticalConnected(shapeId, none, up, down, both);

        return () -> new VerticalConnectedBlock(properties, shapeId);
    }
}
