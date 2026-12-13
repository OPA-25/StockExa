




# from datetime import datetime
# import os
# import pickle
# import re
# import urllib.parse
# import xml.etree.ElementTree as ET
# from collections import defaultdict, deque

# from dotenv import load_dotenv
# from flask import Flask, jsonify, request
# import numpy as np
# import pandas as pd
# import requests
# from sklearn.ensemble import RandomForestClassifier, RandomForestRegressor
# from sqlalchemy import create_engine, text
# from vaderSentiment.vaderSentiment import SentimentIntensityAnalyzer

# load_dotenv()

# app = Flask(__name__)

# DB_URL = (
#     f"mysql+pymysql://{os.getenv('DB_USER')}:{os.getenv('DB_PASSWORD')}"
#     f"@{os.getenv('DB_HOST')}:{os.getenv('DB_PORT')}/{os.getenv('DB_NAME')}"
# )
# engine = create_engine(DB_URL)

# MODEL_PATH = "model.pkl"
# MODEL_PATH_INTRADAY = "model_intraday.pkl"
# NEWS_API_KEY = os.getenv("NEWS_API_KEY")
# analyzer = SentimentIntensityAnalyzer()

# # =========================================================================
# # In-Memory Tracking for 5-Min Profit/Loss Simulation & History
# # =========================================================================
# # Stores past predictions: { "SYMBOL": deque([ {timestamp, buy_price, range_low, range_high} ]) }
# INTRADAY_PRED_LOG = defaultdict(lambda: deque(maxlen=20))
# # Stores completed 5-min trade outcomes: { "SYMBOL": deque([ {timestamp, buyPrice, exitPrice, pnlPerShare} ], maxlen=5) }
# INTRADAY_PNL_HISTORY = defaultdict(lambda: deque(maxlen=5))


# def calculate_statistical_range(current_price, predicted_price, volatility_pct, time_horizon_multiplier=1.0, z_score=1.28155):
#     vol_ratio = max(volatility_pct / 100.0, 0.003)
#     expected_std_dev = current_price * vol_ratio * np.sqrt(time_horizon_multiplier)
    
#     margin = z_score * expected_std_dev
#     center_price = (current_price + predicted_price) / 2.0
    
#     is_intraday = time_horizon_multiplier <= 0.5
#     max_cap_pct = 0.0050 if is_intraday else 0.0150 
    
#     max_allowed_margin = current_price * max_cap_pct
#     clamped_margin = min(margin, max_allowed_margin)
    
#     raw_low = min(current_price, center_price) - clamped_margin
#     raw_high = max(current_price, center_price) + clamped_margin

#     range_low = round(max(raw_low, current_price * (1 - max_cap_pct)), 2)
#     range_high = round(min(raw_high, current_price * (1 + max_cap_pct)), 2)
    
#     return range_low, range_high


# def load_candles():
#     query = text("""
#         SELECT token, trading_symbol, candle_date, open_price, high_price,
#                low_price, close_price, volume
#         FROM historical_candle
#         ORDER BY token, candle_date
#     """)
#     with engine.connect() as conn:
#         result = conn.execute(query)
#         rows = result.fetchall()
#         columns = result.keys()
#     return pd.DataFrame(rows, columns=columns)


# def build_features(df):
#     all_rows = []
#     for token, group in df.groupby("token"):
#         group = group.sort_values("candle_date").reset_index(drop=True)
#         group["sma20"] = group["close_price"].rolling(20).mean()
#         group["sma50"] = group["close_price"].rolling(50).mean()
#         group["day_return_pct"] = group["close_price"].pct_change() * 100
#         group["volume_ratio"] = group["volume"] / group["volume"].rolling(20).mean()
#         group["range_pct"] = (
#             (group["close_price"] - group["low_price"])
#             / (group["high_price"] - group["low_price"]).replace(0, pd.NA)
#         ) * 100

#         delta = group["close_price"].diff()
#         gain = delta.clip(lower=0).rolling(14).mean()
#         loss = (-delta.clip(upper=0)).rolling(14).mean()
#         rs = gain / loss.replace(0, 1e-9)
#         group["rsi14"] = 100 - (100 / (1 + rs))
#         group["sma_gap_pct"] = ((group["sma20"] - group["sma50"]) / group["sma50"]) * 100
#         group["volatility_pct"] = group["day_return_pct"].rolling(20).std()

#         group["next_close"] = group["close_price"].shift(-1)
#         group["label_up"] = (group["next_close"] > group["close_price"]).astype(int)
#         group["next_return_pct"] = (
#             (group["next_close"] - group["close_price"]) / group["close_price"]
#         ) * 100

#         all_rows.append(group)

#     combined = pd.concat(all_rows, ignore_index=True)
#     combined = combined.dropna(
#         subset=[
#             "sma20", "sma50", "rsi14", "volume_ratio", "range_pct",
#             "sma_gap_pct", "volatility_pct", "next_close", "next_return_pct"
#         ]
#     )
#     return combined


# FEATURE_COLUMNS = ["rsi14", "sma_gap_pct", "volume_ratio", "range_pct", "day_return_pct"]


# @app.route("/train", methods=["POST"])
# def train():
#     df = load_candles()
#     if df.empty:
#         return jsonify({"error": "No historical candle data found."}), 400

#     coverage = (
#         df.groupby("trading_symbol")["candle_date"]
#         .agg(firstDate="min", lastDate="max", totalDays="count")
#         .reset_index()
#     )
#     coverage_list = coverage.to_dict(orient="records")

#     featured = build_features(df)
#     if len(featured) < 30:
#         return jsonify({
#             "error": f"Only {len(featured)} usable rows after feature engineering.",
#             "dataCoverage": coverage_list
#         }), 400

#     X = featured[FEATURE_COLUMNS]
#     y_direction = featured["label_up"]
#     y_return = featured["next_return_pct"]

#     classifier = RandomForestClassifier(n_estimators=100, random_state=42)
#     classifier.fit(X, y_direction)

#     regressor = RandomForestRegressor(n_estimators=100, random_state=42)
#     regressor.fit(X, y_return)

#     with open(MODEL_PATH, "wb") as f:
#         pickle.dump({"classifier": classifier, "regressor": regressor}, f)

#     direction_accuracy = classifier.score(X, y_direction)
#     return jsonify({
#         "message": f"Delivery Random Forest model trained on {len(featured)} rows.",
#         "trainAccuracy": round(direction_accuracy, 4),
#         "trainedAt": datetime.now().isoformat(),
#         "dataCoverage": coverage_list
#     })


# @app.route("/predict", methods=["GET", "POST"])
# def predict():
#     if not os.path.exists(MODEL_PATH):
#         return jsonify({"error": "Model not trained yet."}), 400

#     trade_type = request.args.get("trade_type", "delivery").lower()
#     horizon = 0.2 if trade_type == "intraday" else 5.0

#     live_prices = {}
#     if request.method == "POST":
#         body = request.get_json(silent=True) or {}
#         if "livePrices" in body and isinstance(body["livePrices"], dict):
#             live_prices = body["livePrices"]
#         elif isinstance(body, dict):
#             live_prices = body

#     print(f"[DEBUG] Method={request.method}, live_prices received ({len(live_prices)} entries): {live_prices}")

#     with open(MODEL_PATH, "rb") as f:
#         saved = pickle.load(f)
#     classifier = saved["classifier"]
#     regressor = saved["regressor"]

#     df = load_candles()
#     latest_rows = []

#     for token, group in df.groupby("token"):
#         group = group.sort_values("candle_date").reset_index(drop=True)
#         group["sma20"] = group["close_price"].rolling(20).mean()
#         group["sma50"] = group["close_price"].rolling(50).mean()
#         group["day_return_pct"] = group["close_price"].pct_change() * 100
#         group["volume_ratio"] = group["volume"] / group["volume"].rolling(20).mean()
#         group["range_pct"] = (
#             (group["close_price"] - group["low_price"])
#             / (group["high_price"] - group["low_price"]).replace(0, pd.NA)
#         ) * 100
#         delta = group["close_price"].diff()
#         gain = delta.clip(lower=0).rolling(14).mean()
#         loss = (-delta.clip(upper=0)).rolling(14).mean()
#         rs = gain / loss.replace(0, 1e-9)
#         group["rsi14"] = 100 - (100 / (1 + rs))
#         group["sma_gap_pct"] = ((group["sma20"] - group["sma50"]) / group["sma50"]) * 100
#         group["volatility_pct"] = group["day_return_pct"].rolling(20).std()

#         last_row = group.dropna(subset=FEATURE_COLUMNS + ["volatility_pct"]).tail(1)
#         if not last_row.empty:
#             latest_rows.append(last_row)

#     if not latest_rows:
#         return jsonify({"error": "Not enough data to predict."}), 400

#     latest_df = pd.concat(latest_rows, ignore_index=True)
#     X = latest_df[FEATURE_COLUMNS]

#     probabilities = classifier.predict_proba(X)[:, 1]
#     predicted_returns = regressor.predict(X)

#     results = []
#     for i, row in latest_df.iterrows():
#         prob_up = float(probabilities[i])
#         confidence = abs(prob_up - 0.5) * 2
#         predicted_return_pct = float(predicted_returns[i])

#         trading_symbol = str(row["trading_symbol"]).strip()
#         historical_close = float(row["close_price"])

#         clean_sym = trading_symbol.replace("-EQ", "").strip()
#         live_price = (
#             live_prices.get(trading_symbol) or 
#             live_prices.get(clean_sym) or 
#             live_prices.get(f"{clean_sym}-EQ")
#         )

#         current_price = float(live_price) if live_price is not None and float(live_price) > 0 else historical_close
#         predicted_price = current_price * (1 + predicted_return_pct / 100)

#         volatility = float(row.get("volatility_pct", 1.0))
#         range_low, range_high = calculate_statistical_range(
#             current_price, predicted_price, volatility, time_horizon_multiplier=horizon
#         )

#         results.append({
#             "token": row["token"],
#             "tradingSymbol": trading_symbol,
#             "currentPrice": round(current_price, 2),
#             "probabilityUp": round(prob_up * 100, 2),
#             "confidence": round(confidence * 100, 2),
#             "predictedReturnPct": round(predicted_return_pct, 2),
#             "predictedPrice": round(predicted_price, 2),
#             "mlRangeLow": range_low,
#             "mlRangeHigh": range_high
#         })

#     return jsonify(results)


# def fetch_google_news_rss(company_name, trading_symbol):
#     clean_sym = re.sub(r"-EQ$", "", trading_symbol).strip()
#     clean_company = re.sub(r" Limited| Ltd| India", "", company_name, flags=re.I).strip()

#     query = f"{clean_company} OR {clean_sym} share price news"
#     encoded_query = urllib.parse.quote(query)
#     url = f"https://news.google.com/rss/search?q={encoded_query}&hl=en-IN&gl=IN&ceid=IN:en"

#     headers = {
#         "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"
#     }

#     try:
#         resp = requests.get(url, headers=headers, timeout=8)
#         if resp.status_code != 200:
#             return []

#         root = ET.fromstring(resp.text)
#         articles = []
#         for item in root.findall(".//item")[:10]:
#             title = item.find("title").text if item.find("title") is not None else ""
#             link = item.find("link").text if item.find("link") is not None else ""
#             pub_date = item.find("pubDate").text if item.find("pubDate") is not None else ""

#             if title:
#                 articles.append({
#                     "title": title,
#                     "source": {"name": "Google News"},
#                     "url": link,
#                     "publishedAt": pub_date
#                 })
#         return articles
#     except Exception as e:
#         print(f"[RSS Error] {e}")
#         return []


# def fetch_news_for_stock(company_name, trading_symbol):
#     if NEWS_API_KEY:
#         try:
#             clean_sym = re.sub(r"-EQ$", "", trading_symbol).strip()
#             url = "https://newsapi.org/v2/everything"
#             params = {
#                 "q": f"{company_name} OR {clean_sym}",
#                 "language": "en",
#                 "sortBy": "publishedAt",
#                 "pageSize": 10,
#                 "apiKey": NEWS_API_KEY
#             }
#             res = requests.get(url, params=params, timeout=5)
#             if res.status_code == 200:
#                 data = res.json()
#                 if data.get("status") == "ok" and data.get("articles"):
#                     return data.get("articles")
#         except Exception:
#             pass

#     return fetch_google_news_rss(company_name, trading_symbol)


# def score_sentiment(text):
#     if not text:
#         return 0.0

#     vader_score = analyzer.polarity_scores(text)["compound"]

#     pos_words = {"profit", "growth", "bullish", "rally", "surge", "gain", "up", "higher", "buy", "record", "jump", "soar", "rise", "target"}
#     neg_words = {"loss", "fall", "bearish", "drop", "decline", "down", "lower", "sell", "slump", "plunge", "crash", "risk", "penalty"}

#     words = set(text.lower().split())
#     kw_score = sum(1 for w in words if w in pos_words) - sum(1 for w in words if w in neg_words)

#     if kw_score != 0:
#         return (vader_score + (kw_score * 0.4)) / 2.0

#     return vader_score


# @app.route("/predict-with-news/<trading_symbol>/<company_name>", methods=["GET"])
# def predict_with_news(trading_symbol, company_name):
#     company_name = urllib.parse.unquote(company_name)
#     trade_type = request.args.get("trade_type", "delivery").lower()
#     horizon = 0.2 if trade_type == "intraday" else 5.0

#     live_cmp = request.args.get("cmp", type=float)

#     if not os.path.exists(MODEL_PATH):
#         return jsonify({"error": "Model not trained yet."}), 400

#     with open(MODEL_PATH, "rb") as f:
#         saved = pickle.load(f)
#     classifier = saved["classifier"]
#     regressor = saved.get("regressor")

#     df = load_candles()
#     stock_df = df[df["trading_symbol"] == trading_symbol]
#     if stock_df.empty and trading_symbol.endswith("-EQ"):
#         stock_df = df[df["trading_symbol"] == trading_symbol.replace("-EQ", "")]

#     if stock_df.empty:
#         return jsonify({"error": f"No historical data for {trading_symbol}"}), 400

#     group = stock_df.sort_values("candle_date").reset_index(drop=True)
#     group["sma20"] = group["close_price"].rolling(20).mean()
#     group["sma50"] = group["close_price"].rolling(50).mean()
#     group["day_return_pct"] = group["close_price"].pct_change() * 100
#     group["volume_ratio"] = group["volume"] / group["volume"].rolling(20).mean()
#     group["range_pct"] = (
#         (group["close_price"] - group["low_price"])
#         / (group["high_price"] - group["low_price"]).replace(0, pd.NA)
#     ) * 100
#     delta = group["close_price"].diff()
#     gain = delta.clip(lower=0).rolling(14).mean()
#     loss = (-delta.clip(upper=0)).rolling(14).mean()
#     rs = gain / loss.replace(0, 1e-9)
#     group["rsi14"] = 100 - (100 / (1 + rs))
#     group["sma_gap_pct"] = ((group["sma20"] - group["sma50"]) / group["sma50"]) * 100
#     group["volatility_pct"] = group["day_return_pct"].rolling(20).std()

#     last_row = group.dropna(subset=FEATURE_COLUMNS).tail(1)
#     if last_row.empty:
#         return jsonify({"error": f"Not enough indicator data for {trading_symbol}"}), 400

#     X = last_row[FEATURE_COLUMNS]
#     technical_prob_up = float(classifier.predict_proba(X)[:, 1][0]) * 100
#     confidence = abs((technical_prob_up / 100.0) - 0.5) * 2 * 100

#     historical_close = float(last_row["close_price"].values[0])
#     current_price = live_cmp if live_cmp is not None and live_cmp > 0 else historical_close

#     predicted_return_pct = 0.0
#     if regressor is not None:
#         predicted_return_pct = float(regressor.predict(X)[0])

#     predicted_price = current_price * (1 + predicted_return_pct / 100)

#     volatility = float(last_row["volatility_pct"].values[0]) if "volatility_pct" in last_row and not pd.isna(last_row["volatility_pct"].values[0]) else 1.0

#     ml_range_low, ml_range_high = calculate_statistical_range(
#         current_price, predicted_price, volatility, time_horizon_multiplier=horizon
#     )

#     articles = fetch_news_for_stock(company_name, trading_symbol)

#     headlines_data = []
#     scores = []
#     for article in articles:
#         title = article.get("title", "")
#         if not title:
#             continue
#         score = score_sentiment(title)
#         scores.append(score)

#         label = "Bullish" if score >= 0.1 else ("Bearish" if score <= -0.1 else "Neutral")

#         headlines_data.append({
#             "headline": title,
#             "source": article.get("source", {}).get("name", "Google News"),
#             "url": article.get("url", ""),
#             "sentimentScore": round(score, 4),
#             "sentimentLabel": label
#         })

#     total_score = sum(scores)
#     avg_score = total_score / len(scores) if scores else 0.0

#     news_prob_up = (avg_score + 1) / 2 * 100
#     combined_prob_up = (technical_prob_up * 0.8) + (news_prob_up * 0.2)

#     return jsonify({
#         "tradingSymbol": trading_symbol,
#         "technicalProbabilityUp": round(technical_prob_up, 2),
#         "mlProbabilityUp": round(technical_prob_up, 2),
#         "mlConfidence": round(confidence, 2),
#         "mlPredictedPrice": round(predicted_price, 2),
#         "mlPredictedReturnPct": round(predicted_return_pct, 2),
#         "mlRangeLow": ml_range_low,
#         "mlRangeHigh": ml_range_high,
#         "newsSentimentScore": round(total_score, 2),
#         "newsSentimentLabel": "Bullish" if total_score > 0.5 else ("Bearish" if total_score < -0.5 else "Neutral"),
#         "combinedProbabilityUp": round(combined_prob_up, 2),
#         "headlineCount": len(headlines_data),
#         "headlines": headlines_data
#     })


# # =========================================================================
# # ENHANCED INTRADAY (5-MINUTE) PREDICTION & ACCURACY MODULE
# # =========================================================================

# INTRADAY_FEATURE_COLUMNS = [
#     "rsi14", "sma_gap_pct", "volume_ratio", "range_pct", 
#     "bar_return_pct", "ema_cross", "momentum_5"
# ]


# def load_intraday_candles():
#     query = text("""
#         SELECT token, trading_symbol, candle_timestamp, open_price, high_price,
#                low_price, close_price, volume
#         FROM intraday_candle
#         ORDER BY token, candle_timestamp
#     """)
#     with engine.connect() as conn:
#         result = conn.execute(query)
#         rows = result.fetchall()
#         columns = result.keys()
#     return pd.DataFrame(rows, columns=columns)


# def build_intraday_features(df):
#     all_rows = []

#     for token, group in df.groupby("token"):
#         group = group.sort_values("candle_timestamp").reset_index(drop=True)

#         group["ema9"] = group["close_price"].ewm(span=9).mean()
#         group["ema21"] = group["close_price"].ewm(span=21).mean()
#         group["ema_cross"] = (group["ema9"] - group["ema21"]) / group["ema21"] * 100

#         group["sma20"] = group["close_price"].rolling(20).mean()
#         group["sma50"] = group["close_price"].rolling(50).mean()
#         group["bar_return_pct"] = group["close_price"].pct_change() * 100
#         group["momentum_5"] = group["close_price"].pct_change(5) * 100
#         group["volume_ratio"] = group["volume"] / group["volume"].rolling(20).mean()
#         group["range_pct"] = (
#             (group["close_price"] - group["low_price"])
#             / (group["high_price"] - group["low_price"]).replace(0, pd.NA)
#         ) * 100

#         delta = group["close_price"].diff()
#         gain = delta.clip(lower=0).rolling(14).mean()
#         loss = (-delta.clip(upper=0)).rolling(14).mean()
#         rs = gain / loss.replace(0, 1e-9)
#         group["rsi14"] = 100 - (100 / (1 + rs))

#         group["sma_gap_pct"] = ((group["sma20"] - group["sma50"]) / group["sma50"]) * 100
#         group["volatility_pct"] = group["bar_return_pct"].rolling(20).std()

#         group["next_close"] = group["close_price"].shift(-1)
#         group["label_up"] = (group["next_close"] > group["close_price"]).astype(int)
#         group["next_return_pct"] = (
#             (group["next_close"] - group["close_price"]) / group["close_price"]
#         ) * 100

#         all_rows.append(group)

#     combined = pd.concat(all_rows, ignore_index=True)
#     combined = combined.dropna(subset=[
#         "sma20", "sma50", "rsi14", "volume_ratio", "range_pct",
#         "sma_gap_pct", "volatility_pct", "next_close", "next_return_pct",
#         "ema_cross", "momentum_5"
#     ])
#     return combined


# @app.route("/train-intraday", methods=["POST"])
# def train_intraday():
#     df = load_intraday_candles()
#     if df.empty:
#         return jsonify({"error": "No intraday candle data found. Run intraday fetch first."}), 400

#     featured = build_intraday_features(df)
#     if len(featured) < 30:
#         return jsonify({"error": f"Only {len(featured)} usable intraday rows — need more data."}), 400

#     X = featured[INTRADAY_FEATURE_COLUMNS]
#     y_direction = featured["label_up"]
#     y_return = featured["next_return_pct"]

#     # Upgraded from LogisticRegression to RandomForest to boost directional prediction accuracy
#     classifier = RandomForestClassifier(n_estimators=150, max_depth=10, random_state=42)
#     classifier.fit(X, y_direction)

#     regressor = RandomForestRegressor(n_estimators=150, max_depth=10, random_state=42)
#     regressor.fit(X, y_return)

#     with open(MODEL_PATH_INTRADAY, "wb") as f:
#         pickle.dump({"classifier": classifier, "regressor": regressor}, f)

#     accuracy = classifier.score(X, y_direction)
#     return jsonify({
#         "message": f"Intraday model trained on {len(featured)} 5-min bars across {featured['token'].nunique()} stock(s).",
#         "trainAccuracy": round(accuracy, 4)
#     })


# @app.route("/predict-intraday", methods=["GET", "POST"])
# def predict_intraday():
#     if not os.path.exists(MODEL_PATH_INTRADAY):
#         return jsonify({"error": "Intraday model not trained yet. Call /train-intraday first."}), 400

#     live_prices = {}
#     if request.method == "POST":
#         body = request.get_json(silent=True) or {}
#         if "livePrices" in body and isinstance(body["livePrices"], dict):
#             live_prices = body["livePrices"]
#         elif isinstance(body, dict):
#             live_prices = body

#     print(f"[DEBUG-INTRADAY] Method={request.method}, live_prices received ({len(live_prices)} entries): {live_prices}")

#     with open(MODEL_PATH_INTRADAY, "rb") as f:
#         saved = pickle.load(f)
#     classifier = saved["classifier"]
#     regressor = saved["regressor"]

#     df = load_intraday_candles()

#     latest_rows = []
#     for token, group in df.groupby("token"):
#         group = group.sort_values("candle_timestamp").reset_index(drop=True)
#         group["ema9"] = group["close_price"].ewm(span=9).mean()
#         group["ema21"] = group["close_price"].ewm(span=21).mean()
#         group["ema_cross"] = (group["ema9"] - group["ema21"]) / group["ema21"] * 100

