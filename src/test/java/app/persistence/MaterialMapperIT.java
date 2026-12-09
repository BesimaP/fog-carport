package app.persistence;

import app.entities.Material;
import app.exceptions.DatabaseException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;


public class MaterialMapperIT extends TestDatabase {

    @Test
    void getAllMaterialsReturnsAllMaterials() throws DatabaseException {

        List<Material> getAllMaterials = materialMapper.getAllMaterials();
        assertEquals(7, getAllMaterials.size());

    }

    @ParameterizedTest
    @CsvSource({
            "1001, 97x97 mm trykimp. stolpe, m,   45.00",
            "1003, 25x200 mm trykimp. brædt, m,   35.00",
            "1006, Plastmo Ecolite blåtonet, stk, 350.00"
    })
    void getAllMaterialsReadsAllFieldsCorrectly(String itemNumber, String name, String unit, double price) throws DatabaseException {
        List<Material> materials = materialMapper.getAllMaterials();
        Material material = findByItemNumber(materials, itemNumber);

        assertNotNull(material);
        assertEquals(name, material.getName());
        assertEquals(unit, material.getUnit());
        assertEquals(price, material.getPrice(), 0.001);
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
