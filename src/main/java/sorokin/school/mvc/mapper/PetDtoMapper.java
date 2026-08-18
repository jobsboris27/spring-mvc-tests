package sorokin.school.mvc.mapper;

import org.springframework.stereotype.Component;
import sorokin.school.mvc.controller.dto.PetDto;
import sorokin.school.mvc.model.Pet;

@Component
public class PetDtoMapper {

    public Pet map(PetDto dto) {
        if (dto == null) {
            return null;
        }

        Pet pet = new Pet();
        pet.setName(dto.getName());
        pet.setUserId(dto.getUserId());

        return pet;
    }
}
