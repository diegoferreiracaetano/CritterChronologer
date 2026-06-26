package com.udacity.jdnd.course3.critter.pet;

import com.udacity.jdnd.course3.critter.common.ResourceNotFoundException;
import com.udacity.jdnd.course3.critter.user.Customer;
import com.udacity.jdnd.course3.critter.user.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class PetService {
    private final PetRepository petRepository;
    private final CustomerRepository customerRepository;

    public PetService(PetRepository petRepository, CustomerRepository customerRepository) {
        this.petRepository = petRepository;
        this.customerRepository = customerRepository;
    }

    public Pet savePet(Pet pet, long ownerId) {
        Customer customer = customerRepository.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found: " + ownerId));
        pet.setCustomer(customer);
        Pet savedPet = petRepository.save(pet);
        customer.getPets().add(savedPet);
        return savedPet;
    }

    @Transactional(readOnly = true)
    public Pet getPet(long petId) {
        return petRepository.findById(petId)
                .orElseThrow(() -> new ResourceNotFoundException("Pet not found: " + petId));
    }

    @Transactional(readOnly = true)
    public List<Pet> getAllPets() {
        return petRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Pet> getPetsByOwner(long ownerId) {
        return petRepository.findByCustomerId(ownerId);
    }
}