#         group["sma20"] = group["close_price"].rolling(20).mean()
#         group["sma50"] = group["close_price"].rolling(50).mean()
#         group["bar_return_pct"] = group["close_price"].pct_change() * 100
#         group["momentum_5"] = group["close_price"].pct_change(5) * 100
#         group["volume_ratio"] = group["volume"] / group["volume"].rolling(20).mean()
#         group["range_pct"] = (
#             (group["close_price"] - group["low_price"])
#             / (group["high_price"] - group["low_price"]).replace(0, pd.NA)
#         ) * 100
#         delta = group["close_price"].diff()
#         gain = delta.clip(lower=0).rolling(14).mean()
#         loss = (-delta.clip(upper=0)).rolling(14).mean()
#         rs = gain / loss.replace(0, 1e-9)
#         group["rsi14"] = 100 - (100 / (1 + rs))
#         group["sma_gap_pct"] = ((group["sma20"] - group["sma50"]) / group["sma50"]) * 100
#         group["volatility_pct"] = group["bar_return_pct"].rolling(20).std()

#         last_row = group.dropna(subset=INTRADAY_FEATURE_COLUMNS + ["volatility_pct"]).tail(1)
#         if not last_row.empty:
#             latest_rows.append(last_row)

#     if not latest_rows:
#         return jsonify({"error": "Not enough intraday data to predict for any stock yet."}), 400

#     latest_df = pd.concat(latest_rows, ignore_index=True)
#     X = latest_df[INTRADAY_FEATURE_COLUMNS]

#     probabilities = classifier.predict_proba(X)[:, 1]
#     predicted_returns = regressor.predict(X)

#     results = []
#     for i, row in latest_df.iterrows():
#         prob_up = float(probabilities[i])
#         predicted_return_pct = float(predicted_returns[i])
#         volatility_pct = float(row["volatility_pct"])

#         trading_symbol = str(row["trading_symbol"]).strip()
#         historical_close = float(row["close_price"])

#         clean_sym = trading_symbol.replace("-EQ", "").strip()
#         live_price = (
#             live_prices.get(trading_symbol) or 
#             live_prices.get(clean_sym) or 
#             live_prices.get(f"{clean_sym}-EQ")
#         )

#         current_price = float(live_price) if live_price is not None and float(live_price) > 0 else historical_close
#         predicted_price = current_price * (1 + predicted_return_pct / 100)
        
#         range_low, range_high = calculate_statistical_range(
#             current_price, predicted_price, volatility_pct, time_horizon_multiplier=0.2
#         )

#         # Track P&L against the previous bar prediction
#         stock_log = INTRADAY_PRED_LOG[clean_sym]
#         simulated_pnl = 0.0

#         if len(stock_log) > 0:
#             last_pred = stock_log[-1]
#             buy_at = last_pred["buy_price"]
#             simulated_pnl = round(current_price - buy_at, 2)

#             if len(INTRADAY_PNL_HISTORY[clean_sym]) == 0 or INTRADAY_PNL_HISTORY[clean_sym][-1]["timestamp"] != last_pred["timestamp"]:
#                 INTRADAY_PNL_HISTORY[clean_sym].append({
#                     "timestamp": last_pred["timestamp"],
#                     "buyPrice": buy_at,
#                     "exitPrice": current_price,
#                     "pnlPerShare": simulated_pnl
#                 })

#         stock_log.append({
#             "timestamp": datetime.now().strftime("%H:%M:%S"),
#             "buy_price": current_price,
#             "range_low": range_low,
#             "range_high": range_high
#         })

#         results.append({
#             "tradingSymbol": trading_symbol,
#             "currentPrice": round(current_price, 2),
#             "probabilityUp": round(prob_up * 100, 2),
#             "predictedReturnPct": round(predicted_return_pct, 3),
#             "predictedPrice": round(predicted_price, 2),
#             "rangeLow": range_low,
#             "rangeHigh": range_high,
#             "simulatedPnl": simulated_pnl,
#             "last5PnlTrades": list(INTRADAY_PNL_HISTORY[clean_sym])
#         })

#     return jsonify(results)


# @app.route("/health", methods=["GET"])
# def health():
#     return jsonify({
#         "status": "ok",
#         "modelExists": os.path.exists(MODEL_PATH),
#         "intradayModelExists": os.path.exists(MODEL_PATH_INTRADAY)
#     })


# if __name__ == "__main__":
#     app.run(host="0.0.0.0", port=5001)








# ================= new ml logic ======================


# """
# StockExa ML Microservice — Professional Prediction Engine
# ============================================================
# Endpoints preserved exactly (same paths, same methods):
#     /train, /predict, /train-intraday, /predict-intraday,
#     /predict-with-news, /health

# All previously returned JSON fields are kept; only new fields
# are appended. Existing DB tables (historical_candle, intraday_candle)
# and their schemas are unchanged.
# """

# from datetime import datetime
# import os
# import pickle
# import re
# import urllib.parse
# import xml.etree.ElementTree as ET
# from collections import defaultdict, deque

# from dotenv import load_dotenv
# from flask import Flask, jsonify, request
# import numpy as np
# import pandas as pd
# import requests
# from sklearn.base import clone
# from sklearn.calibration import CalibratedClassifierCV
# from sklearn.ensemble import (
#     RandomForestClassifier, RandomForestRegressor,
#     GradientBoostingClassifier, GradientBoostingRegressor,
#     ExtraTreesClassifier, ExtraTreesRegressor,
# )
# from sklearn.metrics import (
#     accuracy_score, precision_score, recall_score, f1_score, roc_auc_score,
#     mean_absolute_error, mean_squared_error, r2_score,
# )
# from sklearn.model_selection import TimeSeriesSplit, RandomizedSearchCV
# from sklearn.pipeline import Pipeline
# from sklearn.preprocessing import RobustScaler
# from sqlalchemy import create_engine, text
# from vaderSentiment.vaderSentiment import SentimentIntensityAnalyzer

# load_dotenv()

# app = Flask(__name__)

# DB_URL = (
#     f"mysql+pymysql://{os.getenv('DB_USER')}:{os.getenv('DB_PASSWORD')}"
#     f"@{os.getenv('DB_HOST')}:{os.getenv('DB_PORT')}/{os.getenv('DB_NAME')}"
# )
# engine = create_engine(DB_URL)

# MODEL_PATH = "model.pkl"
# MODEL_PATH_INTRADAY = "model_intraday.pkl"
# NEWS_API_KEY = os.getenv("NEWS_API_KEY")
# analyzer = SentimentIntensityAnalyzer()

# # =========================================================================
# # In-memory tracking (same pattern as before; per-symbol rolling state)
# # =========================================================================
# INTRADAY_PRED_LOG = defaultdict(lambda: deque(maxlen=20))
# INTRADAY_PNL_HISTORY = defaultdict(lambda: deque(maxlen=5))

# DELIVERY_ERROR_LOG = defaultdict(lambda: deque(maxlen=30))
# INTRADAY_ERROR_LOG = defaultdict(lambda: deque(maxlen=30))
# NEWS_ERROR_LOG = defaultdict(lambda: deque(maxlen=30))

# MIN_TRAIN_ROWS = 50
# MIN_INTRADAY_TRAIN_ROWS = 50


# # =========================================================================
# # SECTION 1 — SHARED TECHNICAL FEATURE ENGINEERING (~44 features)
# # Reused for both historical (daily) and intraday (5-min) candles so
# # there is exactly ONE place indicators are calculated.
# # =========================================================================

# FEATURE_COLUMNS = [
#     "macd", "macd_signal", "macd_hist",
#     "bar_return_pct", "rsi14", "atr_pct",
#     "plus_di", "minus_di", "adx14",
#     "dist_vwap", "bb_width", "bb_position",
#     "roc10", "momentum5", "momentum10",
#     "cci20", "mfi14", "williams_r14", "stoch_rsi",
#     "volume_ratio", "relative_volume", "volume_spike",
#     "range_pct", "daily_range_pct", "gap_pct",
#     "dist_ema20", "dist_ema50",
#     "trend_strength", "rolling_volatility", "rolling_mean_return", "rolling_std",
#     "body_pct", "upper_wick_pct", "lower_wick_pct",
#     "trend_3", "trend_5", "trend_10",
#     "high_breakout", "low_breakdown", "support_distance", "resistance_distance",
#     "trend_direction", "sma_gap_pct", "ema_cross",
# ]


# def compute_technical_features(group: pd.DataFrame) -> pd.DataFrame:
#     """
#     Takes a single-symbol OHLCV dataframe (already sorted ascending by date/time)
#     and appends ~44 engineered, mostly-stationary features in place.
#     Expects columns: open_price, high_price, low_price, close_price, volume.
#     """
#     close = group["close_price"]
#     high = group["high_price"]
#     low = group["low_price"]
#     open_ = group["open_price"]
#     volume = group["volume"]

#     # --- EMAs (raw levels kept only as intermediates for derived features) ---
#     for span in (9, 20, 21, 50, 100, 200):
#         group[f"ema{span}"] = close.ewm(span=span, adjust=False).mean()

#     group["sma20"] = close.rolling(20).mean()
#     group["sma50"] = close.rolling(50).mean()

#     # --- MACD ---
#     ema12 = close.ewm(span=12, adjust=False).mean()
#     ema26 = close.ewm(span=26, adjust=False).mean()
#     group["macd"] = ema12 - ema26
#     group["macd_signal"] = group["macd"].ewm(span=9, adjust=False).mean()
#     group["macd_hist"] = group["macd"] - group["macd_signal"]

#     # --- Returns ---
#     group["bar_return_pct"] = close.pct_change() * 100

#     # --- RSI14 ---
#     delta = close.diff()
#     gain = delta.clip(lower=0).rolling(14).mean()
#     loss = (-delta.clip(upper=0)).rolling(14).mean()
#     rs = gain / loss.replace(0, 1e-9)
#     group["rsi14"] = 100 - (100 / (1 + rs))

#     # --- ATR / ATR% ---
#     prev_close = close.shift(1)
#     tr = pd.concat(
#         [(high - low), (high - prev_close).abs(), (low - prev_close).abs()], axis=1
#     ).max(axis=1)
#     group["atr14"] = tr.rolling(14).mean()
#     group["atr_pct"] = (group["atr14"] / close.replace(0, 1e-9)) * 100

#     # --- ADX / +DI / -DI ---
#     up_move = high.diff()
#     down_move = -low.diff()
#     plus_dm = np.where((up_move > down_move) & (up_move > 0), up_move, 0.0)
#     minus_dm = np.where((down_move > up_move) & (down_move > 0), down_move, 0.0)
#     tr14_sum = tr.rolling(14).sum().replace(0, 1e-9)
#     plus_di = 100 * pd.Series(plus_dm, index=group.index).rolling(14).sum() / tr14_sum
#     minus_di = 100 * pd.Series(minus_dm, index=group.index).rolling(14).sum() / tr14_sum
#     dx = ((plus_di - minus_di).abs() / (plus_di + minus_di).replace(0, 1e-9)) * 100
#     group["plus_di"] = plus_di
#     group["minus_di"] = minus_di
#     group["adx14"] = dx.rolling(14).mean()

#     # --- OBV / VWAP distance ---
#     direction = np.sign(close.diff().fillna(0))
#     group["obv"] = (direction * volume).fillna(0).cumsum()

#     typical_price = (high + low + close) / 3
#     vwap = (typical_price * volume).rolling(20).sum() / volume.rolling(20).sum().replace(0, 1e-9)
#     group["vwap"] = vwap
#     group["dist_vwap"] = ((close - vwap) / vwap.replace(0, 1e-9)) * 100

#     # --- Bollinger Bands ---
#     bb_mid = close.rolling(20).mean()
#     bb_std = close.rolling(20).std()
#     bb_upper = bb_mid + 2 * bb_std
#     bb_lower = bb_mid - 2 * bb_std
#     group["bb_width"] = (bb_upper - bb_lower) / bb_mid.replace(0, 1e-9) * 100
#     group["bb_position"] = (close - bb_lower) / (bb_upper - bb_lower).replace(0, 1e-9)

#     # --- ROC / Momentum (percentage form, cross-symbol comparable) ---
#     group["roc10"] = close.pct_change(10) * 100
#     group["momentum5"] = (close.diff(5) / close.shift(5).replace(0, 1e-9)) * 100
#     group["momentum10"] = (close.diff(10) / close.shift(10).replace(0, 1e-9)) * 100

#     # --- CCI20 ---
#     tp = (high + low + close) / 3
#     tp_sma = tp.rolling(20).mean()
#     tp_mad = tp.rolling(20).apply(lambda x: np.mean(np.abs(x - np.mean(x))), raw=True)
#     group["cci20"] = (tp - tp_sma) / (0.015 * tp_mad.replace(0, 1e-9))

#     # --- MFI14 ---
#     raw_money_flow = tp * volume
#     pos_flow = raw_money_flow.where(tp > tp.shift(1), 0).rolling(14).sum()
#     neg_flow = raw_money_flow.where(tp < tp.shift(1), 0).rolling(14).sum()
#     mfr = pos_flow / neg_flow.replace(0, 1e-9)
#     group["mfi14"] = 100 - 100 / (1 + mfr)

#     # --- Williams %R ---
#     hh14 = high.rolling(14).max()
#     ll14 = low.rolling(14).min()
#     group["williams_r14"] = (hh14 - close) / (hh14 - ll14).replace(0, 1e-9) * -100

#     # --- Stochastic RSI ---
#     rsi_min = group["rsi14"].rolling(14).min()
#     rsi_max = group["rsi14"].rolling(14).max()
#     group["stoch_rsi"] = (group["rsi14"] - rsi_min) / (rsi_max - rsi_min).replace(0, 1e-9)

#     # --- Volume features ---
#     vol_sma20 = volume.rolling(20).mean().replace(0, 1e-9)
#     group["volume_ratio"] = volume / vol_sma20
#     group["relative_volume"] = group["volume_ratio"]
#     group["volume_spike"] = (group["volume_ratio"] > 2.0).astype(int)

#     # --- Range / gap ---
#     group["range_pct"] = (close - low) / (high - low).replace(0, 1e-9) * 100
#     group["daily_range_pct"] = (high - low) / close.replace(0, 1e-9) * 100
#     group["gap_pct"] = (open_ - close.shift(1)) / close.shift(1).replace(0, 1e-9) * 100

#     # --- Distance from key MAs ---
#     group["dist_ema20"] = (close - group["ema20"]) / group["ema20"].replace(0, 1e-9) * 100
#     group["dist_ema50"] = (close - group["ema50"]) / group["ema50"].replace(0, 1e-9) * 100

#     # --- Trend / volatility statistics ---
#     group["trend_strength"] = ((group["ema9"] - group["ema50"]) / group["ema50"].replace(0, 1e-9)) * 100
#     group["rolling_volatility"] = group["bar_return_pct"].rolling(20).std()
#     group["rolling_mean_return"] = group["bar_return_pct"].rolling(20).mean()
#     group["rolling_std"] = close.rolling(20).std()

#     # --- Candle anatomy ---
#     candle_range = (high - low).replace(0, 1e-9)
#     body_top = pd.concat([open_, close], axis=1).max(axis=1)
#     body_bottom = pd.concat([open_, close], axis=1).min(axis=1)
#     group["body_pct"] = (close - open_).abs() / candle_range * 100
#     group["upper_wick_pct"] = (high - body_top) / candle_range * 100
#     group["lower_wick_pct"] = (body_bottom - low) / candle_range * 100

#     # --- Multi-window trend (sign-of-return sum) ---
#     sign_ret = np.sign(close.diff())
#     group["trend_3"] = sign_ret.rolling(3).sum()
#     group["trend_5"] = sign_ret.rolling(5).sum()
#     group["trend_10"] = sign_ret.rolling(10).sum()

#     # --- Breakouts / support-resistance distance ---
#     roll_high20 = high.rolling(20).max()
#     roll_low20 = low.rolling(20).min()
#     group["high_breakout"] = (close > roll_high20.shift(1)).astype(int)
#     group["low_breakdown"] = (close < roll_low20.shift(1)).astype(int)
#     group["support_distance"] = (close - roll_low20) / close.replace(0, 1e-9) * 100
#     group["resistance_distance"] = (roll_high20 - close) / close.replace(0, 1e-9) * 100

#     # --- Legacy-compatible features (kept for continuity) ---
#     group["trend_direction"] = np.sign(group["ema9"] - group["ema21"])
#     group["sma_gap_pct"] = ((group["sma20"] - group["sma50"]) / group["sma50"].replace(0, 1e-9)) * 100
#     group["ema_cross"] = ((group["ema9"] - group["ema21"]) / group["ema21"].replace(0, 1e-9)) * 100

#     group.replace([np.inf, -np.inf], np.nan, inplace=True)
#     return group


# def build_training_dataset(df: pd.DataFrame, date_col: str) -> pd.DataFrame:
#     """Adds features + next-bar target columns, grouped per symbol, then drops NaNs."""
#     all_rows = []
#     for token, group in df.groupby("token"):
#         group = group.sort_values(date_col).reset_index(drop=True)
#         group = compute_technical_features(group)

#         group["next_close"] = group["close_price"].shift(-1)
#         group["label_up"] = (group["next_close"] > group["close_price"]).astype(int)
#         group["next_return_pct"] = (
#             (group["next_close"] - group["close_price"]) / group["close_price"].replace(0, 1e-9)
#         ) * 100
#         all_rows.append(group)

#     combined = pd.concat(all_rows, ignore_index=True)
#     combined = combined.replace([np.inf, -np.inf], np.nan)
#     combined = combined.dropna(subset=FEATURE_COLUMNS + ["next_close", "next_return_pct"])
#     return combined


# def build_latest_snapshot(df: pd.DataFrame, date_col: str) -> pd.DataFrame:
#     """Returns the most recent valid feature row per symbol (no target needed)."""
#     latest_rows = []
#     for token, group in df.groupby("token"):
#         group = group.sort_values(date_col).reset_index(drop=True)
#         group = compute_technical_features(group)
#         last_row = group.dropna(subset=FEATURE_COLUMNS).tail(1)
#         if not last_row.empty:
#             latest_rows.append(last_row)
#     if not latest_rows:
#         return pd.DataFrame()
#     return pd.concat(latest_rows, ignore_index=True)


# def _cast_numeric(df: pd.DataFrame) -> pd.DataFrame:
#     """Defensive cast — MySQL DECIMAL columns can arrive as Decimal/object dtype."""
#     for col in ("open_price", "high_price", "low_price", "close_price", "volume"):
#         if col in df.columns:
#             df[col] = pd.to_numeric(df[col], errors="coerce").astype(float)
#     return df


# # =========================================================================
# # SECTION 2 — DATA LOADING (unchanged queries / tables)
# # =========================================================================

# def load_candles():
#     query = text("""
#         SELECT token, trading_symbol, candle_date, open_price, high_price,
#                low_price, close_price, volume
#         FROM historical_candle
#         ORDER BY token, candle_date
#     """)
#     with engine.connect() as conn:
#         result = conn.execute(query)
#         rows = result.fetchall()
#         columns = result.keys()
#     return _cast_numeric(pd.DataFrame(rows, columns=columns))


# def load_intraday_candles():
#     query = text("""
#         SELECT token, trading_symbol, candle_timestamp, open_price, high_price,
#                low_price, close_price, volume
#         FROM intraday_candle
#         ORDER BY token, candle_timestamp
#     """)
#     with engine.connect() as conn:
#         result = conn.execute(query)
#         rows = result.fetchall()
#         columns = result.keys()
#     return _cast_numeric(pd.DataFrame(rows, columns=columns))


# # =========================================================================
# # SECTION 3 — ENSEMBLE MODEL TRAINING
# # =========================================================================

# RF_PARAM_DIST = {
#     "model__n_estimators": [100, 150, 200, 300],
#     "model__max_depth": [4, 6, 8, 10, None],
#     "model__min_samples_leaf": [2, 5, 10, 20],
# }
# GB_PARAM_DIST = {
#     "model__n_estimators": [100, 150, 200],
#     "model__max_depth": [2, 3, 4],
#     "model__learning_rate": [0.03, 0.05, 0.08, 0.1],
#     "model__subsample": [0.7, 0.85, 1.0],
# }
# ET_PARAM_DIST = {
#     "model__n_estimators": [100, 150, 200, 300],
#     "model__max_depth": [4, 6, 8, 10, None],
#     "model__min_samples_leaf": [2, 5, 10, 20],
# }


# def build_pipeline(estimator):
#     return Pipeline([("scaler", RobustScaler()), ("model", estimator)])


# def maybe_tune(pipeline, param_dist, X, y, tscv, scoring, n_iter=5):
#     """RandomizedSearchCV with a safe fallback to a plain fit if search fails."""
#     try:
#         search = RandomizedSearchCV(
#             pipeline, param_distributions=param_dist, n_iter=n_iter,
#             cv=tscv, scoring=scoring, random_state=42, n_jobs=-1, error_score="raise",
#         )
#         search.fit(X, y)
#         return search.best_estimator_
#     except Exception as ex:
#         print(f"[WARN] hyperparameter search failed, using defaults: {ex}")
#         pipeline.fit(X, y)
#         return pipeline


# def classification_metrics(y_true, y_pred, y_prob):
#     metrics = {
#         "accuracy": float(accuracy_score(y_true, y_pred)),
#         "precision": float(precision_score(y_true, y_pred, zero_division=0)),
#         "recall": float(recall_score(y_true, y_pred, zero_division=0)),
#         "f1": float(f1_score(y_true, y_pred, zero_division=0)),
#     }
#     try:
#         metrics["rocAuc"] = float(roc_auc_score(y_true, y_prob))
#     except Exception:
#         metrics["rocAuc"] = None
#     return metrics


# def regression_metrics(y_true, y_pred):
#     y_true = np.asarray(y_true, dtype=float)
#     y_pred = np.asarray(y_pred, dtype=float)
#     mae = float(mean_absolute_error(y_true, y_pred))
#     rmse = float(np.sqrt(mean_squared_error(y_true, y_pred)))
#     denom = np.where(np.abs(y_true) < 1e-6, 1e-6, np.abs(y_true))
#     mape = float(np.mean(np.abs((y_true - y_pred) / denom)) * 100)
#     r2 = float(r2_score(y_true, y_pred)) if len(y_true) > 1 else 0.0
#     return {"mae": mae, "rmse": rmse, "mape": mape, "r2": r2}


# def _avg_metrics(metric_dicts):
#     if not metric_dicts:
#         return {}
#     keys = metric_dicts[0].keys()
#     out = {}
#     for k in keys:
#         vals = [m[k] for m in metric_dicts if m.get(k) is not None]
#         out[k] = float(np.mean(vals)) if vals else None
#     return out


# def train_ensemble(X: pd.DataFrame, y_dir: pd.Series, y_ret: pd.Series):
#     """
#     Trains a 3-model ensemble (RandomForest, GradientBoosting, ExtraTrees) for
#     both direction (calibrated classifiers) and return (regressors), using
#     TimeSeriesSplit throughout (no shuffling, no leakage).
#     """
#     n_samples = len(X)
#     n_splits = int(np.clip(n_samples // 50, 2, 5))
#     tscv = TimeSeriesSplit(n_splits=n_splits)
#     enable_search = 200 <= n_samples <= 6000  # keep training time bounded

#     classifier_specs = {
#         "rf": (RandomForestClassifier(n_estimators=200, max_depth=8, min_samples_leaf=5, random_state=42, n_jobs=-1), RF_PARAM_DIST),
#         "gb": (GradientBoostingClassifier(n_estimators=150, max_depth=3, learning_rate=0.05, random_state=42), GB_PARAM_DIST),
#         "et": (ExtraTreesClassifier(n_estimators=200, max_depth=8, min_samples_leaf=5, random_state=42, n_jobs=-1), ET_PARAM_DIST),
#     }
#     regressor_specs = {
#         "rf": (RandomForestRegressor(n_estimators=200, max_depth=8, min_samples_leaf=5, random_state=42, n_jobs=-1), RF_PARAM_DIST),
#         "gb": (GradientBoostingRegressor(n_estimators=150, max_depth=3, learning_rate=0.05, random_state=42), GB_PARAM_DIST),
#         "et": (ExtraTreesRegressor(n_estimators=200, max_depth=8, min_samples_leaf=5, random_state=42, n_jobs=-1), ET_PARAM_DIST),
#     }

