package uk.co.cablepost.conveyorbelts.util;

import dev.latvian.mods.itemfilters.api.ItemFiltersAPI;
import dev.latvian.mods.itemfilters.item.BaseFilterItem;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;

public class ItemFilters {
    public static boolean Filter(ItemStack filterStackParam, ItemStack inputStackParam){
//        ItemStack inputStack = inputStackParam.copy();
//        NbtCompound newNbt = inputStack.getOrCreateNbt();
//        newNbt.putBoolean("IsFilterItem", true);
//        newNbt.putInt("Count", 1);
//        inputStack.writeNbt(newNbt);
//        inputStack.removeSubNbt("tag");
//        inputStack.setCount(1);
//        inputStack.removeSubNbt("Count");
//
//        ItemStack filterStack = filterStackParam.copy();
//        NbtCompound newNbt2 = filterStack.getOrCreateNbt();
//        newNbt2.putBoolean("IsFilterItem", true);
//        filterStack.writeNbt(newNbt2);
//        filterStack.removeSubNbt("tag");
//        filterStack.setCount(1);

        if(FabricLoader.getInstance().isModLoaded("itemfilters")){
            return
                    !filterStackParam.isEmpty() &&
                    ItemFiltersAPI.filter(filterStackParam, inputStackParam)
            ;
        }

        return inputStackParam.getItem().equals(filterStackParam.getItem());

        //return ItemStack.canCombine(inputStack, filterStack);
    }

    public static boolean IsFilterItem(ItemStack stack){
        if(!FabricLoader.getInstance().isModLoaded("itemfilters")){
            return false;
        }

        return stack.getItem() instanceof BaseFilterItem;
    }
}
