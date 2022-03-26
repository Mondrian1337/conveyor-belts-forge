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
import uk.co.cablepost.conveyorbelts.block.SlopedConveyorBeltDown;
import uk.co.cablepost.conveyorbelts.block.SlopedConveyorBeltUp;
import uk.co.cablepost.conveyorbelts.blockEntity.ConveyorBeltBlockEntity;
import uk.co.cablepost.conveyorbelts.blockEntity.FilterConveyorBeltBlockEntity;
import uk.co.cablepost.conveyorbelts.blockEntity.SlopedConveyorBeltDownBlockEntity;
import uk.co.cablepost.conveyorbelts.blockEntity.SlopedConveyorBeltUpBlockEntity;
import uk.co.cablepost.conveyorbelts.screenHandler.ConveyorBeltScreenHandler;
import uk.co.cablepost.conveyorbelts.screenHandler.FilterConveyorBeltScreenHandler;

import java.util.HashMap;
import java.util.Map;

public class ConveyorBelts implements ModInitializer {
    public static final String MOD_ID = "conveyorbelts";

    public Map<String, Integer> BELT_TIERS = new HashMap<>(){{
        put("wood", 30);
        put("iron", 15);
        put("gold", 7);
        //put("ender", 5);
    }};

    public static final Identifier CONVEYOR_BELT_IDENTIFIER = new Identifier(MOD_ID, "conveyor_belt");
    public static final ScreenHandlerType<ConveyorBeltScreenHandler> CONVEYOR_BELT_SCREEN_HANDLER = ScreenHandlerRegistry.registerSimple(CONVEYOR_BELT_IDENTIFIER, ConveyorBeltScreenHandler::new);

    public String currentConveyorBeltInitted;

    public Map<String, ConveyorBelt> CONVEYOR_BELTS = new HashMap<>();
    public Map<String, Identifier> CONVEYOR_BELTS_IDENTIFIERS = new HashMap<>();
    public Map<String, BlockEntityType<ConveyorBeltBlockEntity>> CONVEYOR_BELTS_BLOCK_ENTITIES = new HashMap<>();


    public SlopedConveyorBeltUp SLOPED_CONVEYOR_BELT_UP = new SlopedConveyorBeltUp(FabricBlockSettings.of(Material.METAL).strength(0.8f));
    public static final Identifier SLOPED_CONVEYOR_BELT_UP_IDENTIFIER = new Identifier(MOD_ID, "sloped_conveyor_belt_up");
    public static BlockEntityType<SlopedConveyorBeltUpBlockEntity> SLOPED_CONVEYOR_BELT_UP_BLOCK_ENTITY;

    public SlopedConveyorBeltDown SLOPED_CONVEYOR_BELT_DOWN = new SlopedConveyorBeltDown(FabricBlockSettings.of(Material.METAL).strength(0.8f));
    public static final Identifier SLOPED_CONVEYOR_BELT_DOWN_IDENTIFIER = new Identifier(MOD_ID, "sloped_conveyor_belt_down");
    public static BlockEntityType<SlopedConveyorBeltDownBlockEntity> SLOPED_CONVEYOR_BELT_DOWN_BLOCK_ENTITY;

    public FilterConveyorBelt FILTER_CONVEYOR_BELT = new FilterConveyorBelt(FabricBlockSettings.of(Material.METAL).strength(0.8f));
    public static final Identifier FILTER_CONVEYOR_BELT_IDENTIFIER = new Identifier(MOD_ID, "filter_conveyor_belt");
    public static BlockEntityType<FilterConveyorBeltBlockEntity> FILTER_CONVEYOR_BELT_BLOCK_ENTITY;
    public static final ScreenHandlerType<FilterConveyorBeltScreenHandler> FILTER_CONVEYOR_BELT_SCREEN_HANDLER = ScreenHandlerRegistry.registerSimple(FILTER_CONVEYOR_BELT_IDENTIFIER, FilterConveyorBeltScreenHandler::new);

    @Override
    public void onInitialize() {
        GlobalStorage.getInstance().mainObject = this;

        for (Map.Entry<String, Integer> entry : BELT_TIERS.entrySet()) {
            currentConveyorBeltInitted = entry.getKey();

            CONVEYOR_BELTS_IDENTIFIERS.put(entry.getKey(), new Identifier(MOD_ID, entry.getKey() + "_conveyor_belt"));
            CONVEYOR_BELTS.put(entry.getKey(), new ConveyorBelt(FabricBlockSettings.of(Material.METAL).strength(0.8f), false, entry.getKey()));

            CONVEYOR_BELTS_BLOCK_ENTITIES.put(entry.getKey(), Registry.register(
                    Registry.BLOCK_ENTITY_TYPE,
                    CONVEYOR_BELTS_IDENTIFIERS.get(entry.getKey()),
                    FabricBlockEntityTypeBuilder.create(
                            ConveyorBeltBlockEntity::new,
                            CONVEYOR_BELTS.get(entry.getKey())
                    ).build(null)
            ));

            Registry.register(Registry.BLOCK, CONVEYOR_BELTS_IDENTIFIERS.get(entry.getKey()), CONVEYOR_BELTS.get(entry.getKey()));
            Registry.register(Registry.ITEM, CONVEYOR_BELTS_IDENTIFIERS.get(entry.getKey()), new BlockItem(CONVEYOR_BELTS.get(entry.getKey()), new FabricItemSettings().group(ItemGroup.REDSTONE)));
        }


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
