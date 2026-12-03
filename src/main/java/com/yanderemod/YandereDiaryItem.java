package com.yanderemod;

import com.yanderemod.client.ClientHooks;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Clic derecho: abre el menu para elegir a tu companera. */
public class YandereDiaryItem extends Item {

    public YandereDiaryItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) {
            ClientHooks.openCharacterScreen();
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
