package foodmanagementsystem.entity;

public class Food {

    private String id;
    private String name;
    private String category;
    private String price;

    public Food(String id, String name, String category, String price) {
        this.id       = id;
        this.name     = name;
        this.category = category;
        this.price    = price;
    }

    public String getId()       { return id; }
    public String getName()     { return name; }
    public String getCategory() { return category; }
    public String getPrice()    { return price; }

    public void setId(String id)             { this.id = id; }
    public void setName(String name)         { this.name = name; }
    public void setCategory(String category) { this.category = category; }
    public void setPrice(String price)       { this.price = price; }

    public String toLine() {
        return id + "," + name + "," + category + "," + price;
    }

    public static Food fromLine(String line) {
        if (line == null) return null;
        String[] data = line.split(",", -1);
        if (data.length != 4) return null;
        return new Food(data[0], data[1], data[2], data[3]);
    }

    public Object[] toRow() {
        return new Object[]{ id, name, category, price };
    }
}