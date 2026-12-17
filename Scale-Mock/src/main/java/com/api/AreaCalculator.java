package com.api;

import java.lang.Math;
import java.util.*;


interface Shape{
    public double area();
}

class Circle implements Shape{
    private final int r;
    public Circle(int r){
        this.r=r;
    }

    public double area(){
        return r*r*Math.PI;
    }
}

class Triangle implements Shape{
    private final int base;
    private final int height;
    public Triangle(int base,int height){
        this.base=base;
        this.height=height;
    }

    public double area(){
        return 0.5*base*height;
    }
}

class Polygon implements Shape{
    private final int sideLength;
    public Polygon(int sideLength){
        this.sideLength=sideLength;
    }

    public double area(){
        return 0.5*sideLength*sideLength;
    }
}

public class AreaCalculator {
    private final List<Shape> shapes;

    public AreaCalculator(List<Shape> shapes) {
        this.shapes = new ArrayList<>(shapes == null ? List.of() : shapes);
    }

    public double getTotalArea() {
        double total = 0;
        for (Shape shape : shapes) {
            if (shape != null) total += shape.area();
        }
        return total;
    }

    public void addShape(Shape shape) {
        if (shape != null) shapes.add(shape);
    }

    public int shapeCount() {
        return shapes.size();
    }
}




