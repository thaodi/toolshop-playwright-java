package com.toolshop.api.models;

public record Customer(String id, String firstName, String lastName, String email, Address address, String password) {}
