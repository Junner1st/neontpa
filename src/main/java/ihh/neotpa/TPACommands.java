package ihh.neotpa;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.UuidArgument;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

public class TPACommands {
    public static void registerCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        dispatcher.register(Commands.literal("tpa")
                .then(Commands.argument("player", EntityArgument.player())
                        .executes(context -> TPAManager.sendRequest(new TPARequest.Normal(thisPlayer(context), thatPlayer(context))))));
        dispatcher.register(Commands.literal("tpahere")
                .then(Commands.argument("player", EntityArgument.player())
                        .executes(context -> TPAManager.sendRequest(new TPARequest.Here(thisPlayer(context), thatPlayer(context))))));
        registerResponse(dispatcher, "tpaccept", true);
        registerResponse(dispatcher, "tpdeny", false);
        dispatcher.register(Commands.literal("neotpa:respond")
                .then(Commands.argument("id", UuidArgument.uuid())
                        .then(Commands.literal("accept")
                                .executes(context -> respondToInvitation(context, true)))
                        .then(Commands.literal("deny")
                                .executes(context -> respondToInvitation(context, false)))));
        dispatcher.register(Commands.literal("tpcancel")
                .executes(context -> TPAManager.tpCancel(thisPlayer(context), null))
                .then(Commands.argument("player", EntityArgument.player())
                        .executes(context -> TPAManager.tpCancel(thisPlayer(context), thatPlayer(context)))));
    }

    private static void registerResponse(CommandDispatcher<CommandSourceStack> dispatcher, String command, boolean accept) {
        dispatcher.register(Commands.literal(command)
                .executes(context -> TPAManager.respond(thisPlayer(context), null, null, accept))
                .then(Commands.argument("player", EntityArgument.player())
                        .executes(context -> TPAManager.respond(thisPlayer(context), thatPlayer(context), null, accept))));
    }

    private static int respondToInvitation(CommandContext<CommandSourceStack> context, boolean accept) throws CommandSyntaxException {
        return TPAManager.respond(thisPlayer(context), null, UuidArgument.getUuid(context, "id"), accept);
    }

    private static ServerPlayer thisPlayer(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        return context.getSource().getPlayerOrException();
    }

    private static ServerPlayer thatPlayer(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        return EntityArgument.getPlayer(context, "player");
    }
}
