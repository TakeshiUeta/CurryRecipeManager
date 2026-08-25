package com.takeshiueta.curryrecipemanager.service;

import java.io.ByteArrayOutputStream;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.context.Context;

import java.util.List;

import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import com.takeshiueta.curryrecipemanager.entity.Ingredient;
import com.takeshiueta.curryrecipemanager.entity.Recipe;
import com.takeshiueta.curryrecipemanager.entity.RecipeStep;
import com.takeshiueta.curryrecipemanager.mapper.IngredientMapper;
import com.takeshiueta.curryrecipemanager.mapper.RecipeMapper;
import com.takeshiueta.curryrecipemanager.mapper.RecipeStepMapper;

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

	public byte[] generateTestPdf() throws Exception {
		// Thymeleaf用Contextを生成
		Context context = new Context();
		// レシピ1件取得
		Recipe recipe = recipeMapper.findById(1);
		// レシピidと紐付いている材料を取得
		List<Ingredient> ingredients = ingredientMapper.findByRecipeId(1);
		// レシピidと紐付いている調理手順を取得
		List<RecipeStep> steps = recipeStepMapper.findByRecipeId(1);
		//コンテキストにセット
		context.setVariable("recipe", recipe);
		context.setVariable("ingredients", ingredients);
		context.setVariable("steps", steps);
		
		// pdf-test.htmlをThymeleafで処理
		String html = templateEngine.process("pdf/pdf-test", context);

		System.out.println("===== PDF HTML START =====");
		System.out.println(html);
		System.out.println("===== PDF HTML END =====");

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

			return outputStream.toByteArray();
		}

	}

}
