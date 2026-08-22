package com.takeshiueta.curryrecipemanager.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

import com.takeshiueta.curryrecipemanager.entity.Ingredient;
import com.takeshiueta.curryrecipemanager.entity.RecipeStep;

/**
 * ファイルインポートDTO
 */
@Data
public class RecipeImportDto {
	/** レシピ名 */
	private String recipeName;
	/** 調理時間 */
	private Integer cookingTime;
	/** 評価 */
	private Integer evaluation;
	/** 材料一覧 */
	private List<Ingredient> ingredients = new ArrayList<>();
	/** 調理手順一覧 */
	private List<RecipeStep> recipeSteps = new ArrayList<>();
}
