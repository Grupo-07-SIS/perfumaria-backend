package com.perfumaria.mapper;

import com.perfumaria.dto.categoria.CategoriaRequestDTO;
import com.perfumaria.dto.categoria.CategoriaResponseDTO;
import com.perfumaria.model.Categoria;

public class CategoriaMapper {

    public static Categoria toEntity(CategoriaRequestDTO dto) {
        if (dto == null) return null;

        Categoria categoria = new Categoria();
        categoria.setNome(dto.getNome());
        return categoria;
    }

    public static CategoriaResponseDTO toResponse(Categoria categoria, int qtdProdVinculados) {
        if (categoria == null) return null;

        CategoriaResponseDTO dto = new CategoriaResponseDTO();
        dto.setId(categoria.getIdCategoria());
        dto.setNome(categoria.getNome());
        dto.setQtdProdVinculados(qtdProdVinculados);
        return dto;
    }
}
