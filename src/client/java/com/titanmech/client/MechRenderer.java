package com.titanmech.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.titanmech.MechEntity;
import com.titanmech.TitanMech;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

public class MechRenderer extends MobRenderer<MechEntity, MechModel.State, MechModel> {
    private static final Identifier TEXTURE = TitanMech.id("textures/entity/mech.png");

    public MechRenderer(EntityRendererProvider.Context context) {
        super(context, new MechModel(context.bakeLayer(TitanMechClient.LAYER)), 1.5f);
        RenderType glow = RenderTypes.eyes(TitanMech.id("textures/entity/mech_glow.png"));
        addLayer(new EyesLayer<MechModel.State, MechModel>(this) {
            @Override
            public RenderType renderType() { return glow; }
        });
    }

    @Override
    public MechModel.State createRenderState() { return new MechModel.State(); }

    @Override
    public void extractRenderState(MechEntity mech, MechModel.State state, float partialTick) {
        super.extractRenderState(mech, state, partialTick);
        Minecraft client = Minecraft.getInstance();
        LivingEntity pilot = mech.getControllingPassenger();
        state.flags = mech.mechFlags();
for (int i = 0; i < MechEntity.ANIMS; i++) {
state.anim[i] = Mth.lerp(partialTick, mech.animOld[i], mech.anim[i]);
}
        state.aim = pilot == null ? 0 : pilot.getXRot() * Mth.DEG_TO_RAD;
        state.cockpit = client.player != null && client.player.getVehicle() == mech
                && client.options.getCameraType().isFirstPerson();
    }

    @Override
    protected void scale(MechModel.State state, PoseStack poseStack) { poseStack.scale(1.8f, 1.8f, 1.8f); }

    @Override
    public Identifier getTextureLocation(MechModel.State state) { return TEXTURE; }
}
