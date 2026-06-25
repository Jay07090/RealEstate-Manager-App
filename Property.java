public abstract class Property {
    private int id;
    private String location;
    private double price;
    private String type;

    public Property(int id, String location, double price, String type) {
        this.id = id;
        this.location = location;
        this.price = price;
        this.type = type;
    }

    public int getId() { return id; }
    public String getLocation() { return location; }
    public double getPrice() { return price; }
    public String getType() { return type; }

    public abstract String getDetails();

    public String toCSV() {
        return id + "," + type + "," + location + "," + price;
    }
}
