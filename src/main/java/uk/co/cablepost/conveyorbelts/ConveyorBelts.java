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
import uk.co.cablepost.conveyorbelts.block.*;
import uk.co.cablepost.conveyorbelts.blockEntity.*;
import uk.co.cablepost.conveyorbelts.screenHandler.ConveyorBeltScreenHandler;
import uk.co.cablepost.conveyorbelts.screenHandler.FilterConveyorBeltScreenHandler;

import java.util.HashMap;
import java.util.Map;

public class ConveyorBelts implements ModInitializer {
    public static final String MOD_ID = "conveyorbelts";

    //BELT TRANSFER COOL DOWNS
    public static final int WOOD_TRANSFER_COOLDOWN = 30;
    public static final int IRON_TRANSFER_COOLDOWN = 15;
    public static final int GOLD_TRANSFER_COOLDOWN = 7;

    //BELT BLOCKS

    //==== REGULAR ====

    //wood

    public WoodConveyorBelt WOOD_CONVEYOR_BELT = new WoodConveyorBelt(FabricBlockSettings.of(Material.WOOD).strength(0.8f));
    public static final Identifier WOOD_CONVEYOR_BELT_IDENTIFIER = new Identifier(MOD_ID, "wood_conveyor_belt");
    public static BlockEntityType<WoodConveyorBeltBlockEntity> WOOD_CONVEYOR_BELT_BLOCK_ENTITY;

    //iron

    public IronConveyorBelt IRON_CONVEYOR_BELT = new IronConveyorBelt(FabricBlockSettings.of(Material.METAL).strength(0.8f));
    public static final Identifier IRON_CONVEYOR_BELT_IDENTIFIER = new Identifier(MOD_ID, "iron_conveyor_belt");
    public static BlockEntityType<IronConveyorBeltBlockEntity> IRON_CONVEYOR_BELT_BLOCK_ENTITY;

    //gold

    public GoldConveyorBelt GOLD_CONVEYOR_BELT = new GoldConveyorBelt(FabricBlockSettings.of(Material.METAL).strength(0.8f));
    public static final Identifier GOLD_CONVEYOR_BELT_IDENTIFIER = new Identifier(MOD_ID, "gold_conveyor_belt");
    public static BlockEntityType<GoldConveyorBeltBlockEntity> GOLD_CONVEYOR_BELT_BLOCK_ENTITY;

    //==== SLOPED UP ====

    public SlopedConveyorBeltUp SLOPED_CONVEYOR_BELT_UP = new SlopedConveyorBeltUp(FabricBlockSettings.of(Material.METAL).strength(0.8f));
    public static final Identifier SLOPED_CONVEYOR_BELT_UP_IDENTIFIER = new Identifier(MOD_ID, "sloped_conveyor_belt_up");
    public static BlockEntityType<SlopedConveyorBeltUpBlockEntity> SLOPED_CONVEYOR_BELT_UP_BLOCK_ENTITY;

    //==== SLOPED DOWN ====

    public SlopedConveyorBeltDown SLOPED_CONVEYOR_BELT_DOWN = new SlopedConveyorBeltDown(FabricBlockSettings.of(Material.METAL).strength(0.8f));
    public static final Identifier SLOPED_CONVEYOR_BELT_DOWN_IDENTIFIER = new Identifier(MOD_ID, "sloped_conveyor_belt_down");
    public static BlockEntityType<SlopedConveyorBeltDownBlockEntity> SLOPED_CONVEYOR_BELT_DOWN_BLOCK_ENTITY;

    //==== FILTER ====

    public FilterConveyorBelt FILTER_CONVEYOR_BELT = new FilterConveyorBelt(FabricBlockSettings.of(Material.METAL).strength(0.8f));
    public static final Identifier FILTER_CONVEYOR_BELT_IDENTIFIER = new Identifier(MOD_ID, "filter_conveyor_belt");
    public static BlockEntityType<FilterConveyorBeltBlockEntity> FILTER_CONVEYOR_BELT_BLOCK_ENTITY;

    //BELT SCREENS
    public static final ScreenHandlerType<ConveyorBeltScreenHandler> CONVEYOR_BELT_SCREEN_HANDLER = ScreenHandlerRegistry.registerSimple(new Identifier(MOD_ID, "conveyor_belt_screen"), ConveyorBeltScreenHandler::new);
    public static final ScreenHandlerType<FilterConveyorBeltScreenHandler> FILTER_CONVEYOR_BELT_SCREEN_HANDLER = ScreenHandlerRegistry.registerSimple(new Identifier(MOD_ID, "filter_conveyor_belt_screen"), FilterConveyorBeltScreenHandler::new);

