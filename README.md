StockExa - Live NSE Stock Analysis, Options, News Sentiment and ML Prediction Portal

StockExa is a full-stack web portal built for tracking and analyzing Indian equity stocks listed on the National Stock Exchange (NSE). Instead of opening separate apps for live prices, technical charts, Futures and Options (F&O) contracts, machine learning predictions, and company news, StockExa brings all of them together into one live dashboard.


1. How the Project Is Structured

This repository has three main folders that work together:

1) stockexa-react (Frontend - Port 3000)
Built with React 19. It provides the web dashboard where you connect your Angel One broker session, search and manage your watchlist, view live stock prices, check technical signals and option suggestions, read news headlines, and turn on Beginner Mode hints.

2) stockexa-spring (Backend - Port 9090)
Built with Java 17 and Spring Boot 3.2.5, connected to a MySQL database named stockexa. It handles Angel One SmartAPI login using TOTP, downloads NSE equity and F&O option lists, fetches live quotes, stores daily and 5-minute candle data, calculates technical indicators, checks ATM option contracts, and runs automated background schedulers.

3) stockexa-ml (Machine Learning and News Service - Port 5001)
Built with Python Flask and scikit-learn. It reads daily and 5-minute candle data directly from MySQL, calculates 44 technical features, trains ensemble models (Random Forest, Gradient Boosting, and Extra Trees), generates price predictions and signals, tracks simulated 5-minute intraday profit/loss, and scores recent news headlines using VADER sentiment analysis.


2. How the Portal Works (Step-by-Step)

Step 1: Broker Connection (Angel One SmartAPI)
At the bottom of the portal, the Broker Status bar shows whether Angel One is CONNECTED or DISCONNECTED. When you click Connect to Angel One, the Spring Boot backend generates a 6-digit TOTP code from your configured TOTP secret and logs into Angel One SmartAPI. The session tokens are saved in MySQL inside the angel_one_session table.

Step 2: Loading Stocks and Building Your Watchlist
In the My Watchlist panel, you click Load / Refresh Stock List to download Angel One's master instrument file and save all NSE equity stocks into the instrument_master table. Then you type a stock symbol or company name (for example RELIANCE or TCS) into the search bar. It searches after a short 300ms pause and lets you click Add to save the stock to your watchlist table. As soon as a stock is added, the backend automatically fetches up to 750 days (about 2 years) of daily candle data into the historical_candle table.

Step 3: Live Prices and After-Hours Fallback
During NSE market hours (Monday to Friday, 9:15 AM to 3:30 PM IST), the portal fetches live quotes (CMP, Day High, Day Low, Day Change %, and Volume) from Angel One every 8 seconds and refreshes the dashboard automatically. When the market is closed, the backend uses the latest closing price stored in historical_candle so the dashboard still shows valid prices.

Step 4: Technical Indicators, Verdict, Action, and Risk Sizing
Using the stored daily candles, the Java backend calculates SMA20, SMA50, RSI14, ATR14, and 52-week High and Low. Based on these indicators, it shows:
- Trend: Bullish when SMA20 is above SMA50, otherwise Bearish.
- Verdict: What the indicators lean toward (Buy, Sell, or Hold).
- Action: A stricter trade recommendation that shows Buy or Sell only when the confidence score is 3 or higher; otherwise it stays Hold.
- Trade Type and Targets: High-volatility stocks (ATR% >= 2.5%) are marked Intraday and others are marked Delivery. The system calculates entry range, stop-loss, and target prices using ATR.
- Suggested Quantity: Uses a 1% portfolio risk rule on a default capital of Rs. 1,00,000 (maximum Rs. 1,000 risk per trade) to suggest how many shares to buy or sell.

Step 5: Futures and Options (F&O) Analysis
When you click Load Option Contracts, the backend loads NSE stock options (OPTSTK on NFO) into the option_instrument table. When Recalculate Options runs, for every stock with a Buy or Sell verdict, it finds the nearest-expiry At-The-Money (ATM) strike closest to the current price (Call for Buy, Put for Sell), fetches its live option premium, and calculates lot size, required investment, target (1.5x premium), stop-loss (0.7x premium), and liquidity status.

