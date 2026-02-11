# KaziSasikumarAlexandersamSadheesh_DataLabBitcoin

Project: Bitcoin volume/event impact analysis

Goal: Analyze how the number of Bitcoin trades (proxied by trading volume) has changed over time and which major event caused the greatest change.

Files created:
- `src/BitcoinEntry.java` — model class for a CSV row
- `src/Main.java` — reads `data/bitcoin.csv`, computes 30-day rolling average, computes event impacts, writes `output/volume_chart.html`

Quick start:
1. Download the Kaggle dataset (Bitcoin Historical Data) CSV and save it as `data/bitcoin.csv` in the project root.
2. Compile and run (Windows PowerShell):

```powershell
javac -d out src/*.java
java -cp out Main data/bitcoin.csv
```

3. Open `output/volume_chart.html` in a browser to view interactive charts and the ranked event impacts.

Notes:
- The program uses `Volume` as a proxy for number of trades.
- Event impact is measured as the percent change between the 30-day mean volume before and after each event.
- I can add more visualizations, change the event list or window size, or produce CSV summaries on request.