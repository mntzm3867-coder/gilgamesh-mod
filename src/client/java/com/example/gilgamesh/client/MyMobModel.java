package com.example.gilgamesh.client;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import com.example.gilgamesh.MyMobEntity;

public class MyMobModel extends HierarchicalModel<MyMobEntity> {

	private ModelPart mfFind(ModelPart p, String name) {
		if (p.hasChild(name)) return p.getChild(name);
		for (ModelPart c : p.getAllParts().values()) {
			ModelPart r = mfFind(c, name);
			if (r != null) return r;
		}
		return null;
	}
	private final ModelPart root;
	private final ModelPart p_head;
	private final ModelPart p_legL;
	private final ModelPart p_legR;
	private final ModelPart p_armL;
	private final ModelPart p_armR;

public MyMobModel(ModelPart root) {
		this.root = root;
		this.p_head = mfFind(root, "head");
		this.p_legL = mfFind(root, "legL");
		this.p_legR = mfFind(root, "legR");
		this.p_armL = mfFind(root, "armL");
		this.p_armR = mfFind(root, "armR");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition bodyRef = root.addOrReplaceChild("body",
			CubeListBuilder.create().texOffs(0, 0).addBox(-4.000F, 0.000F, -2.000F, 8.000F, 12.000F, 4.000F),
			PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.0000F, 0.0000F, 0.0000F));
		PartDefinition legLRef = root.addOrReplaceChild("legL",
			CubeListBuilder.create().texOffs(88, 0).addBox(-2.000F, -12.000F, -2.000F, 4.000F, 12.000F, 4.000F),
			PartPose.offsetAndRotation(-2.000F, 12.000F, 0.000F, 0.0000F, 0.0000F, 0.0000F));
		PartDefinition legRRef = root.addOrReplaceChild("legR",
			CubeListBuilder.create().texOffs(104, 0).addBox(0.000F, -12.000F, -2.000F, 4.000F, 12.000F, 4.000F),
			PartPose.offsetAndRotation(2.000F, 12.000F, 0.000F, 0.0000F, 0.0000F, 0.0000F));
		PartDefinition headRef = bodyRef.addOrReplaceChild("head",
			CubeListBuilder.create().texOffs(24, 0).addBox(-4.000F, -8.000F, -4.000F, 8.000F, 8.000F, 8.000F),
			PartPose.offsetAndRotation(0.000F, 12.000F, 0.000F, 0.0000F, 0.0000F, 0.0000F));
		PartDefinition armLRef = bodyRef.addOrReplaceChild("armL",
			CubeListBuilder.create().texOffs(56, 0).addBox(-2.000F, -10.000F, -2.000F, 4.000F, 12.000F, 4.000F),
			PartPose.offsetAndRotation(-6.000F, 10.000F, 0.000F, 0.0000F, 0.0000F, 0.0000F));
		PartDefinition armRRef = bodyRef.addOrReplaceChild("armR",
			CubeListBuilder.create().texOffs(72, 0).addBox(0.000F, -10.000F, -2.000F, 4.000F, 12.000F, 4.000F),
			PartPose.offsetAndRotation(6.000F, 10.000F, 0.000F, 0.0000F, 0.0000F, 0.0000F));
		return LayerDefinition.create(mesh, 32, 16);
	}

	@Override
	public ModelPart root() {
		return this.root;
	}

	@Override
	public void setupAnim(MyMobEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw, float headPitch) {
		this.p_head.yRot = headYaw * 0.017453292F;
		this.p_head.xRot = headPitch * 0.017453292F;
		float swing = limbSwing * 0.6662F;
		this.p_legL.xRot = Mth.cos(swing) * 1.4F * limbSwingAmount;
		this.p_legR.xRot = Mth.cos(swing + 3.1415927F) * 1.4F * limbSwingAmount;
		this.p_armL.xRot = Mth.cos(swing + 3.1415927F) * 0.9F * limbSwingAmount;
		this.p_armR.xRot = Mth.cos(swing) * 0.9F * limbSwingAmount;
		mfAnim(entity, limbSwing, limbSwingAmount);
	}

	/* أسماء العظام المتحركة — الحركات المفتاحية تُطبَّق فوق الوضعية الأساس */
	private static final String[] ANIM_BONES = {"body","head","armL","armR","legL","legR"};
	private static final float[] ANIM_IDLE = {
		0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 1f, 0f, 0f, 0f, 0f, 0f, 
		0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f
	};
	private static final float[] ANIM_WALK = {
		0f, 0f, 0f, 0f, 0f, 0f, 0f, 30f, 0f, 0f, -30f, 0f, 0f, -40f, 0f, 0f, 40f, 0f, 0f, 0.5f, 0f, 0f, 0f, 
		0f, 0f, 0f, -30f, 0f, 0f, 30f, 0f, 0f, 40f, 0f, 0f, -40f, 0f, 0f, 1f, 0f, 0f, 0f, 0f, 0f, 0f, 30f, 
		0f, 0f, -30f, 0f, 0f, -40f, 0f, 0f, 40f, 0f, 0f
	};
	private static final float[] ANIM_ATTACK = {
		0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0.4f, 0f, 0f, 0f, -15f, 
		0f, 0f, -130f, 0f, 0f, -130f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 1f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 
		0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f
	};
	private static final float ANIM_IDLE_LEN = 0.9333F; /* ثوانٍ للدورة */
	private static final float ANIM_WALK_LEN = 0.8F;
	private static final float ANIM_ATTACK_LEN = 0.55F;

	private static void sampleAnim(float[] kf, float time, boolean loop, float len, float[] out) {
		int nb = ANIM_BONES.length;
		int stride = 1 + nb * 3;
		int frames = kf.length / stride;
		if (frames == 0) return;
		float tt = loop && len > 1e-4f ? (time % len) : Math.min(time, len);
		if (tt <= kf[0]) {
			for (int i = 0; i < nb * 3; i++) out[i] = kf[1 + i];
			return;
		}
		for (int f = 0; f + 1 < frames; f++) {
			float t0 = kf[f * stride], t1 = kf[(f + 1) * stride];
			if (tt >= t0 && tt <= t1) {
				float a = (t1 - t0) <= 1e-6f ? 0f : (tt - t0) / (t1 - t0);
				for (int i = 0; i < nb * 3; i++) out[i] = kf[f * stride + 1 + i] * (1f - a) + kf[(f + 1) * stride + 1 + i] * a;
				return;
			}
		}
		int last = (frames - 1) * stride + 1;
		for (int i = 0; i < nb * 3; i++) out[i] = kf[last + i];
	}

	private ModelPart mfFind(ModelPart p, String name) {
		if (p.hasChild(name)) return p.getChild(name);
		for (ModelPart c : p.getAllParts().values()) {
			ModelPart r = mfFind(c, name);
			if (r != null) return r;
		}
		return null;
	}

	private void applyBones(float[] angles, float scale) {
		for (int b = 0; b < ANIM_BONES.length; b++) {
			ModelPart part = this.mfFind(this.root, ANIM_BONES[b]);
			if (part == null) continue;
			part.xRot += angles[b * 3] * 0.017453292F * scale;
			part.yRot += angles[b * 3 + 1] * 0.017453292F * scale;
			part.zRot += angles[b * 3 + 2] * 0.017453292F * scale;
		}
	}

	private void mfAnim(MyMobEntity entity, float limbSwing, float limbSwingAmount) {
		float[] out = new float[ANIM_BONES.length * 3];
		float idleTime = (entity.tickCount % 56) / 56.0F * ANIM_IDLE_LEN;
		sampleAnim(ANIM_IDLE, idleTime, true, ANIM_IDLE_LEN, out);
		applyBones(out, 1.0F);
		if (limbSwingAmount > 0.01F) {
			float phase = limbSwing * 0.6662F;
			float walkTime = ((phase / 6.2831855F) % 1.0F + 1.0F) % 1.0F * ANIM_WALK_LEN;
			sampleAnim(ANIM_WALK, walkTime, true, ANIM_WALK_LEN, out);
			applyBones(out, limbSwingAmount);
		}
		float attackProgress = entity.getAttackAnim(1.0F);
		if (attackProgress > 0.01F) {
			sampleAnim(ANIM_ATTACK, attackProgress * ANIM_ATTACK_LEN, false, ANIM_ATTACK_LEN, out);
			applyBones(out, attackProgress);
		}
	}
}
