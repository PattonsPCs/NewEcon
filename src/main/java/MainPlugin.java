import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import org.bukkit.plugin.java.JavaPlugin;
import storage.Storage;
import storage.YamlStorage;

import java.util.List;
import java.util.UUID;

public class MainPlugin extends JavaPlugin {
    private Storage<UUID, Integer> storage;

    @Override
    public void onEnable(){
        saveDefaultConfig();

        try{
            storage = new YamlStorage(this, "data.yml");
        } catch (Exception e){
            getLogger().severe("Failed to load storage! Disabling plugin.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        this.getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, commands -> {
            BalanceCommand balCommand = new BalanceCommand(this, storage);
            commands.registrar().register(balCommand.buildCommand(), "Checks a player's balance", List.of("bal", "money"));
        });

        getLogger().info("Economy Plugin has been enabled!");
    }

    @Override
    public void onDisable(){
        if(storage != null){
           storage.shutdown();
        }
        getLogger().info("Economy Plugin is disabled.");
    }
}