#     classifiers, regressors, importances = {}, {}, {}

#     for name, (est, pdist) in classifier_specs.items():
#         pipe = build_pipeline(est)
#         pipe = maybe_tune(pipe, pdist, X, y_dir, tscv, "roc_auc") if enable_search else pipe.fit(X, y_dir) or pipe
#         model_step = pipe.named_steps["model"]
#         if hasattr(model_step, "feature_importances_"):
#             importances[name] = model_step.feature_importances_
#         try:
#             calibrated = CalibratedClassifierCV(clone(pipe), method="sigmoid", cv=tscv)
#             calibrated.fit(X, y_dir)
#             classifiers[name] = calibrated
#         except Exception as ex:
#             print(f"[WARN] calibration failed for classifier '{name}', using uncalibrated: {ex}")
#             classifiers[name] = pipe

#     for name, (est, pdist) in regressor_specs.items():
#         pipe = build_pipeline(est)
#         pipe = maybe_tune(pipe, pdist, X, y_ret, tscv, "neg_mean_absolute_error") if enable_search else pipe.fit(X, y_ret) or pipe
#         regressors[name] = pipe

#     agg_importance = {}
#     if importances:
#         stacked = np.mean(list(importances.values()), axis=0)
#         agg_importance = dict(zip(X.columns, stacked.tolist()))

#     # --- Out-of-fold ensemble metrics (fresh lightweight models per fold) ---
#     clf_metrics_list, reg_metrics_list = [], []
#     for train_idx, test_idx in tscv.split(X):
#         X_tr, X_te = X.iloc[train_idx], X.iloc[test_idx]
#         y_dir_tr, y_dir_te = y_dir.iloc[train_idx], y_dir.iloc[test_idx]
#         y_ret_tr, y_ret_te = y_ret.iloc[train_idx], y_ret.iloc[test_idx]

#         if y_dir_tr.nunique() < 2 or len(X_te) == 0:
#             continue

#         fold_probs, fold_preds_ret = [], []
#         for _, (est, _) in classifier_specs.items():
#             try:
#                 p = build_pipeline(clone(est))
#                 p.fit(X_tr, y_dir_tr)
#                 fold_probs.append(p.predict_proba(X_te)[:, 1])
#             except Exception:
#                 continue
#         for _, (est, _) in regressor_specs.items():
#             try:
#                 p = build_pipeline(clone(est))
#                 p.fit(X_tr, y_ret_tr)
#                 fold_preds_ret.append(p.predict(X_te))
#             except Exception:
#                 continue

#         if fold_probs:
#             avg_prob = np.mean(fold_probs, axis=0)
#             avg_pred_label = (avg_prob >= 0.5).astype(int)
#             clf_metrics_list.append(classification_metrics(y_dir_te.values, avg_pred_label, avg_prob))
#         if fold_preds_ret:
#             avg_ret = np.mean(fold_preds_ret, axis=0)
#             reg_metrics_list.append(regression_metrics(y_ret_te.values, avg_ret))

#     return {
#         "classifiers": classifiers,
#         "regressors": regressors,
#         "featureImportance": agg_importance,
#         "classificationMetrics": _avg_metrics(clf_metrics_list),
#         "regressionMetrics": _avg_metrics(reg_metrics_list),
#         "nSplits": n_splits,
#         "hyperparameterSearch": enable_search,
#     }


# def load_model_bundle(path):
#     if not os.path.exists(path):
#         return None, "Model not trained yet."
#     with open(path, "rb") as f:
#         bundle = pickle.load(f)
#     if not isinstance(bundle, dict) or "classifiers" not in bundle or "regressors" not in bundle:
#         return None, "Model file is from an older version. Please retrain via /train or /train-intraday."
#     return bundle, None


# def ensemble_predict(bundle, X: pd.DataFrame):
#     probs = []
#     for name, clf in bundle["classifiers"].items():
#         try:
#             probs.append(clf.predict_proba(X)[:, 1])
#         except Exception as ex:
#             print(f"[WARN] classifier '{name}' predict failed: {ex}")
#     if not probs:
#         raise RuntimeError("No classifiers available for prediction.")
#     probs = np.array(probs)
#     prob_up = probs.mean(axis=0)
#     prob_std = probs.std(axis=0)

#     preds = []
#     for name, reg in bundle["regressors"].items():
#         try:
#             preds.append(reg.predict(X))
#         except Exception as ex:
#             print(f"[WARN] regressor '{name}' predict failed: {ex}")
#     if not preds:
#         raise RuntimeError("No regressors available for prediction.")
#     preds = np.array(preds)
#     pred_return = preds.mean(axis=0)
#     pred_std = preds.std(axis=0)

#     return prob_up, prob_std, pred_return, pred_std


# # =========================================================================
# # SECTION 4 — CONFIDENCE, RANGE, ADAPTIVE CORRECTION, BUY/SELL SCORING
# # =========================================================================

# def compute_confidence(prob_up, prob_std, pred_return, pred_std, historical_mae):
#     prob_dist = abs(prob_up - 0.5) * 2
#     agreement = 1.0 - min(prob_std * 4.0, 1.0)
#     denom = max(abs(pred_return), 0.5)
#     reg_consistency = 1.0 - min(pred_std / denom, 1.0)
#     hist_factor = 0.65 if historical_mae is None else (1.0 - min(historical_mae / 2.0, 1.0))

#     score = (0.35 * prob_dist + 0.30 * agreement + 0.20 * reg_consistency + 0.15 * hist_factor)
#     return float(np.clip(score * 100, 1, 99))


# def compute_prediction_range(current_price, predicted_price, atr_pct, rolling_vol_pct,
#                               pred_std_pct, confidence, is_intraday, ci_level=90):
#     z_map = {80: 1.28155, 90: 1.645, 95: 1.95996}
#     z = z_map.get(ci_level, 1.645)

#     candidates = [v for v in (atr_pct, rolling_vol_pct, pred_std_pct) if v is not None and not np.isnan(v)]
#     vol_estimate_pct = max(candidates + [0.05])

#     uncertainty_multiplier = 1.0 + (1.0 - confidence / 100.0) * 0.5
#     std_dev_price = current_price * (vol_estimate_pct / 100.0) * uncertainty_multiplier
#     margin = z * std_dev_price

#     max_cap_pct = 0.02 if is_intraday else 0.08
#     margin = min(margin, current_price * max_cap_pct)
#     margin = max(margin, current_price * 0.0008)

#     center = (current_price + predicted_price) / 2.0
#     low = min(current_price, center) - margin
#     high = max(current_price, center) + margin
#     return round(low, 2), round(high, 2), round(margin, 2)


# def apply_adaptive_correction(symbol, current_price, raw_predicted_return_pct, error_log_store, damping=0.25):
#     """
#     Evaluates the previous prediction against the now-current price, tracks
#     rolling error per symbol, and nudges the new prediction to compensate
#     for a persistent bias (systematic under/over-prediction).
#     """
#     log = error_log_store[symbol]
#     if log:
#         last = log[-1]
#         if "predicted_return_pct" in last and "base_price" in last and last["base_price"] > 0:
#             actual_return_pct = (current_price - last["base_price"]) / last["base_price"] * 100
#             last["actual_return_pct"] = actual_return_pct
#             last["error"] = actual_return_pct - last["predicted_return_pct"]

#     errors = [e["error"] for e in log if "error" in e]
#     bias = float(np.mean(errors)) if errors else 0.0
#     corrected = raw_predicted_return_pct + bias * damping
#     mae = float(np.mean([abs(e) for e in errors])) if errors else None

#     log.append({"base_price": current_price, "predicted_return_pct": corrected})
#     return corrected, bias, mae


# def compute_signal(prob_up, trend_direction, momentum_component, rsi14, news_component=0.0, news_weight=0.0):
#     prob_component = (prob_up - 0.5) * 2
#     trend_component = float(np.clip(trend_direction, -1, 1))
#     rsi_component = float(np.clip((rsi14 - 50) / 50, -1, 1)) if not np.isnan(rsi14) else 0.0
#     momentum_component = float(np.clip(momentum_component, -1, 1))

#     remaining = 1.0 - news_weight
#     w_prob, w_trend, w_mom, w_rsi = 0.45 * remaining, 0.25 * remaining, 0.20 * remaining, 0.10 * remaining

#     score = (w_prob * prob_component + w_trend * trend_component +
#              w_mom * momentum_component + w_rsi * rsi_component + news_weight * news_component)

#     if score >= 0.6:
#         signal = "Strong Buy"
#     elif score >= 0.3:
#         signal = "Buy"
#     elif score >= 0.1:
#         signal = "Weak Buy"
#     elif score > -0.1:
#         signal = "Hold"
#     elif score > -0.3:
#         signal = "Weak Sell"
#     elif score > -0.6:
#         signal = "Sell"
#     else:
#         signal = "Strong Sell"

#     return {
#         "signal": signal,
#         "signalStrength": round(abs(score) * 100, 2),
#         "buyStrength": round(max(score, 0) * 100, 2),
#         "sellStrength": round(max(-score, 0) * 100, 2),
#     }


# def risk_level_from_volatility(vol_pct, is_intraday):
#     low_thresh, high_thresh = (0.15, 0.4) if is_intraday else (1.0, 3.0)
#     if vol_pct is None or np.isnan(vol_pct):
#         return "Unknown"
#     if vol_pct < low_thresh:
#         return "Low"
#     if vol_pct < high_thresh:
#         return "Medium"
#     return "High"


# def prediction_quality_from_confidence(confidence):
#     if confidence >= 70:
#         return "High"
#     if confidence >= 40:
#         return "Medium"
#     return "Low"


# def select_live_price(live_prices: dict, trading_symbol: str):
#     if not isinstance(live_prices, dict):
#         return None
#     clean_sym = trading_symbol.replace("-EQ", "").strip()
#     return (
#         live_prices.get(trading_symbol)
#         or live_prices.get(clean_sym)
#         or live_prices.get(f"{clean_sym}-EQ")
#         or live_prices.get(trading_symbol.lower())
#         or live_prices.get(clean_sym.lower())
#     )


# # =========================================================================
# # SECTION 5 — DELIVERY ENDPOINTS: /train, /predict
# # =========================================================================

# @app.route("/train", methods=["POST"])
# def train():
#     df = load_candles()
#     if df.empty:
#         return jsonify({"error": "No historical candle data found."}), 400

#     coverage = (
#         df.groupby("trading_symbol")["candle_date"]
#         .agg(firstDate="min", lastDate="max", totalDays="count")
#         .reset_index()
#     )
#     coverage_list = coverage.to_dict(orient="records")

#     featured = build_training_dataset(df, date_col="candle_date")
#     if len(featured) < MIN_TRAIN_ROWS:
#         return jsonify({
#             "error": f"Only {len(featured)} usable rows after feature engineering (need {MIN_TRAIN_ROWS}+).",
#             "dataCoverage": coverage_list,
#         }), 400

#     X = featured[FEATURE_COLUMNS]
#     y_direction = featured["label_up"]
#     y_return = featured["next_return_pct"]

#     result = train_ensemble(X, y_direction, y_return)

#     bundle = {
#         "classifiers": result["classifiers"],
#         "regressors": result["regressors"],
#         "feature_columns": FEATURE_COLUMNS,
#         "feature_importance": result["featureImportance"],
#         "metrics": {
#             "classification": result["classificationMetrics"],
#             "regression": result["regressionMetrics"],
#         },
#         "trained_at": datetime.now().isoformat(),
#         "train_rows": len(featured),
#         "symbols": sorted(featured["trading_symbol"].unique().tolist()),
#     }
#     with open(MODEL_PATH, "wb") as f:
#         pickle.dump(bundle, f)

#     top_features = sorted(result["featureImportance"].items(), key=lambda kv: kv[1], reverse=True)[:20]

#     return jsonify({
#         "message": f"Ensemble model (RandomForest + GradientBoosting + ExtraTrees) trained on {len(featured)} rows.",
#         "trainAccuracy": round(result["classificationMetrics"].get("accuracy") or 0.0, 4),
#         "trainedAt": bundle["trained_at"],
#         "dataCoverage": coverage_list,
#         "modelsUsed": ["RandomForest", "GradientBoosting", "ExtraTrees"],
#         "featureCount": len(FEATURE_COLUMNS),
#         "hyperparameterSearch": result["hyperparameterSearch"],
#         "cvSplits": result["nSplits"],
#         "metrics": bundle["metrics"],
#         "topFeatures": [{"feature": k, "importance": round(v, 5)} for k, v in top_features],
#     })


# @app.route("/predict", methods=["GET", "POST"])
# def predict():
#     bundle, err = load_model_bundle(MODEL_PATH)
#     if err:
#         return jsonify({"error": err}), 400

#     trade_type = request.args.get("trade_type", "delivery").lower()
#     is_intraday = trade_type == "intraday"

#     live_prices = {}
#     if request.method == "POST":
#         body = request.get_json(silent=True) or {}
#         if "livePrices" in body and isinstance(body["livePrices"], dict):
#             live_prices = body["livePrices"]
#         elif "live_prices" in body and isinstance(body["live_prices"], dict):
#             live_prices = body["live_prices"]
#         elif isinstance(body, dict):
#             live_prices = body

#     df = load_candles()
#     if df.empty:
#         return jsonify({"error": "No candle data available in database."}), 400

#     latest_df = build_latest_snapshot(df, date_col="candle_date")
#     if latest_df.empty:
#         return jsonify({"error": "Not enough data to predict."}), 400

#     X = latest_df[FEATURE_COLUMNS]
#     prob_up_arr, prob_std_arr, pred_return_arr, pred_std_arr = ensemble_predict(bundle, X)

#     results = []
#     for i, row in latest_df.reset_index(drop=True).iterrows():
#         trading_symbol = str(row["trading_symbol"]).strip()
#         historical_close = float(row["close_price"])
#         live_price = select_live_price(live_prices, trading_symbol)
#         current_price = float(live_price) if live_price is not None and float(live_price) > 0 else historical_close

#         prob_up = float(prob_up_arr[i])
#         prob_std = float(prob_std_arr[i])
#         raw_predicted_return_pct = float(pred_return_arr[i])
#         pred_std_pct = float(pred_std_arr[i])

#         symbol_key = trading_symbol.replace("-EQ", "").strip()
#         corrected_return_pct, bias, historical_mae = apply_adaptive_correction(
#             symbol_key, current_price, raw_predicted_return_pct, DELIVERY_ERROR_LOG
#         )

#         predicted_price = current_price * (1 + corrected_return_pct / 100)
#         confidence = compute_confidence(prob_up, prob_std, corrected_return_pct, pred_std_pct, historical_mae)

#         atr_pct = float(row.get("atr_pct", np.nan))
#         rolling_vol_pct = float(row.get("rolling_volatility", np.nan))
#         range_low, range_high, expected_error = compute_prediction_range(
#             current_price, predicted_price, atr_pct, rolling_vol_pct, pred_std_pct, confidence, is_intraday
#         )

#         rsi14 = float(row.get("rsi14", np.nan))
#         trend_direction = float(row.get("trend_direction", 0.0))
#         momentum_component = float(np.clip(row.get("momentum5", 0.0) / max(rolling_vol_pct if not np.isnan(rolling_vol_pct) else 0.3, 0.3), -1, 1))
#         signal_info = compute_signal(prob_up, trend_direction, momentum_component, rsi14)

#         results.append({
#             "token": row["token"],
#             "tradingSymbol": trading_symbol,
#             "currentPrice": round(current_price, 2),
#             "probabilityUp": round(prob_up * 100, 2),
#             "confidence": round(confidence, 2),
#             "predictedReturnPct": round(corrected_return_pct, 2),
#             "predictedPrice": round(predicted_price, 2),
#             "mlRangeLow": range_low,
#             "mlRangeHigh": range_high,
#             "probabilityDown": round((1 - prob_up) * 100, 2),
#             "expectedError": expected_error,
#             "riskLevel": risk_level_from_volatility(rolling_vol_pct, is_intraday),
#             "trend": "Up" if trend_direction > 0 else ("Down" if trend_direction < 0 else "Flat"),
#             "momentum": round(float(row.get("momentum5", 0.0)), 3),
#             "volatility": round(rolling_vol_pct, 3) if not np.isnan(rolling_vol_pct) else None,
#             "modelAgreement": round((1 - min(prob_std * 4.0, 1.0)) * 100, 2),
#             "predictionQuality": prediction_quality_from_confidence(confidence),
#             **signal_info,
#         })

#     return jsonify(results)


# # =========================================================================
# # SECTION 6 — NEWS HELPERS
# # =========================================================================

# def fetch_google_news_rss(company_name, trading_symbol):
#     clean_sym = re.sub(r"-EQ$", "", trading_symbol).strip()
#     clean_company = re.sub(r" Limited| Ltd| India", "", company_name, flags=re.I).strip()

#     query = f"{clean_company} OR {clean_sym} share price news"
#     encoded_query = urllib.parse.quote(query)
#     url = f"https://news.google.com/rss/search?q={encoded_query}&hl=en-IN&gl=IN&ceid=IN:en"

#     headers = {
#         "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"
#     }

#     try:
#         resp = requests.get(url, headers=headers, timeout=8)
#         if resp.status_code != 200:
#             return []

#         root = ET.fromstring(resp.text)
#         articles = []
#         for item in root.findall(".//item")[:10]:
#             title = item.find("title").text if item.find("title") is not None else ""
#             link = item.find("link").text if item.find("link") is not None else ""
#             pub_date = item.find("pubDate").text if item.find("pubDate") is not None else ""
#             if title:
#                 articles.append({
#                     "title": title,
#                     "source": {"name": "Google News"},
#                     "url": link,
#                     "publishedAt": pub_date,
#                 })
#         return articles
#     except Exception as e:
#         print(f"[RSS Error] {e}")
#         return []


# def fetch_news_for_stock(company_name, trading_symbol):
#     if NEWS_API_KEY:
#         try:
#             clean_sym = re.sub(r"-EQ$", "", trading_symbol).strip()
#             url = "https://newsapi.org/v2/everything"
#             params = {
#                 "q": f"{company_name} OR {clean_sym}",
#                 "language": "en",
#                 "sortBy": "publishedAt",
#                 "pageSize": 10,
#                 "apiKey": NEWS_API_KEY,
#             }
#             res = requests.get(url, params=params, timeout=5)
#             if res.status_code == 200:
#                 data = res.json()
#                 if data.get("status") == "ok" and data.get("articles"):
#                     return data.get("articles")
#         except Exception:
#             pass

#     return fetch_google_news_rss(company_name, trading_symbol)


# def score_sentiment(text_in):
#     if not text_in:
#         return 0.0

#     vader_score = analyzer.polarity_scores(text_in)["compound"]

#     pos_words = {"profit", "growth", "bullish", "rally", "surge", "gain", "up", "higher", "buy", "record", "jump", "soar", "rise", "target"}
#     neg_words = {"loss", "fall", "bearish", "drop", "decline", "down", "lower", "sell", "slump", "plunge", "crash", "risk", "penalty"}

#     words = set(text_in.lower().split())
#     kw_score = sum(1 for w in words if w in pos_words) - sum(1 for w in words if w in neg_words)

#     if kw_score != 0:
#         return (vader_score + (kw_score * 0.4)) / 2.0
#     return vader_score


# def compute_news_weight(avg_score, headline_count):
#     if headline_count == 0:
#         return 0.0
#     magnitude = min(abs(avg_score), 1.0)
#     base = 0.10 + magnitude * 0.35
#     if headline_count < 3:
#         base *= 0.6
#     return round(min(base, 0.45), 3)


# @app.route("/predict-with-news/<path:trading_symbol>/<path:company_name>", methods=["GET"])
# @app.route("/predict-with-news/<path:trading_symbol>", methods=["GET"])
# def predict_with_news(trading_symbol, company_name=None):
#     trading_symbol = urllib.parse.unquote(trading_symbol).strip()
#     company_name = urllib.parse.unquote(company_name).strip() if company_name else trading_symbol
#     trade_type = request.args.get("trade_type", "delivery").lower()
#     is_intraday = trade_type == "intraday"
#     live_cmp = request.args.get("cmp", type=float)

#     bundle, err = load_model_bundle(MODEL_PATH)
#     if err:
#         return jsonify({"error": err}), 400

#     df = load_candles()
#     if df.empty:
#         return jsonify({"error": "No candle data available in database."}), 400

#     clean_sym = trading_symbol.replace("-EQ", "").strip().upper()
#     stock_df = df[df["trading_symbol"].str.upper().str.replace("-EQ", "") == clean_sym]

#     if stock_df.empty:
#         return jsonify({"error": f"No historical data found for symbol '{trading_symbol}'"}), 400

#     group = stock_df.sort_values("candle_date").reset_index(drop=True)
#     group = compute_technical_features(group)
#     last_row = group.dropna(subset=FEATURE_COLUMNS).tail(1)
#     if last_row.empty:
#         return jsonify({"error": f"Not enough indicator data for {trading_symbol}"}), 400

#     X = last_row[FEATURE_COLUMNS]
#     prob_up_arr, prob_std_arr, pred_return_arr, pred_std_arr = ensemble_predict(bundle, X)
#     technical_prob_up = float(prob_up_arr[0]) * 100
#     prob_std = float(prob_std_arr[0])
#     raw_predicted_return_pct = float(pred_return_arr[0])
#     pred_std_pct = float(pred_std_arr[0])

#     historical_close = float(last_row["close_price"].values[0])
#     current_price = live_cmp if live_cmp is not None and live_cmp > 0 else historical_close

#     symbol_key = trading_symbol.replace("-EQ", "").strip()
#     corrected_return_pct, bias, historical_mae = apply_adaptive_correction(
#         symbol_key, current_price, raw_predicted_return_pct, NEWS_ERROR_LOG
#     )
#     predicted_price = current_price * (1 + corrected_return_pct / 100)
#     confidence = compute_confidence(technical_prob_up / 100.0, prob_std, corrected_return_pct, pred_std_pct, historical_mae)

#     atr_pct = float(last_row.get("atr_pct", pd.Series([np.nan])).values[0])
#     rolling_vol_pct = float(last_row.get("rolling_volatility", pd.Series([np.nan])).values[0])
#     ml_range_low, ml_range_high, expected_error = compute_prediction_range(
#         current_price, predicted_price, atr_pct, rolling_vol_pct, pred_std_pct, confidence, is_intraday
#     )

#     # --- News ---
#     articles = fetch_news_for_stock(company_name, trading_symbol)
#     headlines_data, scores = [], []
#     for article in articles:
#         title = article.get("title", "")
#         if not title:
#             continue
#         score = score_sentiment(title)
#         scores.append(score)
#         label = "Bullish" if score >= 0.1 else ("Bearish" if score <= -0.1 else "Neutral")
#         headlines_data.append({
#             "headline": title,
#             "source": article.get("source", {}).get("name", "Google News"),
#             "url": article.get("url", ""),
#             "sentimentScore": round(score, 4),
#             "sentimentLabel": label,
#         })

#     total_score = sum(scores)
#     avg_score = total_score / len(scores) if scores else 0.0
#     news_prob_up = (avg_score + 1) / 2 * 100

#     news_weight = compute_news_weight(avg_score, len(headlines_data))
#     combined_prob_up = (technical_prob_up * (1 - news_weight)) + (news_prob_up * news_weight)

