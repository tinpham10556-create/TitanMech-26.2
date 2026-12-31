package com.titanmech;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

public class TitanMech implements ModInitializer {
    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath("titanmech", path);
    }

    private static final ResourceKey<EntityType<?>> MECH_KEY = ResourceKey.create(Registries.ENTITY_TYPE, id("mech"));
    public static final EntityType<MechEntity> MECH = Registry.register(BuiltInRegistries.ENTITY_TYPE, MECH_KEY,
            EntityType.Builder.<MechEntity>of(MechEntity::new, MobCategory.MISC)
                    .sized(2.4f, 4.5f).passengerAttachments(3.1f).clientTrackingRange(10).build(MECH_KEY));

    private static final ResourceKey<Item> CORE_KEY = ResourceKey.create(Registries.ITEM, id("titan_core"));
    public static final Item CORE = Registry.register(BuiltInRegistries.ITEM, CORE_KEY,
            new TitanCoreItem(new Item.Properties().setId(CORE_KEY).stacksTo(1).fireResistant()));

    @Override
    public void onInitialize() {
        FabricDefaultAttributeRegistry.register(MECH, MechEntity.attributes());
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(tab -> tab.accept(CORE));
        PayloadTypeRegistry.serverboundPlay().register(ActionPayload.TYPE, ActionPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(ActionPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            if (player.getVehicle() instanceof MechEntity mech && mech.getControllingPassenger() == player) {
                mech.act(player, payload.action());
            }
        });
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) ->
                !(entity.getVehicle() instanceof MechEntity) || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY));
    }
}
