package com.takeshiueta.curryrecipemanager.dto;

import lombok.Data;

/**
 * インポートエラー時に返却
 * */
@Data
public class ImportError {
	/** 失敗したレシピ名 */
	private String recipeName;
	/** エラーメッセージ */
	private String message;
}