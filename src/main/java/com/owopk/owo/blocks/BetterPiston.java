package com.owopk.owo.blocks;

import net.minecraft.block.Block;
import net.minecraft.block.BlockPistonBase;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class BetterPiston extends BlockPistonBase {


    public BetterPiston(boolean isSticky) {
        super(isSticky);
        this.setUnlocalizedName(isSticky ? "pistonStickyBase" : "pistonBase");
        this.setCreativeTab(CreativeTabs.tabRedstone);
    }

    @Override
    public void onNeighborBlockChange(World worldIn, BlockPos pos, IBlockState state, Block neighborBlock)
    {
        System.out.println("UPDATE");
    }

}
