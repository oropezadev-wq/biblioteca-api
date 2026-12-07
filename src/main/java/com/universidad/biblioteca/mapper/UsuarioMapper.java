package com.universidad.biblioteca.mapper;

import com.universidad.biblioteca.dto.UsuarioResponse;
import com.universidad.biblioteca.entity.Rol;
import com.universidad.biblioteca.entity.Usuario;
import org.mapstruct.Mapper;

import java.util.List;

/** Convierte Usuario en UsuarioResponse. El DTO no tiene contraseña, así que nunca se devuelve. */
@Mapper(componentModel = "spring")
public interface UsuarioMapper {

    UsuarioResponse toResponse(Usuario usuario);

    List<UsuarioResponse> toResponseList(List<Usuario> usuarios);

    // MapStruct usa este método para pasar cada Rol del Set a texto, por ejemplo "ROLE_ADMIN"
    default String rolATexto(Rol rol) {
        return rol.getNombre().name();
    }
}
