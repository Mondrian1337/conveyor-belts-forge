package uk.co.cablepost.conveyorbelts;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.fabricmc.fabric.api.screenhandler.v1.ScreenHandlerRegistry;
import net.minecraft.block.Material;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.item.ItemGroup;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.util.Identifier;
import net.minecraft.util.registry.Registry;
import uk.co.cablepost.conveyorbelts.block.*;
import uk.co.cablepost.conveyorbelts.blockEntity.*;
import uk.co.cablepost.conveyorbelts.blockItem.ConveyorBeltBockItem;
import uk.co.cablepost.conveyorbelts.screenHandler.ConveyorBeltScreenHandler;
import uk.co.cablepost.conveyorbelts.screenHandler.FilterConveyorBeltScreenHandler;

public class ConveyorBelts implements ModInitializer {
    public static final String MOD_ID = "conveyorbelts";

    //BELT TRANSFER COOL DOWNS
    public static final int WOOD_TRANSFER_COOLDOWN = 30;
    public static final int IRON_TRANSFER_COOLDOWN = 4;
    public static final int GOLD_TRANSFER_COOLDOWN = 2;

    //BELT ENTITY MOVE SPEEDS
    public static final double WOOD_ENTITY_MOVE_SPEED = 0.011f;
    public static final double IRON_ENTITY_MOVE_SPEED = 0.108f;
    public static final double GOLD_ENTITY_MOVE_SPEED = 0.375f;

    //BELT MOVE ITEMS TO CENTER SPEED
    public static final int WOOD_MOVE_TO_CENTER_SPEED = 2;
    public static final int IRON_MOVE_TO_CENTER_SPEED = 5;
    public static final int GOLD_MOVE_TO_CENTER_SPEED = 12;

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

    //wood
    public WoodSlopedConveyorBeltUp WOOD_SLOPED_CONVEYOR_BELT_UP = new WoodSlopedConveyorBeltUp(FabricBlockSettings.of(Material.WOOD).strength(0.8f));
    public static final Identifier WOOD_SLOPED_CONVEYOR_BELT_UP_IDENTIFIER = new Identifier(MOD_ID, "wood_sloped_conveyor_belt_up");
    public static BlockEntityType<WoodSlopedConveyorBeltUpBlockEntity> WOOD_SLOPED_CONVEYOR_BELT_UP_BLOCK_ENTITY;

    //iron
    public IronSlopedConveyorBeltUp IRON_SLOPED_CONVEYOR_BELT_UP = new IronSlopedConveyorBeltUp(FabricBlockSettings.of(Material.METAL).strength(0.8f));
    public static final Identifier IRON_SLOPED_CONVEYOR_BELT_UP_IDENTIFIER = new Identifier(MOD_ID, "iron_sloped_conveyor_belt_up");
    public static BlockEntityType<IronSlopedConveyorBeltUpBlockEntity> IRON_SLOPED_CONVEYOR_BELT_UP_BLOCK_ENTITY;

    //gold
    public GoldSlopedConveyorBeltUp GOLD_SLOPED_CONVEYOR_BELT_UP = new GoldSlopedConveyorBeltUp(FabricBlockSettings.of(Material.METAL).strength(0.8f));
    public static final Identifier GOLD_SLOPED_CONVEYOR_BELT_UP_IDENTIFIER = new Identifier(MOD_ID, "gold_sloped_conveyor_belt_up");
    public static BlockEntityType<GoldSlopedConveyorBeltUpBlockEntity> GOLD_SLOPED_CONVEYOR_BELT_UP_BLOCK_ENTITY;

    //==== SLOPED DOWN ====

    //wood
    public WoodSlopedConveyorBeltDown WOOD_SLOPED_CONVEYOR_BELT_DOWN = new WoodSlopedConveyorBeltDown(FabricBlockSettings.of(Material.WOOD).strength(0.8f));
    public static final Identifier WOOD_SLOPED_CONVEYOR_BELT_DOWN_IDENTIFIER = new Identifier(MOD_ID, "wood_sloped_conveyor_belt_down");
    public static BlockEntityType<WoodSlopedConveyorBeltDownBlockEntity> WOOD_SLOPED_CONVEYOR_BELT_DOWN_BLOCK_ENTITY;

