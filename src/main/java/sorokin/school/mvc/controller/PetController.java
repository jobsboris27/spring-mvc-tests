package sorokin.school.mvc.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sorokin.school.mvc.controller.dto.PetDto;
import sorokin.school.mvc.mapper.PetDtoMapper;
import sorokin.school.mvc.model.Pet;
import sorokin.school.mvc.service.PetService;

@RestController
@RequestMapping("/pets")
public class PetController {
    private final PetService petService;
    private final PetDtoMapper petDtoMapper;

    public PetController(PetService petService, PetDtoMapper petDtoMapper) {
        this.petService = petService;
        this.petDtoMapper = petDtoMapper;
    }

    @PostMapping
    public ResponseEntity<Pet> createPet(@Valid @RequestBody PetDto petDto) {
        var pet = petDtoMapper.map(petDto);
        return new ResponseEntity<>(petService.createPet(pet), HttpStatus.CREATED);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePet(@PathVariable Long id) {
        petService.deletePet(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