#     rsi14 = float(last_row.get("rsi14", pd.Series([np.nan])).values[0])
#     trend_direction = float(last_row.get("trend_direction", pd.Series([0.0])).values[0])
#     mom_val = last_row.get("momentum5", pd.Series([0.0])).values[0]
#     vol_denom = max(rolling_vol_pct if not np.isnan(rolling_vol_pct) else 0.3, 0.3)
#     momentum_component = float(np.clip(mom_val / vol_denom, -1, 1))

#     signal_info = compute_signal(
#         technical_prob_up / 100.0, trend_direction, momentum_component, rsi14,
#         news_component=float(np.clip(avg_score, -1, 1)), news_weight=news_weight,
#     )

#     return jsonify({
#         "tradingSymbol": trading_symbol,
#         "technicalProbabilityUp": round(technical_prob_up, 2),
#         "mlProbabilityUp": round(technical_prob_up, 2),
#         "mlConfidence": round(confidence, 2),
#         "mlPredictedPrice": round(predicted_price, 2),
#         "mlPredictedReturnPct": round(corrected_return_pct, 2),
#         "mlRangeLow": ml_range_low,
#         "mlRangeHigh": ml_range_high,
#         "newsSentimentScore": round(total_score, 2),
#         "newsSentimentLabel": "Bullish" if total_score > 0.5 else ("Bearish" if total_score < -0.5 else "Neutral"),
#         "combinedProbabilityUp": round(combined_prob_up, 2),
#         "headlineCount": len(headlines_data),
#         "headlines": headlines_data,
#         "newsWeight": news_weight,
#         "expectedError": expected_error,
#         "riskLevel": risk_level_from_volatility(rolling_vol_pct, is_intraday),
#         "trend": "Up" if trend_direction > 0 else ("Down" if trend_direction < 0 else "Flat"),
#         "momentum": round(float(mom_val), 3),
#         "volatility": round(rolling_vol_pct, 3) if not np.isnan(rolling_vol_pct) else None,
#         "modelAgreement": round((1 - min(prob_std * 4.0, 1.0)) * 100, 2),
#         "predictionQuality": prediction_quality_from_confidence(confidence),
#         **signal_info,
#     })


# # =========================================================================
# # SECTION 7 — INTRADAY (5-MINUTE) ENDPOINTS
# # =========================================================================

# @app.route("/train-intraday", methods=["POST"])
# def train_intraday():
#     df = load_intraday_candles()
#     if df.empty:
#         return jsonify({"error": "No intraday candle data found. Run intraday fetch first."}), 400

#     featured = build_training_dataset(df, date_col="candle_timestamp")
#     if len(featured) < MIN_INTRADAY_TRAIN_ROWS:
#         return jsonify({"error": f"Only {len(featured)} usable intraday rows — need {MIN_INTRADAY_TRAIN_ROWS}+."}), 400

#     X = featured[FEATURE_COLUMNS]
#     y_direction = featured["label_up"]
#     y_return = featured["next_return_pct"]

#     result = train_ensemble(X, y_direction, y_return)

#     bundle = {
#         "classifiers": result["classifiers"],
#         "regressors": result["regressors"],
#         "feature_columns": FEATURE_COLUMNS,
#         "feature_importance": result["featureImportance"],
#         "metrics": {
#             "classification": result["classificationMetrics"],
#             "regression": result["regressionMetrics"],
#         },
#         "trained_at": datetime.now().isoformat(),
#         "train_rows": len(featured),
#         "symbols": sorted(featured["trading_symbol"].unique().tolist()),
#     }
#     with open(MODEL_PATH_INTRADAY, "wb") as f:
#         pickle.dump(bundle, f)

#     top_features = sorted(result["featureImportance"].items(), key=lambda kv: kv[1], reverse=True)[:20]

#     return jsonify({
#         "message": f"Intraday ensemble model trained on {len(featured)} 5-min bars across {featured['token'].nunique()} stock(s).",
#         "trainAccuracy": round(result["classificationMetrics"].get("accuracy") or 0.0, 4),
#         "trainedAt": bundle["trained_at"],
#         "modelsUsed": ["RandomForest", "GradientBoosting", "ExtraTrees"],
#         "featureCount": len(FEATURE_COLUMNS),
#         "hyperparameterSearch": result["hyperparameterSearch"],
#         "cvSplits": result["nSplits"],
#         "metrics": bundle["metrics"],
#         "topFeatures": [{"feature": k, "importance": round(v, 5)} for k, v in top_features],
#     })


# @app.route("/predict-intraday", methods=["GET", "POST"])
# def predict_intraday():
#     bundle, err = load_model_bundle(MODEL_PATH_INTRADAY)
#     if err:
#         return jsonify({"error": err}), 400

#     live_prices = {}
#     if request.method == "POST":
#         body = request.get_json(silent=True) or {}
#         if "livePrices" in body and isinstance(body["livePrices"], dict):
#             live_prices = body["livePrices"]
#         elif "live_prices" in body and isinstance(body["live_prices"], dict):
#             live_prices = body["live_prices"]
#         elif isinstance(body, dict):
#             live_prices = body

#     df = load_intraday_candles()
#     if df.empty:
#         return jsonify({"error": "No intraday candle data available in database."}), 400

#     latest_df = build_latest_snapshot(df, date_col="candle_timestamp")
#     if latest_df.empty:
#         return jsonify({"error": "Not enough intraday data to predict for any stock yet."}), 400

#     X = latest_df[FEATURE_COLUMNS]
#     prob_up_arr, prob_std_arr, pred_return_arr, pred_std_arr = ensemble_predict(bundle, X)

#     results = []
#     for i, row in latest_df.reset_index(drop=True).iterrows():
#         trading_symbol = str(row["trading_symbol"]).strip()
#         historical_close = float(row["close_price"])
#         live_price = select_live_price(live_prices, trading_symbol)
#         current_price = float(live_price) if live_price is not None and float(live_price) > 0 else historical_close

#         prob_up = float(prob_up_arr[i])
#         prob_std = float(prob_std_arr[i])
#         raw_predicted_return_pct = float(pred_return_arr[i])
#         pred_std_pct = float(pred_std_arr[i])

#         clean_sym = trading_symbol.replace("-EQ", "").strip()
#         corrected_return_pct, bias, historical_mae = apply_adaptive_correction(
#             clean_sym, current_price, raw_predicted_return_pct, INTRADAY_ERROR_LOG
#         )
#         predicted_price = current_price * (1 + corrected_return_pct / 100)
#         confidence = compute_confidence(prob_up, prob_std, corrected_return_pct, pred_std_pct, historical_mae)

#         atr_pct = float(row.get("atr_pct", np.nan))
#         rolling_vol_pct = float(row.get("rolling_volatility", np.nan))
#         range_low, range_high, expected_error = compute_prediction_range(
#             current_price, predicted_price, atr_pct, rolling_vol_pct, pred_std_pct, confidence, is_intraday=True
#         )

#         stock_log = INTRADAY_PRED_LOG[clean_sym]
#         simulated_pnl = 0.0
#         if len(stock_log) > 0:
#             last_pred = stock_log[-1]
#             buy_at = last_pred["buy_price"]
#             simulated_pnl = round(current_price - buy_at, 2)
#             if len(INTRADAY_PNL_HISTORY[clean_sym]) == 0 or INTRADAY_PNL_HISTORY[clean_sym][-1]["timestamp"] != last_pred["timestamp"]:
#                 INTRADAY_PNL_HISTORY[clean_sym].append({
#                     "timestamp": last_pred["timestamp"],
#                     "buyPrice": buy_at,
#                     "exitPrice": current_price,
#                     "pnlPerShare": simulated_pnl,
#                 })
#         stock_log.append({
#             "timestamp": datetime.now().strftime("%H:%M:%S"),
#             "buy_price": current_price,
#             "range_low": range_low,
#             "range_high": range_high,
#         })

#         rsi14 = float(row.get("rsi14", np.nan))
#         trend_direction = float(row.get("trend_direction", 0.0))
#         momentum_component = float(np.clip(row.get("momentum5", 0.0) / max(rolling_vol_pct if not np.isnan(rolling_vol_pct) else 0.3, 0.3), -1, 1))
#         signal_info = compute_signal(prob_up, trend_direction, momentum_component, rsi14)

#         results.append({
#             "tradingSymbol": trading_symbol,
#             "currentPrice": round(current_price, 2),
#             "probabilityUp": round(prob_up * 100, 2),
#             "predictedReturnPct": round(corrected_return_pct, 3),
#             "predictedPrice": round(predicted_price, 2),
#             "rangeLow": range_low,
#             "rangeHigh": range_high,
#             "simulatedPnl": simulated_pnl,
#             "last5PnlTrades": list(INTRADAY_PNL_HISTORY[clean_sym]),
#             "confidence": round(confidence, 2),
#             "probabilityDown": round((1 - prob_up) * 100, 2),
#             "expectedError": expected_error,
#             "riskLevel": risk_level_from_volatility(rolling_vol_pct, is_intraday=True),
#             "trend": "Up" if trend_direction > 0 else ("Down" if trend_direction < 0 else "Flat"),
#             "momentum": round(float(row.get("momentum5", 0.0)), 3),
#             "volatility": round(rolling_vol_pct, 3) if not np.isnan(rolling_vol_pct) else None,
#             "modelAgreement": round((1 - min(prob_std * 4.0, 1.0)) * 100, 2),
#             "predictionQuality": prediction_quality_from_confidence(confidence),
#             **signal_info,
#         })

#     return jsonify(results)


# # =========================================================================
# # SECTION 8 — HEALTH + BONUS READ-ONLY ENDPOINTS
# # =========================================================================

# @app.route("/health", methods=["GET"])
# def health():
#     resp = {
#         "status": "ok",
#         "modelExists": os.path.exists(MODEL_PATH),
#         "intradayModelExists": os.path.exists(MODEL_PATH_INTRADAY),
#     }
#     for path, key in ((MODEL_PATH, "modelTrainedAt"), (MODEL_PATH_INTRADAY, "intradayModelTrainedAt")):
#         try:
#             bundle, err = load_model_bundle(path)
#             resp[key] = bundle.get("trained_at") if bundle else None
#         except Exception:
#             resp[key] = None
#     return jsonify(resp)


# @app.route("/feature-importance", methods=["GET"])
# def feature_importance():
#     trade_type = request.args.get("trade_type", "delivery").lower()
#     path = MODEL_PATH_INTRADAY if trade_type == "intraday" else MODEL_PATH
#     bundle, err = load_model_bundle(path)
#     if err:
#         return jsonify({"error": err}), 400

#     top = sorted(bundle.get("feature_importance", {}).items(), key=lambda kv: kv[1], reverse=True)[:20]
#     return jsonify({
#         "tradeType": trade_type,
#         "trainedAt": bundle.get("trained_at"),
#         "topFeatures": [{"feature": k, "importance": round(v, 5)} for k, v in top],
#     })


# @app.route("/model-metrics", methods=["GET"])
# def model_metrics():
#     trade_type = request.args.get("trade_type", "delivery").lower()
#     path = MODEL_PATH_INTRADAY if trade_type == "intraday" else MODEL_PATH
#     bundle, err = load_model_bundle(path)
#     if err:
#         return jsonify({"error": err}), 400

#     return jsonify({
#         "tradeType": trade_type,
#         "trainedAt": bundle.get("trained_at"),
#         "trainRows": bundle.get("train_rows"),
#         "symbols": bundle.get("symbols"),
#         "metrics": bundle.get("metrics"),
#     })


# if __name__ == "__main__":
#     app.run(host="0.0.0.0", port=5001)




# """
# StockExa ML Microservice — Professional Prediction Engine
# ============================================================
# Endpoints preserved:
#     /train, /predict, /train-intraday, /predict-intraday,
#     /predict-with-news, /health, /feature-importance, /model-metrics
# """

# from datetime import datetime
# import os
# import pickle
# import re
# import urllib.parse
# import xml.etree.ElementTree as ET
# from collections import defaultdict, deque

# from dotenv import load_dotenv
# from flask import Flask, jsonify, request
# import numpy as np
# import pandas as pd
# import requests
# from sklearn.base import clone
# from sklearn.calibration import CalibratedClassifierCV
# from sklearn.ensemble import (
#     RandomForestClassifier, RandomForestRegressor,
#     GradientBoostingClassifier, GradientBoostingRegressor,
#     ExtraTreesClassifier, ExtraTreesRegressor,
# )
# from sklearn.metrics import (
#     accuracy_score, precision_score, recall_score, f1_score, roc_auc_score,
#     mean_absolute_error, mean_squared_error, r2_score,
# )
# from sklearn.model_selection import TimeSeriesSplit, RandomizedSearchCV
# from sklearn.pipeline import Pipeline
# from sklearn.preprocessing import RobustScaler
# from sqlalchemy import create_engine, text
# from vaderSentiment.vaderSentiment import SentimentIntensityAnalyzer

# load_dotenv()

# app = Flask(__name__)

# DB_URL = (
#     f"mysql+pymysql://{os.getenv('DB_USER')}:{os.getenv('DB_PASSWORD')}"
#     f"@{os.getenv('DB_HOST')}:{os.getenv('DB_PORT')}/{os.getenv('DB_NAME')}"
# )
# engine = create_engine(DB_URL)

# MODEL_PATH = "model.pkl"
# MODEL_PATH_INTRADAY = "model_intraday.pkl"
# NEWS_API_KEY = os.getenv("NEWS_API_KEY")
# analyzer = SentimentIntensityAnalyzer()

# INTRADAY_PRED_LOG = defaultdict(lambda: deque(maxlen=20))
# INTRADAY_PNL_HISTORY = defaultdict(lambda: deque(maxlen=5))

# DELIVERY_ERROR_LOG = defaultdict(lambda: deque(maxlen=30))
# INTRADAY_ERROR_LOG = defaultdict(lambda: deque(maxlen=30))
# NEWS_ERROR_LOG = defaultdict(lambda: deque(maxlen=30))

# MIN_TRAIN_ROWS = 50
# MIN_INTRADAY_TRAIN_ROWS = 50

# FEATURE_COLUMNS = [
#     "macd", "macd_signal", "macd_hist",
#     "bar_return_pct", "rsi14", "atr_pct",
#     "plus_di", "minus_di", "adx14",
#     "dist_vwap", "bb_width", "bb_position",
#     "roc10", "momentum5", "momentum10",
#     "cci20", "mfi14", "williams_r14", "stoch_rsi",
#     "volume_ratio", "relative_volume", "volume_spike",
#     "range_pct", "daily_range_pct", "gap_pct",
#     "dist_ema20", "dist_ema50",
#     "trend_strength", "rolling_volatility", "rolling_mean_return", "rolling_std",
#     "body_pct", "upper_wick_pct", "lower_wick_pct",
#     "trend_3", "trend_5", "trend_10",
#     "high_breakout", "low_breakdown", "support_distance", "resistance_distance",
#     "trend_direction", "sma_gap_pct", "ema_cross",
# ]


# def compute_technical_features(group: pd.DataFrame) -> pd.DataFrame:
#     close = group["close_price"]
#     high = group["high_price"]
#     low = group["low_price"]
#     open_ = group["open_price"]
#     volume = group["volume"]

#     for span in (9, 20, 21, 50, 100, 200):
#         group[f"ema{span}"] = close.ewm(span=span, adjust=False).mean()

#     group["sma20"] = close.rolling(20).mean()
#     group["sma50"] = close.rolling(50).mean()

#     ema12 = close.ewm(span=12, adjust=False).mean()
#     ema26 = close.ewm(span=26, adjust=False).mean()
#     group["macd"] = ema12 - ema26
#     group["macd_signal"] = group["macd"].ewm(span=9, adjust=False).mean()
#     group["macd_hist"] = group["macd"] - group["macd_signal"]

#     group["bar_return_pct"] = close.pct_change() * 100

#     delta = close.diff()
#     gain = delta.clip(lower=0).rolling(14).mean()
#     loss = (-delta.clip(upper=0)).rolling(14).mean()
#     rs = gain / loss.replace(0, 1e-9)
#     group["rsi14"] = 100 - (100 / (1 + rs))

#     prev_close = close.shift(1)
#     tr = pd.concat(
#         [(high - low), (high - prev_close).abs(), (low - prev_close).abs()], axis=1
#     ).max(axis=1)
#     group["atr14"] = tr.rolling(14).mean()
#     group["atr_pct"] = (group["atr14"] / close.replace(0, 1e-9)) * 100

#     up_move = high.diff()
#     down_move = -low.diff()
#     plus_dm = np.where((up_move > down_move) & (up_move > 0), up_move, 0.0)
#     minus_dm = np.where((down_move > up_move) & (down_move > 0), down_move, 0.0)
#     tr14_sum = tr.rolling(14).sum().replace(0, 1e-9)
#     plus_di = 100 * pd.Series(plus_dm, index=group.index).rolling(14).sum() / tr14_sum
#     minus_di = 100 * pd.Series(minus_dm, index=group.index).rolling(14).sum() / tr14_sum
#     dx = ((plus_di - minus_di).abs() / (plus_di + minus_di).replace(0, 1e-9)) * 100
#     group["plus_di"] = plus_di
#     group["minus_di"] = minus_di
#     group["adx14"] = dx.rolling(14).mean()

#     direction = np.sign(close.diff().fillna(0))
#     group["obv"] = (direction * volume).fillna(0).cumsum()

#     typical_price = (high + low + close) / 3
#     vwap = (typical_price * volume).rolling(20).sum() / volume.rolling(20).sum().replace(0, 1e-9)
#     group["vwap"] = vwap
#     group["dist_vwap"] = ((close - vwap) / vwap.replace(0, 1e-9)) * 100

#     bb_mid = close.rolling(20).mean()
#     bb_std = close.rolling(20).std()
#     bb_upper = bb_mid + 2 * bb_std
#     bb_lower = bb_mid - 2 * bb_std
#     group["bb_width"] = (bb_upper - bb_lower) / bb_mid.replace(0, 1e-9) * 100
#     group["bb_position"] = (close - bb_lower) / (bb_upper - bb_lower).replace(0, 1e-9)

#     group["roc10"] = close.pct_change(10) * 100
#     group["momentum5"] = (close.diff(5) / close.shift(5).replace(0, 1e-9)) * 100
#     group["momentum10"] = (close.diff(10) / close.shift(10).replace(0, 1e-9)) * 100

#     tp = (high + low + close) / 3
#     tp_sma = tp.rolling(20).mean()
#     tp_mad = tp.rolling(20).apply(lambda x: np.mean(np.abs(x - np.mean(x))), raw=True)
#     group["cci20"] = (tp - tp_sma) / (0.015 * tp_mad.replace(0, 1e-9))

#     raw_money_flow = tp * volume
#     pos_flow = raw_money_flow.where(tp > tp.shift(1), 0).rolling(14).sum()
#     neg_flow = raw_money_flow.where(tp < tp.shift(1), 0).rolling(14).sum()
#     mfr = pos_flow / neg_flow.replace(0, 1e-9)
#     group["mfi14"] = 100 - 100 / (1 + mfr)

#     hh14 = high.rolling(14).max()
#     ll14 = low.rolling(14).min()
#     group["williams_r14"] = (hh14 - close) / (hh14 - ll14).replace(0, 1e-9) * -100

#     rsi_min = group["rsi14"].rolling(14).min()
#     rsi_max = group["rsi14"].rolling(14).max()
#     group["stoch_rsi"] = (group["rsi14"] - rsi_min) / (rsi_max - rsi_min).replace(0, 1e-9)

#     vol_sma20 = volume.rolling(20).mean().replace(0, 1e-9)
#     group["volume_ratio"] = volume / vol_sma20
#     group["relative_volume"] = group["volume_ratio"]
#     group["volume_spike"] = (group["volume_ratio"] > 2.0).astype(int)

#     group["range_pct"] = (close - low) / (high - low).replace(0, 1e-9) * 100
#     group["daily_range_pct"] = (high - low) / close.replace(0, 1e-9) * 100
#     group["gap_pct"] = (open_ - close.shift(1)) / close.shift(1).replace(0, 1e-9) * 100

#     group["dist_ema20"] = (close - group["ema20"]) / group["ema20"].replace(0, 1e-9) * 100
#     group["dist_ema50"] = (close - group["ema50"]) / group["ema50"].replace(0, 1e-9) * 100

#     group["trend_strength"] = ((group["ema9"] - group["ema50"]) / group["ema50"].replace(0, 1e-9)) * 100
#     group["rolling_volatility"] = group["bar_return_pct"].rolling(20).std()
#     group["rolling_mean_return"] = group["bar_return_pct"].rolling(20).mean()
#     group["rolling_std"] = close.rolling(20).std()

#     candle_range = (high - low).replace(0, 1e-9)
#     body_top = pd.concat([open_, close], axis=1).max(axis=1)
#     body_bottom = pd.concat([open_, close], axis=1).min(axis=1)
#     group["body_pct"] = (close - open_).abs() / candle_range * 100
#     group["upper_wick_pct"] = (high - body_top) / candle_range * 100
#     group["lower_wick_pct"] = (body_bottom - low) / candle_range * 100

#     sign_ret = np.sign(close.diff())
#     group["trend_3"] = sign_ret.rolling(3).sum()
#     group["trend_5"] = sign_ret.rolling(5).sum()
#     group["trend_10"] = sign_ret.rolling(10).sum()

#     roll_high20 = high.rolling(20).max()
#     roll_low20 = low.rolling(20).min()
#     group["high_breakout"] = (close > roll_high20.shift(1)).astype(int)
#     group["low_breakdown"] = (close < roll_low20.shift(1)).astype(int)
#     group["support_distance"] = (close - roll_low20) / close.replace(0, 1e-9) * 100
#     group["resistance_distance"] = (roll_high20 - close) / close.replace(0, 1e-9) * 100

#     group["trend_direction"] = np.sign(group["ema9"] - group["ema21"])
#     group["sma_gap_pct"] = ((group["sma20"] - group["sma50"]) / group["sma50"].replace(0, 1e-9)) * 100
#     group["ema_cross"] = ((group["ema9"] - group["ema21"]) / group["ema21"].replace(0, 1e-9)) * 100

#     group.replace([np.inf, -np.inf], np.nan, inplace=True)
#     return group


# def build_training_dataset(df: pd.DataFrame, date_col: str) -> pd.DataFrame:
#     all_rows = []
#     for token, group in df.groupby("token"):
#         group = group.sort_values(date_col).reset_index(drop=True)
#         group = compute_technical_features(group)

#         group["next_close"] = group["close_price"].shift(-1)
#         group["label_up"] = (group["next_close"] > group["close_price"]).astype(int)
#         group["next_return_pct"] = (
#             (group["next_close"] - group["close_price"]) / group["close_price"].replace(0, 1e-9)
#         ) * 100
#         all_rows.append(group)

#     combined = pd.concat(all_rows, ignore_index=True)
#     combined = combined.replace([np.inf, -np.inf], np.nan)
#     combined = combined.dropna(subset=FEATURE_COLUMNS + ["next_close", "next_return_pct"])
#     return combined


# def build_latest_snapshot(df: pd.DataFrame, date_col: str) -> pd.DataFrame:
#     latest_rows = []
#     for token, group in df.groupby("token"):
#         group = group.sort_values(date_col).reset_index(drop=True)
#         group = compute_technical_features(group)
#         last_row = group.dropna(subset=FEATURE_COLUMNS).tail(1)
#         if not last_row.empty:
#             latest_rows.append(last_row)
#     if not latest_rows:
#         return pd.DataFrame()
#     return pd.concat(latest_rows, ignore_index=True)


