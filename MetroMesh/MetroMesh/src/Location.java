public class Location {
    String name;
    char type;      // 'H' = hospital, 'N' = normal
    int index;      // index in the graph

    Location(String name, char type, int index) {
        this.name = name;
        this.type = type;
        this.index = index;
    }
    boolean isHospital() { return type == 'H'; }
    String typeName() { return isHospital() ? "Hospital" : "Normal"; }
}
