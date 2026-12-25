package com.example.gilgamesh.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.resources.ResourceLocation;
import com.example.gilgamesh.MyMobEntity;

public class MyMobClient implements ClientModInitializer {

	public static final ModelLayerLocation LAYER = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("gilgamesh", "my_mob"), "main");

	@Override
	public void onInitializeClient() {
		EntityModelLayerRegistry.registerModelLayer(LAYER, MyMobModel::createBodyLayer);
		EntityRendererRegistry.register(MyMobEntity.TYPE, MyMobRenderer::new);
	}
}
