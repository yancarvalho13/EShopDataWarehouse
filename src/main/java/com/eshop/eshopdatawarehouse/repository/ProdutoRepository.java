package com.eshop.eshopdatawarehouse.repository;

import com.eshop.eshopdatawarehouse.domain.Produto;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {
}
