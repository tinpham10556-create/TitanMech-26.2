package com.titanmech.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.titanmech.ActionPayload;
import com.titanmech.MechEntity;
import com.titanmech.TitanMech;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.world.phys.Vec3;

public class TitanMechClient implements ClientModInitializer {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(TitanMech.id("mech"), "main");
    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(TitanMech.id("mech"));

    private KeyMapping fire, plasma, spear, shield, overdrive, dash, slam;
    private int fuel = 60, dashWait, slamWait;
    private boolean slamming;

    private static KeyMapping key(String name, int code) {
        return KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.titanmech." + name, InputConstants.Type.KEYSYM, code, CATEGORY));
    }

    @Override
    public void onInitializeClient() {
        ModelLayerRegistry.registerModelLayer(LAYER, MechModel::createLayer);
        EntityRenderers.register(TitanMech.MECH, MechRenderer::new);
        fire = key("fire", InputConstants.KEY_R);
        plasma = key("plasma", InputConstants.KEY_G);
        spear = key("spear", InputConstants.KEY_V);
        dash = key("dash", InputConstants.KEY_X);
        shield = key("shield", InputConstants.KEY_C);
        overdrive = key("overdrive", InputConstants.KEY_B);
        slam = key("slam", InputConstants.KEY_Z);
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private static void send(int action) { ClientPlayNetworking.send(new ActionPayload(action)); }

    private static boolean pressed(KeyMapping key) {
        boolean hit = false;
        while (key.consumeClick()) hit = true;
        return hit;
    }

    private void tick(Minecraft client) {
        boolean doPlasma = pressed(plasma), doSpear = pressed(spear), doShield = pressed(shield);
        boolean doOver = pressed(overdrive), doDash = pressed(dash), doSlam = pressed(slam);
        if (client.player == null || !(client.player.getVehicle() instanceof MechEntity mech)) { slamming = false; return; }
        if (dashWait > 0) dashWait--;
        if (slamWait > 0) slamWait--;
        if (fire.isDown() && client.player.tickCount % 2 == 0) send(MechEntity.GATLING);
        if (doPlasma) send(MechEntity.PLASMA);
        if (doSpear) send(MechEntity.SPEAR);
        if (doShield) send(MechEntity.SHIELD);
        if (doOver) send(MechEntity.OVERDRIVE);
        if (doDash && dashWait == 0) {
            Vec3 look = Vec3.directionFromRotation(0, client.player.getYRot());
            mech.setDeltaMovement(mech.getDeltaMovement().add(look.x * 1.8, 0.2, look.z * 1.8));
            dashWait = 20; send(MechEntity.DASH);
        }
        if (mech.onGround()) fuel = 60;
        if (!slamming && client.options.keyJump.isDown() && fuel > 0) {
            Vec3 v = mech.getDeltaMovement(); mech.setDeltaMovement(v.x, 0.42, v.z); fuel--; send(MechEntity.JET);
        }
        if (doSlam && !mech.onGround() && slamWait == 0) slamming = true;
        if (slamming) {
            if (mech.onGround()) { slamming = false; slamWait = 60; send(MechEntity.SLAM); }
            else { Vec3 v = mech.getDeltaMovement(); mech.setDeltaMovement(v.x * 0.5, -2.0, v.z * 0.5); }
        }
    }
}