    //iron
    public IronSlopedConveyorBeltDown IRON_SLOPED_CONVEYOR_BELT_DOWN = new IronSlopedConveyorBeltDown(FabricBlockSettings.of(Material.METAL).strength(0.8f));
    public static final Identifier IRON_SLOPED_CONVEYOR_BELT_DOWN_IDENTIFIER = new Identifier(MOD_ID, "iron_sloped_conveyor_belt_down");
    public static BlockEntityType<IronSlopedConveyorBeltDownBlockEntity> IRON_SLOPED_CONVEYOR_BELT_DOWN_BLOCK_ENTITY;

    //gold
    public GoldSlopedConveyorBeltDown GOLD_SLOPED_CONVEYOR_BELT_DOWN = new GoldSlopedConveyorBeltDown(FabricBlockSettings.of(Material.METAL).strength(0.8f));
    public static final Identifier GOLD_SLOPED_CONVEYOR_BELT_DOWN_IDENTIFIER = new Identifier(MOD_ID, "gold_sloped_conveyor_belt_down");
    public static BlockEntityType<GoldSlopedConveyorBeltDownBlockEntity> GOLD_SLOPED_CONVEYOR_BELT_DOWN_BLOCK_ENTITY;

    //==== FILTER ====

    //wood
    public WoodFilterConveyorBelt WOOD_FILTER_CONVEYOR_BELT = new WoodFilterConveyorBelt(FabricBlockSettings.of(Material.WOOD).strength(0.8f));
    public static final Identifier WOOD_FILTER_CONVEYOR_BELT_IDENTIFIER = new Identifier(MOD_ID, "wood_filter_conveyor_belt");
    public static BlockEntityType<WoodFilterConveyorBeltBlockEntity> WOOD_FILTER_CONVEYOR_BELT_BLOCK_ENTITY;

    //iron
    public IronFilterConveyorBelt IRON_FILTER_CONVEYOR_BELT = new IronFilterConveyorBelt(FabricBlockSettings.of(Material.METAL).strength(0.8f));
    public static final Identifier IRON_FILTER_CONVEYOR_BELT_IDENTIFIER = new Identifier(MOD_ID, "iron_filter_conveyor_belt");
    public static BlockEntityType<IronFilterConveyorBeltBlockEntity> IRON_FILTER_CONVEYOR_BELT_BLOCK_ENTITY;

    //gold
    public GoldFilterConveyorBelt GOLD_FILTER_CONVEYOR_BELT = new GoldFilterConveyorBelt(FabricBlockSettings.of(Material.METAL).strength(0.8f));
    public static final Identifier GOLD_FILTER_CONVEYOR_BELT_IDENTIFIER = new Identifier(MOD_ID, "gold_filter_conveyor_belt");
    public static BlockEntityType<GoldFilterConveyorBeltBlockEntity> GOLD_FILTER_CONVEYOR_BELT_BLOCK_ENTITY;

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
        Registry.register(Registry.ITEM, WOOD_CONVEYOR_BELT_IDENTIFIER, new ConveyorBeltBockItem(WOOD_CONVEYOR_BELT, new FabricItemSettings().group(ItemGroup.REDSTONE)));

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
        Registry.register(Registry.ITEM, IRON_CONVEYOR_BELT_IDENTIFIER, new ConveyorBeltBockItem(IRON_CONVEYOR_BELT, new FabricItemSettings().group(ItemGroup.REDSTONE)));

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
        Registry.register(Registry.ITEM, GOLD_CONVEYOR_BELT_IDENTIFIER, new ConveyorBeltBockItem(GOLD_CONVEYOR_BELT, new FabricItemSettings().group(ItemGroup.REDSTONE)));


        //==== SLOPED UP ====

        //wood

