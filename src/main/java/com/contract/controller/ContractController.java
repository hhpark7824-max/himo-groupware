package com.contract.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import com.contract.service.ContractService;
import com.contract.dto.ContractHeaderDto;
import com.contract.dto.ContractLoadResponse;
import com.contract.dto.ContractPrintRequest;

import org.springframework.http.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/contract")
public class ContractController {

    private final ContractService service;

    @GetMapping
    public String view() {
        return "contract/contract_view";
    }

    @GetMapping("/load")
    @ResponseBody
    public ContractLoadResponse load(@RequestParam String poderNo) {
        ContractHeaderDto head = service.loadHeader(poderNo);

        return ContractLoadResponse.builder()
                .head(head)
                .details(service.loadDetails(poderNo, head.getPoderDt()))
                .build();
    }

    @PostMapping("/print")
    @ResponseBody
    public String print(@RequestBody ContractPrintRequest req) {
        service.generatePdf(req);
        return "PDF 생성 완료";
    }

    @GetMapping("/file/{poderNo}")
    public ResponseEntity<byte[]> download(@PathVariable String poderNo) {
        byte[] data = service.loadPdfFile(poderNo);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(
                ContentDisposition.builder("attachment")
                        .filename(poderNo + ".pdf")
                        .build()
        );

        return new ResponseEntity<>(data, headers, HttpStatus.OK);
    }
}