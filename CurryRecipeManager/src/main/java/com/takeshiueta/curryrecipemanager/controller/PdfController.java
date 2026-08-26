package com.takeshiueta.curryrecipemanager.controller;

import java.nio.charset.StandardCharsets;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.takeshiueta.curryrecipemanager.dto.PdfOutputDto;
import com.takeshiueta.curryrecipemanager.service.PdfService;

@Controller
public class PdfController {
	// PDFビジネスロジック
	@Autowired
	private PdfService pdfService;

	@GetMapping("/pdf/pdf")
	public ResponseEntity<byte[]> generatePdf(@RequestParam Integer id) throws Exception {
		// PDF生成
		PdfOutputDto output = pdfService.generatePdf(id);
		//ダウンロード用の設定を作る
		ContentDisposition contentDisposition = ContentDisposition.attachment()
				//ファイル名を設定して文字コードをUTF8に
				.filename(output.getFileName(), StandardCharsets.UTF_8).build();
		//HTTPレスポンスは200
		return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF)
				//ダウンロード情報をHTTPヘッダーに設定してPDFを格納 
				.header(HttpHeaders.CONTENT_DISPOSITION, contentDisposition.toString()).body(output.getPdf());
	}
}