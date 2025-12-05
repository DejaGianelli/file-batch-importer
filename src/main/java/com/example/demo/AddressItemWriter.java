package com.example.demo;

import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;
import org.springframework.beans.factory.annotation.Autowired;

public class AddressItemWriter implements ItemWriter<Address> {

    private final AddressRepository addressRepository;

    @Autowired
    public AddressItemWriter(AddressRepository addressRepository) {
        this.addressRepository = addressRepository;
    }

    @Override
    public void write(Chunk<? extends Address> chunk) throws Exception {
        if (!chunk.isEmpty()) {
            addressRepository.saveAll(chunk);
        }
    }
}
