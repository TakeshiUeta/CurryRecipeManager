package com.takeshiueta.curryrecipemanager.dto;

import java.util.List;
import lombok.Data;

@Data
/** 
 * インポート終了後の結果
 */
public class ImportResult {
	/** 登録成功カウント */
	private Integer successCount;
	/** 登録失敗カウント */
	private Integer failureCount;
	/** 失敗したレシピ名とメッセージを格納 */
	private List<ImportError> errors;
}