# def _cast_numeric(df: pd.DataFrame) -> pd.DataFrame:
#     for col in ("open_price", "high_price", "low_price", "close_price", "volume"):
#         if col in df.columns:
#             df[col] = pd.to_numeric(df[col], errors="coerce").astype(float)
#     return df


# def load_candles():
#     query = text("""
#         SELECT token, trading_symbol, candle_date, open_price, high_price,
#                low_price, close_price, volume
#         FROM historical_candle
#         ORDER BY token, candle_date
#     """)
#     with engine.connect() as conn:
#         result = conn.execute(query)
#         rows = result.fetchall()
#         columns = result.keys()
#     return _cast_numeric(pd.DataFrame(rows, columns=columns))


# def load_intraday_candles():
#     query = text("""
#         SELECT token, trading_symbol, candle_timestamp, open_price, high_price,
#                low_price, close_price, volume
#         FROM intraday_candle
#         ORDER BY token, candle_timestamp
#     """)
#     with engine.connect() as conn:
#         result = conn.execute(query)
#         rows = result.fetchall()
#         columns = result.keys()
#     return _cast_numeric(pd.DataFrame(rows, columns=columns))


# RF_PARAM_DIST = {
#     "model__n_estimators": [100, 150, 200, 300],
#     "model__max_depth": [4, 6, 8, 10, None],
#     "model__min_samples_leaf": [2, 5, 10, 20],
# }
# GB_PARAM_DIST = {
#     "model__n_estimators": [100, 150, 200],
#     "model__max_depth": [2, 3, 4],
#     "model__learning_rate": [0.03, 0.05, 0.08, 0.1],
#     "model__subsample": [0.7, 0.85, 1.0],
# }
# ET_PARAM_DIST = {
#     "model__n_estimators": [100, 150, 200, 300],
#     "model__max_depth": [4, 6, 8, 10, None],
#     "model__min_samples_leaf": [2, 5, 10, 20],
# }


# def build_pipeline(estimator):
#     return Pipeline([("scaler", RobustScaler()), ("model", estimator)])


# def maybe_tune(pipeline, param_dist, X, y, tscv, scoring, n_iter=5):
#     try:
#         search = RandomizedSearchCV(
#             pipeline, param_distributions=param_dist, n_iter=n_iter,
#             cv=tscv, scoring=scoring, random_state=42, n_jobs=-1, error_score="raise",
#         )
#         search.fit(X, y)
#         return search.best_estimator_
#     except Exception:
#         pipeline.fit(X, y)
#         return pipeline


# def classification_metrics(y_true, y_pred, y_prob):
#     metrics = {
#         "accuracy": float(accuracy_score(y_true, y_pred)),
#         "precision": float(precision_score(y_true, y_pred, zero_division=0)),
#         "recall": float(recall_score(y_true, y_pred, zero_division=0)),
#         "f1": float(f1_score(y_true, y_pred, zero_division=0)),
#     }
#     try:
#         metrics["rocAuc"] = float(roc_auc_score(y_true, y_prob))
#     except Exception:
#         metrics["rocAuc"] = None
#     return metrics


# def regression_metrics(y_true, y_pred):
#     y_true = np.asarray(y_true, dtype=float)
#     y_pred = np.asarray(y_pred, dtype=float)
#     mae = float(mean_absolute_error(y_true, y_pred))
#     rmse = float(np.sqrt(mean_squared_error(y_true, y_pred)))
#     denom = np.where(np.abs(y_true) < 1e-6, 1e-6, np.abs(y_true))
#     mape = float(np.mean(np.abs((y_true - y_pred) / denom)) * 100)
#     r2 = float(r2_score(y_true, y_pred)) if len(y_true) > 1 else 0.0
#     return {"mae": mae, "rmse": rmse, "mape": mape, "r2": r2}


# def _avg_metrics(metric_dicts):
#     if not metric_dicts:
#         return {}
#     keys = metric_dicts[0].keys()
#     out = {}
#     for k in keys:
#         vals = [m[k] for m in metric_dicts if m.get(k) is not None]
#         out[k] = float(np.mean(vals)) if vals else None
#     return out


# def train_ensemble(X: pd.DataFrame, y_dir: pd.Series, y_ret: pd.Series):
#     n_samples = len(X)
#     n_splits = int(np.clip(n_samples // 50, 2, 5))
#     tscv = TimeSeriesSplit(n_splits=n_splits)
#     enable_search = 200 <= n_samples <= 6000

#     classifier_specs = {
#         "rf": (RandomForestClassifier(n_estimators=200, max_depth=8, min_samples_leaf=5, random_state=42, n_jobs=-1), RF_PARAM_DIST),
#         "gb": (GradientBoostingClassifier(n_estimators=150, max_depth=3, learning_rate=0.05, random_state=42), GB_PARAM_DIST),
#         "et": (ExtraTreesClassifier(n_estimators=200, max_depth=8, min_samples_leaf=5, random_state=42, n_jobs=-1), ET_PARAM_DIST),
#     }
#     regressor_specs = {
#         "rf": (RandomForestRegressor(n_estimators=200, max_depth=8, min_samples_leaf=5, random_state=42, n_jobs=-1), RF_PARAM_DIST),
#         "gb": (GradientBoostingRegressor(n_estimators=150, max_depth=3, learning_rate=0.05, random_state=42), GB_PARAM_DIST),
#         "et": (ExtraTreesRegressor(n_estimators=200, max_depth=8, min_samples_leaf=5, random_state=42, n_jobs=-1), ET_PARAM_DIST),
#     }

#     classifiers, regressors, importances = {}, {}, {}

#     for name, (est, pdist) in classifier_specs.items():
#         pipe = build_pipeline(est)
#         pipe = maybe_tune(pipe, pdist, X, y_dir, tscv, "roc_auc") if enable_search else pipe.fit(X, y_dir) or pipe
#         model_step = pipe.named_steps["model"]
#         if hasattr(model_step, "feature_importances_"):
#             importances[name] = model_step.feature_importances_
#         try:
#             calibrated = CalibratedClassifierCV(clone(pipe), method="sigmoid", cv=tscv)
#             calibrated.fit(X, y_dir)
#             classifiers[name] = calibrated
#         except Exception:
#             classifiers[name] = pipe

#     for name, (est, pdist) in regressor_specs.items():
#         pipe = build_pipeline(est)
#         pipe = maybe_tune(pipe, pdist, X, y_ret, tscv, "neg_mean_absolute_error") if enable_search else pipe.fit(X, y_ret) or pipe
#         regressors[name] = pipe

#     agg_importance = {}
#     if importances:
#         stacked = np.mean(list(importances.values()), axis=0)
#         agg_importance = dict(zip(X.columns, stacked.tolist()))

#     clf_metrics_list, reg_metrics_list = [], []
#     for train_idx, test_idx in tscv.split(X):
#         X_tr, X_te = X.iloc[train_idx], X.iloc[test_idx]
#         y_dir_tr, y_dir_te = y_dir.iloc[train_idx], y_dir.iloc[test_idx]
#         y_ret_tr, y_ret_te = y_ret.iloc[train_idx], y_ret.iloc[test_idx]

#         if y_dir_tr.nunique() < 2 or len(X_te) == 0:
#             continue

#         fold_probs, fold_preds_ret = [], []
#         for _, (est, _) in classifier_specs.items():
#             try:
#                 p = build_pipeline(clone(est))
#                 p.fit(X_tr, y_dir_tr)
#                 fold_probs.append(p.predict_proba(X_te)[:, 1])
#             except Exception:
#                 continue
#         for _, (est, _) in regressor_specs.items():
#             try:
#                 p = build_pipeline(clone(est))
#                 p.fit(X_tr, y_ret_tr)
#                 fold_preds_ret.append(p.predict(X_te))
#             except Exception:
#                 continue

#         if fold_probs:
#             avg_prob = np.mean(fold_probs, axis=0)
#             avg_pred_label = (avg_prob >= 0.5).astype(int)
#             clf_metrics_list.append(classification_metrics(y_dir_te.values, avg_pred_label, avg_prob))
#         if fold_preds_ret:
#             avg_ret = np.mean(fold_preds_ret, axis=0)
#             reg_metrics_list.append(regression_metrics(y_ret_te.values, avg_ret))

#     return {
#         "classifiers": classifiers,
#         "regressors": regressors,
#         "featureImportance": agg_importance,
#         "classificationMetrics": _avg_metrics(clf_metrics_list),
#         "regressionMetrics": _avg_metrics(reg_metrics_list),
#         "nSplits": n_splits,
#         "hyperparameterSearch": enable_search,
#     }


# def execute_auto_train(is_intraday=False):
#     """Internal helper to automatically trigger model training when files are missing."""
#     try:
#         if is_intraday:
#             df = load_intraday_candles()
#             date_col = "candle_timestamp"
#             path = MODEL_PATH_INTRADAY
#             min_rows = MIN_INTRADAY_TRAIN_ROWS
#         else:
#             df = load_candles()
#             date_col = "candle_date"
#             path = MODEL_PATH
#             min_rows = MIN_TRAIN_ROWS

#         if df.empty:
#             return None, "No candle data found in database for auto-training."

#         featured = build_training_dataset(df, date_col=date_col)
#         if len(featured) < min_rows:
#             return None, f"Not enough usable rows for training ({len(featured)}/{min_rows})."

#         X = featured[FEATURE_COLUMNS]
#         y_direction = featured["label_up"]
#         y_return = featured["next_return_pct"]

#         result = train_ensemble(X, y_direction, y_return)

#         bundle = {
#             "classifiers": result["classifiers"],
#             "regressors": result["regressors"],
#             "feature_columns": FEATURE_COLUMNS,
#             "feature_importance": result["featureImportance"],
#             "metrics": {
#                 "classification": result["classificationMetrics"],
#                 "regression": result["regressionMetrics"],
#             },
#             "trained_at": datetime.now().isoformat(),
#             "train_rows": len(featured),
#             "symbols": sorted(featured["trading_symbol"].unique().tolist()),
#         }
#         with open(path, "wb") as f:
#             pickle.dump(bundle, f)

#         return bundle, None
#     except Exception as e:
#         return None, f"Auto-train failed: {str(e)}"


# def load_model_bundle(path):
#     # FALLBACK & AUTO-TRAIN LOGIC
#     target_path = path
#     if not os.path.exists(target_path):
#         is_intraday = (target_path == MODEL_PATH_INTRADAY)
#         # Attempt auto-training on missing model file
#         bundle, err = execute_auto_train(is_intraday=is_intraday)
#         if bundle:
#             return bundle, None
        
#         # Secondary fallback to the other model if auto-train fails
#         fallback_path = MODEL_PATH_INTRADAY if target_path == MODEL_PATH else MODEL_PATH
#         if os.path.exists(fallback_path):
#             target_path = fallback_path
#         else:
#             return None, err or "Model not trained yet."

#     try:
#         with open(target_path, "rb") as f:
#             bundle = pickle.load(f)
#         if not isinstance(bundle, dict) or "classifiers" not in bundle or "regressors" not in bundle:
#             # Re-train if file corrupted
#             is_intraday = (path == MODEL_PATH_INTRADAY)
#             return execute_auto_train(is_intraday=is_intraday)
#         return bundle, None
#     except Exception as e:
#         return None, f"Error loading model: {str(e)}"


# def ensemble_predict(bundle, X: pd.DataFrame):
#     probs = []
#     for name, clf in bundle["classifiers"].items():
#         try:
#             probs.append(clf.predict_proba(X)[:, 1])
#         except Exception:
#             pass
#     if not probs:
#         raise RuntimeError("No classifiers available for prediction.")
#     probs = np.array(probs)
#     prob_up = probs.mean(axis=0)
#     prob_std = probs.std(axis=0)

#     preds = []
#     for name, reg in bundle["regressors"].items():
#         try:
#             preds.append(reg.predict(X))
#         except Exception:
#             pass
#     if not preds:
#         raise RuntimeError("No regressors available for prediction.")
#     preds = np.array(preds)
#     pred_return = preds.mean(axis=0)
#     pred_std = preds.std(axis=0)

#     return prob_up, prob_std, pred_return, pred_std


# def compute_confidence(prob_up, prob_std, pred_return, pred_std, historical_mae):
#     prob_dist = abs(prob_up - 0.5) * 2.0
#     agreement = 1.0 - min(prob_std * 3.0, 1.0)
#     denom = max(abs(pred_return), 0.2)
#     reg_consistency = 1.0 - min((pred_std / denom) * 0.5, 1.0)

#     score = (0.40 * prob_dist + 0.35 * agreement + 0.25 * reg_consistency)
#     return float(np.clip(score * 100, 15.0, 98.0))


# def compute_prediction_range(current_price, predicted_price, atr_pct, rolling_vol_pct,
#                               pred_std_pct, confidence, is_intraday, ci_level=90):
#     z_map = {80: 1.28155, 90: 1.645, 95: 1.95996}
#     z = z_map.get(ci_level, 1.645)

#     candidates = [v for v in (atr_pct, rolling_vol_pct, pred_std_pct) if v is not None and not np.isnan(v)]
#     vol_estimate_pct = max(candidates + [0.05])

#     uncertainty_multiplier = 1.0 + (1.0 - confidence / 100.0) * 0.5
#     std_dev_price = current_price * (vol_estimate_pct / 100.0) * uncertainty_multiplier
#     margin = z * std_dev_price

#     max_cap_pct = 0.02 if is_intraday else 0.08
#     margin = min(margin, current_price * max_cap_pct)
#     margin = max(margin, current_price * 0.0008)

#     center = (current_price + predicted_price) / 2.0
#     low = min(current_price, center) - margin
#     high = max(current_price, center) + margin
#     return round(low, 2), round(high, 2), round(margin, 2)


# def apply_adaptive_correction(symbol, current_price, raw_predicted_return_pct, error_log_store, damping=0.25):
#     log = error_log_store[symbol]
#     if log:
#         last = log[-1]
#         if "predicted_return_pct" in last and "base_price" in last and last["base_price"] > 0:
#             actual_return_pct = (current_price - last["base_price"]) / last["base_price"] * 100
#             last["actual_return_pct"] = actual_return_pct
#             last["error"] = actual_return_pct - last["predicted_return_pct"]

#     errors = [e["error"] for e in log if "error" in e]
#     bias = float(np.mean(errors)) if errors else 0.0
#     corrected = raw_predicted_return_pct + bias * damping
#     mae = float(np.mean([abs(e) for e in errors])) if errors else None

#     log.append({"base_price": current_price, "predicted_return_pct": corrected})
#     return corrected, bias, mae


# def compute_signal(prob_up, trend_direction, momentum_component, rsi14, news_component=0.0, news_weight=0.0):
#     prob_component = (prob_up - 0.5) * 2
#     trend_component = float(np.clip(trend_direction, -1, 1))
#     rsi_component = float(np.clip((rsi14 - 50) / 50, -1, 1)) if not np.isnan(rsi14) else 0.0
#     momentum_component = float(np.clip(momentum_component, -1, 1))

#     remaining = 1.0 - news_weight
#     w_prob, w_trend, w_mom, w_rsi = 0.45 * remaining, 0.25 * remaining, 0.20 * remaining, 0.10 * remaining

#     score = (w_prob * prob_component + w_trend * trend_component +
#              w_mom * momentum_component + w_rsi * rsi_component + news_weight * news_component)

#     if score >= 0.6:
#         signal = "Strong Buy"
#     elif score >= 0.3:
#         signal = "Buy"
#     elif score >= 0.1:
#         signal = "Weak Buy"
#     elif score > -0.1:
#         signal = "Hold"
#     elif score > -0.3:
#         signal = "Weak Sell"
#     elif score > -0.6:
#         signal = "Sell"
#     else:
#         signal = "Strong Sell"

#     return {
#         "signal": signal,
#         "mlSignal": signal,
#         "intradaySignal": signal,
#         "signalStrength": round(abs(score) * 100, 2),
#         "buyStrength": round(max(score, 0) * 100, 2),
#         "sellStrength": round(max(-score, 0) * 100, 2),
#     }


# def risk_level_from_volatility(vol_pct, is_intraday):
#     low_thresh, high_thresh = (0.15, 0.4) if is_intraday else (1.0, 3.0)
#     if vol_pct is None or np.isnan(vol_pct):
#         return "Unknown"
#     if vol_pct < low_thresh:
#         return "Low"
#     if vol_pct < high_thresh:
#         return "Medium"
#     return "High"


# def prediction_quality_from_confidence(confidence):
#     if confidence >= 70:
#         return "High"
#     if confidence >= 40:
#         return "Medium"
#     return "Low"


# def select_live_price(live_prices: dict, trading_symbol: str):
#     if not isinstance(live_prices, dict):
#         return None
#     clean_sym = trading_symbol.replace("-EQ", "").strip()
#     return (
#         live_prices.get(trading_symbol)
#         or live_prices.get(clean_sym)
#         or live_prices.get(f"{clean_sym}-EQ")
#         or live_prices.get(trading_symbol.lower())
#         or live_prices.get(clean_sym.lower())
#     )


# @app.route("/train", methods=["POST"])
# def train():
#     df = load_candles()
#     if df.empty:
#         return jsonify({"error": "No historical candle data found."}), 400

#     coverage = (
#         df.groupby("trading_symbol")["candle_date"]
#         .agg(firstDate="min", lastDate="max", totalDays="count")
#         .reset_index()
#     )
#     coverage_list = coverage.to_dict(orient="records")

#     featured = build_training_dataset(df, date_col="candle_date")
#     if len(featured) < MIN_TRAIN_ROWS:
#         return jsonify({
#             "error": f"Only {len(featured)} usable rows after feature engineering (need {MIN_TRAIN_ROWS}+).",
#             "dataCoverage": coverage_list,
#         }), 400

#     X = featured[FEATURE_COLUMNS]
#     y_direction = featured["label_up"]
#     y_return = featured["next_return_pct"]

#     result = train_ensemble(X, y_direction, y_return)

#     bundle = {
#         "classifiers": result["classifiers"],
#         "regressors": result["regressors"],
#         "feature_columns": FEATURE_COLUMNS,
#         "feature_importance": result["featureImportance"],
#         "metrics": {
#             "classification": result["classificationMetrics"],
#             "regression": result["regressionMetrics"],
#         },
#         "trained_at": datetime.now().isoformat(),
#         "train_rows": len(featured),
#         "symbols": sorted(featured["trading_symbol"].unique().tolist()),
#     }
#     with open(MODEL_PATH, "wb") as f:
#         pickle.dump(bundle, f)

#     top_features = sorted(result["featureImportance"].items(), key=lambda kv: kv[1], reverse=True)[:20]

#     return jsonify({
#         "message": f"Ensemble model trained on {len(featured)} rows.",
#         "trainAccuracy": round(result["classificationMetrics"].get("accuracy") or 0.0, 4),
#         "trainedAt": bundle["trained_at"],
#         "dataCoverage": coverage_list,
#         "modelsUsed": ["RandomForest", "GradientBoosting", "ExtraTrees"],
#         "featureCount": len(FEATURE_COLUMNS),
#         "hyperparameterSearch": result["hyperparameterSearch"],
#         "cvSplits": result["nSplits"],
#         "metrics": bundle["metrics"],
#         "topFeatures": [{"feature": k, "importance": round(v, 5)} for k, v in top_features],
#     })


# @app.route("/predict", methods=["GET", "POST"])
# def predict():
#     bundle, err = load_model_bundle(MODEL_PATH)
#     if err:
#         return jsonify({"error": err}), 400

#     trade_type = request.args.get("trade_type", "delivery").lower()
#     is_intraday = trade_type == "intraday"

#     live_prices = {}
#     if request.method == "POST":
#         body = request.get_json(silent=True) or {}
#         if "livePrices" in body and isinstance(body["livePrices"], dict):
#             live_prices = body["livePrices"]
#         elif "live_prices" in body and isinstance(body["live_prices"], dict):
#             live_prices = body["live_prices"]
#         elif isinstance(body, dict):
#             live_prices = body

#     df = load_candles()
#     if df.empty:
#         df = load_intraday_candles()
#         date_col = "candle_timestamp"
#     else:
#         date_col = "candle_date"

#     if df.empty:
#         return jsonify({"error": "No candle data available in database."}), 400

#     latest_df = build_latest_snapshot(df, date_col=date_col)
#     if latest_df.empty:
#         return jsonify({"error": "Not enough data to predict."}), 400

#     X = latest_df[FEATURE_COLUMNS]
#     prob_up_arr, prob_std_arr, pred_return_arr, pred_std_arr = ensemble_predict(bundle, X)

#     results = []
#     for i, row in latest_df.reset_index(drop=True).iterrows():
#         trading_symbol = str(row["trading_symbol"]).strip()
#         historical_close = float(row["close_price"])
#         live_price = select_live_price(live_prices, trading_symbol)
#         current_price = float(live_price) if live_price is not None and float(live_price) > 0 else historical_close

#         prob_up = float(prob_up_arr[i])
#         prob_std = float(prob_std_arr[i])
#         raw_predicted_return_pct = float(pred_return_arr[i])
#         pred_std_pct = float(pred_std_arr[i])

#         symbol_key = trading_symbol.replace("-EQ", "").strip()
#         corrected_return_pct, bias, historical_mae = apply_adaptive_correction(
#             symbol_key, current_price, raw_predicted_return_pct, DELIVERY_ERROR_LOG
#         )

#         predicted_price = current_price * (1 + corrected_return_pct / 100)
#         confidence = compute_confidence(prob_up, prob_std, corrected_return_pct, pred_std_pct, historical_mae)

#         atr_pct = float(row.get("atr_pct", np.nan))
#         rolling_vol_pct = float(row.get("rolling_volatility", np.nan))
#         range_low, range_high, expected_error = compute_prediction_range(
#             current_price, predicted_price, atr_pct, rolling_vol_pct, pred_std_pct, confidence, is_intraday
#         )

#         rsi14 = float(row.get("rsi14", np.nan))
#         trend_direction = float(row.get("trend_direction", 0.0))
#         momentum_component = float(np.clip(row.get("momentum5", 0.0) / max(rolling_vol_pct if not np.isnan(rolling_vol_pct) else 0.3, 0.3), -1, 1))
#         signal_info = compute_signal(prob_up, trend_direction, momentum_component, rsi14)

#         results.append({
#             "token": row["token"],
#             "tradingSymbol": trading_symbol,
#             "currentPrice": round(current_price, 2),
#             "probabilityUp": round(prob_up * 100, 2),
#             "confidence": round(confidence, 2),
#             "predictedReturnPct": round(corrected_return_pct, 2),
#             "predictedPrice": round(predicted_price, 2),
#             "mlRangeLow": range_low,
#             "mlRangeHigh": range_high,
#             "probabilityDown": round((1 - prob_up) * 100, 2),
#             "expectedError": expected_error,
#             "riskLevel": risk_level_from_volatility(rolling_vol_pct, is_intraday),
#             "trend": "Up" if trend_direction > 0 else ("Down" if trend_direction < 0 else "Flat"),
#             "momentum": round(float(row.get("momentum5", 0.0)), 3),
#             "volatility": round(rolling_vol_pct, 3) if not np.isnan(rolling_vol_pct) else None,
#             "modelAgreement": round((1 - min(prob_std * 3.0, 1.0)) * 100, 2),
#             "predictionQuality": prediction_quality_from_confidence(confidence),
#             **signal_info,
#         })

#     return jsonify(results)


