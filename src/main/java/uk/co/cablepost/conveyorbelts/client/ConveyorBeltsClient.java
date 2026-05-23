package uk.co.cablepost.conveyorbelts.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.model.geom.ModelLayerLocation;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.lwjgl.glfw.GLFW;
import uk.co.cablepost.conveyorbelts.ConveyorBelts;
import uk.co.cablepost.conveyorbelts.blockEntityRenderer.ConveyorBeltBlockEntityRenderer;
import uk.co.cablepost.conveyorbelts.network.ConveyorBeltsNetworking;
import uk.co.cablepost.conveyorbelts.robotic_arm.base.RoboticArmBlockEntityRenderer;
import uk.co.cablepost.conveyorbelts.robotic_arm.base.RoboticArmModel;
import uk.co.cablepost.conveyorbelts.robotic_arm.base.RoboticArmScreen;
import uk.co.cablepost.conveyorbelts.robotic_arm.filter.FilterRoboticArmScreen;
import uk.co.cablepost.conveyorbelts.screen.ConveyorBeltScreen;
import uk.co.cablepost.conveyorbelts.screen.FilterConveyorBeltScreen;

public class ConveyorBeltsClient {

    public static KeyMapping beltPlacementKeyBinding;
    public static boolean invertBeltPlacement = false;


    public static final ModelLayerLocation ROBOTIC_ARM_MODEL_LAYER = new ModelLayerLocation(new ResourceLocation(ConveyorBelts.MOD_ID, "robotic_arm_model_layer"), "main");//https://discord.com/channels/507304429255393322/807617488313516032/971248602196377600

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(ConveyorBeltsClient::clientSetup);
        modEventBus.addListener(ConveyorBeltsClient::registerRenderers);
        modEventBus.addListener(ConveyorBeltsClient::registerLayerDefinitions);
        modEventBus.addListener(ConveyorBeltsClient::registerKeyMappings);
        MinecraftForge.EVENT_BUS.register(ConveyorBeltsClient.class);
    }

    private static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            // Conveyor SCREENS
            MenuScreens.register(ConveyorBelts.CONVEYOR_BELT_MENU.get(), ConveyorBeltScreen::new);
            MenuScreens.register(ConveyorBelts.FILTER_CONVEYOR_BELT_MENU.get(), FilterConveyorBeltScreen::new);

            // Arm SCREENS
            MenuScreens.register(ConveyorBelts.ROBOTIC_ARM_MENU.get(), RoboticArmScreen::new);
            MenuScreens.register(ConveyorBelts.FILTER_ROBOTIC_ARM_MENU.get(), FilterRoboticArmScreen::new);
        });
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        //==== REGULAR ====
        event.registerBlockEntityRenderer(ConveyorBelts.WOOD_CONVEYOR_BELT_BLOCK_ENTITY.get(), ConveyorBeltBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ConveyorBelts.IRON_CONVEYOR_BELT_BLOCK_ENTITY.get(), ConveyorBeltBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ConveyorBelts.GOLD_CONVEYOR_BELT_BLOCK_ENTITY.get(), ConveyorBeltBlockEntityRenderer::new);

        //==== SLOPED UP ====
        event.registerBlockEntityRenderer(ConveyorBelts.WOOD_SLOPED_CONVEYOR_BELT_UP_BLOCK_ENTITY.get(), ConveyorBeltBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ConveyorBelts.IRON_SLOPED_CONVEYOR_BELT_UP_BLOCK_ENTITY.get(), ConveyorBeltBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ConveyorBelts.GOLD_SLOPED_CONVEYOR_BELT_UP_BLOCK_ENTITY.get(), ConveyorBeltBlockEntityRenderer::new);

        //==== SLOPED DOWN ====
        event.registerBlockEntityRenderer(ConveyorBelts.WOOD_SLOPED_CONVEYOR_BELT_DOWN_BLOCK_ENTITY.get(), ConveyorBeltBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ConveyorBelts.IRON_SLOPED_CONVEYOR_BELT_DOWN_BLOCK_ENTITY.get(), ConveyorBeltBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ConveyorBelts.GOLD_SLOPED_CONVEYOR_BELT_DOWN_BLOCK_ENTITY.get(), ConveyorBeltBlockEntityRenderer::new);

        //==== FILTER ====
        event.registerBlockEntityRenderer(ConveyorBelts.WOOD_FILTER_CONVEYOR_BELT_BLOCK_ENTITY.get(), ConveyorBeltBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ConveyorBelts.IRON_FILTER_CONVEYOR_BELT_BLOCK_ENTITY.get(), ConveyorBeltBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ConveyorBelts.GOLD_FILTER_CONVEYOR_BELT_BLOCK_ENTITY.get(), ConveyorBeltBlockEntityRenderer::new);

        event.registerBlockEntityRenderer(ConveyorBelts.WOOD_ROBOTIC_ARM_BLOCK_ENTITY.get(), RoboticArmBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ConveyorBelts.IRON_ROBOTIC_ARM_BLOCK_ENTITY.get(), RoboticArmBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ConveyorBelts.GOLD_ROBOTIC_ARM_BLOCK_ENTITY.get(), RoboticArmBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ConveyorBelts.NETHERITE_ROBOTIC_ARM_BLOCK_ENTITY.get(), RoboticArmBlockEntityRenderer::new);

        event.registerBlockEntityRenderer(ConveyorBelts.WOOD_FILTER_ROBOTIC_ARM_BLOCK_ENTITY.get(), RoboticArmBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ConveyorBelts.IRON_FILTER_ROBOTIC_ARM_BLOCK_ENTITY.get(), RoboticArmBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ConveyorBelts.GOLD_FILTER_ROBOTIC_ARM_BLOCK_ENTITY.get(), RoboticArmBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ConveyorBelts.NETHERITE_FILTER_ROBOTIC_ARM_BLOCK_ENTITY.get(), RoboticArmBlockEntityRenderer::new);
    }

    private static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(ROBOTIC_ARM_MODEL_LAYER, RoboticArmModel::getTexturedModelData);
    }

    private static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        beltPlacementKeyBinding = new KeyMapping(
                "key.conveyorbelts.belt_key", // The translation key of the keybinding's name
                InputConstants.Type.KEYSYM, // The type of the keybinding, KEYSYM for keyboard, MOUSE for mouse.
                GLFW.GLFW_KEY_R, // The keycode of the key
                "category.conveyorbelts" // The translation key of the keybinding's category.
        );
        event.register(beltPlacementKeyBinding);
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || beltPlacementKeyBinding == null) {
            return;
        }

        while (beltPlacementKeyBinding.consumeClick()) {
            onBeltKey();
        }
    }

    @SubscribeEvent
    public static void onPlayerLogin(ClientPlayerNetworkEvent.LoggingIn event) {
        invertBeltPlacement = true;
        invertBeltPlacement(false);
    }

    public static void onBeltKey(){
        Minecraft client = Minecraft.getInstance();
        if(client.player == null){
            return;
        }

        if(client.player.isShiftKeyDown()){
            cycleBeltElevationType();
        }
        else {
            invertBeltPlacement(true);
        }
    }

    public static void invertBeltPlacement(boolean sendChatMessage){
        invertBeltPlacement = !invertBeltPlacement;

        ConveyorBeltsNetworking.sendInvertBeltPlacement(invertBeltPlacement, sendChatMessage);
    }

    public static void cycleBeltElevationType(){
        ConveyorBeltsNetworking.sendCycleBeltElevationType();
    }
}
