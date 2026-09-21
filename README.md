# compare-list-array

`List<Float>` vs `Array<Float>` vs `FloatArray` の性能特性を比較する用のリポジトリ。

## 比較項目

各項目は、なるべく観点が被らないように選んでいる。

1. **要素ごとの掛け算**：連続した領域を逐次に読み書きする、最も基本的なアクセスパターンでの差
2. **転置**：非連続（飛び飛び）な読み取りが混ざった時に、アクセスパターンの悪さがどう効いてくるか
3. **配列コピー**：`copyOf()` / `ArrayList(a)` のような、バルクコピー最適化（intrinsic）を使えるかどうかの差
4. **動的な追加**：サイズが未知のまま先頭から積み上げていく、構造的な伸長コストの差（固定長 vs 可変長）
5. **行列積**：上記の要素（連続/非連続アクセス・算術演算）が混ざった、総合力を見るための複合ベンチマーク

### 総合早見表

○＝速い、△＝中間、×＝遅い（JVM・Native共通の傾向、詳細な数値は後述）

|項目|List\<Float>|Array\<Float>|FloatArray|
|:--|:-:|:-:|:-:|
|1. 要素ごとの掛け算|×|△|○|
|2. 転置|×|△|○|
|3. 配列コピー|△※|△|○|
|4. 動的な追加|○|×|△|
|5. 行列積|×|△|○|

※ 配列コピーはJVMではList/Array/FloatArrayがほぼ同水準（僅差でArray/Listが優勢）だが、Nativeでは差が大きく開きFloatArrayが最速・Listが最遅になる。詳細は下表参照。

計測には[kotlinx-benchmark](https://github.com/Kotlin/kotlinx-benchmark)（JVM側は内部でJMHを利用）を使用。

## 実行方法

```bash
./gradlew benchmark
```

登録済みの全ターゲット（JVM / JS (Node.js) / Kotlin Native）をまとめて実行する。

## 計測結果

- `AMD Ryzen 5 5500` / Windows
- 要素ごとの掛け算・配列コピー：サイズ100,000
- 転置：`MAT_M=128, MAT_N=128`（M行N列 → N行M列。定数を変えれば長方形でも計測可能）
- 行列積：`MAT_M=128, MAT_K=128, MAT_N=128`（M行K列 × K行N列 → M行N列。定数を変えれば非正方行列でも計測可能）
- 動的な追加：サイズ未知の状態から2,000要素まで積み上げ
- kotlinx-benchmarkの設定：デフォルト値をそのまま使用（`warmups=5, iterations=5, iterationTime=10s, forks=1`）

数値はすべてスループット（ops/s、大きいほど速い）。

### 1. 要素ごとの掛け算

|型|JVM|Native (mingwX64)|
|:--|--:|--:|
|List\<Float>|1,979 ops/s|144 ops/s|
|Array\<Float>|3,029 ops/s|568 ops/s|
|FloatArray|22,793 ops/s|5,025 ops/s|

### 2. 転置

|型|JVM|Native (mingwX64)|
|:--|--:|--:|
|List\<Float>|13,994 ops/s|1,269 ops/s|
|Array\<Float>|22,022 ops/s|27,909 ops/s|
|FloatArray|40,930 ops/s|46,996 ops/s|

### 3. 配列コピー

|型|JVM|Native (mingwX64)|
|:--|--:|--:|
|List\<Float>|22,601 ops/s|639 ops/s|
|Array\<Float>|22,675 ops/s|2,920 ops/s|
|FloatArray|20,123 ops/s|9,760 ops/s|

### 4. 動的な追加

|型|JVM|Native (mingwX64)|
|:--|--:|--:|
|List\<Float>（ArrayList#add）|121,390 ops/s|13,557 ops/s|
|Array\<Float>（毎回+でコピー）|1,021 ops/s|392 ops/s|
|FloatArray（毎回+でコピー）|1,019 ops/s|929 ops/s|

### 5. 行列積

|型|JVM|Native (mingwX64)|
|:--|--:|--:|
|List\<Float>|81 ops/s|24 ops/s|
|Array\<Float>|107 ops/s|41 ops/s|
|FloatArray|1,736 ops/s|562 ops/s|

※ いずれも参考値。JVM実装・フラグ・実行環境によって変動するため、傾向として見ること。
