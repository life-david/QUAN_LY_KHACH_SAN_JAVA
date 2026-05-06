package project.model;

public class Service {

    private int id;
    private String service_name;
    private String type;
    private double price;
    private String unit;
    private int capacity;
    private String level;

    // Constructor
    public Service(int id, String service_name, String type, double price, String unit, int capacity, String level) {
        this.id = id;
        this.service_name = service_name;
        this.type = type;
        this.price = price;
        this.unit = unit;
        this.capacity = capacity;
        this.level = level;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getService_name() {
        return service_name;
    }

    public void setService_name(String service_name) {
        this.service_name = service_name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }


    public int getCapacity() {
        return capacity;
    }
    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    @Override
    public String toString() {
        return "Service{" +
                "id=" + id +
                ", service_name='" + service_name + '\'' +
                ", type='" + type + '\'' +
                ", price=" + price +
                ", unit='" + unit + '\'' +
                ", capacity=" + capacity +
                ", level='" + level + '\'' +
                '}';
    }
}