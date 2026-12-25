# ECサイト（最小構成）設計シート

使用技術

Java 21
Spring Boot
Thymeleaf
MySQL
Spring Data JPA
Spring Security
AWS

## 1. 機能リスト

| No. | 機能 | 内容 | 利用者 |
|---|---|---|---|
| 1 | 商品一覧 | 登録されている商品の名前と価格を一覧表示する | 全員 |
| 2 | 商品詳細 | 選択した商品の説明と価格を表示する | 全員 |
| 3 | カートに入れる | 商品と数量を指定してカートに追加する | ログインユーザー |
| 4 | カートを見る | カートに入れた商品の名前・数量・小計・合計金額を表示する | ログインユーザー |
| 5 | カートから削除 | カートに入れた商品の中から不要な商品を削除する | ログインユーザー |
| 6 | 注文の確定 | カートの内容を注文として保存し、注文完了画面を表示する | ログインユーザー |
| 7 | ログイン・ログアウト | ユーザー名とパスワードを使ってログイン・ログアウトする。パスワードはハッシュ化して保存する | 全員 |
| 8 | 入力チェック | カートに追加する数量が1以上99以下の整数であることを確認する | ログインユーザー |

### データの準備

商品データと顧客データは、SQLスクリプトを使ってあらかじめデータベースに登録する。

画面からの商品登録や会員登録機能は実装しない。

---

## 2. 画面一覧と遷移図・URL設計

### 画面一覧

| 画面名 | 内容 |
|---|---|
| 商品一覧画面 | 商品の名前と価格を一覧表示する |
| 商品詳細画面 | 選択した商品の説明と価格を表示する |
| カート画面 | カート内の商品・数量・小計・合計金額を表示する |
| 注文完了画面 | 注文が完了したことを表示する |
| ログイン画面 | ユーザー名とパスワードでログインする |

### 画面遷移

1. 商品一覧画面から商品名をクリックして商品詳細画面へ移動する。
2. 商品詳細画面から数量を指定してカートに追加する。
3. カート画面で商品・数量・金額を確認する。
4. 不要な商品はカートから削除する。
5. 注文を確定すると注文完了画面へ移動する。
6. 未ログイン状態でカートや注文を利用しようとした場合はログイン画面へ移動する。
7. 注文完了後は商品一覧画面へ戻る。

### URL設計

| 機能 | URL | HTTPメソッド |
|---|---|---|
| 商品一覧 | /products | GET |
| 商品詳細 | /products/{id} | GET |
| カートに入れる | /cart/add | POST |
| カートを見る | /cart | GET |
| カートの行を削除 | /cart/{id}/delete | POST |
| 注文の確定 | /orders | POST |
| 注文完了 | /orders/complete | GET |
| ログイン画面 | /login | GET・POST |

---

## 3. ER図・データベース設計

### テーブル一覧

| テーブル名 | 内容 |
|---|---|
| customers | 顧客情報 |
| products | 商品情報 |
| cart_items | カート情報 |
| orders | 注文情報 |
| order_items | 注文明細情報 |

### customers（顧客）

| カラム名 | データ型 | 内容 |
|---|---|---|
| id | int | 顧客ID（主キー） |
| username | varchar | ユーザー名 |
| password | varchar | ハッシュ化したパスワード |
| display_name | varchar | 画面に表示する名前 |

### products（商品）

| カラム名 | データ型 | 内容 |
|---|---|---|
| id | int | 商品ID（主キー） |
| name | varchar | 商品名 |
| price | int | 商品価格 |
| description | varchar | 商品説明 |

### cart_items（カート）

| カラム名 | データ型 | 内容 |
|---|---|---|
| id | int | カートID（主キー） |
| customer_id | int | 顧客ID（外部キー） |
| product_id | int | 商品ID（外部キー） |
| quantity | int | 商品の数量 |

**判断ポイント：同じ顧客が同じ商品をもう一度カートに入れた場合**

既存の行の数量に追加する方式にする。

理由：同じ商品が複数行に分かれることを防ぎ、カートの中身を分かりやすく管理できるため。

### orders（注文）

| カラム名 | データ型 | 内容 |
|---|---|---|
| id | int | 注文ID（主キー） |
| customer_id | int | 顧客ID（外部キー） |
| created_at | datetime | 注文日時 |
| total_price | int | 注文合計金額 |

**判断ポイント：合計金額の列を持つか**

合計金額の列を持つ方式にする。

理由：注文時点の合計金額を保存でき、後から商品価格が変更されても過去の注文金額を確認できるため。

### order_items（注文明細）

| カラム名 | データ型 | 内容 |
|---|---|---|
| id | int | 注文明細ID（主キー） |
| order_id | int | 注文ID（外部キー） |
| product_id | int | 商品ID（外部キー） |
| quantity | int | 注文した数量 |
| unit_price | int | 注文時の商品単価 |

**判断ポイント：注文したときの価格を保存するか**

注文時の商品単価を保存する方式にする。

理由：商品価格が後から変更されても、注文した当時の価格を確認できるようにするため。

### テーブル間の関係

- customers と cart_items は1対多
- products と cart_items は1対多
- customers と orders は1対多
- orders と order_items は1対多
- products と order_items は1対多

---

## 4. オプション機能

今回はオプション機能を追加しない。

理由：まずは必須機能をすべて完成させ、検証チェックリストを通過してAWSで公開することを優先するため。

---

## 5. 開発方針

- 必須機能をすべて実装する。
- 商品データと顧客データはSQLスクリプトで事前に登録する。
- カート情報はデータベースのテーブルで管理する。
- 注文情報と注文明細情報を別々のテーブルで管理する。
- 実際のクレジットカード決済は実装しない。
- 注文確定後はカートを空にする。
- オプション機能は追加しない。
- 検証チェックリストを完成させる。
- AWSにデプロイして公開URLで動作確認する。

## 6. 実装の順番

1. データベースのテーブル・エンティティ・リポジトリを作成し、商品データと顧客データを登録する。
2. ログイン・ログアウト機能を実装する。
3. 商品一覧画面と商品詳細画面を実装する。
4. カートへの追加・表示・削除機能を実装する。
5. 注文登録・注文完了画面を実装し、注文後にカートを空にする。

## 7. SQL(5つのテーブル)
CREATE DATABASE IF NOT EXISTS ec_site
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE ec_site;

CREATE TABLE customers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL
);

CREATE TABLE products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    price INT NOT NULL,
    stock INT NOT NULL
);

CREATE TABLE cart_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    FOREIGN KEY (customer_id) REFERENCES customers(id),
    FOREIGN KEY (product_id) REFERENCES products(id)
);

CREATE TABLE orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    total_price INT NOT NULL,
    created_at DATETIME NOT NULL,
    FOREIGN KEY (customer_id) REFERENCES customers(id)
);

CREATE TABLE order_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    price INT NOT NULL,
    FOREIGN KEY (order_id) REFERENCES orders(id),
    FOREIGN KEY (product_id) REFERENCES products(id)
);