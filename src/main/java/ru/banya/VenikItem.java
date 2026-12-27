package ru.banya;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.Comparator;
import java.util.List;

public class VenikItem extends Item {
    public VenikItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel server) {
            StoveBlockEntity stove = StoveBlockEntity.findFor(server, player);
            if (stove != null) steam(server, stove, player);
        }
        player.getCooldowns().addCooldown(this, 20);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    private static void steam(ServerLevel level, StoveBlockEntity stove, Player user) {
        List<Player> inside = stove.playersInside(level);
        Player other = inside.stream()
                .filter(p -> p != user)
                .min(Comparator.comparingDouble((Player p) -> p.distanceToSqr(user)))
                .orElse(null);
        Player steamed = other != null ? other : user;

        level.playSound(null, steamed.blockPosition(),
                net.minecraft.sounds.SoundEvent.createVariableRangeEvent(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(Banya.MODID, "koch")),
                SoundSource.PLAYERS, 1.0F, 1.0F);
        level.sendParticles(ParticleTypes.CLOUD, steamed.getX(), steamed.getY() + 1.0, steamed.getZ(),
                12, 0.3, 0.4, 0.3, 0.01);

        if (other != null) {
            // Выглядит как обычное сообщение в чате: <Ник> коч!
            Component line = Component.translatable("chat.type.text", other.getDisplayName(), "коч!");
            inside.forEach(p -> p.sendSystemMessage(line));
        }
    }
}
