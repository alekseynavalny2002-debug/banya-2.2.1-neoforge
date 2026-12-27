package ru.banya;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;

/**
 * Builds a compact rectangular wooden sauna. The layout intentionally follows
 * the reference screenshots: stone-brick foundation, solid plank walls, one
 * small side window, a broad flat canopy roof and a straight masonry chimney.
 */
public class BanyaItem extends Item {
    public BanyaItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        if (player == null) return InteractionResult.PASS;
        if (level.isClientSide) return InteractionResult.SUCCESS;

        BlockPos origin = context.getClickedPos().relative(context.getClickedFace());
        Direction forward = context.getHorizontalDirection();
        ItemStack stack = context.getItemInHand();

        if (!player.mayUseItemAt(origin, context.getClickedFace(), stack) || !hasRoom(level, origin, forward)) {
            player.displayClientMessage(Component.translatable("message.banya.no_room"), true);
            return InteractionResult.FAIL;
        }

        build(level, origin, forward);
        if (!player.getAbilities().instabuild) stack.shrink(1);
        return InteractionResult.CONSUME;
    }

    // right spans the front wall; depth runs from the entrance toward the back wall.
    private static BlockPos at(BlockPos origin, Direction forward, int right, int up, int depth) {
        return origin.relative(forward.getClockWise(), right).relative(forward, depth).above(up);
    }

    private static boolean hasRoom(Level level, BlockPos origin, Direction forward) {
        // Complete bounding volume: 9 wide, 8 deep, 9 high (including chimney cap).
        for (int right = -4; right <= 4; right++) {
            for (int up = 0; up <= 8; up++) {
                for (int depth = 0; depth <= 7; depth++) {
                    BlockPos pos = at(origin, forward, right, up, depth);
                    if (level.isOutsideBuildHeight(pos) || !level.getBlockState(pos).canBeReplaced()) return false;
                }
            }
        }
        return true;
    }

    private static void put(Level level, BlockPos pos, BlockState state) {
        level.setBlock(pos, state, 3);
    }

    private static BlockState verticalLog() {
        return Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState()
                .setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
    }

    private static void build(Level level, BlockPos origin, Direction forward) {
        BlockState foundation = Blocks.STONE_BRICKS.defaultBlockState();
        BlockState floor = Blocks.SPRUCE_PLANKS.defaultBlockState();
        BlockState wall = Blocks.SPRUCE_PLANKS.defaultBlockState();
        BlockState corner = verticalLog();
        BlockState roofFill = Blocks.DARK_OAK_SLAB.defaultBlockState();
        BlockState roofTrim = Blocks.DARK_OAK_PLANKS.defaultBlockState();

        // 1) Continuous stone-brick foundation under the whole cabin.
        for (int right = -3; right <= 3; right++) {
            for (int depth = 1; depth <= 6; depth++) {
                put(level, at(origin, forward, right, 0, depth), foundation);
                put(level, at(origin, forward, right, 1, depth), floor);
            }
        }

        // 2) Solid rectangular walls. Four stripped-log corner posts run up to the roof.
        for (int up = 2; up <= 4; up++) {
            for (int right = -3; right <= 3; right++) {
                for (int depth = 1; depth <= 6; depth++) {
                    boolean perimeter = Math.abs(right) == 3 || depth == 1 || depth == 6;
                    if (!perimeter) continue;
                    boolean isCorner = Math.abs(right) == 3 && (depth == 1 || depth == 6);
                    BlockState state = isCorner ? corner : wall;

                    // Centered entrance in the front wall.
                    if (depth == 1 && right == 0 && (up == 2 || up == 3)) {
                        state = Blocks.AIR.defaultBlockState();
                    }
                    // The single small 1x1 window is on the right side only.
                    if (right == 3 && depth == 3 && up == 3) {
                        state = Blocks.GLASS.defaultBlockState();
                    }
                    put(level, at(origin, forward, right, up, depth), state);
                }
            }
        }

        // Corner timber continues down the outside face, making the frame visible.
        for (int up = 1; up <= 4; up++) {
            for (int right : new int[]{-3, 3}) {
                for (int depth : new int[]{1, 6}) {
                    put(level, at(origin, forward, right, up, depth), corner);
                }
            }
        }

        // 3) Flat, continuous canopy roof with a wide overhang on every side.
        // Inner roof is slab-thin; the outer ring is full dark-oak plank trim.
        for (int right = -4; right <= 4; right++) {
            for (int depth = 0; depth <= 7; depth++) {
                boolean edge = Math.abs(right) == 4 || depth == 0 || depth == 7;
                put(level, at(origin, forward, right, 5, depth), edge ? roofTrim : roofFill);
            }
        }

        // Extra fascia along the front and back edges gives the canopy a distinct visor.
        for (int right = -4; right <= 4; right++) {
            put(level, at(origin, forward, right, 4, 0),
                    Blocks.DARK_OAK_STAIRS.defaultBlockState()
                            .setValue(StairBlock.FACING, forward.getOpposite())
                            .setValue(StairBlock.HALF, Half.TOP));
            put(level, at(origin, forward, right, 4, 7),
                    Blocks.DARK_OAK_STAIRS.defaultBlockState()
                            .setValue(StairBlock.FACING, forward)
                            .setValue(StairBlock.HALF, Half.TOP));
        }

        // Four slim spruce-fence posts support the roof overhang from the ground.
        for (int right : new int[]{-4, 4}) {
            for (int depth : new int[]{0, 7}) {
                for (int up = 0; up <= 4; up++) {
                    put(level, at(origin, forward, right, up, depth), Blocks.SPRUCE_FENCE.defaultBlockState());
                }
            }
        }

        // Simple entrance step, centered below the door.
        put(level, at(origin, forward, 0, 0, 0),
                Blocks.SPRUCE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, forward));

        // 4) Spruce door, explicitly set as a correct two-block door.
        BlockState door = Blocks.SPRUCE_DOOR.defaultBlockState()
                .setValue(DoorBlock.FACING, forward)
                .setValue(DoorBlock.HINGE, DoorHingeSide.LEFT)
                .setValue(DoorBlock.OPEN, false)
                .setValue(DoorBlock.POWERED, false);
        put(level, at(origin, forward, 0, 2, 1), door.setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER));
        put(level, at(origin, forward, 0, 3, 1), door.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));

        // 5) Benches down both side walls, with simple wooden back rests.
        for (int depth = 2; depth <= 5; depth++) {
            put(level, at(origin, forward, -2, 2, depth), Blocks.SPRUCE_SLAB.defaultBlockState());
            put(level, at(origin, forward, 2, 2, depth), Blocks.SPRUCE_SLAB.defaultBlockState());
        }

        // Hanging lantern under the roof, near the middle of the room.
        put(level, at(origin, forward, 0, 4, 3),
                Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));

        // 6) Stove centered against the back wall. The stone-brick chimney rises
        // directly from the stove, passes through the roof and ends above it.
        int stoveRight = 0;
        int stoveDepth = 5;
        put(level, at(origin, forward, stoveRight, 2, stoveDepth),
                Banya.STOVE.get().defaultBlockState().setValue(StoveBlock.FACING, forward.getOpposite()));

        for (int up = 3; up <= 7; up++) {
            put(level, at(origin, forward, stoveRight, up, stoveDepth), foundation);
        }

        // Stone cap around the smoke outlet, like the reference chimney crown.
        for (int right = -1; right <= 1; right++) {
            for (int depth = 4; depth <= 6; depth++) {
                if (right == 0 && depth == stoveDepth) continue;
                put(level, at(origin, forward, right, 8, depth), Blocks.STONE_BRICK_SLAB.defaultBlockState());
            }
        }
    }
}
