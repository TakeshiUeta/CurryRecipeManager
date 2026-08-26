package com.takeshiueta.curryrecipemanager.dto;

import lombok.Data;

/**PDF出力用dto*/
@Data
public class PdfOutputDto {

    /** PDFデータ */
    private byte[] pdf;

    /** ファイル名 */
    private String fileName;
}