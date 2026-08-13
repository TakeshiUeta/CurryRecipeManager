# ==============================
# ビルドステージ
# ==============================
FROM eclipse-temurin:17-jdk AS build

# コンテナ内の作業ディレクトリを設定
WORKDIR /app
# プロジェクト一式をコピー
COPY . .
# MavenでJARを作成
RUN ./mvnw clean package -DskipTests

# ==============================
# 実行ステージ
# ==============================
FROM eclipse-temurin:17-jdk
# コンテナ内の作業ディレクトリ
WORKDIR /app
# ビルドしたJARをコピー
COPY --from=build /app/target/CurryRecipeManager-0.0.1-SNAPSHOT.jar app.jar
# H2 File Databaseをコピー
COPY --from=build /app/data ./data
# Spring Bootアプリケーションを起動
ENTRYPOINT ["java", "-jar", "app.jar"]