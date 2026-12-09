package com.deadorbit.registry;

import com.deadorbit.DeadOrbit;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.EnumMap;
import java.util.List;
import java.util.function.Supplier;

public final class ModArmorMaterials {
    public static final DeferredRegister<ArmorMaterial> MATERIALS = DeferredRegister.create(Registries.ARMOR_MATERIAL, DeadOrbit.MODID);

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> SCAVENGER = reg("scavenger", 1, 3, 4, 2, 8, 0f, 0f, SoundEvents.ARMOR_EQUIP_LEATHER, () -> ModItems.SCRAP_METAL.get());
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> ENFORCER = reg("enforcer", 2, 5, 6, 2, 10, 1f, 0f, SoundEvents.ARMOR_EQUIP_IRON, () -> ModItems.REFINED_ALLOY.get());
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> VANGUARD = reg("vanguard", 3, 6, 8, 3, 10, 3f, 0.2f, SoundEvents.ARMOR_EQUIP_NETHERITE, () -> ModItems.REFINED_ALLOY.get());
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> LATTICE = reg("lattice", 3, 7, 9, 4, 15, 3.5f, 0.1f, SoundEvents.ARMOR_EQUIP_ELYTRA, () -> ModItems.LATTICE_THREAD.get());

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> PROTOTYPE = reg("prototype", 3, 7, 9, 4, 12, 4f, 0.15f, SoundEvents.ARMOR_EQUIP_NETHERITE, () -> ModItems.ORBITAL_PLATING.get());
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> ORBITAL = reg("orbital", 4, 8, 10, 5, 18, 5f, 0.3f, SoundEvents.ARMOR_EQUIP_NETHERITE, () -> ModItems.ORBITAL_PLATING.get());

    private static DeferredHolder<ArmorMaterial, ArmorMaterial> reg(String name, int boots, int legs, int chest, int helm, int ench, float tough, float kb,
                                                                     Holder<SoundEvent> sound, Supplier<ItemLike> repair) {
        return MATERIALS.register(name, () -> {
            EnumMap<ArmorItem.Type, Integer> def = new EnumMap<>(ArmorItem.Type.class);
            def.put(ArmorItem.Type.BOOTS, boots);
            def.put(ArmorItem.Type.LEGGINGS, legs);
            def.put(ArmorItem.Type.CHESTPLATE, chest);
            def.put(ArmorItem.Type.HELMET, helm);
            def.put(ArmorItem.Type.BODY, chest);
            return new ArmorMaterial(def, ench, sound, () -> Ingredient.of(repair.get()), List.of(new ArmorMaterial.Layer(DeadOrbit.id(name))), tough, kb);
        });
    }

    private ModArmorMaterials() {}
}
