package app.persistence;

import app.entities.Material;
import app.exceptions.DatabaseException;
import org.junit.jupiter.api.Test;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;


public class MaterialMapperTest extends TestDatabase {

    @Test
    void getAllMaterialsReturnsAllMaterials() throws DatabaseException {

        List<Material> getAllMaterials = materialMapper.getAllMaterials();
        assertEquals(7, getAllMaterials.size());

    }

    @Test
    void getAllMaterialsReadsAllFieldsCorrectly() throws DatabaseException {
        List<Material> materials = materialMapper.getAllMaterials();
        Material post = findByItemNumber(materials, "1001");

        assertNotNull(post);
        assertEquals("97x97 mm trykimp. stolpe", post.getName());
        assertEquals("m", post.getUnit());
        assertEquals(45.00, post.getPrice(), 0.001);
    }

    // Finds a material in the list by its item number (null if not found)
    private Material findByItemNumber(List<Material> materials, String itemNumber) {
        for (Material material : materials) {
            if (material.getItemNumber().equals(itemNumber)) {
                return material;
            }
        }
        return null;
    }

}
