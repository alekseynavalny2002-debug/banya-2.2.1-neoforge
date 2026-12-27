package ru.banya;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(Banya.MODID)
public class Banya {
    public static final String MODID = "banya";

    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, MODID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, MODID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MODID);
    private static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    public static final DeferredHolder<Block, Block> STOVE = BLOCKS.register("banya_stove",
            () -> new StoveBlock(BlockBehaviour.Properties.of().strength(3.5F).sound(SoundType.STONE)
                    .lightLevel(state -> state.getValue(StoveBlock.LIT) ? 13 : 0)));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<StoveBlockEntity>> STOVE_ENTITY =
            BLOCK_ENTITIES.register("banya_stove",
                    () -> BlockEntityType.Builder.of(StoveBlockEntity::new, STOVE.get()).build(null));

    public static final DeferredHolder<Item, Item> BANYA = ITEMS.register("banya",
            () -> new BanyaItem(new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> STOVE_ITEM = ITEMS.register("banya_stove",
            () -> new BlockItem(STOVE.get(), new Item.Properties()));
    public static final DeferredHolder<Item, Item> VENIK = ITEMS.register("venik",
            () -> new VenikItem(new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> HAT = ITEMS.register("banya_hat",
            () -> new HatItem(new Item.Properties().stacksTo(1)));

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = TABS.register("banya",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.banya"))
                    .icon(() -> new ItemStack(BANYA.get()))
                    .displayItems((params, output) -> {
                        output.accept(BANYA.get());
                        output.accept(STOVE_ITEM.get());
                        output.accept(VENIK.get());
                        output.accept(HAT.get());
                    })
                    .build());

    public Banya(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        BLOCK_ENTITIES.register(modEventBus);
        TABS.register(modEventBus);
        Network.register(modEventBus);
    }
}
