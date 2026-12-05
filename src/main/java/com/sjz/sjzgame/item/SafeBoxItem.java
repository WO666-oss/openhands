package com.sjz.sjzgame.item;

import com.sjz.sjzgame.equipment.SafeBoxTier;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

public class SafeBoxItem extends Item {
    private final SafeBoxTier tier;

    public SafeBoxItem(SafeBoxTier tier, Properties properties) {
        super(properties);
        this.tier = tier;
    }

    public SafeBoxTier tier() {
        return tier;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.sjzgame.safe_box",
                tier.roman(), tier.columns(), tier.rows()));
    }
}
