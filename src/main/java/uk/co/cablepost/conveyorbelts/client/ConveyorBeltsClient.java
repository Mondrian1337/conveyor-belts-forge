package uk.co.cablepost.conveyorbelts.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendereregistry.v1.BlockEntityRendererRegistry;
import net.fabricmc.fabric.api.client.screenhandler.v1.ScreenRegistry;
import uk.co.cablepost.conveyorbelts.ConveyorBelts;
import uk.co.cablepost.conveyorbelts.blockEntityRenderer.ConveyorBeltBlockEntityRenderer;
import uk.co.cablepost.conveyorbelts.screen.ConveyorBeltScreen;
import uk.co.cablepost.conveyorbelts.screen.FilterConveyorBeltScreen;

@Environment(EnvType.CLIENT)
public class ConveyorBeltsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ScreenRegistry.register(ConveyorBelts.CONVEYOR_BELT_SCREEN_HANDLER, ConveyorBeltScreen::new);
        BlockEntityRendererRegistry.INSTANCE.register(ConveyorBelts.CONVEYOR_BELT_BLOCK_ENTITY, ConveyorBeltBlockEntityRenderer::new);

        ScreenRegistry.register(ConveyorBelts.SLOPED_CONVEYOR_BELT_SCREEN_HANDLER, ConveyorBeltScreen::new);
        BlockEntityRendererRegistry.INSTANCE.register(ConveyorBelts.SLOPED_CONVEYOR_BELT_BLOCK_ENTITY, ConveyorBeltBlockEntityRenderer::new);

        ScreenRegistry.register(ConveyorBelts.FILTER_CONVEYOR_BELT_SCREEN_HANDLER, FilterConveyorBeltScreen::new);
        BlockEntityRendererRegistry.INSTANCE.register(ConveyorBelts.FILTER_CONVEYOR_BELT_BLOCK_ENTITY, ConveyorBeltBlockEntityRenderer::new);
    }
}
