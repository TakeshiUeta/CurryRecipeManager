package com.takeshiueta.curryrecipemanager.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

import com.takeshiueta.curryrecipemanager.dto.ImportError;
import com.takeshiueta.curryrecipemanager.dto.ImportResult;
import com.takeshiueta.curryrecipemanager.dto.RecipeImportDto;

/**
 * インポートファイルビジネスロジック
 */
@Service
public class RecipeImportService {
	@Autowired
	private RecipeImportTransactionService transactionService;

	/** インポートファイル情報をDB登録するメソッド */
	public ImportResult importFileInsert(List<RecipeImportDto> dtos) {
		//インポート終了後の結果
		ImportResult result = new ImportResult();
		//登録成功カウント
		Integer successCount = 0;
		//登録失敗カウント
		Integer failureCount = 0;
		//失敗したレシピ名とメッセージリスト
		List<ImportError> errors = new ArrayList<>();
		
		for (RecipeImportDto dto : dtos) {
			try {
				//DB登録
				transactionService.importOneRecipe(dto);
				successCount++;
			} catch (DataAccessException e) {
				//インポートエラー時に返却
				ImportError impError = new ImportError();
				failureCount++;
				//失敗したレシピ名をセットする
				impError.setRecipeName(dto.getRecipeName());
				//エラーメッセージをセット
				impError.setMessage(dto.getRecipeName()+"の登録に失敗しました");
				//リストに追加
				errors.add(impError);
			}
		}
		//インポート結果にそれぞれの値を詰める
		result.setFailureCount(failureCount);
		result.setSuccessCount(successCount);
		result.setErrors(errors);
		return result;
	}

}
