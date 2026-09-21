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

○＝速い、△＝中間、×＝遅い（JVM・JS・Native共通の傾向、詳細な数値は後述）

|項目|List\<Float>|Array\<Float>|FloatArray|
|:--|:-:|:-:|:-:|
|1. 要素ごとの掛け算|×|△|○|
|2. 転置|×|△|○|
|3. 配列コピー|△※|△|○|
|4. 動的な追加|○|×|△|
|5. 行列積|×|△|○|

※ 配列コピーはJVMではList/Array/FloatArrayがほぼ同水準（僅差でArrayが優勢）だが、JS・Nativeでは差が大きく開きFloatArrayが最速になる（最遅はJSではList・Arrayがほぼ同水準、NativeではListが最遅）。詳細は下表参照。

計測には[kotlinx-benchmark](https://github.com/Kotlin/kotlinx-benchmark)（JVM側は内部でJMHを利用）を使用。

## 実行方法

```bash
./gradlew benchmark
```

登録済みの全ターゲット（JVM / JS (Node.js) / Kotlin Native）をまとめて実行する。

## 計測結果

- GitHub Actions（`ubuntu-latest`）上で実行（[実行ログ](https://github.com/Wansuko-cmd/compare-list-array/actions/runs/35565168811)）
- 要素ごとの掛け算・配列コピー：サイズ100,000
- 転置：`MAT_M=128, MAT_N=128`（M行N列 → N行M列。定数を変えれば長方形でも計測可能）
- 行列積：`MAT_M=128, MAT_K=128, MAT_N=128`（M行K列 × K行N列 → M行N列。定数を変えれば非正方行列でも計測可能）
- 動的な追加：サイズ未知の状態から2,000要素まで積み上げ
- kotlinx-benchmarkの設定：デフォルト値をそのまま使用（`warmups=5, iterations=5, iterationTime=10s, forks=1`）

数値はすべてスループット（ops/s、大きいほど速い）。

### 1. 要素ごとの掛け算

|型|JVM|JS (Node.js)|Native (linuxX64)|
|:--|--:|--:|--:|
|List\<Float>|2,002 ops/s|514 ops/s|265 ops/s|
|Array\<Float>|3,440 ops/s|1,132 ops/s|544 ops/s|
|FloatArray|36,112 ops/s|8,448 ops/s|3,387 ops/s|

### 2. 転置

|型|JVM|JS (Node.js)|Native (linuxX64)|
|:--|--:|--:|--:|
|List\<Float>|17,339 ops/s|3,346 ops/s|3,013 ops/s|
|Array\<Float>|25,401 ops/s|5,387 ops/s|26,752 ops/s|
|FloatArray|59,047 ops/s|35,859 ops/s|48,025 ops/s|

### 3. 配列コピー

|型|JVM|JS (Node.js)|Native (linuxX64)|
|:--|--:|--:|--:|
|List\<Float>|43,591 ops/s|2,416 ops/s|1,126 ops/s|
|Array\<Float>|44,968 ops/s|2,417 ops/s|2,122 ops/s|
|FloatArray|43,305 ops/s|16,028 ops/s|4,717 ops/s|

### 4. 動的な追加

|型|JVM|JS (Node.js)|Native (linuxX64)|
|:--|--:|--:|--:|
|List\<Float>（ArrayList#add）|158,245 ops/s|42,737 ops/s|25,530 ops/s|
|Array\<Float>（毎回+でコピー）|2,074 ops/s|840 ops/s|147 ops/s|
|FloatArray（毎回+でコピー）|2,163 ops/s|167 ops/s|332 ops/s|

### 5. 行列積

|型|JVM|JS (Node.js)|Native (linuxX64)|
|:--|--:|--:|--:|
|List\<Float>|90 ops/s|52 ops/s|20 ops/s|
|Array\<Float>|104 ops/s|685 ops/s|36 ops/s|
|FloatArray|1,676 ops/s|429 ops/s|635 ops/s|

※ いずれも参考値。JVM実装・フラグ・実行環境によって変動するため、傾向として見ること。
