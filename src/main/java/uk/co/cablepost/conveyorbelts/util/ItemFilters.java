package uk.co.cablepost.conveyorbelts.util;

import net.minecraft.world.item.ItemStack;

public class ItemFilters {
    public static boolean Filter(ItemStack filterStackParam, ItemStack inputStackParam){
        return inputStackParam.getItem().equals(filterStackParam.getItem());
    }

    public static boolean IsFilterItem(ItemStack stack){
        return false;
    }
}
