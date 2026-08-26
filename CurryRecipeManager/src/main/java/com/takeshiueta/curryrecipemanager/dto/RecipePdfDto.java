package com.takeshiueta.curryrecipemanager.dto;

import java.util.ArrayList;
import java.util.List;

import com.takeshiueta.curryrecipemanager.form.IngredientForm;
import com.takeshiueta.curryrecipemanager.form.RecipeStepForm;

import lombok.Data;

/**
 * PDF作成用dto
 */
@Data
public class RecipePdfDto {
	/** レシピ名 */
	private String recipeName;
	/** 調理時間 */
	private Integer cookingTime;
	/** 評価 */
	private Integer evaluation;
	/** 材料一覧 */
	private List<IngredientForm> ingredients = new ArrayList<>();
	/** 調理手順一覧 */
	private List<RecipeStepForm> recipeSteps = new ArrayList<>();

}
