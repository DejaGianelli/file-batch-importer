package com.example.demo;

import org.springframework.batch.item.file.LineMapper;

public class AddressLineMapper implements LineMapper<Address> {

    @Override
    public Address mapLine(String line, int lineNumber) {
        String fullAddress = line.split(";")[1];
        String[] split = fullAddress.split(",");
        String street = split[0].trim();
        String number = split[1].split("-")[0].trim();
        String city = split[1].split("-")[1].trim();
        Address address = new Address();
        address.setStreet(street);
        address.setNumber(number);
        address.setCity(city);
        return address;
    }
}
