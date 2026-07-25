package com.owopk.owo.commands;

import ibxm.Player;
import net.minecraft.client.Minecraft;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.Vec3;
import scala.actors.threadpool.Arrays;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.List;

public class Tier extends CommandBase {

    private ArrayList<Double> blocks = new ArrayList<>();
    private ArrayList<Double> slimes = new ArrayList<>();
    private ArrayList<Double> repSlimes = new ArrayList<>();
    private ArrayList<ArrayList<Double>> slimePerms = new ArrayList<>();
    private double landing = 0.0;
    private double ceiling = 0.2;
    private double maxHeight = 0.0;
    private double minSlime = 256.0;
    final double [][] squeezes = new double[][]{
            {0.0,0.0125},
            {0.0,0.2}, {0.015625,0.2}, {0.0625,0.2}, {0.125,0.2}, {0.1875,0.2},
            {0.25,0.45}, {0.375,0.45},
            {0.5,0.7}, {0.5625,0.7}, {0.625,0.7},
            {0.75,1.0125}, {0.8125,1.0125}, {0.875,1.0125}
    };

    @Override
    public String getCommandName() {
        return "tier";
    }

    @Override
    public String getCommandUsage(ICommandSender sender) {
        return "/" + this.getCommandName();
    }

    @Override
    public boolean canCommandSenderUseCommand(ICommandSender sender) {
        return true; // return true otherwise you won't be able to use the command
    }

    private ArrayList<ArrayList<Double>> perm(int depth){ //makes like slimes^depth many arrays of slime
        ArrayList<ArrayList<Double>> perms = new ArrayList<ArrayList<Double>>();
        for (int i=0; i < Math.pow(slimes.size(),depth); i++){
            ArrayList<Double> bounces = new ArrayList<Double>();
            for (int j=0; j<depth; j++){
                bounces.add(slimes.get(i/(int)(Math.pow(depth,j))%slimes.size()));
            }
            perms.add(bounces);
        }
        return perms;
    }

    private ArrayList<ArrayList<Double>> simulate(){
        ArrayList<ArrayList<Double>> validPerms = new ArrayList<>();

        for (double block : blocks) { for (ArrayList<Double> perm : slimePerms){ for (double v : new Double[]{0.0, 0.42}) {
            double h = block;
            ArrayList<Double> permProg = new ArrayList<>();
            permProg.add(v);
            for (double slime : perm) {
                for (int t = 0; t < 32; t++) {
                    if (Math.abs(v) < 0.005) { //probably prevent float error idk
                        v = 0.0;
                    }

                    h += v; //move the guy for next tick
                    if (h < slime && v < 0) { //if new height is below slime, bounce up
                        permProg.add(slime); //remember which slimes used
                        h = slime;
                        v *= -1;
                        v -= 0.08; //do acceleration and drag for next tick but like if u hit the slime
                        v *= 0.98;
                        if (slime != perm.get(perm.size()-1)) break; //move onto next slime if not the last slime
                    } else {
                        v -= 0.08; //do acceleration and drag for next tick
                        v *= 0.98;
                    }

                    boolean ignore = v>0 && slime == perm.get(0); //if ur going up after jumping then ignore
                    if (h > landing && h < ceiling && !validPerms.contains(permProg) && !ignore) {
                        permProg.add(v);
                        validPerms.add(new ArrayList<>(permProg));
                    }
                }
            }
        } } }

        return validPerms;
    }

