package com.pyding.trove.old;

import com.pyding.trove.CommonEvents;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;

import java.util.List;

public final class TroveCommand extends CommandBase {
    @Override
    public String getName() {
        return "trove";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/trove reload";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (args.length != 1 || !args[0].equals("reload")) throw new WrongUsageException(getUsage(sender));
        CommonEvents.reload();
        CommonEvents.syncAll();
        sender.sendMessage(new TextComponentTranslation("message.trove_of_wonders.reloaded"));
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args, BlockPos pos) {
        return args.length == 1 ? getListOfStringsMatchingLastWord(args, "reload") : List.of();
    }
}
