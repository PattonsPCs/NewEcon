package storage;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.bukkit.plugin.java.JavaPlugin;


import java.nio.ByteBuffer;
import java.sql.*;
import java.util.UUID;

public abstract class AbstractSQL implements Storage<UUID, Integer> {
    private final HikariDataSource ds;
    private final JavaPlugin plugin;

    public AbstractSQL(JavaPlugin plugin, String jdbcUrl, String user, String password){
        this.plugin = plugin;
        HikariConfig cfg = new HikariConfig();
        cfg.setJdbcUrl(jdbcUrl);
        cfg.setUsername(user);
        cfg.setPassword(password);
        ds = new HikariDataSource(cfg);
    }

    public AbstractSQL(JavaPlugin plugin, String jdbcUrl){
        this.plugin = plugin;
        HikariConfig cfg = new HikariConfig();
        cfg.setJdbcUrl(jdbcUrl);
        ds = new HikariDataSource(cfg);
    }

    @Override
    public void create(){
        String sql = "CREATE TABLE IF NOT EXISTS balances(uuid CHAR(36) PRIMARY KEY, data BLOB NOT NULL)";
        try (Connection conn = ds.getConnection(); Statement stmt = conn.createStatement()){
            stmt.executeUpdate(sql);
        } catch (SQLException e){
            plugin.getLogger().severe("Failed to create table: " + e);
        }

    }

    @Override
    public void save(UUID playerID, Integer balance) {
        String sql = "INSERT INTO balances(uuid, data) VALUES(?,?) ON DUPLICATE KEY UPDATE data = ?";
        try(Connection conn = ds.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)){
            pstmt.setString(1, playerID.toString());
            byte[] data = serialize(balance);
            pstmt.setBytes(2, data);
            pstmt.executeUpdate();
        } catch (SQLException e){
            plugin.getLogger().severe("Failed to save data: " + e);
        }
    }


    @Override
    public Integer read(UUID playerID) {
        String sql = "SELECT data FROM balances WHERE uuid = ?";
        try(Connection conn = ds.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)){
            pstmt.setString(1, playerID.toString());
            try(ResultSet rs = pstmt.executeQuery()){
                if(rs.next()){
                    byte[] bytes = rs.getBytes(1);
                    return deserialize(bytes);
                }
            }
        } catch(SQLException e){
            plugin.getLogger().severe("Failed to read data: " + e);
        }
        return 0;
    }

    @Override
    public void delete(UUID playerID){
        String sql = "DELETE FROM balances WHERE uuid = ?";
        try(Connection conn = ds.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)){
            pstmt.setString(1, playerID.toString());
            pstmt.executeUpdate();
        } catch(SQLException e){
            plugin.getLogger().severe("Failed to delete data: " + e);
        }
    }

    @Override
    public void shutdown(){
        if(ds != null && !ds.isClosed()){
            ds.close();
        }
    }


    private byte[] serialize(Integer balance){
        byte[] bytes = new byte[Integer.BYTES];
        ByteBuffer.wrap(bytes).putInt(balance);
        return bytes;
    }

    private Integer deserialize(byte[] bytes){
        if(bytes == null || bytes.length < Integer.BYTES){
            return 0;
        }
        return ByteBuffer.wrap(bytes).getInt();
    }




}
