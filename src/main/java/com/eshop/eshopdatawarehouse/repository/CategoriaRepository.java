package com.eshop.eshopdatawarehouse.repository;

import com.eshop.eshopdatawarehouse.domain.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
}
