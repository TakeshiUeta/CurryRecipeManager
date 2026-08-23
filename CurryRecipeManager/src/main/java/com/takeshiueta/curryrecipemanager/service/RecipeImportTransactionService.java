package com.takeshiueta.curryrecipemanager.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.takeshiueta.curryrecipemanager.dto.RecipeImportDto;
import com.takeshiueta.curryrecipemanager.entity.Ingredient;
import com.takeshiueta.curryrecipemanager.entity.Recipe;
import com.takeshiueta.curryrecipemanager.entity.RecipeStep;
import com.takeshiueta.curryrecipemanager.mapper.IngredientMapper;
import com.takeshiueta.curryrecipemanager.mapper.RecipeMapper;
import com.takeshiueta.curryrecipemanager.mapper.RecipeStepMapper;

/**
 * インポートファイルのDBビジネスロジック
 */
@Service
public class RecipeImportTransactionService {
	// レシピマッパー
	@Autowired
	private RecipeMapper recipeMapper;
	// 材料マッパー
	@Autowired
	private IngredientMapper ingredientMapper;
	// 調理手順マッパー
	@Autowired
	private RecipeStepMapper stepMapper;

	/** インポートファイルdtoをDB登録するメソッド */
	@Transactional
	public void importOneRecipe(RecipeImportDto dto) {
		// レシピ基本情報
		Recipe recipe = new Recipe();

		// dtoからレシピ名、調理時間、評価をゲット
		String recipeName = dto.getRecipeName();
		Integer cookingTime = dto.getCookingTime();
		Integer evaluation = dto.getEvaluation();
		// dtoから材料一覧をゲット
		List<Ingredient> ingredients = dto.getIngredients();
		// dtoから調理手順一覧をゲット
		List<RecipeStep> steps = dto.getRecipeSteps();
		// それぞれの値をレシピ基本情報Entityにセット
		recipe.setRecipeName(recipeName);
		recipe.setCookingTime(cookingTime);
		recipe.setEvaluation(evaluation);
		// レシピ基本情報をＤＢ登録
		recipeMapper.insertOne(recipe);
		// レシピ基本情報からレシピIDをゲット
		Integer recipeId = recipe.getId();
		// 材料一覧にレシピIdをセットしてDB登録
		for (Ingredient ingredient : ingredients) {
			ingredient.setRecipeId(recipeId);
			ingredientMapper.insertOne(ingredient);
		}
		// 調理手順一覧にレシピIdをセットしてDB登録
		for (RecipeStep step : steps) {
			step.setRecipeId(recipeId);
			stepMapper.insertOne(step);
		}
	}

}