# def fetch_google_news_rss(company_name, trading_symbol):
#     clean_sym = re.sub(r"-EQ$", "", trading_symbol).strip()
#     clean_company = re.sub(r" Limited| Ltd| India", "", company_name, flags=re.I).strip()

#     query = f"{clean_company} OR {clean_sym} share price news"
#     encoded_query = urllib.parse.quote(query)
#     url = f"https://news.google.com/rss/search?q={encoded_query}&hl=en-IN&gl=IN&ceid=IN:en"

#     headers = {
#         "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"
#     }

#     try:
#         resp = requests.get(url, headers=headers, timeout=8)
#         if resp.status_code != 200:
#             return []

#         root = ET.fromstring(resp.text)
#         articles = []
#         for item in root.findall(".//item")[:10]:
#             title = item.find("title").text if item.find("title") is not None else ""
#             link = item.find("link").text if item.find("link") is not None else ""
#             pub_date = item.find("pubDate").text if item.find("pubDate") is not None else ""
#             if title:
#                 articles.append({
#                     "title": title,
#                     "source": {"name": "Google News"},
#                     "url": link,
#                     "publishedAt": pub_date,
#                 })
#         return articles
#     except Exception:
#         return []


# def fetch_news_for_stock(company_name, trading_symbol):
#     if NEWS_API_KEY:
#         try:
#             clean_sym = re.sub(r"-EQ$", "", trading_symbol).strip()
#             url = "https://newsapi.org/v2/everything"
#             params = {
#                 "q": f"{company_name} OR {clean_sym}",
#                 "language": "en",
#                 "sortBy": "publishedAt",
#                 "pageSize": 10,
#                 "apiKey": NEWS_API_KEY,
#             }
#             res = requests.get(url, params=params, timeout=5)
#             if res.status_code == 200:
#                 data = res.json()
#                 if data.get("status") == "ok" and data.get("articles"):
#                     return data.get("articles")
#         except Exception:
#             pass

#     return fetch_google_news_rss(company_name, trading_symbol)


# def score_sentiment(text_in):
#     if not text_in:
#         return 0.0

#     vader_score = analyzer.polarity_scores(text_in)["compound"]
#     pos_words = {"profit", "growth", "bullish", "rally", "surge", "gain", "up", "higher", "buy", "record", "jump", "soar", "rise", "target"}
#     neg_words = {"loss", "fall", "bearish", "drop", "decline", "down", "lower", "sell", "slump", "plunge", "crash", "risk", "penalty"}

#     words = set(text_in.lower().split())
#     kw_score = sum(1 for w in words if w in pos_words) - sum(1 for w in words if w in neg_words)

#     if kw_score != 0:
#         return (vader_score + (kw_score * 0.4)) / 2.0
#     return vader_score


# def compute_news_weight(avg_score, headline_count):
#     if headline_count == 0:
#         return 0.0
#     magnitude = min(abs(avg_score), 1.0)
#     base = 0.10 + magnitude * 0.35
#     if headline_count < 3:
#         base *= 0.6
#     return round(min(base, 0.45), 3)


# @app.route("/predict-with-news/<path:trading_symbol>/<path:company_name>", methods=["GET"])
# @app.route("/predict-with-news/<path:trading_symbol>", methods=["GET"])
# def predict_with_news(trading_symbol, company_name=None):
#     trading_symbol = urllib.parse.unquote(trading_symbol).strip()
#     company_name = urllib.parse.unquote(company_name).strip() if company_name else trading_symbol
#     trade_type = request.args.get("trade_type", "delivery").lower()
#     is_intraday = trade_type == "intraday"
#     live_cmp = request.args.get("cmp", type=float)

#     bundle, err = load_model_bundle(MODEL_PATH)
#     if err:
#         return jsonify({"error": err}), 400

#     df = load_candles()
#     date_col = "candle_date"
#     if df.empty:
#         df = load_intraday_candles()
#         date_col = "candle_timestamp"

#     if df.empty:
#         return jsonify({"error": "No candle data available in database."}), 400

#     clean_sym = trading_symbol.replace("-EQ", "").strip().upper()
#     stock_df = df[df["trading_symbol"].str.upper().str.replace("-EQ", "") == clean_sym]

#     if stock_df.empty:
#         return jsonify({"error": f"No historical data found for symbol '{trading_symbol}'"}), 400

#     group = stock_df.sort_values(date_col).reset_index(drop=True)
#     group = compute_technical_features(group)
#     last_row = group.dropna(subset=FEATURE_COLUMNS).tail(1)
#     if last_row.empty:
#         return jsonify({"error": f"Not enough indicator data for {trading_symbol}"}), 400

#     X = last_row[FEATURE_COLUMNS]
#     prob_up_arr, prob_std_arr, pred_return_arr, pred_std_arr = ensemble_predict(bundle, X)
#     technical_prob_up = float(prob_up_arr[0]) * 100
#     prob_std = float(prob_std_arr[0])
#     raw_predicted_return_pct = float(pred_return_arr[0])
#     pred_std_pct = float(pred_std_arr[0])

#     historical_close = float(last_row["close_price"].values[0])
#     current_price = live_cmp if live_cmp is not None and live_cmp > 0 else historical_close

#     symbol_key = trading_symbol.replace("-EQ", "").strip()
#     corrected_return_pct, bias, historical_mae = apply_adaptive_correction(
#         symbol_key, current_price, raw_predicted_return_pct, NEWS_ERROR_LOG
#     )
#     predicted_price = current_price * (1 + corrected_return_pct / 100)
#     confidence = compute_confidence(technical_prob_up / 100.0, prob_std, corrected_return_pct, pred_std_pct, historical_mae)

#     atr_pct = float(last_row.get("atr_pct", pd.Series([np.nan])).values[0])
#     rolling_vol_pct = float(last_row.get("rolling_volatility", pd.Series([np.nan])).values[0])
#     ml_range_low, ml_range_high, expected_error = compute_prediction_range(
#         current_price, predicted_price, atr_pct, rolling_vol_pct, pred_std_pct, confidence, is_intraday
#     )

#     articles = fetch_news_for_stock(company_name, trading_symbol)
#     headlines_data, scores = [], []
#     for article in articles:
#         title = article.get("title", "")
#         if not title:
#             continue
#         score = score_sentiment(title)
#         scores.append(score)
#         label = "Bullish" if score >= 0.1 else ("Bearish" if score <= -0.1 else "Neutral")
#         headlines_data.append({
#             "headline": title,
#             "source": article.get("source", {}).get("name", "Google News"),
#             "url": article.get("url", ""),
#             "sentimentScore": round(score, 4),
#             "sentimentLabel": label,
#         })

#     total_score = sum(scores)
#     avg_score = total_score / len(scores) if scores else 0.0
#     news_prob_up = (avg_score + 1) / 2 * 100

#     news_weight = compute_news_weight(avg_score, len(headlines_data))
#     combined_prob_up = (technical_prob_up * (1 - news_weight)) + (news_prob_up * news_weight)

#     rsi14 = float(last_row.get("rsi14", pd.Series([np.nan])).values[0])
#     trend_direction = float(last_row.get("trend_direction", pd.Series([0.0])).values[0])
#     mom_val = last_row.get("momentum5", pd.Series([0.0])).values[0]
#     vol_denom = max(rolling_vol_pct if not np.isnan(rolling_vol_pct) else 0.3, 0.3)
#     momentum_component = float(np.clip(mom_val / vol_denom, -1, 1))

#     signal_info = compute_signal(
#         technical_prob_up / 100.0, trend_direction, momentum_component, rsi14,
#         news_component=float(np.clip(avg_score, -1, 1)), news_weight=news_weight,
#     )

#     return jsonify({
#         "tradingSymbol": trading_symbol,
#         "technicalProbabilityUp": round(technical_prob_up, 2),
#         "mlProbabilityUp": round(technical_prob_up, 2),
#         "mlConfidence": round(confidence, 2),
#         "mlPredictedPrice": round(predicted_price, 2),
#         "mlPredictedReturnPct": round(corrected_return_pct, 2),
#         "mlRangeLow": ml_range_low,
#         "mlRangeHigh": ml_range_high,
#         "newsSentimentScore": round(total_score, 2),
#         "newsSentimentLabel": "Bullish" if total_score > 0.5 else ("Bearish" if total_score < -0.5 else "Neutral"),
#         "combinedProbabilityUp": round(combined_prob_up, 2),
#         "headlineCount": len(headlines_data),
#         "headlines": headlines_data,
#         "newsWeight": news_weight,
#         "expectedError": expected_error,
#         "riskLevel": risk_level_from_volatility(rolling_vol_pct, is_intraday),
#         "trend": "Up" if trend_direction > 0 else ("Down" if trend_direction < 0 else "Flat"),
#         "momentum": round(float(mom_val), 3),
#         "volatility": round(rolling_vol_pct, 3) if not np.isnan(rolling_vol_pct) else None,
#         "modelAgreement": round((1 - min(prob_std * 3.0, 1.0)) * 100, 2),
#         "predictionQuality": prediction_quality_from_confidence(confidence),
#         **signal_info,
#     })


# @app.route("/train-intraday", methods=["POST"])
# def train_intraday():
#     df = load_intraday_candles()
#     if df.empty:
#         return jsonify({"error": "No intraday candle data found."}), 400

#     featured = build_training_dataset(df, date_col="candle_timestamp")
#     if len(featured) < MIN_INTRADAY_TRAIN_ROWS:
#         return jsonify({"error": f"Only {len(featured)} usable intraday rows — need {MIN_INTRADAY_TRAIN_ROWS}+."}), 400

#     X = featured[FEATURE_COLUMNS]
#     y_direction = featured["label_up"]
#     y_return = featured["next_return_pct"]

#     result = train_ensemble(X, y_direction, y_return)

#     bundle = {
#         "classifiers": result["classifiers"],
#         "regressors": result["regressors"],
#         "feature_columns": FEATURE_COLUMNS,
#         "feature_importance": result["featureImportance"],
#         "metrics": {
#             "classification": result["classificationMetrics"],
#             "regression": result["regressionMetrics"],
#         },
#         "trained_at": datetime.now().isoformat(),
#         "train_rows": len(featured),
#         "symbols": sorted(featured["trading_symbol"].unique().tolist()),
#     }
#     with open(MODEL_PATH_INTRADAY, "wb") as f:
#         pickle.dump(bundle, f)

#     top_features = sorted(result["featureImportance"].items(), key=lambda kv: kv[1], reverse=True)[:20]

#     return jsonify({
#         "message": f"Intraday ensemble model trained on {len(featured)} 5-min bars.",
#         "trainAccuracy": round(result["classificationMetrics"].get("accuracy") or 0.0, 4),
#         "trainedAt": bundle["trained_at"],
#         "modelsUsed": ["RandomForest", "GradientBoosting", "ExtraTrees"],
#         "featureCount": len(FEATURE_COLUMNS),
#         "hyperparameterSearch": result["hyperparameterSearch"],
#         "cvSplits": result["nSplits"],
#         "metrics": bundle["metrics"],
#         "topFeatures": [{"feature": k, "importance": round(v, 5)} for k, v in top_features],
#     })


# @app.route("/predict-intraday", methods=["GET", "POST"])
# def predict_intraday():
#     bundle, err = load_model_bundle(MODEL_PATH_INTRADAY)
#     if err:
#         return jsonify({"error": err}), 400

#     live_prices = {}
#     if request.method == "POST":
#         body = request.get_json(silent=True) or {}
#         if "livePrices" in body and isinstance(body["livePrices"], dict):
#             live_prices = body["livePrices"]
#         elif "live_prices" in body and isinstance(body["live_prices"], dict):
#             live_prices = body["live_prices"]
#         elif isinstance(body, dict):
#             live_prices = body

#     df = load_intraday_candles()
#     if df.empty:
#         return jsonify({"error": "No intraday candle data available in database."}), 400

#     latest_df = build_latest_snapshot(df, date_col="candle_timestamp")
#     if latest_df.empty:
#         return jsonify({"error": "Not enough intraday data to predict."}), 400

#     X = latest_df[FEATURE_COLUMNS]
#     prob_up_arr, prob_std_arr, pred_return_arr, pred_std_arr = ensemble_predict(bundle, X)

#     results = []
#     for i, row in latest_df.reset_index(drop=True).iterrows():
#         trading_symbol = str(row["trading_symbol"]).strip()
#         historical_close = float(row["close_price"])
#         live_price = select_live_price(live_prices, trading_symbol)
#         current_price = float(live_price) if live_price is not None and float(live_price) > 0 else historical_close

#         prob_up = float(prob_up_arr[i])
#         prob_std = float(prob_std_arr[i])
#         raw_predicted_return_pct = float(pred_return_arr[i])
#         pred_std_pct = float(pred_std_arr[i])

#         clean_sym = trading_symbol.replace("-EQ", "").strip()
#         corrected_return_pct, bias, historical_mae = apply_adaptive_correction(
#             clean_sym, current_price, raw_predicted_return_pct, INTRADAY_ERROR_LOG
#         )
#         predicted_price = current_price * (1 + corrected_return_pct / 100)
#         confidence = compute_confidence(prob_up, prob_std, corrected_return_pct, pred_std_pct, historical_mae)

#         atr_pct = float(row.get("atr_pct", np.nan))
#         rolling_vol_pct = float(row.get("rolling_volatility", np.nan))
#         range_low, range_high, expected_error = compute_prediction_range(
#             current_price, predicted_price, atr_pct, rolling_vol_pct, pred_std_pct, confidence, is_intraday=True
#         )

#         stock_log = INTRADAY_PRED_LOG[clean_sym]
#         simulated_pnl = 0.0
#         if len(stock_log) > 0:
#             last_pred = stock_log[-1]
#             buy_at = last_pred["buy_price"]
#             simulated_pnl = round(current_price - buy_at, 2)
#             if len(INTRADAY_PNL_HISTORY[clean_sym]) == 0 or INTRADAY_PNL_HISTORY[clean_sym][-1]["timestamp"] != last_pred["timestamp"]:
#                 INTRADAY_PNL_HISTORY[clean_sym].append({
#                     "timestamp": last_pred["timestamp"],
#                     "buyPrice": buy_at,
#                     "exitPrice": current_price,
#                     "pnlPerShare": simulated_pnl,
#                 })
#         stock_log.append({
#             "timestamp": datetime.now().strftime("%H:%M:%S"),
#             "buy_price": current_price,
#             "range_low": range_low,
#             "range_high": range_high,
#         })

#         rsi14 = float(row.get("rsi14", np.nan))
#         trend_direction = float(row.get("trend_direction", 0.0))
#         momentum_component = float(np.clip(row.get("momentum5", 0.0) / max(rolling_vol_pct if not np.isnan(rolling_vol_pct) else 0.3, 0.3), -1, 1))
#         signal_info = compute_signal(prob_up, trend_direction, momentum_component, rsi14)

#         results.append({
#             "tradingSymbol": trading_symbol,
#             "currentPrice": round(current_price, 2),
#             "probabilityUp": round(prob_up * 100, 2),
#             "predictedReturnPct": round(corrected_return_pct, 3),
#             "predictedPrice": round(predicted_price, 2),
#             "rangeLow": range_low,
#             "rangeHigh": range_high,
#             "simulatedPnl": simulated_pnl,
#             "last5PnlTrades": list(INTRADAY_PNL_HISTORY[clean_sym]),
#             "confidence": round(confidence, 2),
#             "probabilityDown": round((1 - prob_up) * 100, 2),
#             "expectedError": expected_error,
#             "riskLevel": risk_level_from_volatility(rolling_vol_pct, is_intraday=True),
#             "trend": "Up" if trend_direction > 0 else ("Down" if trend_direction < 0 else "Flat"),
#             "momentum": round(float(row.get("momentum5", 0.0)), 3),
#             "volatility": round(rolling_vol_pct, 3) if not np.isnan(rolling_vol_pct) else None,
#             "modelAgreement": round((1 - min(prob_std * 3.0, 1.0)) * 100, 2),
#             "predictionQuality": prediction_quality_from_confidence(confidence),
#             **signal_info,
#         })

#     return jsonify(results)


# @app.route("/health", methods=["GET"])
# def health():
#     resp = {
#         "status": "ok",
#         "modelExists": os.path.exists(MODEL_PATH),
#         "intradayModelExists": os.path.exists(MODEL_PATH_INTRADAY),
#     }
#     for path, key in ((MODEL_PATH, "modelTrainedAt"), (MODEL_PATH_INTRADAY, "intradayModelTrainedAt")):
#         try:
#             bundle, err = load_model_bundle(path)
#             resp[key] = bundle.get("trained_at") if bundle else None
#         except Exception:
#             resp[key] = None
#     return jsonify(resp)


# @app.route("/feature-importance", methods=["GET"])
# def feature_importance():
#     trade_type = request.args.get("trade_type", "delivery").lower()
#     path = MODEL_PATH_INTRADAY if trade_type == "intraday" else MODEL_PATH
#     bundle, err = load_model_bundle(path)
#     if err:
#         return jsonify({"error": err}), 400

#     top = sorted(bundle.get("feature_importance", {}).items(), key=lambda kv: kv[1], reverse=True)[:20]
#     return jsonify({
#         "tradeType": trade_type,
#         "trainedAt": bundle.get("trained_at"),
#         "topFeatures": [{"feature": k, "importance": round(v, 5)} for k, v in top],
#     })


# @app.route("/model-metrics", methods=["GET"])
# def model_metrics():
#     trade_type = request.args.get("trade_type", "delivery").lower()
#     path = MODEL_PATH_INTRADAY if trade_type == "intraday" else MODEL_PATH
#     bundle, err = load_model_bundle(path)
#     if err:
#         return jsonify({"error": err}), 400

#     return jsonify({
#         "tradeType": trade_type,
#         "trainedAt": bundle.get("trained_at"),
#         "trainRows": bundle.get("train_rows"),
#         "symbols": bundle.get("symbols"),
#         "metrics": bundle.get("metrics"),
#     })


# if __name__ == "__main__":
#     app.run(host="0.0.0.0", port=5001)




"""
StockExa ML Microservice — Professional Prediction Engine
============================================================
Endpoints preserved:
    /train, /predict, /train-intraday, /predict-intraday,
    /predict-with-news, /health, /feature-importance, /model-metrics
"""

from datetime import datetime
import os
import pickle
import re
import urllib.parse
import xml.etree.ElementTree as ET
from collections import defaultdict, deque

from dotenv import load_dotenv
from flask import Flask, jsonify, request
import numpy as np
import pandas as pd
import requests
from sklearn.base import clone
from sklearn.calibration import CalibratedClassifierCV
from sklearn.ensemble import (
    RandomForestClassifier, RandomForestRegressor,
    GradientBoostingClassifier, GradientBoostingRegressor,
    ExtraTreesClassifier, ExtraTreesRegressor,
)
from sklearn.metrics import (
    accuracy_score, precision_score, recall_score, f1_score, roc_auc_score,
    mean_absolute_error, mean_squared_error, r2_score,
)
from sklearn.model_selection import TimeSeriesSplit, RandomizedSearchCV
from sklearn.pipeline import Pipeline
from sklearn.preprocessing import RobustScaler
from sqlalchemy import create_engine, text
from vaderSentiment.vaderSentiment import SentimentIntensityAnalyzer

load_dotenv()

app = Flask(__name__)

DB_URL = (
    f"mysql+pymysql://{os.getenv('DB_USER')}:{os.getenv('DB_PASSWORD')}"
    f"@{os.getenv('DB_HOST')}:{os.getenv('DB_PORT')}/{os.getenv('DB_NAME')}"
)
engine = create_engine(DB_URL)

MODEL_PATH = "model.pkl"
MODEL_PATH_INTRADAY = "model_intraday.pkl"
NEWS_API_KEY = os.getenv("NEWS_API_KEY")
analyzer = SentimentIntensityAnalyzer()

INTRADAY_PRED_LOG = defaultdict(lambda: deque(maxlen=20))
INTRADAY_PNL_HISTORY = defaultdict(lambda: deque(maxlen=5))

DELIVERY_ERROR_LOG = defaultdict(lambda: deque(maxlen=30))
INTRADAY_ERROR_LOG = defaultdict(lambda: deque(maxlen=30))
NEWS_ERROR_LOG = defaultdict(lambda: deque(maxlen=30))

MIN_TRAIN_ROWS = 50
MIN_INTRADAY_TRAIN_ROWS = 50

FEATURE_COLUMNS = [
    "macd", "macd_signal", "macd_hist",
    "bar_return_pct", "rsi14", "atr_pct",
    "plus_di", "minus_di", "adx14",
    "dist_vwap", "bb_width", "bb_position",
    "roc10", "momentum5", "momentum10",
    "cci20", "mfi14", "williams_r14", "stoch_rsi",
    "volume_ratio", "relative_volume", "volume_spike",
    "range_pct", "daily_range_pct", "gap_pct",
    "dist_ema20", "dist_ema50",
    "trend_strength", "rolling_volatility", "rolling_mean_return", "rolling_std",
    "body_pct", "upper_wick_pct", "lower_wick_pct",
    "trend_3", "trend_5", "trend_10",
    "high_breakout", "low_breakdown", "support_distance", "resistance_distance",
    "trend_direction", "sma_gap_pct", "ema_cross",
]


