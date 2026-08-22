package com.takeshiueta.curryrecipemanager.exception;

/**
 * インポートファイルのフォーマットが不正な場合に発生する例外
 */
public class ImportFormatException extends RuntimeException {

	public ImportFormatException(String message) {
		super(message);
	}

	public ImportFormatException(String message, Throwable cause) {
		super(message, cause);
	}
}