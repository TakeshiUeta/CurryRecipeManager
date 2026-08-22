package com.takeshiueta.curryrecipemanager.parser;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import com.takeshiueta.curryrecipemanager.dto.RecipeImportDto;
import com.takeshiueta.curryrecipemanager.entity.Ingredient;
import com.takeshiueta.curryrecipemanager.entity.RecipeStep;
import com.takeshiueta.curryrecipemanager.exception.ImportFormatException;

/**
 * CSVファイル読み込みクラス
 */
@Component
public class RecipeImportParser {

	/** dto作成メソッド */
	public List<RecipeImportDto> parse(InputStream inputStream) throws IOException {
		// ファイルインポートDTO
		List<RecipeImportDto> recipes = new ArrayList<>();
		// ファイル読み込み
		try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
			// 1行分のテキスト
			String line;
			// セクション名
			String section = "";
			// ヘッダー読み込みフラグ
			boolean skipHeader = false;
			// 1レシピ分のDTO
			RecipeImportDto currentRecipe = null;
			// セクション正常フラグ
			boolean sectionFound = false;
			// セクション裁定リスト
			List<String> sections = new ArrayList<>();
			sections.add("[RECIPE]");
			sections.add("[INGREDIENT]");
			sections.add("[STEP]");
			// 実際のセクションを格納するリスト
			List<String> exSections = new ArrayList<>();

			// 1行分のテキストがnull以外は処理を繰り返す
			while ((line = reader.readLine()) != null) {
				// lineが今どこを読んでいるかを認識してセクションに何が入っているかを確認して順番を確認する
				if (line.startsWith("[") && line.endsWith("]")) {
					exSections.add(line);
					// []が存在するためセクション名あり
					sectionFound = true;
					// ここで1行ずつ処理する
					if (line.equals("[RECIPE]")) {
						// セクションが空文字じゃないかつSTEPでもない場合はフォーマットエラー
						if (!section.isEmpty() && !section.equals("STEP")) {
							throw new ImportFormatException("セクションの順序が不正です");
						}
						// すでにレシピを読み込んでいたら、前のレシピを確定
						if (currentRecipe != null) {
							recipes.add(currentRecipe);
						}
						// レシピ
						section = "RECIPE";
						// 1レシピ分のDTOを作成
						currentRecipe = new RecipeImportDto();
					} else if (line.equals("[INGREDIENT]")) {
						// セクションがレシピじゃない場合はフォーマットエラー
						if (!section.equals("RECIPE")) {
							throw new ImportFormatException("セクションの順序が不正です");
						}
						// 材料
						section = "INGREDIENT";
					} else if (line.equals("[STEP]")) {
						// セクションが材料じゃない場合はフォーマットエラー
						if (!section.equals("INGREDIENT")) {
							throw new ImportFormatException("セクションの順序が不正です");
						}
						// 手順
						section = "STEP";
					} else {
						throw new ImportFormatException("セクション名が不正です");
					}
					// セクションが検出されたときにヘッダーフラグをtrueにする
					skipHeader = true;
				} else if (line.isBlank()) {
					// 空行
					continue;
				} else if (skipHeader) {
					// ヘッダーをスキップ
					skipHeader = false;
				} else {
					// 現在のsectionに応じて項目を処理
					if ("RECIPE".equals(section)) {
						// 区切り文字
						String[] values = line.split(",", -1);
						// 区切り文字が3以外の場合フォーマットエラー
						if (values.length != 3) {
							throw new ImportFormatException("項目数が不正です。");
						}
						// レシピ名
						currentRecipe.setRecipeName(values[0]);
						String recipeName = currentRecipe.getRecipeName();
						// レシピ名がない場合フォーマットエラー
						if (recipeName.isBlank()) {
							throw new ImportFormatException("レシピ名は必須です。");
						}
						// 調理時間がない場合フォーマットエラー
						if (values[1].isBlank()) {
							throw new ImportFormatException("調理時間は必須です。");
						}
						
						try {
							// 調理時間
							currentRecipe.setCookingTime(Integer.valueOf(values[1]));
							// 調理時間が数列以外の場合はフォーマットエラー
						} catch (NumberFormatException e) {
							throw new ImportFormatException("調理時間の型が不正です。", e);
						}
						
						// 評価がない場合フォーマットエラー
						if (values[2].isBlank()) {
						    throw new ImportFormatException("評価は必須です。");
						}
						
						try {
							// 評価
							currentRecipe.setEvaluation(Integer.valueOf(values[2]));
						} catch (NumberFormatException e) {
							throw new ImportFormatException("評価の型が不正です。", e);
						}
						
						Integer evaluation = currentRecipe.getEvaluation();
						// レシピ名が100文字より大きい場合フォーマットエラー
						if (recipeName.length() > 100) {
							throw new ImportFormatException("レシピ名は100文字以内で記載してください。");
						}
						// 評価が1～5以外ならフォーマットエラー
						if (evaluation < 1 || evaluation > 5) {
							throw new ImportFormatException("評価は1～5の範囲で指定してください。");
						}
					} else if ("INGREDIENT".equals(section)) {
						// 材料のEntityクラスをnew
						Ingredient ingredient = new Ingredient();
						// 区切り文字。カンマは除外
						String[] values = line.split(",", -1);
						// 区切り文字が3以外の場合フォーマットエラー
						if (values.length != 3) {
							throw new ImportFormatException("項目数が不正です。");
						}
						// 材料名
						String ingredientName = values[0];
						// 分量
						String amount = values[1];
						// 単位
						String unit = values[2];
						// 材料名がない場合フォーマットエラー
						if (ingredientName.isBlank()) {
							throw new ImportFormatException("材料名は必須です。");
						}
						// 材料名が100文字より大きい場合フォーマットエラー
						if (ingredientName.length() > 100) {
							throw new ImportFormatException("材料名は100文字以内で記載してください。");
						}
						// 分量がない場合フォーマットエラー
						if (amount.isBlank()) {
							throw new ImportFormatException("分量は必須です。");
						}
						// 分量が20桁以上の場合はフォーマットエラー
						if (amount.length() > 20) {
							throw new ImportFormatException("分量は20文字以内で記載してください。");
						}
						// 単位がない場合フォーマットエラー
						if (unit.isBlank()) {
							throw new ImportFormatException("単位は必須です。");
						}
						// 単位が3桁以上の場合はフォーマットエラー
						if (unit.length() > 3) {
							throw new ImportFormatException("単位は3文字以内で記載してください。");
						}
						// それぞれの値をセット
						ingredient.setIngredientName(ingredientName);
						ingredient.setAmount(amount);
						ingredient.setUnit(unit);
						// dtoに詰める
						currentRecipe.getIngredients().add(ingredient);
					} else if ("STEP".equals(section)) {
						// 手順のEntityクラスをnew
						RecipeStep recipeStep = new RecipeStep();
						// 区切り文字。カンマは除外
						String[] values = line.split(",", -1);
						// 区切り文字が2以外の場合フォーマットエラー
						if (values.length != 2) {
							throw new ImportFormatException("項目数が不正です。");
						}
						try {
							// 手順番号がない場合フォーマットエラー
							if (values[0].isBlank()) {
								throw new ImportFormatException("手順番号は必須です。");
							}
							// 手順番号
							Integer stepNo = Integer.valueOf(values[0]);
							// 手順番号をセット
							recipeStep.setStepNo(stepNo);
							// 手順番号が数列以外の場合はフォーマットエラー
						} catch (NumberFormatException e) {
							throw new ImportFormatException("手順番号の型が不正です。", e);
						}
						// 手順内容
						String content = values[1];
						// 手順内容がない場合フォーマットエラー
						if (content.isBlank()) {
							throw new ImportFormatException("手順内容は必須です。");
						}
						// 手順内容が500桁以上の場合はフォーマットエラー
						if (content.length() > 500) {
							throw new ImportFormatException("500文字以内で記載してください。");
						}
						// 手順内容をセット
						recipeStep.setContent(content);
						// dtoに詰める
						currentRecipe.getRecipeSteps().add(recipeStep);
					}
				}
			}
			// 必須セクション裁定
			for (int i = 0; i < sections.size(); i++) {
				String sectionA = sections.get(i);
				// セクション名有無フラグ
				boolean sectionHave = false;
				for (int j = 0; j < exSections.size(); j++) {
					String sectionB = exSections.get(j);
					if (sectionA.equals(sectionB)) {
						sectionHave = true;
					}
				}
				if (!sectionHave) {
					throw new ImportFormatException("必須セクションが存在しません");
				}
			}
			// セクション不在
			if (!sectionFound) {
				throw new ImportFormatException("セクションが存在しません");
			}
			if (currentRecipe != null) {
				recipes.add(currentRecipe);
			}
		} catch (NumberFormatException e) {
			throw new ImportFormatException("数値項目の型が不正です。", e);
		}
		return recipes;
	}
}
