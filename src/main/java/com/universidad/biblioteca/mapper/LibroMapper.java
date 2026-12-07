package com.universidad.biblioteca.mapper;

import com.universidad.biblioteca.dto.LibroResponse;
import com.universidad.biblioteca.entity.Libro;
import org.mapstruct.Mapper;

/** Convierte Libro en LibroResponse. MapStruct escribe la implementación al compilar (target/generated-sources). */
@Mapper(componentModel = "spring")
public interface LibroMapper {

    // Los campos se llaman igual en la entidad y en el DTO, así que no hace falta @Mapping
    LibroResponse toResponse(Libro libro);
}
