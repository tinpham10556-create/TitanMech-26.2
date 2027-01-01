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
        public final float[] anim = new float[MechEntity.ANIMS];
        public int flags;
        public float aim;
        public boolean cockpit;
    }

    private final ModelPart torso, head, leftLeg, rightLeg, leftShin, rightShin, leftFoot, rightFoot;
    private final ModelPart rightArm, leftArm, gunArm, barrels, clawArm, spear, fingerA, fingerB, fingerC;

    public MechModel(ModelPart root) {
        super(root);
        torso = root.getChild("torso");
        head = torso.getChild("head");
        leftLeg = root.getChild("left_leg"); rightLeg = root.getChild("right_leg");
        leftShin = leftLeg.getChild("shin"); rightShin = rightLeg.getChild("shin");
        leftFoot = leftShin.getChild("foot"); rightFoot = rightShin.getChild("foot");
        rightArm = root.getChild("right_arm"); leftArm = root.getChild("left_arm");
        gunArm = rightArm.getChild("forearm"); barrels = gunArm.getChild("barrels");
        clawArm = leftArm.getChild("forearm"); spear = clawArm.getChild("spear");
        fingerA = clawArm.getChild("finger_a"); fingerB = clawArm.getChild("finger_b"); fingerC = clawArm.getChild("finger_c");
    }

    private static CubeListBuilder yellow(CubeListBuilder b) { return b.texOffs(0, 0); }
    private static CubeListBuilder dark(CubeListBuilder b) { return b.texOffs(64, 0); }
    private static CubeListBuilder hazard(CubeListBuilder b) { return b.texOffs(0, 32); }
    private static CubeListBuilder rust(CubeListBuilder b) { return b.texOffs(64, 32); }
    private static CubeListBuilder red(CubeListBuilder b) { return b.texOffs(0, 64); }
    private static CubeListBuilder glow(CubeListBuilder b) { return b.texOffs(64, 64); }
    private static CubeListBuilder cubes() { return CubeListBuilder.create(); }

    private static void finger(PartDefinition hand, String name, float x, float z) {
        CubeListBuilder f = cubes();
        yellow(f).addBox(-1, 0, -1, 2, 6, 2).addBox(-1, 5, -1.5f, 2, 2, 2);
        hand.addOrReplaceChild(name, f, PartPose.offset(x, 9, z));
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition(); PartDefinition root = mesh.getRoot();
        for (int s : new int[] {1, -1}) {
            CubeListBuilder thigh = cubes();
            yellow(thigh).addBox(-2.5f, 0, -2.5f, 5, 7, 5);
            dark(thigh).addBox(-3, -1, -1.5f, 6, 3, 3);
            PartDefinition leg = root.addOrReplaceChild(s > 0 ? "left_leg" : "right_leg", thigh, PartPose.offset(5 * s, 6, 0));
            CubeListBuilder shin = cubes();
            dark(shin).addBox(-2, -1, -2, 4, 4, 4).addBox(-2, 7, -2, 4, 2, 4);
            yellow(shin).addBox(-3, 2, -3.5f, 6, 6, 6);
            rust(shin).addBox(-1, 1, 2.5f, 2, 7, 2);
            PartDefinition lower = leg.addOrReplaceChild("shin", shin, PartPose.offset(0, 7, 0));
            CubeListBuilder foot = cubes();
            yellow(foot).addBox(-4, 0, -6, 8, 3, 10).addBox(-4, 1, -8, 3, 2, 2).addBox(1, 1, -8, 3, 2, 2);
            lower.addOrReplaceChild("foot", foot, PartPose.offset(0, 8, 0));
        }
        CubeListBuilder body = cubes();
        dark(body).addBox(-5, -2, -3, 10, 4, 6).addBox(-7, -14, -5, 14, 12, 10).addBox(-6, -22, 1, 3, 8, 3).addBox(3, -22, 1, 3, 8, 3);
        yellow(body).addBox(-8, -14, -5.5f, 4, 8, 2).addBox(4, -14, -5.5f, 4, 8, 2);
        rust(body).addBox(-5, -13, 4, 10, 10, 3).addBox(-4, -3.5f, -5.5f, 8, 2, 1);
        glow(body).addBox(-2.5f, -10, -5.6f, 5, 5, 1).addBox(-2, -10, 6.5f, 4, 4, 1);
        dark(body).addBox(-1.5f, -10, -6, 1, 5, 1).addBox(0.5f, -10, -6, 1, 5, 1);
        PartDefinition chest = root.addOrReplaceChild("torso", body, PartPose.offset(0, 6, 0));

        CubeListBuilder skull = cubes();
        yellow(skull).addBox(-3.5f, -6, -6, 7, 6, 6);
        dark(skull).addBox(-2.5f, -5, -6.3f, 5, 4, 1);
        red(skull).addBox(-1.5f, -4.5f, -6.7f, 3, 3, 1);
        chest.addOrReplaceChild("head", skull, PartPose.offset(0, -13, 0));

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
        yellow(claw).addBox(-3, 0, -3, 6, 8, 6); dark(claw).addBox(-2.5f, 8, -2.5f, 5, 2, 5);
        PartDefinition hand = left.addOrReplaceChild("forearm", claw, PartPose.offsetAndRotation(1, 6, 0, -0.6f, 0, 0));
        finger(hand, "finger_a", -2.5f, -2); finger(hand, "finger_b", 2.5f, -2); finger(hand, "finger_c", 0, 2.5f);
        CubeListBuilder lance = cubes(); glow(lance).addBox(-0.5f, 0, -0.5f, 1, 28, 1);
        hand.addOrReplaceChild("spear", lance, PartPose.offset(0, 2, 0));
        return LayerDefinition.create(mesh, 128, 128);
    }

    private static float smooth(float x) { x = Mth.clamp(x, 0, 1); return x * x * (3 - 2 * x); }

    @Override
    public void setupAnim(State s) {
        super.setupAnim(s);
        float age = s.ageInTicks;
        float power = smooth(s.anim[MechEntity.A_POWER]);
        float fire = s.anim[MechEntity.A_FIRE];
        float jet = smooth(s.anim[MechEntity.A_JET]);
        float guard = smooth(s.anim[MechEntity.A_SHIELD]);
        float dash = smooth(s.anim[MechEntity.A_DASH]);
        float kick = s.anim[MechEntity.A_KICK] * s.anim[MechEntity.A_KICK];
        float aim = s.aim * power;

        float spearLeft = s.anim[MechEntity.A_SPEAR], p = 1 - spearLeft, wind = 0, thrust = 0;
        if (spearLeft > 0) {
            if (p < 0.3f) wind = smooth(p / 0.3f);
            else if (p < 0.55f) { wind = 1 - smooth((p - 0.3f) / 0.25f); thrust = 1 - wind; }
            else thrust = 1 - smooth((p - 0.55f) / 0.45f);
        }

        float landLeft = s.anim[MechEntity.A_LAND], squash = 0;
        if (landLeft > 0) {
            float t = 1 - landLeft;
            squash = t < 0.2f ? smooth(t / 0.2f) : (1 - (t - 0.2f) / 0.8f) * (1 - (t - 0.2f) / 0.8f);
        }

        float speed = Math.min(s.walkAnimationSpeed, 1) * (1 - jet) * (1 - dash);
        float walk = s.walkAnimationPos * 0.3f, sin = Mth.sin(walk), cos = Mth.cos(walk);
        float crouch = Math.min((1 - power) + squash * 1.1f + guard * 0.4f, 1.4f) * 0.7f * (1 - jet);
        float step = 0.6f * speed * cos;
        float drop = 18 * (1 - Mth.cos(crouch)) + 18 * (1 - Mth.cos(step));

        float leftThigh = -crouch - step - 0.35f * jet - 0.7f * dash;
        float rightThigh = -crouch + step - 0.1f * jet + 0.5f * dash;
        float leftKnee = 2 * crouch + Math.max(0, -sin) * speed + 0.8f * jet + 0.4f * dash;
        float rightKnee = 2 * crouch + Math.max(0, sin) * speed + 0.6f * jet + 0.4f * dash;
        leftLeg.xRot = leftThigh; rightLeg.xRot = rightThigh;
        leftShin.xRot = leftKnee; rightShin.xRot = rightKnee;
        leftFoot.xRot = -(leftThigh + leftKnee) * (1 - jet) + 0.4f * jet;
        rightFoot.xRot = -(rightThigh + rightKnee) * (1 - jet) + 0.4f * jet;

        float breath = Mth.sin(age * 0.08f) * 0.35f * power;
        float lean = 0.1f * speed + 0.5f * dash + 0.2f * jet + 0.25f * thrust + 0.15f * squash - 0.18f * kick;
        float twist = cos * 0.1f * speed - 0.45f * wind + 0.45f * thrust + 0.25f * kick;
        torso.xRot = lean; torso.yRot = twist; torso.zRot = sin * 0.07f * speed;
        torso.y += drop + breath; leftLeg.y += drop; rightLeg.y += drop;
        if ((s.flags & MechEntity.F_OVER) != 0) torso.x += Mth.sin(age * 7) * 0.2f;

        head.yRot = (Mth.sin(age * 0.035f) * 0.3f * (1 - fire) - twist) * power;
        head.xRot = aim * 0.6f + 0.55f * (1 - power) - lean * 0.6f;

        float armY = drop + breath * 1.4f + (1 - Mth.cos(lean)) * 11;
        rightArm.y += armY; leftArm.y += armY;
        rightArm.z += Mth.sin(twist) * 10 - Mth.sin(lean) * 11 + 4 * kick;
        leftArm.z += -Mth.sin(twist) * 10 - Mth.sin(lean) * 11;

        float spread = 0.04f + Mth.sin(age * 0.08f) * 0.03f + 0.4f * jet + 0.5f * squash;
        rightArm.zRot = spread - 0.4f * guard; leftArm.zRot = -spread + 0.4f * guard;
        rightArm.xRot = -cos * 0.2f * speed - 0.15f * fire - 0.5f * guard + 0.6f * dash;
        leftArm.xRot = cos * 0.35f * speed - 0.9f * guard + 0.6f * dash + 0.8f * wind - 0.3f * thrust;

        gunArm.xRot = -Mth.HALF_PI + 1.2f * (1 - power) + aim * 0.8f - 0.6f * kick - 0.6f * dash;
        gunArm.y += Mth.sin(age * 3.1f) * 0.5f * fire;
        gunArm.z += Mth.cos(age * 2.7f) * 0.35f * fire + 2 * kick;
        barrels.yRot = s.anim[MechEntity.A_SPIN];

        float elbow = -0.6f - 0.9f * wind - 0.9f * guard + 0.4f * (1 - power);
        clawArm.xRot = Mth.lerp(thrust, elbow, -Mth.HALF_PI + aim);
        float open = (0.15f + Mth.sin(age * 0.12f) * 0.1f) * power + 0.8f * wind + 0.5f * guard + 0.4f * jet + 0.6f * squash;
        fingerA.zRot = open; fingerA.xRot = -open * 0.5f;
        fingerB.zRot = -open; fingerB.xRot = -open * 0.5f;
        fingerC.xRot = open;
        spear.visible = spearLeft > 0;
        spear.yScale = Mth.clamp(p * 3, 0.1f, 1);

        torso.visible = !s.cockpit;
        if (s.cockpit) { rightArm.y -= 6; leftArm.y -= 6; rightArm.z -= 3; leftArm.z -= 3; }
    }
}
