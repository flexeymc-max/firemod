package com.example.firemod;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.*;
import net.minecraft.world.item.equipment.*;
import net.minecraft.world.level.block.Block;

public class FireMod implements ModInitializer {
    static final List<Item> ALL = new ArrayList<>();

    static Identifier id(String name) {
        return Identifier.fromNamespaceAndPath("firemod", name);
    }

    static Item add(String name, Function<Item.Properties, Item> factory, Item.Properties props) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, id(name));
        Item item = factory.apply(props.setId(key).fireResistant());
        Registry.register(BuiltInRegistries.ITEM, key, item);
        ALL.add(item);
        return item;
    }

    @Override
    public void onInitialize() {
        TagKey<Item> repair = TagKey.create(Registries.ITEM, id("repairs_fire"));
        TagKey<Block> incorrect = TagKey.create(Registries.BLOCK, id("incorrect_for_fire_tool"));
        ToolMaterial tool = new ToolMaterial(incorrect, 3000, 11.0F, 5.0F, 20, repair);
        ArmorMaterial armor = new ArmorMaterial(45,
                Map.of(ArmorType.HELMET, 4, ArmorType.CHESTPLATE, 9, ArmorType.LEGGINGS, 7, ArmorType.BOOTS, 4),
                20, SoundEvents.ARMOR_EQUIP_NETHERITE, 4.0F, 0.15F, repair,
                ResourceKey.create(EquipmentAssets.ROOT_ID, id("fire")));

        add("fire_ingot", Item::new, new Item.Properties());
        add("fire_wand", FireWandItem::new, new Item.Properties().durability(500));
        add("fire_sword", Item::new, new Item.Properties().sword(tool, 3.0F, -2.4F));
        add("fire_pickaxe", Item::new, new Item.Properties().pickaxe(tool, 1.0F, -2.8F));
        add("fire_axe", p -> new AxeItem(tool, 5.0F, -3.0F, p), new Item.Properties());
        add("fire_shovel", p -> new ShovelItem(tool, 1.5F, -3.0F, p), new Item.Properties());
        add("fire_hoe", p -> new HoeItem(tool, -4.0F, 0.0F, p), new Item.Properties());
        for (ArmorType type : new ArmorType[] {ArmorType.HELMET, ArmorType.CHESTPLATE, ArmorType.LEGGINGS, ArmorType.BOOTS}) {
            add("fire_" + type.getName(), Item::new,
                    new Item.Properties().humanoidArmor(armor, type).durability(type.getDurability(45)));
        }

        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, id("fire_tab"), FabricCreativeModeTab.builder()
                .title(Component.translatable("itemGroup.firemod"))
                .icon(() -> new ItemStack(ALL.get(1)))
                .displayItems((params, output) -> ALL.forEach(output::accept))
                .build());
    }
}