    private void chatSim(ArrayList<ArrayList<Double>> sims, ICommandSender sender){
        for (int i=0; i<sims.size(); i++) {
            ArrayList<Double> sim = sims.get(i);
            boolean up = sim.get(sim.size()-1) > 0;
            boolean jump = sim.get(0) > 0;
            sim.remove(sim.size()-1);
            sim.remove(0);

            if (sims.size()>1){
                sender.addChatMessage(new ChatComponentText(""));
                sender.addChatMessage(new ChatComponentText("SOLUTION " + (i+1)));
            } else {
                sender.addChatMessage(new ChatComponentText("SOLUTION"));
            }
            if (jump) sender.addChatMessage(new ChatComponentText("JUMP + " + sim.toString()));
            else sender.addChatMessage(new ChatComponentText("WALK OFF + " + sim.toString()));
            if (up) sender.addChatMessage(new ChatComponentText("UP"));
            else sender.addChatMessage(new ChatComponentText("DOWN"));
        }
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args) {
        // this code here runs when you use the command in game
        //sender.addChatMessage(new ChatComponentText("Hey your command is running!"));

        if (args.length > 0 && args[0].equalsIgnoreCase("block")) {
            double y = sender.getPositionVector().yCoord;
            if (!blocks.contains(y)) {
                blocks.add(y);
                if (y > maxHeight) maxHeight = y;
            }
            for (double slime : slimes) if (!blocks.contains(slime)) { //you can jump from a slime
                blocks.add(slime);
                if (slime > maxHeight) maxHeight = slime;
            }
            sender.addChatMessage(new ChatComponentText(blocks.toString()));

        } else if (args.length > 0 && args[0].equalsIgnoreCase("slime")) {
            double y = sender.getPositionVector().yCoord;
            repSlimes.add(y); //allows repeats so you can have exact sequence in solve
            if (!slimes.contains(y)){
                slimes.add(y);
                if (y < minSlime) minSlime = y;
            }
            sender.addChatMessage(new ChatComponentText(repSlimes.toString()));

        } else if (args.length > 0 && args[0].equalsIgnoreCase("sim")) {

            int depth = Integer.valueOf(args[1]);
            if (depth<=5 && depth>0){
                slimePerms = perm(depth);
            } else {
                sender.addChatMessage(new ChatComponentText("depth set to 3, input out of range [1,5]"));
                slimePerms = perm(3);
            }

            ArrayList<ArrayList<Double>> sims = simulate();
            if (sims.size() == 0) {
                sender.addChatMessage(new ChatComponentText("NO SOLUTIONS"));
            } else {
                chatSim(sims, sender);
            }

        } else if (args.length > 0 && args[0].equalsIgnoreCase("solve")) {

            sender.addChatMessage(new ChatComponentText(""));
            sender.addChatMessage(new ChatComponentText("SOLVING"));

            slimePerms = perm(repSlimes.size());
            boolean solved = false;
            boolean exact = args.length > 1 && args[1].equalsIgnoreCase("exact");

            for (double i=Math.floor(maxHeight+1.25); i>minSlime-4; i--) {
                for (double[] squeeze : squeezes) {
                    double jump;
                    double v;
                    landing = squeeze[0]+i;
                    ceiling = squeeze[1]+i;
                    ArrayList<ArrayList<Double>> sims = simulate();

                    if (sims.size() == 1) {
                        ArrayList<Double> solve = sims.get(0);
                        jump = solve.remove(0); //remove the jump and velocity flag
                        v = solve.remove(solve.size()-1);

                        if (sims.get(0).equals(repSlimes) || !exact) { //solution is the slimes u wanted, if exact tag
                            solved = true;
                            sender.addChatMessage(new ChatComponentText(""));
                            sender.addChatMessage(new ChatComponentText("landing "+landing));
                            sender.addChatMessage(new ChatComponentText("ceiling "+ceiling));
                            solve.add(0, jump); //add jump and velocity flag back in
                            solve.add(v);
                            chatSim(sims, sender);
                        }
                    }
                }
            }

            if (!solved) sender.addChatMessage(new ChatComponentText("NO SOLUTION"));

        } else if (args.length > 0 && args[0].equalsIgnoreCase("land")) {

            landing = sender.getPositionVector().yCoord;
            sender.addChatMessage(new ChatComponentText("landing " + landing));

        } else if (args.length > 0 && args[0].equalsIgnoreCase("ceil")) {

            ceiling = sender.getPositionVector().yCoord; //where ur feet r when ur at ceiling
            sender.addChatMessage(new ChatComponentText("ceiling " + ceiling));

        } else if (args.length > 0 && args[0].equalsIgnoreCase("clear")) {

            blocks.clear();
            slimes.clear();
            repSlimes.clear();
            maxHeight = 0.0;
            minSlime = 256.0;
            sender.addChatMessage(new ChatComponentText("cleared!"));

        } else if (args.length > 0 && args[0].equalsIgnoreCase("debug")) {

            sender.addChatMessage(new ChatComponentText(""));
            sender.addChatMessage(new ChatComponentText("DEBUGGING"));
            sender.addChatMessage(new ChatComponentText("maxHeight "+maxHeight));
            sender.addChatMessage(new ChatComponentText("minSlime "+minSlime));
            sender.addChatMessage(new ChatComponentText("landing "+landing));
            sender.addChatMessage(new ChatComponentText("ceiling "+ceiling));

        } else if (args.length > 0 && args[0].equalsIgnoreCase("help")) {

            sender.addChatMessage(new ChatComponentText(""));
            sender.addChatMessage(new ChatComponentText("All height related commands take the position of the player's feet, no extra input necessary."));
            sender.addChatMessage(new ChatComponentText("/tier block: Set the heights you can jump from, without repeats, slime blocks are added automatically."));
            sender.addChatMessage(new ChatComponentText("/tier slime: Set the heights and order you want slimes taken, repeats are allowed"));
            sender.addChatMessage(new ChatComponentText("/tier sim [maxBounces]: Ignores your slime order, finds all ways to complete jump while bouncing <= maxBounces."));
            sender.addChatMessage(new ChatComponentText("/tier solve (exact): Uses your slime order if you write \"exact\", generates a gap so that there is only one solution."));
            sender.addChatMessage(new ChatComponentText("/tier land|ceil: Set the landing/ceiling height."));
            sender.addChatMessage(new ChatComponentText("/tier clear: Clears your block and slime lists, keeps same landing/ceiling."));


        }

    }

    @Override
    public List<String> addTabCompletionOptions(ICommandSender sender, String[] args, BlockPos pos) {
        // when you type the command and press tab complete,
        // this method will allow you to cycle through the words that match what you typed
        final String[] options = new String[]{"block", "slime", "sim", "solve", "land", "ceil", "clear", "help"};
        return getListOfStringsMatchingLastWord(args, options);
    }

}
