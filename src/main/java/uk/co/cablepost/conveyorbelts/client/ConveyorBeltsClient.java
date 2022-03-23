package uk.co.cablepost.conveyorbelts.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendereregistry.v1.BlockEntityRendererRegistry;
import net.fabricmc.fabric.api.client.screenhandler.v1.ScreenRegistry;
import uk.co.cablepost.conveyorbelts.ConveyorBelts;
import uk.co.cablepost.conveyorbelts.GlobalStorage;
import uk.co.cablepost.conveyorbelts.block.ConveyorBelt;
import uk.co.cablepost.conveyorbelts.blockEntityRenderer.ConveyorBeltBlockEntityRenderer;
import uk.co.cablepost.conveyorbelts.screen.ConveyorBeltScreen;
import uk.co.cablepost.conveyorbelts.screen.FilterConveyorBeltScreen;

import java.util.Map;

@Environment(EnvType.CLIENT)
public class ConveyorBeltsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ScreenRegistry.register(ConveyorBelts.CONVEYOR_BELT_SCREEN_HANDLER, ConveyorBeltScreen::new);
        //BlockEntityRendererRegistry.INSTANCE.register(ConveyorBelts.CONVEYOR_BELT_BLOCK_ENTITY, ConveyorBeltBlockEntityRenderer::new);

        //BlockEntityRendererRegistry.INSTANCE.register(ConveyorBelts.CONVEYOR_BELT_BLOCK_ENTITY_TIER_1, ConveyorBeltBlockEntityRenderer::new);

        ConveyorBelts main = GlobalStorage.getInstance().mainObject;
        for (Map.Entry<String, Integer> entry : main.BELT_TIERS.entrySet()) {
            BlockEntityRendererRegistry.INSTANCE.register(main.CONVEYOR_BELTS_BLOCK_ENTITIES.get(entry.getKey()), ConveyorBeltBlockEntityRenderer::new);
        }

        ScreenRegistry.register(ConveyorBelts.SLOPED_CONVEYOR_BELT_SCREEN_HANDLER, ConveyorBeltScreen::new);
        BlockEntityRendererRegistry.INSTANCE.register(ConveyorBelts.SLOPED_CONVEYOR_BELT_BLOCK_ENTITY, ConveyorBeltBlockEntityRenderer::new);

        ScreenRegistry.register(ConveyorBelts.FILTER_CONVEYOR_BELT_SCREEN_HANDLER, FilterConveyorBeltScreen::new);
        BlockEntityRendererRegistry.INSTANCE.register(ConveyorBelts.FILTER_CONVEYOR_BELT_BLOCK_ENTITY, ConveyorBeltBlockEntityRenderer::new);
    }
}
