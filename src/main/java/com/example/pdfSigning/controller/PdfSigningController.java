package com.example.pdfSigning.controller;

import org.springframework.web.bind.annotation.*;
import com.example.pdfSigning.dto.SignerRequestDto;
import com.example.pdfSigning.service.PdfSigningService;

@RestController
@RequestMapping("/pdf")
public class PdfSigningController {

    private final PdfSigningService signingService;

    //constructor injection
    public PdfSigningController(PdfSigningService signingService) {
        this.signingService = signingService;
    }

    //sending data to server
    @PostMapping("/sign")
    public String signPdf(@RequestBody SignerRequestDto request) throws Exception {
        signingService.signPdf(request);
        return "PDF Signed Successfully";
    }
}
