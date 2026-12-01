package app.persistence;

import app.entities.Material;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.awt.image.DataBufferShort;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.DateTimeException;
import java.util.ArrayList;
import java.util.List;

public class MaterialMapper {

    private final ConnectionPool connectionPool;
    private static final Logger logger =
            LoggerFactory.getLogger(MaterialMapper.class);

    // The connection pool is given from outside (dependency injection)
    public MaterialMapper(ConnectionPool connectionPool) {
        this.connectionPool = connectionPool;
    }

    // Returns all materials (the calculator picks the ones it needs)
    public List<Material> getAllMaterials() {
        String query = "SELECT * FROM material";
        List<Material> materials = new ArrayList<>();

        try (Connection conn = connectionPool.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                materials.add(new Material(
                        rs.getInt("material_id"),
                        rs.getString("item_number"),
                        rs.getString("name"),
                        rs.getString("unit"),
                        rs.getDouble("price")
                ));
            }
        } catch (SQLException e) {
            logger.error("Materialerne kunne ikke hentes", e);
            throw new DateTimeException("Materialerne kunne ikke hentes.");
        }
        return materials;
    }

}
