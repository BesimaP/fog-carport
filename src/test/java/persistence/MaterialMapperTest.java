package persistence;

import app.entities.Material;
import app.exceptions.DatabaseException;
import app.persistence.MaterialMapper;
import org.junit.jupiter.api.Test;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;


public class MaterialMapperTest extends TestDatabase {

    @Test
    void getAllMaterialsReturnsAllMaterials() throws DatabaseException {

        List<Material> getAllMaterials = materialMapper.getAllMaterials();
        assertEquals(7, getAllMaterials.size());

    }

}
