// PopulationMesh.java
public class PopulationMesh {
    private final String meshCode;
    private final int population;

    public PopulationMesh(String meshCode, int population) {
        this.meshCode = meshCode;
        this.population = population;
    }

    public String getMeshCode() {
        return meshCode;
    }

    public int getPopulation() {
        return population;
    }
}