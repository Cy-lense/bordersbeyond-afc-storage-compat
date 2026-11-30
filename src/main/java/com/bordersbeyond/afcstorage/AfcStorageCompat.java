package com.bordersbeyond.afcstorage;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.p3pp3rf1y.sophisticatedstorage.item.BarrelBlockItem;
import net.p3pp3rf1y.sophisticatedstorage.item.WoodStorageBlockItem;

import java.util.Comparator;
import java.util.List;

@Mod("bordersbeyond_afc_storage")
public final class AfcStorageCompat {
    private static final String MOD_ID = "bordersbeyond_afc_storage";
    private static final List<String> STORAGE_ITEMS = List.of(
        "chest", "barrel", "limited_barrel_1", "limited_barrel_2", "limited_barrel_3", "limited_barrel_4"
    );

    public AfcStorageCompat(IEventBus modBus) {
        DeferredRegister<CreativeModeTab> tabs = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MOD_ID);
        tabs.register("arborfirmacraft", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.bordersbeyond_afc_storage.arborfirmacraft"))
            .icon(() -> new ItemStack(BuiltInRegistries.ITEM.getOptional(
                ResourceLocation.fromNamespaceAndPath("afc", "wood/planks/mahogany")).orElse(Items.OAK_PLANKS)))
            .displayItems((parameters, output) -> {
                BuiltInRegistries.ITEM.keySet().stream()
                    .filter(id -> id.getNamespace().equals("afc"))
                    .sorted(Comparator.comparing(ResourceLocation::getPath))
                    .forEach(id -> output.accept(BuiltInRegistries.ITEM.get(id)));

                WoodType.values().filter(wood -> wood.name().startsWith("afc:"))
                    .sorted(Comparator.comparing(WoodType::name))
                    .forEach(wood -> addStorageVariants(output, wood));
            })
            .build());
        tabs.register(modBus);
    }

    private static void addStorageVariants(CreativeModeTab.Output output, WoodType wood) {
        for (String name : STORAGE_ITEMS) {
            var item = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("sophisticatedstorage", name));
            if (item instanceof WoodStorageBlockItem && BuiltInRegistries.ITEM.containsKey(
                    ResourceLocation.fromNamespaceAndPath("afc", "wood/planks/" + wood.name().substring(4)))) {
                ItemStack stack = new ItemStack(item);
                WoodStorageBlockItem.setWoodType(stack, wood);
                output.accept(stack);
                if (item instanceof BarrelBlockItem) {
                    ItemStack flat = stack.copy();
                    BarrelBlockItem.setFlatTop(flat, true);
                    output.accept(flat);
                }
            }
        }
    }
}
