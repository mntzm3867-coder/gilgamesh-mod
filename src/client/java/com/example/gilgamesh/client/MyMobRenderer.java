package com.example.gilgamesh.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import com.example.gilgamesh.MyMobEntity;

public class MyMobRenderer extends MobRenderer<MyMobEntity, MyMobModel> {

	private static final ResourceLocation TEX = ResourceLocation.fromNamespaceAndPath("gilgamesh", "textures/entity/my_mob.png");

	public MyMobRenderer(EntityRendererProvider.Context ctx) {
		super(ctx, new MyMobModel(ctx.bakeLayer(MyMobClient.LAYER)), 0.5F);
	}

	@Override
	public ResourceLocation getTextureLocation(MyMobEntity entity) {
		return TEX;
	}
}
