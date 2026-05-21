package uk.co.cablepost.conveyorbelts.util;

import net.minecraft.item.ItemStack;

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

        return inputStackParam.getItem().equals(filterStackParam.getItem());

        //return ItemStack.canCombine(inputStack, filterStack);
    }

    public static boolean IsFilterItem(ItemStack stack){
        return false;
    }
}
