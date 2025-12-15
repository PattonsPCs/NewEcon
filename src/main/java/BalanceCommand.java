import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.tree.LiteralCommandNode;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import storage.*;

import java.util.UUID;

public class BalanceCommand {
    private final LiteralArgumentBuilder<CommandSourceStack> root;
    private final EconomyManager manager;


    public BalanceCommand(JavaPlugin plugin, Storage<UUID, Integer> storage){
        manager = new EconomyManager(plugin, storage);
        this.root = Commands.literal("balance")
                .executes(ctx -> {
                    // TODO Make a method for grabbing information from database
                    if(ctx.getSource().getExecutor() instanceof Player player){
                        int balance = manager.modify(player.getUniqueId());
                        player.sendMessage(MiniMessage.miniMessage().deserialize("<gradient:blue:green>Your balance is: </gradient> <gold><bold>" + balance));
                    }
                    return Command.SINGLE_SUCCESS;
                });
    }

    public LiteralCommandNode<CommandSourceStack> buildCommand(){
        return root.build();
    }

}
