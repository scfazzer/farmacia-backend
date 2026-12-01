package com.farmaciasalud.repository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.farmaciasalud.dataaccess.MedicamentoCriteria;
import com.farmaciasalud.model.Medicamento;

@Repository
public interface MedicamentoRepository extends JpaRepository<Medicamento, Long>,
        JpaSpecificationExecutor<Medicamento> {

    Page<Medicamento> findByActivoTrue(Pageable pageable);
    long countByActivoTrue();

    default Page<Medicamento> buscarActivos(String q, Long categoriaId, Long proveedorId,
            Boolean requiereReceta, Pageable pageable) {
        return findAll(MedicamentoCriteria.activos(q, categoriaId, proveedorId, requiereReceta), pageable);
    }

    List<Medicamento> findByCategoriaIdAndActivoTrue(Long categoriaId);
    List<Medicamento> findByProveedorIdAndActivoTrue(Long proveedorId);

    @Query("SELECT m FROM Medicamento m WHERE m.stock <= m.stockMinimo AND m.activo = true ORDER BY m.stock ASC")
    List<Medicamento> findStockBajo();

    @Query("SELECT m FROM Medicamento m WHERE m.fechaVencimiento BETWEEN :hoy AND :limite AND m.activo = true ORDER BY m.fechaVencimiento ASC")
    List<Medicamento> findProximosAVencer(@Param("hoy") LocalDate hoy, @Param("limite") LocalDate limite);

    List<Medicamento> findByRequiereRecetaAndActivoTrue(Boolean requiereReceta);
}
