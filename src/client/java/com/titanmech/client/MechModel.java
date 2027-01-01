package com.titanmech.client;

import com.titanmech.MechEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;

public class MechModel extends EntityModel<MechModel.State> {
    public static class State extends LivingEntityRenderState {
        public int flags; public float aim; public boolean cockpit;
    }

    private final ModelPart torso, leftLeg, rightLeg, leftShin, rightShin;
    private final ModelPart rightArm, leftArm, gunArm, barrels, clawArm, spear;

    public MechModel(ModelPart root) {
        super(root);
        torso = root.getChild("torso");
        leftLeg = root.getChild("left_leg"); rightLeg = root.getChild("right_leg");
        leftShin = leftLeg.getChild("shin"); rightShin = rightLeg.getChild("shin");
        rightArm = root.getChild("right_arm"); leftArm = root.getChild("left_arm");
        gunArm = rightArm.getChild("forearm"); barrels = gunArm.getChild("barrels");
        clawArm = leftArm.getChild("forearm"); spear = clawArm.getChild("spear");
    }

    private static CubeListBuilder yellow(CubeListBuilder b) { return b.texOffs(0, 0); }
    private static CubeListBuilder dark(CubeListBuilder b) { return b.texOffs(64, 0); }
    private static CubeListBuilder hazard(CubeListBuilder b) { return b.texOffs(0, 32); }
    private static CubeListBuilder rust(CubeListBuilder b) { return b.texOffs(64, 32); }
    private static CubeListBuilder red(CubeListBuilder b) { return b.texOffs(0, 64); }
    private static CubeListBuilder glow(CubeListBuilder b) { return b.texOffs(64, 64); }
    private static CubeListBuilder cubes() { return CubeListBuilder.create(); }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition(); PartDefinition root = mesh.getRoot();
        for (int s : new int[] {1, -1}) {
            CubeListBuilder thigh = cubes();
            yellow(thigh).addBox(-2.5f, 0, -2.5f, 5, 7, 5);
            dark(thigh).addBox(-3, -1, -1.5f, 6, 3, 3);
            PartDefinition leg = root.addOrReplaceChild(s > 0 ? "left_leg" : "right_leg", thigh, PartPose.offset(5 * s, 6, 0));
            CubeListBuilder shin = cubes();
            dark(shin).addBox(-2, -1, -2, 4, 4, 4).addBox(-2, 7, -2, 4, 2, 4);
            yellow(shin).addBox(-3, 2, -3.5f, 6, 6, 6).addBox(-4, 8, -6, 8, 3, 10).addBox(-4, 9, -8, 3, 2, 2).addBox(1, 9, -8, 3, 2, 2);
            rust(shin).addBox(-1, 1, 2.5f, 2, 7, 2);
            leg.addOrReplaceChild("shin", shin, PartPose.offset(0, 7, 0));
        }
        CubeListBuilder body = cubes();
        dark(body).addBox(-5, -2, -3, 10, 4, 6).addBox(-7, -14, -5, 14, 12, 10).addBox(-6, -22, 1, 3, 8, 3).addBox(3, -22, 1, 3, 8, 3).addBox(-2.5f, -18, -6.3f, 5, 4, 1);
        yellow(body).addBox(-8, -14, -5.5f, 4, 8, 2).addBox(4, -14, -5.5f, 4, 8, 2).addBox(-3.5f, -19, -6, 7, 6, 6);
        rust(body).addBox(-5, -13, 4, 10, 10, 3).addBox(-4, -3.5f, -5.5f, 8, 2, 1);
        red(body).addBox(-1.5f, -17.5f, -6.7f, 3, 3, 1);
        glow(body).addBox(-2.5f, -10, -5.6f, 5, 5, 1).addBox(-2, -10, 6.5f, 4, 4, 1);
        dark(body).addBox(-1.5f, -10, -6, 1, 5, 1).addBox(0.5f, -10, -6, 1, 5, 1);
        root.addOrReplaceChild("torso", body, PartPose.offset(0, 6, 0));

