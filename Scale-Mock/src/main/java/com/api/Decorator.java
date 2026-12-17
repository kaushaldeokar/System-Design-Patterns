package com.api;

public class Decorator {
}


// ---------- Core interface ----------

interface Coffee {
    double price();
    String description();
}

// ---------- Base drinks (enum) ----------

enum BaseDrink {
    ESPRESSO(10.0, "Espresso"),
    HOUSE_BLEND(10.0, "House Blend");

    final double price;
    final String name;

    BaseDrink(double price, String name) {
        this.price = price;
        this.name = name;
    }
}

class SimpleCoffee implements Coffee {
    private final BaseDrink drink;

    public SimpleCoffee(BaseDrink drink) {
        if (drink == null) throw new IllegalArgumentException("drink must not be null");
        this.drink = drink;
    }

    @Override public double price() { return drink.price; }
    @Override public String description() { return drink.name; }
}

// ---------- Add-on pricing (enum) ----------

enum AddOnPricing {
    MILK(5.0, " + Milk"),
    CARAMEL(6.0, " + Caramel"),
    WHIPPED_CREAM(6.0, " + Whipped Cream");

    final double price;
    final String label;

    AddOnPricing(double price, String label) {
        this.price = price;
        this.label = label;
    }
}

// ---------- Abstract decorator ----------

abstract class CoffeeDecorator implements Coffee {
    protected final Coffee coffee;

    protected CoffeeDecorator(Coffee coffee) {
        if (coffee == null) throw new IllegalArgumentException("coffee must not be null");
        this.coffee = coffee;
    }

    @Override public double price() { return coffee.price(); }
    @Override public String description() { return coffee.description(); }
}

// ---------- Concrete add-ons ----------

class AddOnMilk extends CoffeeDecorator {
    public AddOnMilk(Coffee coffee) { super(coffee); }

    @Override public double price() {
        return super.price() + AddOnPricing.MILK.price;
    }

    @Override public String description() {
        return super.description() + AddOnPricing.MILK.label;
    }
}

class AddOnCaramel extends CoffeeDecorator {
    public AddOnCaramel(Coffee coffee) { super(coffee); }

    @Override public double price() {
        return super.price() + AddOnPricing.CARAMEL.price;
    }

    @Override public String description() {
        return super.description() + AddOnPricing.CARAMEL.label;
    }
}

class AddOnWhippedCream extends CoffeeDecorator {
    public AddOnWhippedCream(Coffee coffee) { super(coffee); }

    @Override public double price() {
        return super.price() + AddOnPricing.WHIPPED_CREAM.price;
    }

    @Override public String description() {
        return super.description() + AddOnPricing.WHIPPED_CREAM.label;
    }
}

// ---------- Builder ----------

class CoffeeBuilder {
    private Coffee current;

    private CoffeeBuilder(Coffee base) {
        this.current = base;
    }

    public static CoffeeBuilder of(BaseDrink drink) {
        return new CoffeeBuilder(new SimpleCoffee(drink));
    }

    public CoffeeBuilder withMilk() {
        current = new AddOnMilk(current);
        return this;
    }

    public CoffeeBuilder withCaramel() {
        current = new AddOnCaramel(current);
        return this;
    }

    public CoffeeBuilder withWhippedCream() {
        current = new AddOnWhippedCream(current);
        return this;
    }

    public Coffee build() {
        return current;
    }
}

// ---------- Main ----------
//
//public class Main {
//    public static void main(String[] args) {
//        Coffee order = CoffeeBuilder.of(BaseDrink.ESPRESSO)
//                .withWhippedCream()
//                .withMilk()
//                .withCaramel()
//                .build();
//
//        System.out.printf("%s = $%.1f%n", order.description(), order.price());
//        // Espresso + Whipped Cream + Milk + Caramel = $27.0
//    }
//}