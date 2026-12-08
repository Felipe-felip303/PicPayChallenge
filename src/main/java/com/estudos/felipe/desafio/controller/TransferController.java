package com.estudos.felipe.desafio.controller;

import com.estudos.felipe.desafio.dto.TransferRequest;
import com.estudos.felipe.desafio.dto.TransferResponse;
import com.estudos.felipe.desafio.service.TransferService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TransferController {

    private final TransferService transferService;

    public TransferController(TransferService transferService) {
        this.transferService = transferService;
    }

    @PostMapping("/transfer")
    public ResponseEntity<TransferResponse> transfer(@Valid @RequestBody TransferRequest request) {
        transferService.transfer(request.getPayer(), request.getPayee(), request.getValue());
        return ResponseEntity.ok(new TransferResponse("Transfer completed successfully"));
    }
}