        CubeListBuilder rs = cubes();
        hazard(rs).addBox(-6, -5, -4, 8, 7, 8); yellow(rs).addBox(-5, -7, -3, 6, 2, 6); dark(rs).addBox(-3, 1, -2, 4, 6, 4);
        PartDefinition right = root.addOrReplaceChild("right_arm", rs, PartPose.offset(-10, -5, 0));
        CubeListBuilder gun = cubes();
        yellow(gun).addBox(-3.5f, 0, -3.5f, 7, 7, 7); rust(gun).addBox(-4, 6, -4, 8, 2, 8);
        PartDefinition forearm = right.addOrReplaceChild("forearm", gun, PartPose.offsetAndRotation(-1, 6, 0, -Mth.HALF_PI, 0, 0));
        CubeListBuilder six = cubes(); dark(six);
        for (int i = 0; i < 6; i++) { float a = i * Mth.PI / 3; six.addBox(Mth.cos(a) * 2.3f - 0.75f, 0, Mth.sin(a) * 2.3f - 0.75f, 1.5f, 10, 1.5f); }
        rust(six).addBox(-2, 5, -2, 4, 1, 4);
        forearm.addOrReplaceChild("barrels", six, PartPose.offset(0, 8, 0));

        CubeListBuilder ls = cubes();
        hazard(ls).addBox(-2, -5, -4, 8, 7, 8); yellow(ls).addBox(-1, -7, -3, 6, 2, 6); dark(ls).addBox(-1, 1, -2, 4, 6, 4);
        PartDefinition left = root.addOrReplaceChild("left_arm", ls, PartPose.offset(10, -5, 0));
        CubeListBuilder claw = cubes();
        yellow(claw).addBox(-3, 0, -3, 6, 8, 6).addBox(-3.5f, 9, -3, 2, 6, 2).addBox(1.5f, 9, -3, 2, 6, 2).addBox(-1, 9, 1.5f, 2, 5, 2).addBox(-2.5f, 14, -3, 2, 2, 2).addBox(0.5f, 14, -3, 2, 2, 2);
        dark(claw).addBox(-2.5f, 8, -2.5f, 5, 2, 5);
        PartDefinition lower = left.addOrReplaceChild("forearm", claw, PartPose.offsetAndRotation(1, 6, 0, -0.6f, 0, 0));
        CubeListBuilder lance = cubes(); glow(lance).addBox(-0.5f, 2, -0.5f, 1, 28, 1);
        lower.addOrReplaceChild("spear", lance, PartPose.ZERO);
        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(State state) {
        super.setupAnim(state);
        float speed = Math.min(state.walkAnimationSpeed, 1);
        float walk = state.walkAnimationPos * 0.35f;
        if ((state.flags & MechEntity.F_JET) != 0) { leftLeg.xRot = rightLeg.xRot = -0.25f; leftShin.xRot = rightShin.xRot = 0.7f; }
        else { leftLeg.xRot = Mth.cos(walk + Mth.PI) * 0.7f * speed; rightLeg.xRot = Mth.cos(walk) * 0.7f * speed; leftShin.xRot = Math.max(0, Mth.sin(walk)) * 0.8f * speed; rightShin.xRot = Math.max(0, -Mth.sin(walk)) * 0.8f * speed; }
        float bob = Mth.sin(state.ageInTicks * 0.08f) * 0.3f + Math.abs(Mth.sin(walk)) * speed;
        torso.y += bob; rightArm.y += bob; leftArm.y += bob;
        rightArm.xRot = Mth.cos(walk + Mth.PI) * 0.15f * speed; leftArm.xRot = Mth.cos(walk) * 0.3f * speed;
        boolean firing = (state.flags & MechEntity.F_FIRE) != 0; gunArm.xRot += state.aim * 0.7f;
        if (firing) { barrels.yRot = state.ageInTicks * 1.8f; gunArm.y += Mth.sin(state.ageInTicks * 3) * 0.4f; }
        boolean thrust = (state.flags & MechEntity.F_SPEAR) != 0;
        if (thrust) { leftArm.xRot = -0.3f; clawArm.xRot = -Mth.HALF_PI + state.aim; }
        spear.visible = thrust;
        if ((state.flags & MechEntity.F_PLASMA) != 0) { gunArm.z += 3; gunArm.xRot -= 0.3f; }
        if ((state.flags & MechEntity.F_LAND) != 0) { torso.y += 3; rightArm.y += 3; leftArm.y += 3; leftLeg.y += 2; rightLeg.y += 2; leftLeg.xRot = rightLeg.xRot = -0.5f; leftShin.xRot = rightShin.xRot = 1.0f; }
        torso.visible = !state.cockpit;
        if (state.cockpit) { rightArm.y -= 6; leftArm.y -= 6; rightArm.z -= 3; leftArm.z -= 3; }
    }
}
