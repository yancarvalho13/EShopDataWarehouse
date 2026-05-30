package com.eshop.eshopdatawarehouse.controller;

import com.eshop.eshopdatawarehouse.dto.EtlStatusResponse;
import com.eshop.eshopdatawarehouse.service.EtlService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/etl")
public class EtlController {

    private final EtlService etlService;

    public EtlController(EtlService etlService) {
        this.etlService = etlService;
    }

    @PostMapping("/executar")
    public ResponseEntity<EtlStatusResponse> executarEtl() {
        return ResponseEntity.ok(etlService.executarEtl());
    }

    @GetMapping("/status")
    public ResponseEntity<EtlStatusResponse> status() {
        return ResponseEntity.ok(etlService.obterStatus());
    }
}
