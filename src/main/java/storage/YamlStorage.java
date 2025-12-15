package storage;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

public class YamlStorage implements Storage<UUID, Integer>{
    private final FileConfiguration config;
    private final File file;
    private final JavaPlugin plugin;
    private final String fileName;

    public YamlStorage(JavaPlugin plugin, String fileName){
        this.plugin = plugin;
        this.fileName = fileName;
        this.file = new File(plugin.getDataFolder(), fileName);
        this.config = YamlConfiguration.loadConfiguration(file);
    }

    @Override
    public void create(){
        if(!file.exists()){
            plugin.saveResource(fileName, false);
        }
    }

    @Override
    public void save(UUID uuid, Integer balance){
        create();
        config.set(uuid.toString(), balance);
        saveToFile();
    }

    @Override
    public Integer read(UUID playerID){
        create();
        return config.getInt(playerID.toString(), 0);
    }

    @Override
    public void delete(UUID playerID){
        create();
        config.set(playerID.toString(), null);
        saveToFile();
    }

    @Override
    public void shutdown(){
        plugin.getLogger().info("Saving " + fileName + " before shutdown.");
        try{
            config.save(file);
        } catch (IOException e){
            plugin.getLogger().severe("CRITICAL: Could not save " + fileName + " during shutdown.");
        }
    }

    private void saveToFile(){
        try{
            config.save(file);
        } catch(IOException e){
            plugin.getLogger().severe("Could not save data to " + fileName);
        }
    }
}