    @Override
    public void onInitialize() {

        //==== REGULAR ====

        //wood

        WOOD_CONVEYOR_BELT_BLOCK_ENTITY = Registry.register(
                Registry.BLOCK_ENTITY_TYPE,
                WOOD_CONVEYOR_BELT_IDENTIFIER,
                FabricBlockEntityTypeBuilder.create(
                        WoodConveyorBeltBlockEntity::new,
                        WOOD_CONVEYOR_BELT
                ).build(null)
        );

        Registry.register(Registry.BLOCK, WOOD_CONVEYOR_BELT_IDENTIFIER, WOOD_CONVEYOR_BELT);
        Registry.register(Registry.ITEM, WOOD_CONVEYOR_BELT_IDENTIFIER, new BlockItem(WOOD_CONVEYOR_BELT, new FabricItemSettings().group(ItemGroup.REDSTONE)));

        //iron

        IRON_CONVEYOR_BELT_BLOCK_ENTITY = Registry.register(
                Registry.BLOCK_ENTITY_TYPE,
                IRON_CONVEYOR_BELT_IDENTIFIER,
                FabricBlockEntityTypeBuilder.create(
                        IronConveyorBeltBlockEntity::new,
                        IRON_CONVEYOR_BELT
                ).build(null)
        );

        Registry.register(Registry.BLOCK, IRON_CONVEYOR_BELT_IDENTIFIER, IRON_CONVEYOR_BELT);
        Registry.register(Registry.ITEM, IRON_CONVEYOR_BELT_IDENTIFIER, new BlockItem(IRON_CONVEYOR_BELT, new FabricItemSettings().group(ItemGroup.REDSTONE)));

        //gold

        GOLD_CONVEYOR_BELT_BLOCK_ENTITY = Registry.register(
                Registry.BLOCK_ENTITY_TYPE,
                GOLD_CONVEYOR_BELT_IDENTIFIER,
                FabricBlockEntityTypeBuilder.create(
                        GoldConveyorBeltBlockEntity::new,
                        GOLD_CONVEYOR_BELT
                ).build(null)
        );

        Registry.register(Registry.BLOCK, GOLD_CONVEYOR_BELT_IDENTIFIER, GOLD_CONVEYOR_BELT);
        Registry.register(Registry.ITEM, GOLD_CONVEYOR_BELT_IDENTIFIER, new BlockItem(GOLD_CONVEYOR_BELT, new FabricItemSettings().group(ItemGroup.REDSTONE)));


        //==== SLOPED UP ====

        SLOPED_CONVEYOR_BELT_UP_BLOCK_ENTITY = Registry.register(
                Registry.BLOCK_ENTITY_TYPE,
                SLOPED_CONVEYOR_BELT_UP_IDENTIFIER,
                FabricBlockEntityTypeBuilder.create(
                        SlopedConveyorBeltUpBlockEntity::new,
                        SLOPED_CONVEYOR_BELT_UP
                ).build(null)
        );
        Registry.register(Registry.BLOCK, SLOPED_CONVEYOR_BELT_UP_IDENTIFIER, SLOPED_CONVEYOR_BELT_UP);
        Registry.register(Registry.ITEM, SLOPED_CONVEYOR_BELT_UP_IDENTIFIER, new BlockItem(SLOPED_CONVEYOR_BELT_UP, new FabricItemSettings().group(ItemGroup.REDSTONE)));

        //==== SLOPED DOWN ====

        SLOPED_CONVEYOR_BELT_DOWN_BLOCK_ENTITY = Registry.register(
                Registry.BLOCK_ENTITY_TYPE,
                SLOPED_CONVEYOR_BELT_DOWN_IDENTIFIER,
                FabricBlockEntityTypeBuilder.create(
                        SlopedConveyorBeltDownBlockEntity::new,
                        SLOPED_CONVEYOR_BELT_DOWN
                ).build(null)
        );
        Registry.register(Registry.BLOCK, SLOPED_CONVEYOR_BELT_DOWN_IDENTIFIER, SLOPED_CONVEYOR_BELT_DOWN);
        Registry.register(Registry.ITEM, SLOPED_CONVEYOR_BELT_DOWN_IDENTIFIER, new BlockItem(SLOPED_CONVEYOR_BELT_DOWN, new FabricItemSettings().group(ItemGroup.REDSTONE)));

        //==== FILTER ====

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
