package com.andreemeilioc.eunoia_e_comm.products.mappers;

import com.andreemeilioc.eunoia_e_comm.products.models.dtos.responses.CategoryBasicResponse;
import com.andreemeilioc.eunoia_e_comm.products.models.entities.Category;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CategoryMapper {
    CategoryBasicResponse categoryEntityToBasicResponse(Category category);
}
