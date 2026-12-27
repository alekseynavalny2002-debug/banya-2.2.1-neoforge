package ru.banya;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Ingredient;
import net.minecraft.world.item.Items;

import java.util.List;
import java.util.Map;

/** A dyeable wool sauna cap with a separate non-dyed decorative overlay. */
public class HatItem extends ArmorItem {
    private static final ArmorMaterial HAT_MATERIAL = new ArmorMaterial(
            Map.of(ArmorItem.Type.HELMET, 1),
            8,
            SoundEvents.ARMOR_EQUIP_LEATHER,
            () -> Ingredient.of(Items.WHITE_WOOL),
            List.of(
                    new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(Banya.MODID, "banya_hat"), "", true),
                    new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(Banya.MODID, "banya_hat_overlay"))
            ),
            0.0F,
            0.0F
    );

    public HatItem(Properties properties) {
        super(Holder.direct(HAT_MATERIAL), ArmorItem.Type.HELMET,
                properties.durability(ArmorItem.Type.HELMET.getDurability(8)));
    }
}