Step 6: Machine Learning Predictions (Daily and 5-Minute Intraday)
- Daily Delivery ML (Train Daily ML Model): Python computes 44 technical features per stock and trains an ensemble of Random Forest, Gradient Boosting, and Extra Trees classifiers and regressors using time-series cross-validation (saved as model.pkl). It gives upward probability, predicted price, expected return %, statistical price range, risk level, confidence, and a 7-level signal from Strong Buy to Strong Sell.
- 5-Minute Intraday ML (Run Intraday 5-min Prediction): The backend fetches the last 10 days of 5-minute candles into intraday_candle, and Python trains a separate intraday ensemble (saved as model_intraday.pkl) to predict the next 5-minute move. Every 5 minutes, the system settles the previous simulated 5-minute trade and updates Live 5m P&L and the last 5 simulated trades.

Step 7: News Sentiment and Combined Probability
When you click Refresh News Sentiment (or when the 4-hour scheduler runs), Python fetches up to 10 recent headlines per stock from NewsAPI (if a key is provided in .env) or Google News RSS. Each headline is scored using VADER Sentiment combined with financial keywords, and the news score is blended with the technical ML probability to produce Combined Prob. Clicking a stock's sentiment label on the dashboard opens all recent headlines with clickable links.

Step 8: Beginner Mode and Automated Background Schedulers
Turning on Beginner Mode in the dashboard legend shows plain-English hints under verdicts (for example, whether a signal is strong enough to consider or just worth watching). Hovering over any column header shows a tooltip explaining what that number means. Once the backend is running, Spring schedulers automatically refresh live prices every 8 seconds, indicators and predictions every 20 seconds, option analysis every 30 seconds, intraday 5-minute data and predictions every 5 minutes, news sentiment every 4 hours, and daily master and historical syncs on weekday mornings.


3. Database Tables (MySQL Database: stockexa)

The Java backend creates and updates 8 tables automatically:
1. angel_one_session: Stores the Angel One broker login session and tokens.
2. instrument_master: Stores NSE equity symbols and tokens.
3. watchlist: Stores the stocks added by the user.
4. historical_candle: Stores 750-day daily OHLCV candles.
5. intraday_candle: Stores 10-day 5-minute OHLCV candles.
6. option_instrument: Stores NFO stock option contracts (OPTSTK).
7. stock_news: Stores fetched news headlines and sentiment scores.
8. stock_dashboard: Stores the combined live price, indicators, F&O, ML, news, and intraday data displayed on the dashboard.


4. How to Run Locally

Prerequisites:
- Java 17 and Maven
- Node.js (v18 or higher) and npm
- Python 3.10 or higher
- MySQL Server running on localhost:3306
- An Angel One SmartAPI account (API Key, Client ID, PIN, and TOTP Secret)

Step 1: Create the MySQL Database
Open MySQL and run:
CREATE DATABASE stockexa;

Step 2: Configure and Start the Python ML Service (stockexa-ml)
Create a .env file inside the stockexa-ml folder with:
DB_HOST=localhost
DB_PORT=3306
DB_NAME=stockexa
DB_USER=root
DB_PASSWORD=your_mysql_password
NEWS_API_KEY=your_optional_newsapi_key

Then open a terminal in stockexa-ml, create and activate a virtual environment, and run:
pip install -r requirements.txt
python app.py
This starts the Flask ML server on port 5001.

Step 3: Configure and Start the Java Backend (stockexa-spring)
Open stockexa-spring/src/main/resources/application.properties and add your MySQL password and Angel One SmartAPI credentials (server.port=9090, spring.datasource.url, username, password, angelone.api-key, angelone.client-id, angelone.client-pin, angelone.totp-secret).
Then open a terminal in stockexa-spring and run:
mvnw.cmd spring-boot:run (on Windows) or ./mvnw spring-boot:run (on Linux/Mac)
This starts the Spring Boot server on port 9090.

Step 4: Start the React Frontend (stockexa-react)
Open a terminal in stockexa-react and run:
npm install
npm start
Then open http://localhost:3000 in your browser.


5. First-Time Usage Order on the Portal

1. Click Connect to Angel One in the broker status bar.
2. Click Load / Refresh Stock List in My Watchlist.
3. Search and add your NSE stocks (such as RELIANCE, TCS, INFY).
4. Click Fetch Historical Data, then Recalculate Indicators.
5. Click Load Option Contracts, then Recalculate Options.
6. Click Train Daily ML Model, Refresh News Sentiment, and Run Intraday (5-min) Prediction.


6. Note

StockExa is built for educational and analytical purposes. The 5-minute P&L tracker and suggested share quantities are calculations and simulations only. The portal does not place real buy or sell orders on your broker account.