        WOOD_SLOPED_CONVEYOR_BELT_UP_BLOCK_ENTITY = Registry.register(
                Registry.BLOCK_ENTITY_TYPE,
                WOOD_SLOPED_CONVEYOR_BELT_UP_IDENTIFIER,
                FabricBlockEntityTypeBuilder.create(
                        WoodSlopedConveyorBeltUpBlockEntity::new,
                        WOOD_SLOPED_CONVEYOR_BELT_UP
                ).build(null)
        );
        Registry.register(Registry.BLOCK, WOOD_SLOPED_CONVEYOR_BELT_UP_IDENTIFIER, WOOD_SLOPED_CONVEYOR_BELT_UP);
        Registry.register(Registry.ITEM, WOOD_SLOPED_CONVEYOR_BELT_UP_IDENTIFIER, new ConveyorBeltBockItem(WOOD_SLOPED_CONVEYOR_BELT_UP, new FabricItemSettings().group(ItemGroup.REDSTONE)));

        //iron

        IRON_SLOPED_CONVEYOR_BELT_UP_BLOCK_ENTITY = Registry.register(
                Registry.BLOCK_ENTITY_TYPE,
                IRON_SLOPED_CONVEYOR_BELT_UP_IDENTIFIER,
                FabricBlockEntityTypeBuilder.create(
                        IronSlopedConveyorBeltUpBlockEntity::new,
                        IRON_SLOPED_CONVEYOR_BELT_UP
                ).build(null)
        );
        Registry.register(Registry.BLOCK, IRON_SLOPED_CONVEYOR_BELT_UP_IDENTIFIER, IRON_SLOPED_CONVEYOR_BELT_UP);
        Registry.register(Registry.ITEM, IRON_SLOPED_CONVEYOR_BELT_UP_IDENTIFIER, new ConveyorBeltBockItem(IRON_SLOPED_CONVEYOR_BELT_UP, new FabricItemSettings().group(ItemGroup.REDSTONE)));

        //gold

        GOLD_SLOPED_CONVEYOR_BELT_UP_BLOCK_ENTITY = Registry.register(
                Registry.BLOCK_ENTITY_TYPE,
                GOLD_SLOPED_CONVEYOR_BELT_UP_IDENTIFIER,
                FabricBlockEntityTypeBuilder.create(
                        GoldSlopedConveyorBeltUpBlockEntity::new,
                        GOLD_SLOPED_CONVEYOR_BELT_UP
                ).build(null)
        );
        Registry.register(Registry.BLOCK, GOLD_SLOPED_CONVEYOR_BELT_UP_IDENTIFIER, GOLD_SLOPED_CONVEYOR_BELT_UP);
        Registry.register(Registry.ITEM, GOLD_SLOPED_CONVEYOR_BELT_UP_IDENTIFIER, new ConveyorBeltBockItem(GOLD_SLOPED_CONVEYOR_BELT_UP, new FabricItemSettings().group(ItemGroup.REDSTONE)));

        //==== SLOPED DOWN ====

        //wood

        WOOD_SLOPED_CONVEYOR_BELT_DOWN_BLOCK_ENTITY = Registry.register(
                Registry.BLOCK_ENTITY_TYPE,
                WOOD_SLOPED_CONVEYOR_BELT_DOWN_IDENTIFIER,
                FabricBlockEntityTypeBuilder.create(
                        WoodSlopedConveyorBeltDownBlockEntity::new,
                        WOOD_SLOPED_CONVEYOR_BELT_DOWN
                ).build(null)
        );
        Registry.register(Registry.BLOCK, WOOD_SLOPED_CONVEYOR_BELT_DOWN_IDENTIFIER, WOOD_SLOPED_CONVEYOR_BELT_DOWN);
        Registry.register(Registry.ITEM, WOOD_SLOPED_CONVEYOR_BELT_DOWN_IDENTIFIER, new ConveyorBeltBockItem(WOOD_SLOPED_CONVEYOR_BELT_DOWN, new FabricItemSettings().group(ItemGroup.REDSTONE)));

        //iron

        IRON_SLOPED_CONVEYOR_BELT_DOWN_BLOCK_ENTITY = Registry.register(
                Registry.BLOCK_ENTITY_TYPE,
                IRON_SLOPED_CONVEYOR_BELT_DOWN_IDENTIFIER,
                FabricBlockEntityTypeBuilder.create(
                        IronSlopedConveyorBeltDownBlockEntity::new,
                        IRON_SLOPED_CONVEYOR_BELT_DOWN
                ).build(null)
        );
        Registry.register(Registry.BLOCK, IRON_SLOPED_CONVEYOR_BELT_DOWN_IDENTIFIER, IRON_SLOPED_CONVEYOR_BELT_DOWN);
        Registry.register(Registry.ITEM, IRON_SLOPED_CONVEYOR_BELT_DOWN_IDENTIFIER, new ConveyorBeltBockItem(IRON_SLOPED_CONVEYOR_BELT_DOWN, new FabricItemSettings().group(ItemGroup.REDSTONE)));

