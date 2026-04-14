package net.grxmrexper;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.render.entity.FlyingItemEntityRenderer;

public class DaggerModClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        // Register a renderer for the thrown dagger entity
        // FlyingItemEntityRenderer renders it as the item's sprite (like a thrown snowball)
        EntityRendererRegistry.register(
            DaggerMod.THROWN_DAGGER_ENTITY,
            FlyingItemEntityRenderer::new
        );
    }
}
