package net.grxmrexper;

import net.grxmrexper.entity.ThrownDaggerEntity;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.component.ComponentType;
import net.minecraft.component.type.AttributeModifierSlot;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributeModifier.Operation;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DaggerMod implements ModInitializer {

    public static final String MOD_ID = "daggermod";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static Item DAGGER_ITEM;
    public static EntityType<ThrownDaggerEntity> THROWN_DAGGER_ENTITY;

    public static ComponentType<Long> LAST_THROW_KEY;
    public static ComponentType<Long> LAST_TELEPORT_KEY;

    @Override
    public void onInitialize() {
        LOGGER.info("Dagger Mod initializing...");

        LAST_THROW_KEY = Registry.register(
                Registries.DATA_COMPONENT_TYPE,
                Identifier.of(MOD_ID, "last_throw"),
                ComponentType.<Long>builder()
                        .codec(com.mojang.serialization.Codec.LONG)
                        .build()
        );

        LAST_TELEPORT_KEY = Registry.register(
                Registries.DATA_COMPONENT_TYPE,
                Identifier.of(MOD_ID, "last_teleport"),
                ComponentType.<Long>builder()
                        .codec(com.mojang.serialization.Codec.LONG)
                        .build()
        );

        // EntityType.Builder.build() now requires a RegistryKey in 1.21.2+
        RegistryKey<EntityType<?>> thrownDaggerKey = RegistryKey.of(
                RegistryKeys.ENTITY_TYPE,
                Identifier.of(MOD_ID, "thrown_dagger")
        );

        THROWN_DAGGER_ENTITY = Registry.register(
                Registries.ENTITY_TYPE,
                thrownDaggerKey,
                EntityType.Builder.<ThrownDaggerEntity>create(ThrownDaggerEntity::new, SpawnGroup.MISC)
                        .dimensions(0.25f, 0.25f)
                        .build(thrownDaggerKey)
        );

        RegistryKey<Item> daggerKey = RegistryKey.of(
                RegistryKeys.ITEM,
                Identifier.of(MOD_ID, "dagger")
        );

        DAGGER_ITEM = Registry.register(
                Registries.ITEM,
                daggerKey,
                new Dagger(new Item.Settings()
                        .maxCount(1)
                        .registryKey(daggerKey)
                        .attributeModifiers(buildAttributeModifiers())
                )
        );

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT).register(entries -> {
            entries.add(DAGGER_ITEM);
        });

        LOGGER.info("Dagger Mod initialized!");
    }

    private static AttributeModifiersComponent buildAttributeModifiers() {
        return AttributeModifiersComponent.builder()
                .add(
                        EntityAttributes.ATTACK_DAMAGE,
                        new EntityAttributeModifier(
                                Identifier.of(MOD_ID, "dagger_attack_damage"),
                                14.0,
                                Operation.ADD_VALUE
                        ),
                        AttributeModifierSlot.MAINHAND
                )
                .add(
                        EntityAttributes.ATTACK_SPEED,
                        new EntityAttributeModifier(
                                Identifier.of(MOD_ID, "dagger_attack_speed"),
                                -2.0,
                                Operation.ADD_VALUE
                        ),
                        AttributeModifierSlot.MAINHAND
                )
                .build();
    }
}