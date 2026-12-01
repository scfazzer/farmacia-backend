package com.farmaciasalud.dataaccess;

import com.farmaciasalud.model.Medicamento;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

public final class MedicamentoCriteria {

    private MedicamentoCriteria() {
    }

    public static Specification<Medicamento> activos(
            String texto, Long categoriaId, Long proveedorId, Boolean requiereReceta) {
        return (root, query, criteria) -> {
            List<Predicate> filtros = new ArrayList<>();
            filtros.add(criteria.isTrue(root.get("activo")));
            if (texto != null && !texto.isEmpty()) {
                var patron = criteria.lower(criteria.literal("%" + texto + "%"));
                filtros.add(criteria.or(
                        criteria.like(criteria.lower(root.get("nombre")), patron),
                        criteria.like(criteria.lower(root.get("principioActivo")), patron)));
            }
            if (categoriaId != null) {
                filtros.add(criteria.equal(root.get("categoria").get("id"), categoriaId));
            }
            if (proveedorId != null) {
                filtros.add(criteria.equal(root.get("proveedor").get("id"), proveedorId));
            }
            if (requiereReceta != null) {
                filtros.add(criteria.equal(root.get("requiereReceta"), requiereReceta));
            }
            return criteria.and(filtros);
        };
    }
}