        //gold

        GOLD_SLOPED_CONVEYOR_BELT_DOWN_BLOCK_ENTITY = Registry.register(
                Registry.BLOCK_ENTITY_TYPE,
                GOLD_SLOPED_CONVEYOR_BELT_DOWN_IDENTIFIER,
                FabricBlockEntityTypeBuilder.create(
                        GoldSlopedConveyorBeltDownBlockEntity::new,
                        GOLD_SLOPED_CONVEYOR_BELT_DOWN
                ).build(null)
        );
        Registry.register(Registry.BLOCK, GOLD_SLOPED_CONVEYOR_BELT_DOWN_IDENTIFIER, GOLD_SLOPED_CONVEYOR_BELT_DOWN);
        Registry.register(Registry.ITEM, GOLD_SLOPED_CONVEYOR_BELT_DOWN_IDENTIFIER, new ConveyorBeltBockItem(GOLD_SLOPED_CONVEYOR_BELT_DOWN, new FabricItemSettings().group(ItemGroup.REDSTONE)));

        //==== FILTER ====

        //wood

        WOOD_FILTER_CONVEYOR_BELT_BLOCK_ENTITY = Registry.register(
                Registry.BLOCK_ENTITY_TYPE,
                WOOD_FILTER_CONVEYOR_BELT_IDENTIFIER,
                FabricBlockEntityTypeBuilder.create(
                        WoodFilterConveyorBeltBlockEntity::new,
                        WOOD_FILTER_CONVEYOR_BELT
                ).build(null)
        );
        Registry.register(Registry.BLOCK, WOOD_FILTER_CONVEYOR_BELT_IDENTIFIER, WOOD_FILTER_CONVEYOR_BELT);
        Registry.register(Registry.ITEM, WOOD_FILTER_CONVEYOR_BELT_IDENTIFIER, new ConveyorBeltBockItem(WOOD_FILTER_CONVEYOR_BELT, new FabricItemSettings().group(ItemGroup.REDSTONE)));

        //iron

        IRON_FILTER_CONVEYOR_BELT_BLOCK_ENTITY = Registry.register(
                Registry.BLOCK_ENTITY_TYPE,
                IRON_FILTER_CONVEYOR_BELT_IDENTIFIER,
                FabricBlockEntityTypeBuilder.create(
                        IronFilterConveyorBeltBlockEntity::new,
                        IRON_FILTER_CONVEYOR_BELT
                ).build(null)
        );
        Registry.register(Registry.BLOCK, IRON_FILTER_CONVEYOR_BELT_IDENTIFIER, IRON_FILTER_CONVEYOR_BELT);
        Registry.register(Registry.ITEM, IRON_FILTER_CONVEYOR_BELT_IDENTIFIER, new ConveyorBeltBockItem(IRON_FILTER_CONVEYOR_BELT, new FabricItemSettings().group(ItemGroup.REDSTONE)));

        //gold

        GOLD_FILTER_CONVEYOR_BELT_BLOCK_ENTITY = Registry.register(
                Registry.BLOCK_ENTITY_TYPE,
                GOLD_FILTER_CONVEYOR_BELT_IDENTIFIER,
                FabricBlockEntityTypeBuilder.create(
                        GoldFilterConveyorBeltBlockEntity::new,
                        GOLD_FILTER_CONVEYOR_BELT
                ).build(null)
        );
        Registry.register(Registry.BLOCK, GOLD_FILTER_CONVEYOR_BELT_IDENTIFIER, GOLD_FILTER_CONVEYOR_BELT);
        Registry.register(Registry.ITEM, GOLD_FILTER_CONVEYOR_BELT_IDENTIFIER, new ConveyorBeltBockItem(GOLD_FILTER_CONVEYOR_BELT, new FabricItemSettings().group(ItemGroup.REDSTONE)));
    }
}
