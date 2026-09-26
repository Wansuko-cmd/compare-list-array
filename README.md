# compare-list-array

`FloatArray` vs `Array<Float>` vs `List<Float>` の性能特性を比較する用のリポジトリ。

## 比較項目

各項目は、なるべく観点が被らないように選んでいる。

1. **要素ごとの掛け算**：連続した領域を逐次に読み書きする、最も基本的なアクセスパターンでの差
2. **転置**：非連続（飛び飛び）な読み取りが混ざった時に、アクセスパターンの悪さがどう効いてくるか
3. **配列コピー**：`copyOf()` / `ArrayList(a)` のような、バルクコピー最適化（intrinsic）を使えるかどうかの差
4. **動的な追加**：サイズが未知のまま先頭から積み上げていく、構造的な伸長コストの差（固定長 vs 可変長）
5. **行列積**：上記の要素（連続/非連続アクセス・算術演算）が混ざった、総合力を見るための複合ベンチマーク

### 総合早見表

○＝速い、△＝中間、×＝遅い（JVM・JS・Native共通の傾向、詳細な数値は後述）

|項目|FloatArray|Array\<Float>|List\<Float>|
|:--|:-:|:-:|:-:|
|1. 要素ごとの掛け算|○|△|×|
|2. 転置|○|△|×|
|3. 配列コピー|○|△|△※|
|4. 動的な追加|△|×|○|
|5. 行列積|○|△|×|

※ 配列コピーはJVMではList/Array/FloatArrayがほぼ同水準（僅差でFloatArrayが優勢）だが、JS・Nativeでは差が大きく開きFloatArrayが最速になる（最遅はJSではList・Arrayがほぼ同水準、NativeではListが最遅）。詳細は下表参照。

計測には[kotlinx-benchmark](https://github.com/Kotlin/kotlinx-benchmark)（JVM側は内部でJMHを利用）を使用。

## 実行方法

```bash
./gradlew benchmark
```

登録済みの全ターゲット（JVM / JS (Node.js) / Kotlin Native）をまとめて実行する。

## 計測結果

- GitHub Actions（`ubuntu-latest`）上で実行（[実行ログ](https://github.com/Wansuko-cmd/compare-list-array/actions/runs/36029153576)）
- 要素ごとの掛け算・配列コピー：サイズ100,000
- 転置：`MAT_M=128, MAT_N=128`（M行N列 → N行M列。定数を変えれば長方形でも計測可能）
- 行列積：`MAT_M=128, MAT_K=128, MAT_N=128`（M行K列 × K行N列 → M行N列。定数を変えれば非正方行列でも計測可能）
- 動的な追加：サイズ未知の状態から2,000要素まで積み上げ
- kotlinx-benchmarkの設定：デフォルト値をそのまま使用（`warmups=5, iterations=5, iterationTime=10s, forks=1`）

数値はすべてスループット（ops/s、大きいほど速い）。

### 1. 要素ごとの掛け算

|型|JVM|JS (Node.js)|Native (linuxX64)|
|:--|--:|--:|--:|
|FloatArray|53,935 ops/s|9,887 ops/s|3,660 ops/s|
|Array\<Float>|5,104 ops/s|1,420 ops/s|597 ops/s|
|List\<Float>|3,284 ops/s|531 ops/s|341 ops/s|

### 2. 転置

|型|JVM|JS (Node.js)|Native (linuxX64)|
|:--|--:|--:|--:|
|FloatArray|72,748 ops/s|50,919 ops/s|50,252 ops/s|
|Array\<Float>|38,377 ops/s|6,890 ops/s|27,252 ops/s|
|List\<Float>|27,299 ops/s|4,678 ops/s|5,358 ops/s|

### 3. 配列コピー

|型|JVM|JS (Node.js)|Native (linuxX64)|
|:--|--:|--:|--:|
|FloatArray|68,858 ops/s|18,729 ops/s|4,741 ops/s|
|Array\<Float>|62,684 ops/s|3,001 ops/s|2,112 ops/s|
|List\<Float>|64,314 ops/s|2,929 ops/s|1,324 ops/s|

### 4. 動的な追加

|型|JVM|JS (Node.js)|Native (linuxX64)|
|:--|--:|--:|--:|
|FloatArray（毎回+でコピー）|3,161 ops/s|222 ops/s|1,105 ops/s|
|Array\<Float>（毎回+でコピー）|3,230 ops/s|1,197 ops/s|173 ops/s|
|List\<Float>（ArrayList#add）|181,660 ops/s|127,024 ops/s|37,745 ops/s|

### 5. 行列積

|型|JVM|JS (Node.js)|Native (linuxX64)|
|:--|--:|--:|--:|
|FloatArray|1,999 ops/s|693 ops/s|823 ops/s|
|Array\<Float>|192 ops/s|998 ops/s|40 ops/s|
|List\<Float>|131 ops/s|72 ops/s|29 ops/s|

※ いずれも参考値。JVM実装・フラグ・実行環境によって変動するため、傾向として見ること。
