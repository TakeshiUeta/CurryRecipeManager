package com.takeshiueta.curryrecipemanager.service;

import java.io.ByteArrayOutputStream;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.context.Context;

import java.util.List;

import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import com.takeshiueta.curryrecipemanager.dto.RecipePdfDto;
import com.takeshiueta.curryrecipemanager.dto.PdfOutputDto;
import com.takeshiueta.curryrecipemanager.entity.Ingredient;
import com.takeshiueta.curryrecipemanager.entity.Recipe;
import com.takeshiueta.curryrecipemanager.entity.RecipeStep;
import com.takeshiueta.curryrecipemanager.form.IngredientForm;
import com.takeshiueta.curryrecipemanager.form.RecipeStepForm;
import com.takeshiueta.curryrecipemanager.mapper.IngredientMapper;
import com.takeshiueta.curryrecipemanager.mapper.RecipeMapper;
import com.takeshiueta.curryrecipemanager.mapper.RecipeStepMapper;

/**
 * PDFビジネスロジック
 */
@Service
public class PdfService {
	// Thymeleafクラス
	@Autowired
	private SpringTemplateEngine templateEngine;
	// レシピマッパー
	@Autowired
	private RecipeMapper recipeMapper;
	// 材料マッパー
	@Autowired
	private IngredientMapper ingredientMapper;
	// 調理手順マッパー
	@Autowired
	private RecipeStepMapper recipeStepMapper;
	/** Modelマッパー(オブジェクト変換) */
	@Autowired
	private ModelMapper modelMapper;

	/** PDF作成 */
	public PdfOutputDto generatePdf(Integer id) throws Exception {
		// PDF用dto
		RecipePdfDto dto = new RecipePdfDto();
		// Thymeleaf用Contextを生成
		Context context = new Context();
		// レシピ1件取得
		Recipe recipe = recipeMapper.findById(id);
		// レシピidと紐付いている材料を取得
		List<Ingredient> ingredients = ingredientMapper.findByRecipeId(id);
		// エンティティクラス→フォームクラスに変換
		List<IngredientForm> ingredientForms = ingredients.stream()
				.map(ingredient -> modelMapper.map(ingredient, IngredientForm.class)).toList();
		// レシピidと紐付いている調理手順を取得
		List<RecipeStep> steps = recipeStepMapper.findByRecipeId(id);
		// エンティティクラス→フォームクラスに変換
		List<RecipeStepForm> stepForms = steps.stream()
				.map(recipeStep -> modelMapper.map(recipeStep, RecipeStepForm.class)).toList();
		// それぞれの値をdtoにセット
		dto.setRecipeName(recipe.getRecipeName());
		dto.setCookingTime(recipe.getCookingTime());
		dto.setEvaluation(recipe.getEvaluation());
		dto.setIngredients(ingredientForms);
		dto.setRecipeSteps(stepForms);
		// コンテキストにセット
		context.setVariable("pdfDto", dto);

		// pdf-test.htmlをThymeleafで処理
		String html = templateEngine.process("pdf/pdf", context);
		// メモリ上のバイト配列を読み込み出力変数とする
		try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
			// PDF生成クラス
			PdfRendererBuilder builder = new PdfRendererBuilder();
			// 日本語フォントを登録
			ClassPathResource fontResource = new ClassPathResource("fonts/NotoSansCJKjp-Regular.ttf");

			// フォントをPDF生成に登録
			builder.useFont(fontResource.getFile(), "Noto Sans JP");
			// htmlをPDF化
			builder.withHtmlContent(html, null);
			// バイト配列をPDFに格納
			builder.toStream(outputStream);
			// PDF生成処理
			builder.run();
			// PDF出力用dto
			PdfOutputDto output = new PdfOutputDto();
			// PDFをセット
			output.setPdf(outputStream.toByteArray());
			// ファイル名をセット
			output.setFileName(recipe.getRecipeName() + ".pdf");
			//dtoを返却
			return output;
		}

	}

}
