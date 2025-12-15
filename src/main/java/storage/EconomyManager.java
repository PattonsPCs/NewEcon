package storage;


import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class EconomyManager {
    private final Map<UUID, Integer> accountCache = new HashMap<>();
    private final Storage<UUID, Integer> storage;
    private final JavaPlugin plugin;
    public EconomyManager(JavaPlugin plugin,Storage<UUID, Integer> storage){
        this.plugin = plugin;
        this.storage = storage;
    }

    public void load(Player player) {
        if(accountCache.containsKey(player.getUniqueId())){
            return;
        }
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () ->{
            int balance = storage.read(player.getUniqueId());

            Bukkit.getScheduler().runTask(plugin, () ->{
                if(player.isOnline()){
                    accountCache.put(player.getUniqueId(), balance);
                }
            });
        });
    }

    public void modify(UUID uuid, Integer amount) throws Exception {
        if(!accountCache.containsKey(uuid)){
            throw new Exception("Player is not in cache.");
        }
        int current = accountCache.get(uuid);
        int newBalance  = current + amount;
        accountCache.put(uuid, newBalance);
    }

    public int read(UUID uuid) throws Exception{
        if(!accountCache.containsKey(uuid)){
            throw new Exception("Player is not in cache.");
        }
        return accountCache.get(uuid);
    }

    public void save (UUID uuid) throws Exception{
        if(!accountCache.containsKey(uuid)){
            throw new Exception("Player is not in cache.");
        }
        int finalBalance = accountCache.remove(uuid);
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () ->{
            storage.save(uuid, finalBalance);
        });
    }
}