def compute_technical_features(group: pd.DataFrame) -> pd.DataFrame:
    close = group["close_price"]
    high = group["high_price"]
    low = group["low_price"]
    open_ = group["open_price"]
    volume = group["volume"]

    for span in (9, 20, 21, 50, 100, 200):
        group[f"ema{span}"] = close.ewm(span=span, adjust=False).mean()

    group["sma20"] = close.rolling(20).mean()
    group["sma50"] = close.rolling(50).mean()

    ema12 = close.ewm(span=12, adjust=False).mean()
    ema26 = close.ewm(span=26, adjust=False).mean()
    group["macd"] = ema12 - ema26
    group["macd_signal"] = group["macd"].ewm(span=9, adjust=False).mean()
    group["macd_hist"] = group["macd"] - group["macd_signal"]

    group["bar_return_pct"] = close.pct_change() * 100

    delta = close.diff()
    gain = delta.clip(lower=0).rolling(14).mean()
    loss = (-delta.clip(upper=0)).rolling(14).mean()
    rs = gain / loss.replace(0, 1e-9)
    group["rsi14"] = 100 - (100 / (1 + rs))

    prev_close = close.shift(1)
    tr = pd.concat(
        [(high - low), (high - prev_close).abs(), (low - prev_close).abs()], axis=1
    ).max(axis=1)
    group["atr14"] = tr.rolling(14).mean()
    group["atr_pct"] = (group["atr14"] / close.replace(0, 1e-9)) * 100

    up_move = high.diff()
    down_move = -low.diff()
    plus_dm = np.where((up_move > down_move) & (up_move > 0), up_move, 0.0)
    minus_dm = np.where((down_move > up_move) & (down_move > 0), down_move, 0.0)
    tr14_sum = tr.rolling(14).sum().replace(0, 1e-9)
    plus_di = 100 * pd.Series(plus_dm, index=group.index).rolling(14).sum() / tr14_sum
    minus_di = 100 * pd.Series(minus_dm, index=group.index).rolling(14).sum() / tr14_sum
    dx = ((plus_di - minus_di).abs() / (plus_di + minus_di).replace(0, 1e-9)) * 100
    group["plus_di"] = plus_di
    group["minus_di"] = minus_di
    group["adx14"] = dx.rolling(14).mean()

    direction = np.sign(close.diff().fillna(0))
    group["obv"] = (direction * volume).fillna(0).cumsum()

    typical_price = (high + low + close) / 3
    vwap = (typical_price * volume).rolling(20).sum() / volume.rolling(20).sum().replace(0, 1e-9)
    group["vwap"] = vwap
    group["dist_vwap"] = ((close - vwap) / vwap.replace(0, 1e-9)) * 100

    bb_mid = close.rolling(20).mean()
    bb_std = close.rolling(20).std()
    bb_upper = bb_mid + 2 * bb_std
    bb_lower = bb_mid - 2 * bb_std
    group["bb_width"] = (bb_upper - bb_lower) / bb_mid.replace(0, 1e-9) * 100
    group["bb_position"] = (close - bb_lower) / (bb_upper - bb_lower).replace(0, 1e-9)

    group["roc10"] = close.pct_change(10) * 100
    group["momentum5"] = (close.diff(5) / close.shift(5).replace(0, 1e-9)) * 100
    group["momentum10"] = (close.diff(10) / close.shift(10).replace(0, 1e-9)) * 100

    tp = (high + low + close) / 3
    tp_sma = tp.rolling(20).mean()
    tp_mad = tp.rolling(20).apply(lambda x: np.mean(np.abs(x - np.mean(x))), raw=True)
    group["cci20"] = (tp - tp_sma) / (0.015 * tp_mad.replace(0, 1e-9))

    raw_money_flow = tp * volume
    pos_flow = raw_money_flow.where(tp > tp.shift(1), 0).rolling(14).sum()
    neg_flow = raw_money_flow.where(tp < tp.shift(1), 0).rolling(14).sum()
    mfr = pos_flow / neg_flow.replace(0, 1e-9)
    group["mfi14"] = 100 - 100 / (1 + mfr)

    hh14 = high.rolling(14).max()
    ll14 = low.rolling(14).min()
    group["williams_r14"] = (hh14 - close) / (hh14 - ll14).replace(0, 1e-9) * -100

    rsi_min = group["rsi14"].rolling(14).min()
    rsi_max = group["rsi14"].rolling(14).max()
    group["stoch_rsi"] = (group["rsi14"] - rsi_min) / (rsi_max - rsi_min).replace(0, 1e-9)

    vol_sma20 = volume.rolling(20).mean().replace(0, 1e-9)
    group["volume_ratio"] = volume / vol_sma20
    group["relative_volume"] = group["volume_ratio"]
    group["volume_spike"] = (group["volume_ratio"] > 2.0).astype(int)

    group["range_pct"] = (close - low) / (high - low).replace(0, 1e-9) * 100
    group["daily_range_pct"] = (high - low) / close.replace(0, 1e-9) * 100
    group["gap_pct"] = (open_ - close.shift(1)) / close.shift(1).replace(0, 1e-9) * 100

    group["dist_ema20"] = (close - group["ema20"]) / group["ema20"].replace(0, 1e-9) * 100
    group["dist_ema50"] = (close - group["ema50"]) / group["ema50"].replace(0, 1e-9) * 100

    group["trend_strength"] = ((group["ema9"] - group["ema50"]) / group["ema50"].replace(0, 1e-9)) * 100
    group["rolling_volatility"] = group["bar_return_pct"].rolling(20).std()
    group["rolling_mean_return"] = group["bar_return_pct"].rolling(20).mean()
    group["rolling_std"] = close.rolling(20).std()

    candle_range = (high - low).replace(0, 1e-9)
    body_top = pd.concat([open_, close], axis=1).max(axis=1)
    body_bottom = pd.concat([open_, close], axis=1).min(axis=1)
    group["body_pct"] = (close - open_).abs() / candle_range * 100
    group["upper_wick_pct"] = (high - body_top) / candle_range * 100
    group["lower_wick_pct"] = (body_bottom - low) / candle_range * 100

    sign_ret = np.sign(close.diff())
    group["trend_3"] = sign_ret.rolling(3).sum()
    group["trend_5"] = sign_ret.rolling(5).sum()
    group["trend_10"] = sign_ret.rolling(10).sum()

    roll_high20 = high.rolling(20).max()
    roll_low20 = low.rolling(20).min()
    group["high_breakout"] = (close > roll_high20.shift(1)).astype(int)
    group["low_breakdown"] = (close < roll_low20.shift(1)).astype(int)
    group["support_distance"] = (close - roll_low20) / close.replace(0, 1e-9) * 100
    group["resistance_distance"] = (roll_high20 - close) / close.replace(0, 1e-9) * 100

    group["trend_direction"] = np.sign(group["ema9"] - group["ema21"])
    group["sma_gap_pct"] = ((group["sma20"] - group["sma50"]) / group["sma50"].replace(0, 1e-9)) * 100
    group["ema_cross"] = ((group["ema9"] - group["ema21"]) / group["ema21"].replace(0, 1e-9)) * 100

    group.replace([np.inf, -np.inf], np.nan, inplace=True)
    return group


def build_training_dataset(df: pd.DataFrame, date_col: str) -> pd.DataFrame:
    all_rows = []
    for token, group in df.groupby("token"):
        group = group.sort_values(date_col).reset_index(drop=True)
        group = compute_technical_features(group)

        group["next_close"] = group["close_price"].shift(-1)
        group["label_up"] = (group["next_close"] > group["close_price"]).astype(int)
        group["next_return_pct"] = (
            (group["next_close"] - group["close_price"]) / group["close_price"].replace(0, 1e-9)
        ) * 100
        all_rows.append(group)

    combined = pd.concat(all_rows, ignore_index=True)
    combined = combined.replace([np.inf, -np.inf], np.nan)
    combined = combined.dropna(subset=FEATURE_COLUMNS + ["next_close", "next_return_pct"])
    return combined


def build_latest_snapshot(df: pd.DataFrame, date_col: str) -> pd.DataFrame:
    latest_rows = []
    for token, group in df.groupby("token"):
        group = group.sort_values(date_col).reset_index(drop=True)
        group = compute_technical_features(group)
        last_row = group.dropna(subset=FEATURE_COLUMNS).tail(1)
        if not last_row.empty:
            latest_rows.append(last_row)
    if not latest_rows:
        return pd.DataFrame()
    return pd.concat(latest_rows, ignore_index=True)


def _cast_numeric(df: pd.DataFrame) -> pd.DataFrame:
    for col in ("open_price", "high_price", "low_price", "close_price", "volume"):
        if col in df.columns:
            df[col] = pd.to_numeric(df[col], errors="coerce").astype(float)
    return df


def load_candles():
    query = text("""
        SELECT token, trading_symbol, candle_date, open_price, high_price,
               low_price, close_price, volume
        FROM historical_candle
        ORDER BY token, candle_date
    """)
    with engine.connect() as conn:
        result = conn.execute(query)
        rows = result.fetchall()
        columns = result.keys()
    return _cast_numeric(pd.DataFrame(rows, columns=columns))


def load_intraday_candles():
    query = text("""
        SELECT token, trading_symbol, candle_timestamp, open_price, high_price,
               low_price, close_price, volume
        FROM intraday_candle
        ORDER BY token, candle_timestamp
    """)
    with engine.connect() as conn:
        result = conn.execute(query)
        rows = result.fetchall()
        columns = result.keys()
    return _cast_numeric(pd.DataFrame(rows, columns=columns))


RF_PARAM_DIST = {
    "model__n_estimators": [100, 150, 200, 300],
    "model__max_depth": [4, 6, 8, 10, None],
    "model__min_samples_leaf": [2, 5, 10, 20],
}
GB_PARAM_DIST = {
    "model__n_estimators": [100, 150, 200],
    "model__max_depth": [2, 3, 4],
    "model__learning_rate": [0.03, 0.05, 0.08, 0.1],
    "model__subsample": [0.7, 0.85, 1.0],
}
ET_PARAM_DIST = {
    "model__n_estimators": [100, 150, 200, 300],
    "model__max_depth": [4, 6, 8, 10, None],
    "model__min_samples_leaf": [2, 5, 10, 20],
}


def build_pipeline(estimator):
    return Pipeline([("scaler", RobustScaler()), ("model", estimator)])


def maybe_tune(pipeline, param_dist, X, y, tscv, scoring, n_iter=5):
    try:
        search = RandomizedSearchCV(
            pipeline, param_distributions=param_dist, n_iter=n_iter,
            cv=tscv, scoring=scoring, random_state=42, n_jobs=-1, error_score="raise",
        )
        search.fit(X, y)
        return search.best_estimator_
    except Exception:
        pipeline.fit(X, y)
        return pipeline


def classification_metrics(y_true, y_pred, y_prob):
    metrics = {
        "accuracy": float(accuracy_score(y_true, y_pred)),
        "precision": float(precision_score(y_true, y_pred, zero_division=0)),
        "recall": float(recall_score(y_true, y_pred, zero_division=0)),
        "f1": float(f1_score(y_true, y_pred, zero_division=0)),
    }
    try:
        metrics["rocAuc"] = float(roc_auc_score(y_true, y_prob))
    except Exception:
        metrics["rocAuc"] = None
    return metrics


def regression_metrics(y_true, y_pred):
    y_true = np.asarray(y_true, dtype=float)
    y_pred = np.asarray(y_pred, dtype=float)
    mae = float(mean_absolute_error(y_true, y_pred))
    rmse = float(np.sqrt(mean_squared_error(y_true, y_pred)))
    denom = np.where(np.abs(y_true) < 1e-6, 1e-6, np.abs(y_true))
    mape = float(np.mean(np.abs((y_true - y_pred) / denom)) * 100)
    r2 = float(r2_score(y_true, y_pred)) if len(y_true) > 1 else 0.0
    return {"mae": mae, "rmse": rmse, "mape": mape, "r2": r2}


def _avg_metrics(metric_dicts):
    if not metric_dicts:
        return {}
    keys = metric_dicts[0].keys()
    out = {}
    for k in keys:
        vals = [m[k] for m in metric_dicts if m.get(k) is not None]
        out[k] = float(np.mean(vals)) if vals else None
    return out


