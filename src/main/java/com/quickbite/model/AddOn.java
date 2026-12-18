package com.quickbite.model;
public class AddOn {
	private int addOnId;
	private String name;
	private double price;

	public AddOn() {
	}

	public AddOn(String name, double price) {
		this.name = name;
		this.price = price;
	}

	public void setId(int id) {
		addOnId = id;
	}

	public int getId() {
		return addOnId;
	}
	
	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public double getPrice() {
		return price;
	}

	public void setPrice(double price) {
		this.price = price;
	}
}
