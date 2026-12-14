package com.example.orbitalportalcannon;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public final class OrbitalPortalCannonItem extends Item {
    private static final int PORTAL_HEIGHT_ABOVE = 20;
    private static final int TNT_COUNT = 50;

    public OrbitalPortalCannonItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<net.minecraft.network.chat.Component> adder, TooltipFlag flag) {
        adder.accept(Component.literal("Right-click: opens a permanent nether portal")
                .withStyle(ChatFormatting.LIGHT_PURPLE));
        adder.accept(Component.literal("20 blocks above you and rains 50 primed TNT!")
                .withStyle(ChatFormatting.LIGHT_PURPLE));
        adder.accept(Component.literal("Single use - breaks after firing.")
                .withStyle(ChatFormatting.RED));
    }

    @Override
    public InteractionResult use(Level level, net.minecraft.world.entity.player.Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.SUCCESS;
        }

        fire(serverLevel, player, stack);

        player.swing(hand, SwingAnimation.DEFAULT, true);
        return InteractionResult.SUCCESS_SERVER;
    }

    private void fire(ServerLevel level, net.minecraft.world.entity.player.Player player, ItemStack stack) {
        java.util.Random random = new java.util.Random();
        Vec3 center = player.position();

        // Nether portal frame 20 blocks above the player, permanent (no frame removal logic,
        // and the portal block itself never breaks by itself).
        buildPortal(level, random, center);

        // 50 primed TNT launched outward from above the player.
        for (int i = 0; i < TNT_COUNT; i++) {
            PrimedTnt tnt = new PrimedTnt(level, center.x, center.y + 3.0 + random.nextDouble() * 2.0, center.z, player);
            // random outward launch direction
            double angle = random.nextDouble() * Math.PI * 2.0;
            double speed = 0.6 + random.nextDouble() * 0.8;
            tnt.setDeltaMovement(
                    Math.cos(angle) * speed,
                    1.0 + random.nextDouble() * 0.6,
                    Math.sin(angle) * speed);
            tnt.setFuse(40 + random.nextInt(60));
            level.addFreshEntity(tnt);
        }

        level.playSound(null, center.x, center.y, center.z, SoundEvents.GENERIC_EXPLODE.value(),
                SoundSource.BLOCKS, 2.0f, 0.8f);

        // Normal block-damaging explosions come from the primed TNT itself; nothing extra needed.

        // One-use: break the rod after firing.
        player.sendSystemMessage(Component.literal("The Orbital Portal Cannon shatters after firing!")
                .withStyle(ChatFormatting.RED));
        stack.setCount(0);
    }

    private void buildPortal(ServerLevel level, java.util.Random random, Vec3 center) {
        int baseX = (int) Math.floor(center.x);
        int baseY = (int) Math.floor(center.y) + PORTAL_HEIGHT_ABOVE;
        int baseZ = (int) Math.floor(center.z);

        // Platform of obsidian to hold the portal in the air
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                BlockPos pos = new BlockPos(baseX + dx, baseY - 1, baseZ + dz);
                if (level.getBlockState(pos).isAir()) {
                    level.setBlock(pos, Blocks.OBSIDIAN.defaultBlockState(), 3);
                }
            }
        }

        // 3x4 portal frame in the X axis, standing on the platform
        int width = 3;
        int height = 4;
        for (int dx = 0; dx < width; dx++) {
            for (int dy = 0; dy < height; dy++) {
                boolean isEdge = dx == 0 || dx == width - 1 || dy == 0 || dy == height - 1;
                BlockPos pos = new BlockPos(baseX + dx, baseY + dy, baseZ);
                if (isEdge) {
                    level.setBlock(pos, Blocks.OBSIDIAN.defaultBlockState(), 3);
                } else {
                    BlockState portal = Blocks.NETHER_PORTAL.defaultBlockState()
                            .setValue(NetherPortalBlock.AXIS, Direction.Axis.X);
                    level.setBlock(pos, portal, 3);
                }
            }
        }
    }
}
