package com.owopk.owo.events;

import net.minecraft.block.Block;
import net.minecraft.block.BlockPistonBase;
import net.minecraft.block.BlockTrapDoor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.command.ICommandManager;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;
import net.minecraftforge.client.ClientCommandHandler;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.client.FMLClientHandler;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;

public class Rclick {

    @SubscribeEvent
    public void onPlayerRightClick(PlayerInteractEvent event) {
        EntityPlayerSP player = Minecraft.getMinecraft().thePlayer;
        // This event fires on both the client and server side.
        // It's crucial to only run your logic on the server to prevent duplicates.
        if (event.world.isRemote || !Minecraft.getMinecraft().isSingleplayer()) {
            return;
        }

        // Get the block that the player right-clicked.
        BlockPos pos = event.pos;
        Block block = event.world.getBlockState(pos).getBlock();

        // Check if the block is an instance of BlockTrapDoor.
        if (block instanceof BlockTrapDoor && block.getMaterial() == Material.iron) {
            // Your custom logic goes here.
            IBlockState state = event.world.getBlockState(pos);
            event.world.setBlockState(pos, state.cycleProperty(BlockTrapDoor.OPEN));
            System.out.println("A trapdoor at " + pos.getX() + ", " + pos.getY() + ", " + pos.getZ() + " was right-clicked!");

            // If you want to do something more specific, like open a GUI,
            // check the player's held item, etc., you can add more checks here.
        }
        else if (block instanceof BlockPistonBase) {
            IBlockState state = event.world.getBlockState(pos);
            event.world.setBlockState(pos, state.cycleProperty(BlockPistonBase.EXTENDED));
        }

        if (player.getCurrentEquippedItem().getItem()== Items.dye)
            ClientCommandHandler.instance.executeCommand(FMLClientHandler.instance().getClientPlayerEntity(), "/mpk tp");
        if (player.getCurrentEquippedItem().getItem()== Items.emerald) {
            ClientCommandHandler.instance.executeCommand(FMLClientHandler.instance().getClientPlayerEntity(), "/mpk coords save");
            player.sendChatMessage("saved coords");
        }
        if (player.getCurrentEquippedItem().getItem()== Items.slime_ball)
            ClientCommandHandler.instance.executeCommand(FMLClientHandler.instance().getClientPlayerEntity(), "/weather clear");
    }
}
