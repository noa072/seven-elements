# Seven Elements (Minecraft 26.2 / Fabric)

注意: このコードはまだビルドもゲーム内テストもしていません。

## 操作
- B: 元素を切り替え(炎→水→風→岩→雷→草→氷)
- R: 技(6秒)
- V: 奥義(30秒)

## ビルド方法 A: GitHub(PCに開発ソフト不要)
1. GitHubで新しいリポジトリを作る
2. このフォルダの中身をアップロードする
3. `.github/workflows/build.yml` が入っているか確認する。無ければ
   「Add file」→「Create new file」でこの名前を入力し、中身を貼り付ける
4. 「Actions」タブ → build → 緑のチェックが付いたら seven-elements-jar をダウンロード

## ビルド方法 B: 自分のPC
JDK 25 と Gradle 9.5.1 を入れて、このフォルダで `gradle build`。
jar は `build/libs/` にできます。

## 導入
1. Minecraft 26.2 に Fabric Loader を入れる
2. `mods` フォルダに Fabric API (26.2用) と、できた jar を入れる
