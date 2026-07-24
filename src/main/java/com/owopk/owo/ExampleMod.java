package com.owopk.owo;

import com.owopk.owo.blocks.BetterPiston;
import com.owopk.owo.commands.ExampleCommand;
import com.owopk.owo.commands.Tier;
import com.owopk.owo.config.ConfigHandler;
import com.owopk.owo.events.ExampleKeybindListener;
import com.owopk.owo.events.Rclick;
import com.owopk.owo.hud.ExampleHUD;
import net.minecraft.block.Block;
import net.minecraft.block.BlockPistonBase;
import net.minecraft.block.BlockTrapDoor;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.client.ClientCommandHandler;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraft.client.Minecraft;

import net.minecraft.init.Blocks;
import net.minecraft.block.BlockFenceGate;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.ExistingSubstitutionException;
import net.minecraftforge.fml.common.registry.GameData;
import net.minecraftforge.fml.common.registry.GameRegistry;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

@Mod(
        modid = ExampleMod.MODID,
        name = ExampleMod.MODNAME,
        version = ExampleMod.VERSION)
public class ExampleMod { // select ExampleMod and hit shift+F6 to rename it

    public static final String MODID = "owopk";      // the id of your mod, it should never change, it is used by forge and servers to identify your mods
    public static final String MODNAME = "OWOPK";// the name of your mod
    public static final String VERSION = "1.1";           // the current version of your mod

    // this method is one entry point of you mod
    // it is called by forge when minecraft is starting
    // it is called before the other methods below
    @EventHandler
    public void preInit(FMLPreInitializationEvent event) throws ExistingSubstitutionException {
        // loads the config file from the disk
        ConfigHandler.loadConfig(event.getSuggestedConfigurationFile());

    }

    @EventHandler
    public void init(FMLInitializationEvent event) {

        // register your commands here
        ClientCommandHandler.instance.registerCommand(new ExampleCommand());
        ClientCommandHandler.instance.registerCommand(new Tier());
        // the ExampleKeybind has a method with the @SubscribeEvent annotation
        // for that code to run, that class needs to be registered on the MinecraftForge EVENT_BUS
        // register your other EventHandlers here

        //MinecraftForge.EVENT_BUS.register(new ExampleKeybindListener());
        //MinecraftForge.EVENT_BUS.register(new ExampleHUD());
        MinecraftForge.EVENT_BUS.register(new Rclick());

        BlockTrapDoor.disableValidation=true;

        if (Loader.isModLoaded("patcher")) {
            // this code will only run if the mod with id "patcher" is loaded
            // you can use it to load or not while modules of your mod that depends on other mods
        }

    }

}
