public class House extends Property {
    private int bedrooms;
    private double areaSqFt;
    private boolean hasParking;

    public House(int id, String location, double price, String type,
                 int bedrooms, double areaSqFt, boolean hasParking) {
        super(id, location, price, type);
        this.bedrooms = bedrooms;
        this.areaSqFt = areaSqFt;
        this.hasParking = hasParking;
    }

    public int getBedrooms() { return bedrooms; }
    public double getAreaSqFt() { return areaSqFt; }
    public boolean hasParking() { return hasParking; }

    @Override
    public String getDetails() {
        return String.format("ID:%d | %s | %s | ₹%.0f | %d bed | %.0f sqft | Parking:%s",
            getId(), getType(), getLocation(), getPrice(),
            bedrooms, areaSqFt, hasParking ? "Yes" : "No");
    }

    @Override
    public String toCSV() {
        return super.toCSV() + "," + bedrooms + "," + areaSqFt + "," + hasParking;
    }

    public static House fromCSV(String line) throws InvalidPropertyException {
        String[] p = line.split(",");
        if (p.length < 7) throw new InvalidPropertyException("Bad CSV: " + line);
        try {
            return new House(Integer.parseInt(p[0].trim()), p[2].trim(),
                Double.parseDouble(p[3].trim()), p[1].trim(),
                Integer.parseInt(p[4].trim()), Double.parseDouble(p[5].trim()),
                Boolean.parseBoolean(p[6].trim()));
        } catch (NumberFormatException e) {
            throw new InvalidPropertyException("Invalid data: " + line);
        }
    }
}
