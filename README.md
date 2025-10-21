# 部品管理システム

## 概要
Java Swingを使った部品管理システムです。部品の追加・削除・CSV保存・読込ができます。

## 実行方法
```bash
javac src/*.java
java -cp src PartManagementGUI
```

## 機能
- 部品の追加・削除
- CSV形式での保存・読込
- バイナリファイル保存
- 合計金額計算

## あえて含まれているバグ

### 1. 文字列比較バグ (deletePart メソッド)
**場所**: 79行目
```java
if (key == id) {  // Bug: should use equals()
```
**問題**: `==` で文字列比較しています。`equals()` を使うべきです。

### 2. NullPointerException (loadSelectedPart メソッド)
**場所**: 95-103行目
```java
Part part = parts.get(id);
// Bug: part might be null, no null check
idField.setText(part.getId());
```
**問題**: `part` がnullの可能性があるのにチェックしていません。

### 3. Off-by-oneエラー (loadCSV メソッド)
**場所**: 142行目
```java
for (int i = 1; i <= lines.length; i++) {
```
**問題**: 配列の範囲外アクセスします。`i < lines.length` にすべきです。

### 4. importエラー
**場所**: 1行目
```java
wt.event.ActionEvent;
```
**問題**: `java.awt.event.ActionEvent` の `ja` が抜けています。

### 5. 未使用import
**場所**: 冒頭部分
- 必要なSwing関連のimportが不足しています
- `javax.swing.*` や `java.awt.*` が必要です

## 修正方法

1. **文字列比較**: `key.equals(id)` に変更
2. **null チェック**: `if (part != null)` を追加
3. **配列範囲**: `i < lines.length` に修正
4. **import修正**: 正しいimport文を追加

## ファイル構成
```
src/
├── Part.java              # 部品データクラス
├── PartManagementGUI.java # メインGUIクラス
├── PartTest.java          # 部品テスト
└── PartManagementGUITest.java # GUIテスト
```

## 注意事項
このコードは学習用で、意図的にバグを含んでいます。実際の開発では適切なエラーハンドリングとnullチェックが必要です。