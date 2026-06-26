package com.udacity.jdnd.course3.critter.pet;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class PetController {
    private final PetService petService;

    public PetController(PetService petService) {
        this.petService = petService;
    }

    @PostMapping("/pet")
    public PetDTO savePet(@RequestBody PetDTO petDTO) {
        return toPetDTO(petService.savePet(toPet(petDTO), petDTO.getOwnerId()));
    }

    @GetMapping("/pet/{petId}")
    public PetDTO getPet(@PathVariable long petId) {
        return toPetDTO(petService.getPet(petId));
    }

    @GetMapping("/pet")
    public List<PetDTO> getPets() {
        return petService.getAllPets().stream().map(this::toPetDTO).toList();
    }

    @GetMapping("/pet/owner/{ownerId}")
    public List<PetDTO> getPetsByOwner(@PathVariable long ownerId) {
        return petService.getPetsByOwner(ownerId).stream().map(this::toPetDTO).toList();
    }

    private Pet toPet(PetDTO petDTO) {
        Pet pet = new Pet();
        if (petDTO.getId() > 0) {
            pet.setId(petDTO.getId());
        }
        pet.setType(petDTO.getType());
        pet.setName(petDTO.getName());
        pet.setBirthDate(petDTO.getBirthDate());
        pet.setNotes(petDTO.getNotes());
        return pet;
    }

    private PetDTO toPetDTO(Pet pet) {
        PetDTO petDTO = new PetDTO();
        petDTO.setId(pet.getId());
        petDTO.setType(pet.getType());
        petDTO.setName(pet.getName());
        petDTO.setBirthDate(pet.getBirthDate());
        petDTO.setNotes(pet.getNotes());
        petDTO.setOwnerId(pet.getCustomer().getId());
        return petDTO;
    }
}
