package com.pyding.trove.old;

import com.pyding.trove.CommonEvents;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.util.ChatComponentTranslation;

import java.util.List;

public final class TroveCommand extends CommandBase {
    @Override
    public String getCommandName() {
        return "trove";
    }

    @Override
    public String getCommandUsage(ICommandSender sender) {
        return "/trove reload";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args) {
        if (args.length != 1 || !args[0].equals("reload")) throw new WrongUsageException(getCommandUsage(sender));
        CommonEvents.reload();
        CommonEvents.syncAll();
        sender.addChatMessage(new ChatComponentTranslation("message.trove_of_wonders.reloaded"));
    }

    @Override
    public List addTabCompletionOptions(ICommandSender sender, String[] args) {
        return args.length == 1 ? getListOfStringsMatchingLastWord(args, "reload") : null;
    }
}
