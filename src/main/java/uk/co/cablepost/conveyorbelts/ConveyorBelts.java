package uk.co.cablepost.conveyorbelts;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.fabricmc.fabric.api.screenhandler.v1.ScreenHandlerRegistry;
import net.minecraft.block.Material;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemGroup;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.util.Identifier;
import net.minecraft.util.registry.Registry;
import uk.co.cablepost.conveyorbelts.block.ConveyorBelt;
import uk.co.cablepost.conveyorbelts.block.FilterConveyorBelt;
import uk.co.cablepost.conveyorbelts.block.SlopedConveyorBelt;
import uk.co.cablepost.conveyorbelts.blockEntity.ConveyorBeltBlockEntity;
import uk.co.cablepost.conveyorbelts.blockEntity.FilterConveyorBeltBlockEntity;
import uk.co.cablepost.conveyorbelts.blockEntity.SlopedConveyorBeltBlockEntity;
import uk.co.cablepost.conveyorbelts.screenHandler.ConveyorBeltScreenHandler;
import uk.co.cablepost.conveyorbelts.screenHandler.FilterConveyorBeltScreenHandler;

public class ConveyorBelts implements ModInitializer {
    public static final String MOD_ID = "conveyorbelts";

    public ConveyorBelt CONVEYOR_BELT = new ConveyorBelt(FabricBlockSettings.of(Material.METAL).strength(0.8f), false);
    public static final Identifier CONVEYOR_BELT_IDENTIFIER = new Identifier(MOD_ID, "conveyor_belt");
    public static BlockEntityType<ConveyorBeltBlockEntity> CONVEYOR_BELT_BLOCK_ENTITY;
    public static final ScreenHandlerType<ConveyorBeltScreenHandler> CONVEYOR_BELT_SCREEN_HANDLER = ScreenHandlerRegistry.registerSimple(CONVEYOR_BELT_IDENTIFIER, ConveyorBeltScreenHandler::new);

    public ConveyorBelt SLOPED_CONVEYOR_BELT = new SlopedConveyorBelt(FabricBlockSettings.of(Material.METAL).strength(0.8f));
    public static final Identifier SLOPED_CONVEYOR_BELT_IDENTIFIER = new Identifier(MOD_ID, "sloped_conveyor_belt");
    public static BlockEntityType<SlopedConveyorBeltBlockEntity> SLOPED_CONVEYOR_BELT_BLOCK_ENTITY;
    public static final ScreenHandlerType<ConveyorBeltScreenHandler> SLOPED_CONVEYOR_BELT_SCREEN_HANDLER = ScreenHandlerRegistry.registerSimple(SLOPED_CONVEYOR_BELT_IDENTIFIER, ConveyorBeltScreenHandler::new);

    public FilterConveyorBelt FILTER_CONVEYOR_BELT = new FilterConveyorBelt(FabricBlockSettings.of(Material.METAL).strength(0.8f));
    public static final Identifier FILTER_CONVEYOR_BELT_IDENTIFIER = new Identifier(MOD_ID, "filter_conveyor_belt");
    public static BlockEntityType<FilterConveyorBeltBlockEntity> FILTER_CONVEYOR_BELT_BLOCK_ENTITY;
    public static final ScreenHandlerType<FilterConveyorBeltScreenHandler> FILTER_CONVEYOR_BELT_SCREEN_HANDLER = ScreenHandlerRegistry.registerSimple(FILTER_CONVEYOR_BELT_IDENTIFIER, FilterConveyorBeltScreenHandler::new);

    @Override
    public void onInitialize() {
        CONVEYOR_BELT_BLOCK_ENTITY = Registry.register(
                Registry.BLOCK_ENTITY_TYPE,
                CONVEYOR_BELT_IDENTIFIER,
                FabricBlockEntityTypeBuilder.create(
                        ConveyorBeltBlockEntity::new,
                        CONVEYOR_BELT
                ).build(null)
        );
        Registry.register(Registry.BLOCK, CONVEYOR_BELT_IDENTIFIER, CONVEYOR_BELT);
        Registry.register(Registry.ITEM, CONVEYOR_BELT_IDENTIFIER, new BlockItem(CONVEYOR_BELT, new FabricItemSettings().group(ItemGroup.REDSTONE)));

        SLOPED_CONVEYOR_BELT_BLOCK_ENTITY = Registry.register(
                Registry.BLOCK_ENTITY_TYPE,
                SLOPED_CONVEYOR_BELT_IDENTIFIER,
                FabricBlockEntityTypeBuilder.create(
                        SlopedConveyorBeltBlockEntity::new,
                        SLOPED_CONVEYOR_BELT
                ).build(null)
        );
        Registry.register(Registry.BLOCK, SLOPED_CONVEYOR_BELT_IDENTIFIER, SLOPED_CONVEYOR_BELT);
        Registry.register(Registry.ITEM, SLOPED_CONVEYOR_BELT_IDENTIFIER, new BlockItem(SLOPED_CONVEYOR_BELT, new FabricItemSettings().group(ItemGroup.REDSTONE)));

        FILTER_CONVEYOR_BELT_BLOCK_ENTITY = Registry.register(
                Registry.BLOCK_ENTITY_TYPE,
                FILTER_CONVEYOR_BELT_IDENTIFIER,
                FabricBlockEntityTypeBuilder.create(
                        FilterConveyorBeltBlockEntity::new,
                        FILTER_CONVEYOR_BELT
                ).build(null)
        );
        Registry.register(Registry.BLOCK, FILTER_CONVEYOR_BELT_IDENTIFIER, FILTER_CONVEYOR_BELT);
        Registry.register(Registry.ITEM, FILTER_CONVEYOR_BELT_IDENTIFIER, new BlockItem(FILTER_CONVEYOR_BELT, new FabricItemSettings().group(ItemGroup.REDSTONE)));
    }
}
