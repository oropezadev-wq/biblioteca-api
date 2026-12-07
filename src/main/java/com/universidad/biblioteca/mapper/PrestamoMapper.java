package com.universidad.biblioteca.mapper;

import com.universidad.biblioteca.dto.PrestamoResponse;
import com.universidad.biblioteca.entity.Prestamo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

/** Convierte Prestamo en PrestamoResponse con el título del libro y el nombre del usuario. */
@Mapper(componentModel = "spring")
public interface PrestamoMapper {

    // @Mapping indica de dónde sale cada campo cuando los nombres no coinciden
    @Mapping(source = "libro.id", target = "libroId")
    @Mapping(source = "libro.titulo", target = "libroTitulo")
    @Mapping(source = "usuario.id", target = "usuarioId")
    @Mapping(source = "usuario.nombre", target = "usuarioNombre")
    PrestamoResponse toResponse(Prestamo prestamo);

    List<PrestamoResponse> toResponseList(List<Prestamo> prestamos);
}
