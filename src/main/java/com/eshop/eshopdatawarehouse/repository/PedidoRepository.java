package com.eshop.eshopdatawarehouse.repository;

import com.eshop.eshopdatawarehouse.domain.Cliente;
import com.eshop.eshopdatawarehouse.domain.Pedido;
import com.eshop.eshopdatawarehouse.domain.StatusPedido;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    List<Pedido> findByCliente(Cliente cliente);

    List<Pedido> findByStatus(StatusPedido status);
}
