package net.haruneko828.sf_deco.block.shape;

import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ModShape {
    //Map 登録
    private static final Map<ResourceLocation, HorizontalShapeSet> HORIZONTAL_SHAPES = new HashMap<>();
    private static final Map<ResourceLocation, DirectionalShapeSet> DIRECTIONAL_SHAPES = new HashMap<>();
    private static final Map<ResourceLocation, SurfaceMountedShapeSet> SURFACE_MOUNTED_SHAPES = new HashMap<>();
    private static final Map<ResourceLocation, HorizontalConnectedShapeSet> HORIZONTAL_CONNECTED_SHAPES = new HashMap<>();
    private static final Map<ResourceLocation, VerticalConnectedShapeSet> VERTICAL_CONNECTED_SHAPES = new HashMap<>();

    private ModShape() {

    }

    //回転ブロック
    public static void registerHorizontal(ResourceLocation id, VoxelShape north) {
        registerHorizontal(id, north, rotateNorthToEast(north), rotateNorthToSouth(north), rotateNorthToWest(north));
    }

    public static void registerHorizontal(ResourceLocation id, VoxelShape north, VoxelShape east, VoxelShape south, VoxelShape west) {
        if (HORIZONTAL_SHAPES.putIfAbsent(id, new HorizontalShapeSet(north, east, south, west)) !=null) {
            throw new IllegalStateException("Duplicate SF Deco horizontal shape: " + id);
        }
    }

    public static HorizontalShapeSet getHorizontalShape(ResourceLocation id) {
        HorizontalShapeSet shapes = HORIZONTAL_SHAPES.get(id);
        if (shapes == null) {
            throw new IllegalStateException("Unknown SF Deco horizontal shape: " + id);
        }
        return shapes;
    }

    private static VoxelShape rotateNorthToEast(VoxelShape shape) {
        return transformShape(shape, 1);
    }

    private static VoxelShape rotateNorthToSouth(VoxelShape shape) {
        return transformShape(shape, 2);
    }

    private static VoxelShape rotateNorthToWest(VoxelShape shape) {
        return transformShape(shape, 3);
    }

    private static VoxelShape transformShape(VoxelShape source, int quarterTurns) {
        return transformShape(source, box -> rotateBox(box, quarterTurns));
    }

    private static VoxelShape transformShapeX(VoxelShape source, int quarterTurns) {
        return transformShape(source, box ->rotateBoxX(box, quarterTurns));
    }

    private static VoxelShape transformShape(VoxelShape source, java.util.function.UnaryOperator<AABB> transform) {
        List<VoxelShape> boxes = source.toAabbs().stream().map(transform).map(Shapes::create).toList();

        if (boxes.isEmpty()) {
            return Shapes.empty();
        }

        if (boxes.size() == 1) {
            return boxes.getFirst();
        }

        VoxelShape result = boxes.getFirst();

        for (int i = 1; i < boxes.size(); i++) {
            result = Shapes.or(result, boxes.get(i));
        }
        return result;
    }

    private static AABB rotateBox(AABB box, int quarterTurns) {
        return switch (quarterTurns) {
            case 1 -> new AABB(1.0 - box.maxZ, box.minY, box.minX, 1.0 - box.minZ, box.maxY, box.maxX);

            case 2 -> new AABB(1.0 - box.maxX, box.minY, 1.0 - box.maxZ, 1.0 - box.minX, box.maxY, 1.0 - box.minZ);

            case 3 -> new AABB(box.minZ, box.minY, 1.0 - box.maxX, box.maxZ, box.maxY, 1.0 - box.minX);

            default -> box;
        };
    }

    private static AABB rotateBoxX(AABB box, int quarterTurns) {
        return switch (quarterTurns) {
            case 1 -> new AABB(box.minX, 1.0 - box.maxZ, box.minY, box.maxX, 1.0 - box.minZ, box.maxY);

            case 3 -> new AABB(box.minX, box.minZ, 1.0 - box.maxY, box.maxX, box.maxZ, 1.0 - box.minY);

            default -> box;
        };
    }

    public record HorizontalShapeSet(VoxelShape north, VoxelShape east, VoxelShape south, VoxelShape west) {
        public VoxelShape get(Direction direction) {
            return switch (direction) {
                case NORTH -> north;
                case EAST -> east;
                case SOUTH -> south;
                case WEST -> west;
                default -> north;
            };
        }
    }


    public static void registerDirectional(ResourceLocation id, VoxelShape north) {
        registerDirectional(id, north, rotateNorthToEast(north), rotateNorthToSouth(north), rotateNorthToWest(north), rotateNorthToUp(north), rotateNorthToDown(north));
    }

    public static void registerDirectional(ResourceLocation id, VoxelShape north, VoxelShape east, VoxelShape south, VoxelShape west, VoxelShape up, VoxelShape down) {
        if (DIRECTIONAL_SHAPES.putIfAbsent(id, new DirectionalShapeSet(north, east, south, west, up, down)) !=null) {
            throw new IllegalStateException("Duplicate SF Deco directional shape: " + id);
        }
    }

    public static DirectionalShapeSet getDirectionalShape(ResourceLocation id) {
        DirectionalShapeSet shapes = DIRECTIONAL_SHAPES.get(id);
        if (shapes == null){
            throw new IllegalStateException("Unknown SF Deco directional shape: " + id);
        }
        return shapes;
    }

    private static VoxelShape rotateNorthToUp(VoxelShape shape) {
        return transformShapeX(shape, 1);
    }

    private static VoxelShape rotateNorthToDown(VoxelShape shape) {
        return transformShapeX(shape, 3);
    }

    public record DirectionalShapeSet(VoxelShape north, VoxelShape east, VoxelShape south, VoxelShape west, VoxelShape up, VoxelShape down) {
        public VoxelShape get(Direction direction) {
            return switch (direction) {
                case NORTH -> north;
                case EAST -> east;
                case SOUTH -> south;
                case WEST -> west;
                case UP -> up;
                case DOWN -> down;
            };
        }
    }


    private static void registerSurfaceMounted(ResourceLocation id, HorizontalShapeSet wall, HorizontalShapeSet up, HorizontalShapeSet down) {
        if (SURFACE_MOUNTED_SHAPES.containsKey(id)) {
            throw new IllegalArgumentException("Duplicate surface mounted shape id: " + id);
        }
        SURFACE_MOUNTED_SHAPES.put(id, new SurfaceMountedShapeSet(wall, up, down));
    }

    public static SurfaceMountedShapeSet getSurfaceMountedShape(ResourceLocation id) {
        SurfaceMountedShapeSet shapes = SURFACE_MOUNTED_SHAPES.get(id);
        if (shapes == null) {
            throw new IllegalArgumentException("Unknown surface mounted shape id: " + id);
        }
        return shapes;
    }

    public static void registerSurfaceMounted(ResourceLocation id, VoxelShape north) {
        HorizontalShapeSet wall = new HorizontalShapeSet(north, rotateNorthToEast(north), rotateNorthToSouth(north), rotateNorthToWest(north));

        VoxelShape upNorth = rotateNorthToUp(north);

        HorizontalShapeSet up = new HorizontalShapeSet(upNorth, rotateNorthToEast(upNorth), rotateNorthToSouth(upNorth), rotateNorthToWest(upNorth));

        VoxelShape downNorth = rotateNorthToDown(north);

        HorizontalShapeSet down = new HorizontalShapeSet(downNorth, rotateNorthToEast(downNorth), rotateNorthToSouth(downNorth), rotateNorthToWest(downNorth));

        registerSurfaceMounted(id, wall, up, down);
    }

    public record SurfaceMountedShapeSet(HorizontalShapeSet wall, HorizontalShapeSet up, HorizontalShapeSet down) {
        public VoxelShape get(Direction facing, Direction horizontalRotation) {
            if (facing == Direction.UP) {return up.get(horizontalRotation);}

            if (facing == Direction.DOWN) {return down.get(horizontalRotation);}

            return wall.get(facing);
        }
    }

    //つながるブロック用
    public static void registerHorizontalConnected(ResourceLocation id, VoxelShape none, VoxelShape left, VoxelShape right, VoxelShape both) {
        if (HORIZONTAL_CONNECTED_SHAPES.containsKey(id)) {
            throw new IllegalArgumentException("Duplicate horizontal connected shape id: " + id);
        }

        HORIZONTAL_CONNECTED_SHAPES.put(id, new HorizontalConnectedShapeSet(createHorizontalShapeSet(none), createHorizontalShapeSet(left), createHorizontalShapeSet(right), createHorizontalShapeSet(both)));
    }

    private static HorizontalShapeSet createHorizontalShapeSet(VoxelShape north) {
        return new HorizontalShapeSet(north, rotateNorthToEast(north), rotateNorthToSouth(north), rotateNorthToWest(north));
    }

    public static HorizontalConnectedShapeSet getHorizontalConnectedShape(ResourceLocation id) {
        HorizontalConnectedShapeSet shapes = HORIZONTAL_CONNECTED_SHAPES.get(id);

        if (shapes == null) {
            throw new IllegalArgumentException("Unknown horizontal connected shape id: " + id);
        }
        return shapes;
    }

    public record HorizontalConnectedShapeSet(HorizontalShapeSet none, HorizontalShapeSet left, HorizontalShapeSet right, HorizontalShapeSet both) {
        public VoxelShape get(boolean leftConnected, boolean rightConnected, Direction facing) {
            HorizontalShapeSet selected;
            if (leftConnected && rightConnected) {
                selected = both;
            }
            else if (leftConnected) {
                selected = left;
            }
            else if (rightConnected) {
                selected = right;
            }
            else {
                selected = none;
            }
            return selected.get(facing);
        }
    }

    public static void registerVerticalConnected(ResourceLocation id, VoxelShape none, VoxelShape up, VoxelShape down, VoxelShape both) {
        VerticalConnectedShapeSet shapes = new VerticalConnectedShapeSet(createVerticalConnectedHorizontalSet(none), createVerticalConnectedHorizontalSet(up), createVerticalConnectedHorizontalSet(down), createVerticalConnectedHorizontalSet(both));
        if (VERTICAL_CONNECTED_SHAPES.putIfAbsent(id, shapes) != null) {
            throw new IllegalArgumentException("Duplicate vertical connected shape id: " + id);
        }
    }

    public static VerticalConnectedShapeSet getVerticalConnectedShape(ResourceLocation id) {
        VerticalConnectedShapeSet shapes = VERTICAL_CONNECTED_SHAPES.get(id);
        if (shapes == null) {
            throw new IllegalArgumentException("Unknown vertical connected shape id: " + id);
        }
        return shapes;
    }

    private static HorizontalShapeSet createVerticalConnectedHorizontalSet(VoxelShape north) {
        return new HorizontalShapeSet(north, rotateNorthToEast(north), rotateNorthToSouth(north), rotateNorthToWest(north));
    }

    public record VerticalConnectedShapeSet(HorizontalShapeSet none, HorizontalShapeSet up, HorizontalShapeSet down, HorizontalShapeSet both) {
        public VoxelShape get(boolean upConnected, boolean downConnected, Direction facing) {
            HorizontalShapeSet selected;
            if (upConnected && downConnected) {
                selected = both;
            } else if (upConnected) {
                selected = up;
            } else if (downConnected) {
                selected = down;
            } else {
                selected = none;
            }
            return selected.get(facing);
        }
    }


}
