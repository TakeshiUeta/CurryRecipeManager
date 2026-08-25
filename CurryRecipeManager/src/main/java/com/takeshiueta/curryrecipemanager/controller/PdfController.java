package com.takeshiueta.curryrecipemanager.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.takeshiueta.curryrecipemanager.service.PdfService;

@Controller
public class PdfController {
	//PDFビジネスロジック
	@Autowired
    private PdfService pdfService;
    
    @GetMapping("/pdf/pdf-test")
    public ResponseEntity<byte[]> generatePdf(Model model) throws Exception {
        // PDF生成
        byte[] pdf = pdfService.generateTestPdf();
        
        return ResponseEntity
        		//HttpStatus ok    		
                .ok()
                //ブラウザをPDFに設定
                .contentType(MediaType.APPLICATION_PDF)
                //表示するPDFデータを格納
                .body(pdf);
    }
}