def train_ensemble(X: pd.DataFrame, y_dir: pd.Series, y_ret: pd.Series):
    n_samples = len(X)
    n_splits = int(np.clip(n_samples // 50, 2, 5))
    tscv = TimeSeriesSplit(n_splits=n_splits)
    enable_search = 200 <= n_samples <= 6000

    classifier_specs = {
        "rf": (RandomForestClassifier(n_estimators=200, max_depth=8, min_samples_leaf=5, random_state=42, n_jobs=-1), RF_PARAM_DIST),
        "gb": (GradientBoostingClassifier(n_estimators=150, max_depth=3, learning_rate=0.05, random_state=42), GB_PARAM_DIST),
        "et": (ExtraTreesClassifier(n_estimators=200, max_depth=8, min_samples_leaf=5, random_state=42, n_jobs=-1), ET_PARAM_DIST),
    }
    regressor_specs = {
        "rf": (RandomForestRegressor(n_estimators=200, max_depth=8, min_samples_leaf=5, random_state=42, n_jobs=-1), RF_PARAM_DIST),
        "gb": (GradientBoostingRegressor(n_estimators=150, max_depth=3, learning_rate=0.05, random_state=42), GB_PARAM_DIST),
        "et": (ExtraTreesRegressor(n_estimators=200, max_depth=8, min_samples_leaf=5, random_state=42, n_jobs=-1), ET_PARAM_DIST),
    }

    classifiers, regressors, importances = {}, {}, {}

    for name, (est, pdist) in classifier_specs.items():
        pipe = build_pipeline(est)
        pipe = maybe_tune(pipe, pdist, X, y_dir, tscv, "roc_auc") if enable_search else pipe.fit(X, y_dir) or pipe
        model_step = pipe.named_steps["model"]
        if hasattr(model_step, "feature_importances_"):
            importances[name] = model_step.feature_importances_
        try:
            calibrated = CalibratedClassifierCV(clone(pipe), method="sigmoid", cv=tscv)
            calibrated.fit(X, y_dir)
            classifiers[name] = calibrated
        except Exception:
            classifiers[name] = pipe

    for name, (est, pdist) in regressor_specs.items():
        pipe = build_pipeline(est)
        pipe = maybe_tune(pipe, pdist, X, y_ret, tscv, "neg_mean_absolute_error") if enable_search else pipe.fit(X, y_ret) or pipe
        regressors[name] = pipe

    agg_importance = {}
    if importances:
        stacked = np.mean(list(importances.values()), axis=0)
        agg_importance = dict(zip(X.columns, stacked.tolist()))

    clf_metrics_list, reg_metrics_list = [], []
    for train_idx, test_idx in tscv.split(X):
        X_tr, X_te = X.iloc[train_idx], X.iloc[test_idx]
        y_dir_tr, y_dir_te = y_dir.iloc[train_idx], y_dir.iloc[test_idx]
        y_ret_tr, y_ret_te = y_ret.iloc[train_idx], y_ret.iloc[test_idx]

        if y_dir_tr.nunique() < 2 or len(X_te) == 0:
            continue

        fold_probs, fold_preds_ret = [], []
        for _, (est, _) in classifier_specs.items():
            try:
                p = build_pipeline(clone(est))
                p.fit(X_tr, y_dir_tr)
                fold_probs.append(p.predict_proba(X_te)[:, 1])
            except Exception:
                continue
        for _, (est, _) in regressor_specs.items():
            try:
                p = build_pipeline(clone(est))
                p.fit(X_tr, y_ret_tr)
                fold_preds_ret.append(p.predict(X_te))
            except Exception:
                continue

        if fold_probs:
            avg_prob = np.mean(fold_probs, axis=0)
            avg_pred_label = (avg_prob >= 0.5).astype(int)
            clf_metrics_list.append(classification_metrics(y_dir_te.values, avg_pred_label, avg_prob))
        if fold_preds_ret:
            avg_ret = np.mean(fold_preds_ret, axis=0)
            reg_metrics_list.append(regression_metrics(y_ret_te.values, avg_ret))

    return {
        "classifiers": classifiers,
        "regressors": regressors,
        "featureImportance": agg_importance,
        "classificationMetrics": _avg_metrics(clf_metrics_list),
        "regressionMetrics": _avg_metrics(reg_metrics_list),
        "nSplits": n_splits,
        "hyperparameterSearch": enable_search,
    }


def execute_auto_train(is_intraday=False):
    """Internal helper to automatically trigger model training when files are missing."""
    try:
        if is_intraday:
            df = load_intraday_candles()
            date_col = "candle_timestamp"
            path = MODEL_PATH_INTRADAY
            min_rows = MIN_INTRADAY_TRAIN_ROWS
        else:
            df = load_candles()
            date_col = "candle_date"
            path = MODEL_PATH
            min_rows = MIN_TRAIN_ROWS

        if df.empty:
            return None, "No candle data found in database for auto-training."

        featured = build_training_dataset(df, date_col=date_col)
        if len(featured) < min_rows:
            return None, f"Not enough usable rows for training ({len(featured)}/{min_rows})."

        X = featured[FEATURE_COLUMNS]
        y_direction = featured["label_up"]
        y_return = featured["next_return_pct"]

        result = train_ensemble(X, y_direction, y_return)

        bundle = {
            "classifiers": result["classifiers"],
            "regressors": result["regressors"],
            "feature_columns": FEATURE_COLUMNS,
            "feature_importance": result["featureImportance"],
            "metrics": {
                "classification": result["classificationMetrics"],
                "regression": result["regressionMetrics"],
            },
            "trained_at": datetime.now().isoformat(),
            "train_rows": len(featured),
            "symbols": sorted(featured["trading_symbol"].unique().tolist()),
        }
        with open(path, "wb") as f:
            pickle.dump(bundle, f)

        return bundle, None
    except Exception as e:
        return None, f"Auto-train failed: {str(e)}"


def load_model_bundle(path):
    # FALLBACK & AUTO-TRAIN LOGIC
    target_path = path
    if not os.path.exists(target_path):
        is_intraday = (target_path == MODEL_PATH_INTRADAY)
        # Attempt auto-training on missing model file
        bundle, err = execute_auto_train(is_intraday=is_intraday)
        if bundle:
            return bundle, None
        
        # Secondary fallback to the other model if auto-train fails
        fallback_path = MODEL_PATH_INTRADAY if target_path == MODEL_PATH else MODEL_PATH
        if os.path.exists(fallback_path):
            target_path = fallback_path
        else:
            return None, err or "Model not trained yet."

    try:
        with open(target_path, "rb") as f:
            bundle = pickle.load(f)
        if not isinstance(bundle, dict) or "classifiers" not in bundle or "regressors" not in bundle:
            # Re-train if file corrupted
            is_intraday = (path == MODEL_PATH_INTRADAY)
            return execute_auto_train(is_intraday=is_intraday)
        return bundle, None
    except Exception as e:
        return None, f"Error loading model: {str(e)}"


def ensemble_predict(bundle, X: pd.DataFrame):
    probs = []
    for name, clf in bundle["classifiers"].items():
        try:
            probs.append(clf.predict_proba(X)[:, 1])
        except Exception:
            pass
    if not probs:
        raise RuntimeError("No classifiers available for prediction.")
    probs = np.array(probs)
    prob_up = probs.mean(axis=0)
    prob_std = probs.std(axis=0)

    preds = []
    for name, reg in bundle["regressors"].items():
        try:
            preds.append(reg.predict(X))
        except Exception:
            pass
    if not preds:
        raise RuntimeError("No regressors available for prediction.")
    preds = np.array(preds)
    pred_return = preds.mean(axis=0)
    pred_std = preds.std(axis=0)

    return prob_up, prob_std, pred_return, pred_std


def compute_confidence(prob_up, prob_std, pred_return, pred_std, historical_mae):
    prob_dist = abs(prob_up - 0.5) * 2.0
    agreement = 1.0 - min(prob_std * 3.0, 1.0)
    denom = max(abs(pred_return), 0.2)
    reg_consistency = 1.0 - min((pred_std / denom) * 0.5, 1.0)

    score = (0.40 * prob_dist + 0.35 * agreement + 0.25 * reg_consistency)
    return float(np.clip(score * 100, 15.0, 98.0))


def compute_prediction_range(current_price, predicted_price, atr_pct, rolling_vol_pct,
                              pred_std_pct, confidence, is_intraday, ci_level=90):
    z_map = {80: 1.28155, 90: 1.645, 95: 1.95996}
    z = z_map.get(ci_level, 1.645)

    candidates = [v for v in (atr_pct, rolling_vol_pct, pred_std_pct) if v is not None and not np.isnan(v)]
    vol_estimate_pct = max(candidates + [0.05])

    uncertainty_multiplier = 1.0 + (1.0 - confidence / 100.0) * 0.5
    std_dev_price = current_price * (vol_estimate_pct / 100.0) * uncertainty_multiplier
    margin = z * std_dev_price

    max_cap_pct = 0.02 if is_intraday else 0.08
    margin = min(margin, current_price * max_cap_pct)
    margin = max(margin, current_price * 0.0008)

    center = (current_price + predicted_price) / 2.0
    low = min(current_price, center) - margin
    high = max(current_price, center) + margin
    return round(low, 2), round(high, 2), round(margin, 2)


def apply_adaptive_correction(symbol, current_price, raw_predicted_return_pct, error_log_store, damping=0.25):
    log = error_log_store[symbol]
    if log:
        last = log[-1]
        if "predicted_return_pct" in last and "base_price" in last and last["base_price"] > 0:
            actual_return_pct = (current_price - last["base_price"]) / last["base_price"] * 100
            last["actual_return_pct"] = actual_return_pct
            last["error"] = actual_return_pct - last["predicted_return_pct"]

    errors = [e["error"] for e in log if "error" in e]
    bias = float(np.mean(errors)) if errors else 0.0
    corrected = raw_predicted_return_pct + bias * damping
    mae = float(np.mean([abs(e) for e in errors])) if errors else None

    log.append({"base_price": current_price, "predicted_return_pct": corrected})
    return corrected, bias, mae


def compute_signal(prob_up, trend_direction, momentum_component, rsi14, news_component=0.0, news_weight=0.0):
    prob_component = (prob_up - 0.5) * 2
    trend_component = float(np.clip(trend_direction, -1, 1))
    rsi_component = float(np.clip((rsi14 - 50) / 50, -1, 1)) if not np.isnan(rsi14) else 0.0
    momentum_component = float(np.clip(momentum_component, -1, 1))

    remaining = 1.0 - news_weight
    w_prob, w_trend, w_mom, w_rsi = 0.45 * remaining, 0.25 * remaining, 0.20 * remaining, 0.10 * remaining

    score = (w_prob * prob_component + w_trend * trend_component +
             w_mom * momentum_component + w_rsi * rsi_component + news_weight * news_component)

    if score >= 0.6:
        signal = "Strong Buy"
    elif score >= 0.3:
        signal = "Buy"
    elif score >= 0.1:
        signal = "Weak Buy"
    elif score > -0.1:
        signal = "Hold"
    elif score > -0.3:
        signal = "Weak Sell"
    elif score > -0.6:
        signal = "Sell"
    else:
        signal = "Strong Sell"

    return {
        "signal": signal,
        "mlSignal": signal,
        "intradaySignal": signal,
        "signalStrength": round(abs(score) * 100, 2),
        "buyStrength": round(max(score, 0) * 100, 2),
        "sellStrength": round(max(-score, 0) * 100, 2),
    }


def risk_level_from_volatility(vol_pct, is_intraday):
    low_thresh, high_thresh = (0.15, 0.4) if is_intraday else (1.0, 3.0)
    if vol_pct is None or np.isnan(vol_pct):
        return "Unknown"
    if vol_pct < low_thresh:
        return "Low"
    if vol_pct < high_thresh:
        return "Medium"
    return "High"


def prediction_quality_from_confidence(confidence):
    if confidence >= 70:
        return "High"
    if confidence >= 40:
        return "Medium"
    return "Low"


def select_live_price(live_prices: dict, trading_symbol: str):
    """
    Returns (price, matched) where `matched` tells the caller whether a live
    price was actually found, or whether the caller should fall back to the
    stale historical close.

    FIX: the previous version only tried a handful of exact-format variants
    (raw, no "-EQ", "-EQ" appended, whole-string lowercase, bare-symbol
    lowercase). If the `trading_symbol` coming from `historical_candle` used
    a different case or dash convention than the keys the Java layer sends
    (which are `stock_dashboard.NseCode`, e.g. "ADANIPOWER-EQ"), every
    variant would miss and the function would return None. The caller would
    then silently fall back to yesterday's `close_price` as "current price",
    which produced predictions/targets computed off a stale base price while
    the dashboard displayed a completely different, fresh CMP next to it.

    This version keeps the fast exact-match attempts first, then — if none
    hit — does a single case/format-normalized scan across the live_prices
    keys so a mismatch in case or "-EQ" formatting can no longer cause a
    silent fallback.
    """
    if not isinstance(live_prices, dict) or not live_prices:
        return None, False

    clean_sym = trading_symbol.replace("-EQ", "").replace("-eq", "").strip()

    direct = (
        live_prices.get(trading_symbol)
        or live_prices.get(clean_sym)
        or live_prices.get(f"{clean_sym}-EQ")
        or live_prices.get(trading_symbol.lower())
        or live_prices.get(clean_sym.lower())
        or live_prices.get(f"{clean_sym.lower()}-eq")
    )
    if direct is not None:
        return direct, True

    # Case/format-insensitive fallback: normalize every key in live_prices
    # (strip "-EQ" in any case, uppercase) and compare against the
    # normalized trading_symbol. Guards against exactly this kind of
    # symbol-format drift between the candle table and stock_dashboard.
    normalized_target = clean_sym.upper()
    for key, value in live_prices.items():
        if not isinstance(key, str):
            continue
        key_clean = key.replace("-EQ", "").replace("-eq", "").strip().upper()
        if key_clean == normalized_target:
            return value, True

    return None, False


@app.route("/train", methods=["POST"])
def train():
    df = load_candles()
    if df.empty:
        return jsonify({"error": "No historical candle data found."}), 400

    coverage = (
        df.groupby("trading_symbol")["candle_date"]
        .agg(firstDate="min", lastDate="max", totalDays="count")
        .reset_index()
    )
    coverage_list = coverage.to_dict(orient="records")

    featured = build_training_dataset(df, date_col="candle_date")
    if len(featured) < MIN_TRAIN_ROWS:
        return jsonify({
            "error": f"Only {len(featured)} usable rows after feature engineering (need {MIN_TRAIN_ROWS}+).",
            "dataCoverage": coverage_list,
        }), 400

    X = featured[FEATURE_COLUMNS]
    y_direction = featured["label_up"]
    y_return = featured["next_return_pct"]

    result = train_ensemble(X, y_direction, y_return)

    bundle = {
        "classifiers": result["classifiers"],
        "regressors": result["regressors"],
        "feature_columns": FEATURE_COLUMNS,
        "feature_importance": result["featureImportance"],
        "metrics": {
            "classification": result["classificationMetrics"],
            "regression": result["regressionMetrics"],
        },
        "trained_at": datetime.now().isoformat(),
        "train_rows": len(featured),
        "symbols": sorted(featured["trading_symbol"].unique().tolist()),
    }
    with open(MODEL_PATH, "wb") as f:
        pickle.dump(bundle, f)

    top_features = sorted(result["featureImportance"].items(), key=lambda kv: kv[1], reverse=True)[:20]

    return jsonify({
        "message": f"Ensemble model trained on {len(featured)} rows.",
        "trainAccuracy": round(result["classificationMetrics"].get("accuracy") or 0.0, 4),
        "trainedAt": bundle["trained_at"],
        "dataCoverage": coverage_list,
        "modelsUsed": ["RandomForest", "GradientBoosting", "ExtraTrees"],
        "featureCount": len(FEATURE_COLUMNS),
        "hyperparameterSearch": result["hyperparameterSearch"],
        "cvSplits": result["nSplits"],
        "metrics": bundle["metrics"],
        "topFeatures": [{"feature": k, "importance": round(v, 5)} for k, v in top_features],
    })


@app.route("/predict", methods=["GET", "POST"])
def predict():
    bundle, err = load_model_bundle(MODEL_PATH)
    if err:
        return jsonify({"error": err}), 400

    trade_type = request.args.get("trade_type", "delivery").lower()
    is_intraday = trade_type == "intraday"

    live_prices = {}
    if request.method == "POST":
        body = request.get_json(silent=True) or {}
        if "livePrices" in body and isinstance(body["livePrices"], dict):
            live_prices = body["livePrices"]
        elif "live_prices" in body and isinstance(body["live_prices"], dict):
            live_prices = body["live_prices"]
        elif isinstance(body, dict):
            live_prices = body

    df = load_candles()
    if df.empty:
        df = load_intraday_candles()
        date_col = "candle_timestamp"
    else:
        date_col = "candle_date"

    if df.empty:
        return jsonify({"error": "No candle data available in database."}), 400

    latest_df = build_latest_snapshot(df, date_col=date_col)
    if latest_df.empty:
        return jsonify({"error": "Not enough data to predict."}), 400

    X = latest_df[FEATURE_COLUMNS]
    prob_up_arr, prob_std_arr, pred_return_arr, pred_std_arr = ensemble_predict(bundle, X)

    results = []
    for i, row in latest_df.reset_index(drop=True).iterrows():
        trading_symbol = str(row["trading_symbol"]).strip()
        historical_close = float(row["close_price"])
        live_price, price_matched = select_live_price(live_prices, trading_symbol)
        current_price = float(live_price) if live_price is not None and float(live_price) > 0 else historical_close

        prob_up = float(prob_up_arr[i])
        prob_std = float(prob_std_arr[i])
        raw_predicted_return_pct = float(pred_return_arr[i])
        pred_std_pct = float(pred_std_arr[i])

        symbol_key = trading_symbol.replace("-EQ", "").strip()
        corrected_return_pct, bias, historical_mae = apply_adaptive_correction(
            symbol_key, current_price, raw_predicted_return_pct, DELIVERY_ERROR_LOG
        )

        predicted_price = current_price * (1 + corrected_return_pct / 100)
        confidence = compute_confidence(prob_up, prob_std, corrected_return_pct, pred_std_pct, historical_mae)

        atr_pct = float(row.get("atr_pct", np.nan))
        rolling_vol_pct = float(row.get("rolling_volatility", np.nan))
        range_low, range_high, expected_error = compute_prediction_range(
            current_price, predicted_price, atr_pct, rolling_vol_pct, pred_std_pct, confidence, is_intraday
        )

        rsi14 = float(row.get("rsi14", np.nan))
        trend_direction = float(row.get("trend_direction", 0.0))
        momentum_component = float(np.clip(row.get("momentum5", 0.0) / max(rolling_vol_pct if not np.isnan(rolling_vol_pct) else 0.3, 0.3), -1, 1))
        signal_info = compute_signal(prob_up, trend_direction, momentum_component, rsi14)

        results.append({
            "token": row["token"],
            "tradingSymbol": trading_symbol,
            "currentPrice": round(current_price, 2),
            "priceSource": "live" if price_matched else "historical_fallback",
            "probabilityUp": round(prob_up * 100, 2),
            "confidence": round(confidence, 2),
            "predictedReturnPct": round(corrected_return_pct, 2),
            "predictedPrice": round(predicted_price, 2),
            "mlRangeLow": range_low,
            "mlRangeHigh": range_high,
            "probabilityDown": round((1 - prob_up) * 100, 2),
            "expectedError": expected_error,
            "riskLevel": risk_level_from_volatility(rolling_vol_pct, is_intraday),
            "trend": "Up" if trend_direction > 0 else ("Down" if trend_direction < 0 else "Flat"),
            "momentum": round(float(row.get("momentum5", 0.0)), 3),
            "volatility": round(rolling_vol_pct, 3) if not np.isnan(rolling_vol_pct) else None,
            "modelAgreement": round((1 - min(prob_std * 3.0, 1.0)) * 100, 2),
            "predictionQuality": prediction_quality_from_confidence(confidence),
            **signal_info,
        })

    return jsonify(results)


def fetch_google_news_rss(company_name, trading_symbol):
    clean_sym = re.sub(r"-EQ$", "", trading_symbol).strip()
    clean_company = re.sub(r" Limited| Ltd| India", "", company_name, flags=re.I).strip()

    query = f"{clean_company} OR {clean_sym} share price news"
    encoded_query = urllib.parse.quote(query)
    url = f"https://news.google.com/rss/search?q={encoded_query}&hl=en-IN&gl=IN&ceid=IN:en"

    headers = {
        "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"
    }

    try:
        resp = requests.get(url, headers=headers, timeout=8)
        if resp.status_code != 200:
            return []

        root = ET.fromstring(resp.text)
        articles = []
        for item in root.findall(".//item")[:10]:
            title = item.find("title").text if item.find("title") is not None else ""
            link = item.find("link").text if item.find("link") is not None else ""
            pub_date = item.find("pubDate").text if item.find("pubDate") is not None else ""
            if title:
                articles.append({
                    "title": title,
                    "source": {"name": "Google News"},
                    "url": link,
                    "publishedAt": pub_date,
                })
        return articles
    except Exception:
        return []


def fetch_news_for_stock(company_name, trading_symbol):
    if NEWS_API_KEY:
        try:
            clean_sym = re.sub(r"-EQ$", "", trading_symbol).strip()
            url = "https://newsapi.org/v2/everything"
            params = {
                "q": f"{company_name} OR {clean_sym}",
                "language": "en",
                "sortBy": "publishedAt",
                "pageSize": 10,
                "apiKey": NEWS_API_KEY,
            }
            res = requests.get(url, params=params, timeout=5)
            if res.status_code == 200:
                data = res.json()
                if data.get("status") == "ok" and data.get("articles"):
                    return data.get("articles")
        except Exception:
            pass

    return fetch_google_news_rss(company_name, trading_symbol)


def score_sentiment(text_in):
    if not text_in:
        return 0.0

    vader_score = analyzer.polarity_scores(text_in)["compound"]
    pos_words = {"profit", "growth", "bullish", "rally", "surge", "gain", "up", "higher", "buy", "record", "jump", "soar", "rise", "target"}
    neg_words = {"loss", "fall", "bearish", "drop", "decline", "down", "lower", "sell", "slump", "plunge", "crash", "risk", "penalty"}

    words = set(text_in.lower().split())
    kw_score = sum(1 for w in words if w in pos_words) - sum(1 for w in words if w in neg_words)

    if kw_score != 0:
        return (vader_score + (kw_score * 0.4)) / 2.0
    return vader_score


def compute_news_weight(avg_score, headline_count):
    if headline_count == 0:
        return 0.0
    magnitude = min(abs(avg_score), 1.0)
    base = 0.10 + magnitude * 0.35
    if headline_count < 3:
        base *= 0.6
    return round(min(base, 0.45), 3)


@app.route("/predict-with-news/<path:trading_symbol>/<path:company_name>", methods=["GET"])
@app.route("/predict-with-news/<path:trading_symbol>", methods=["GET"])
def predict_with_news(trading_symbol, company_name=None):
    trading_symbol = urllib.parse.unquote(trading_symbol).strip()
    company_name = urllib.parse.unquote(company_name).strip() if company_name else trading_symbol
    trade_type = request.args.get("trade_type", "delivery").lower()
    is_intraday = trade_type == "intraday"
    live_cmp = request.args.get("cmp", type=float)

    bundle, err = load_model_bundle(MODEL_PATH)
    if err:
        return jsonify({"error": err}), 400

    df = load_candles()
    date_col = "candle_date"
    if df.empty:
        df = load_intraday_candles()
        date_col = "candle_timestamp"

    if df.empty:
        return jsonify({"error": "No candle data available in database."}), 400

    clean_sym = trading_symbol.replace("-EQ", "").strip().upper()
    stock_df = df[df["trading_symbol"].str.upper().str.replace("-EQ", "") == clean_sym]

    if stock_df.empty:
        return jsonify({"error": f"No historical data found for symbol '{trading_symbol}'"}), 400

    group = stock_df.sort_values(date_col).reset_index(drop=True)
    group = compute_technical_features(group)
    last_row = group.dropna(subset=FEATURE_COLUMNS).tail(1)
    if last_row.empty:
        return jsonify({"error": f"Not enough indicator data for {trading_symbol}"}), 400

    X = last_row[FEATURE_COLUMNS]
    prob_up_arr, prob_std_arr, pred_return_arr, pred_std_arr = ensemble_predict(bundle, X)
    technical_prob_up = float(prob_up_arr[0]) * 100
    prob_std = float(prob_std_arr[0])
    raw_predicted_return_pct = float(pred_return_arr[0])
    pred_std_pct = float(pred_std_arr[0])

    historical_close = float(last_row["close_price"].values[0])
    current_price = live_cmp if live_cmp is not None and live_cmp > 0 else historical_close
    price_matched = live_cmp is not None and live_cmp > 0

    symbol_key = trading_symbol.replace("-EQ", "").strip()
    corrected_return_pct, bias, historical_mae = apply_adaptive_correction(
        symbol_key, current_price, raw_predicted_return_pct, NEWS_ERROR_LOG
    )
    predicted_price = current_price * (1 + corrected_return_pct / 100)
    confidence = compute_confidence(technical_prob_up / 100.0, prob_std, corrected_return_pct, pred_std_pct, historical_mae)

    atr_pct = float(last_row.get("atr_pct", pd.Series([np.nan])).values[0])
    rolling_vol_pct = float(last_row.get("rolling_volatility", pd.Series([np.nan])).values[0])
    ml_range_low, ml_range_high, expected_error = compute_prediction_range(
        current_price, predicted_price, atr_pct, rolling_vol_pct, pred_std_pct, confidence, is_intraday
    )

    articles = fetch_news_for_stock(company_name, trading_symbol)
    headlines_data, scores = [], []
    for article in articles:
        title = article.get("title", "")
        if not title:
            continue
        score = score_sentiment(title)
        scores.append(score)
        label = "Bullish" if score >= 0.1 else ("Bearish" if score <= -0.1 else "Neutral")
        headlines_data.append({
            "headline": title,
            "source": article.get("source", {}).get("name", "Google News"),
            "url": article.get("url", ""),
            "sentimentScore": round(score, 4),
            "sentimentLabel": label,
        })

    total_score = sum(scores)
    avg_score = total_score / len(scores) if scores else 0.0
    news_prob_up = (avg_score + 1) / 2 * 100

    news_weight = compute_news_weight(avg_score, len(headlines_data))
    combined_prob_up = (technical_prob_up * (1 - news_weight)) + (news_prob_up * news_weight)

    rsi14 = float(last_row.get("rsi14", pd.Series([np.nan])).values[0])
    trend_direction = float(last_row.get("trend_direction", pd.Series([0.0])).values[0])
    mom_val = last_row.get("momentum5", pd.Series([0.0])).values[0]
    vol_denom = max(rolling_vol_pct if not np.isnan(rolling_vol_pct) else 0.3, 0.3)
    momentum_component = float(np.clip(mom_val / vol_denom, -1, 1))

    signal_info = compute_signal(
        technical_prob_up / 100.0, trend_direction, momentum_component, rsi14,
        news_component=float(np.clip(avg_score, -1, 1)), news_weight=news_weight,
    )

    return jsonify({
        "tradingSymbol": trading_symbol,
        "priceSource": "live" if price_matched else "historical_fallback",
        "technicalProbabilityUp": round(technical_prob_up, 2),
        "mlProbabilityUp": round(technical_prob_up, 2),
        "mlConfidence": round(confidence, 2),
        "mlPredictedPrice": round(predicted_price, 2),
        "mlPredictedReturnPct": round(corrected_return_pct, 2),
        "mlRangeLow": ml_range_low,
        "mlRangeHigh": ml_range_high,
        "newsSentimentScore": round(total_score, 2),
        "newsSentimentLabel": "Bullish" if total_score > 0.5 else ("Bearish" if total_score < -0.5 else "Neutral"),
        "combinedProbabilityUp": round(combined_prob_up, 2),
        "headlineCount": len(headlines_data),
        "headlines": headlines_data,
        "newsWeight": news_weight,
        "expectedError": expected_error,
        "riskLevel": risk_level_from_volatility(rolling_vol_pct, is_intraday),
        "trend": "Up" if trend_direction > 0 else ("Down" if trend_direction < 0 else "Flat"),
        "momentum": round(float(mom_val), 3),
        "volatility": round(rolling_vol_pct, 3) if not np.isnan(rolling_vol_pct) else None,
        "modelAgreement": round((1 - min(prob_std * 3.0, 1.0)) * 100, 2),
        "predictionQuality": prediction_quality_from_confidence(confidence),
        **signal_info,
    })


@app.route("/train-intraday", methods=["POST"])
def train_intraday():
    df = load_intraday_candles()
    if df.empty:
        return jsonify({"error": "No intraday candle data found."}), 400

    featured = build_training_dataset(df, date_col="candle_timestamp")
    if len(featured) < MIN_INTRADAY_TRAIN_ROWS:
        return jsonify({"error": f"Only {len(featured)} usable intraday rows — need {MIN_INTRADAY_TRAIN_ROWS}+."}), 400

    X = featured[FEATURE_COLUMNS]
    y_direction = featured["label_up"]
    y_return = featured["next_return_pct"]

    result = train_ensemble(X, y_direction, y_return)

    bundle = {
        "classifiers": result["classifiers"],
        "regressors": result["regressors"],
        "feature_columns": FEATURE_COLUMNS,
        "feature_importance": result["featureImportance"],
        "metrics": {
            "classification": result["classificationMetrics"],
            "regression": result["regressionMetrics"],
        },
        "trained_at": datetime.now().isoformat(),
        "train_rows": len(featured),
        "symbols": sorted(featured["trading_symbol"].unique().tolist()),
    }
    with open(MODEL_PATH_INTRADAY, "wb") as f:
        pickle.dump(bundle, f)

    top_features = sorted(result["featureImportance"].items(), key=lambda kv: kv[1], reverse=True)[:20]

    return jsonify({
        "message": f"Intraday ensemble model trained on {len(featured)} 5-min bars.",
        "trainAccuracy": round(result["classificationMetrics"].get("accuracy") or 0.0, 4),
        "trainedAt": bundle["trained_at"],
        "modelsUsed": ["RandomForest", "GradientBoosting", "ExtraTrees"],
        "featureCount": len(FEATURE_COLUMNS),
        "hyperparameterSearch": result["hyperparameterSearch"],
        "cvSplits": result["nSplits"],
        "metrics": bundle["metrics"],
        "topFeatures": [{"feature": k, "importance": round(v, 5)} for k, v in top_features],
    })


@app.route("/predict-intraday", methods=["GET", "POST"])
def predict_intraday():
    bundle, err = load_model_bundle(MODEL_PATH_INTRADAY)
    if err:
        return jsonify({"error": err}), 400

    live_prices = {}
    if request.method == "POST":
        body = request.get_json(silent=True) or {}
        if "livePrices" in body and isinstance(body["livePrices"], dict):
            live_prices = body["livePrices"]
        elif "live_prices" in body and isinstance(body["live_prices"], dict):
            live_prices = body["live_prices"]
        elif isinstance(body, dict):
            live_prices = body

    df = load_intraday_candles()
    if df.empty:
        return jsonify({"error": "No intraday candle data available in database."}), 400

    latest_df = build_latest_snapshot(df, date_col="candle_timestamp")
    if latest_df.empty:
        return jsonify({"error": "Not enough intraday data to predict."}), 400

    X = latest_df[FEATURE_COLUMNS]
    prob_up_arr, prob_std_arr, pred_return_arr, pred_std_arr = ensemble_predict(bundle, X)

    results = []
    for i, row in latest_df.reset_index(drop=True).iterrows():
        trading_symbol = str(row["trading_symbol"]).strip()
        historical_close = float(row["close_price"])
        live_price, price_matched = select_live_price(live_prices, trading_symbol)
        current_price = float(live_price) if live_price is not None and float(live_price) > 0 else historical_close

        prob_up = float(prob_up_arr[i])
        prob_std = float(prob_std_arr[i])
        raw_predicted_return_pct = float(pred_return_arr[i])
        pred_std_pct = float(pred_std_arr[i])

        clean_sym = trading_symbol.replace("-EQ", "").strip()
        corrected_return_pct, bias, historical_mae = apply_adaptive_correction(
            clean_sym, current_price, raw_predicted_return_pct, INTRADAY_ERROR_LOG
        )
        predicted_price = current_price * (1 + corrected_return_pct / 100)
        confidence = compute_confidence(prob_up, prob_std, corrected_return_pct, pred_std_pct, historical_mae)

        atr_pct = float(row.get("atr_pct", np.nan))
        rolling_vol_pct = float(row.get("rolling_volatility", np.nan))
        range_low, range_high, expected_error = compute_prediction_range(
            current_price, predicted_price, atr_pct, rolling_vol_pct, pred_std_pct, confidence, is_intraday=True
        )

        stock_log = INTRADAY_PRED_LOG[clean_sym]
        simulated_pnl = 0.0
        if len(stock_log) > 0:
            last_pred = stock_log[-1]
            buy_at = last_pred["buy_price"]
            simulated_pnl = round(current_price - buy_at, 2)
            if len(INTRADAY_PNL_HISTORY[clean_sym]) == 0 or INTRADAY_PNL_HISTORY[clean_sym][-1]["timestamp"] != last_pred["timestamp"]:
                INTRADAY_PNL_HISTORY[clean_sym].append({
                    "timestamp": last_pred["timestamp"],
                    "buyPrice": buy_at,
                    "exitPrice": current_price,
                    "pnlPerShare": simulated_pnl,
                })
        stock_log.append({
            "timestamp": datetime.now().strftime("%H:%M:%S"),
            "buy_price": current_price,
            "range_low": range_low,
            "range_high": range_high,
        })

        rsi14 = float(row.get("rsi14", np.nan))
        trend_direction = float(row.get("trend_direction", 0.0))
        momentum_component = float(np.clip(row.get("momentum5", 0.0) / max(rolling_vol_pct if not np.isnan(rolling_vol_pct) else 0.3, 0.3), -1, 1))
        signal_info = compute_signal(prob_up, trend_direction, momentum_component, rsi14)

        results.append({
            "tradingSymbol": trading_symbol,
            "currentPrice": round(current_price, 2),
            "priceSource": "live" if price_matched else "historical_fallback",
            "probabilityUp": round(prob_up * 100, 2),
            "predictedReturnPct": round(corrected_return_pct, 3),
            "predictedPrice": round(predicted_price, 2),
            "rangeLow": range_low,
            "rangeHigh": range_high,
            "simulatedPnl": simulated_pnl,
            "last5PnlTrades": list(INTRADAY_PNL_HISTORY[clean_sym]),
            "confidence": round(confidence, 2),
            "probabilityDown": round((1 - prob_up) * 100, 2),
            "expectedError": expected_error,
            "riskLevel": risk_level_from_volatility(rolling_vol_pct, is_intraday=True),
            "trend": "Up" if trend_direction > 0 else ("Down" if trend_direction < 0 else "Flat"),
            "momentum": round(float(row.get("momentum5", 0.0)), 3),
            "volatility": round(rolling_vol_pct, 3) if not np.isnan(rolling_vol_pct) else None,
            "modelAgreement": round((1 - min(prob_std * 3.0, 1.0)) * 100, 2),
            "predictionQuality": prediction_quality_from_confidence(confidence),
            **signal_info,
        })

    return jsonify(results)


@app.route("/health", methods=["GET"])
def health():
    resp = {
        "status": "ok",
        "modelExists": os.path.exists(MODEL_PATH),
        "intradayModelExists": os.path.exists(MODEL_PATH_INTRADAY),
    }
    for path, key in ((MODEL_PATH, "modelTrainedAt"), (MODEL_PATH_INTRADAY, "intradayModelTrainedAt")):
        try:
            bundle, err = load_model_bundle(path)
            resp[key] = bundle.get("trained_at") if bundle else None
        except Exception:
            resp[key] = None
    return jsonify(resp)


@app.route("/feature-importance", methods=["GET"])
def feature_importance():
    trade_type = request.args.get("trade_type", "delivery").lower()
    path = MODEL_PATH_INTRADAY if trade_type == "intraday" else MODEL_PATH
    bundle, err = load_model_bundle(path)
    if err:
        return jsonify({"error": err}), 400

    top = sorted(bundle.get("feature_importance", {}).items(), key=lambda kv: kv[1], reverse=True)[:20]
    return jsonify({
        "tradeType": trade_type,
        "trainedAt": bundle.get("trained_at"),
        "topFeatures": [{"feature": k, "importance": round(v, 5)} for k, v in top],
    })


@app.route("/model-metrics", methods=["GET"])
def model_metrics():
    trade_type = request.args.get("trade_type", "delivery").lower()
    path = MODEL_PATH_INTRADAY if trade_type == "intraday" else MODEL_PATH
    bundle, err = load_model_bundle(path)
    if err:
        return jsonify({"error": err}), 400

    return jsonify({
        "tradeType": trade_type,
        "trainedAt": bundle.get("trained_at"),
        "trainRows": bundle.get("train_rows"),
        "symbols": bundle.get("symbols"),
        "metrics": bundle.get("metrics"),
    })


if __name__ == "__main__":
    app.run(host="0.0.0.0", port=5001)