import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;
import java.util.Arrays;

public class Main {
    static class MarketDrop {
        LocalDate date;
        double btcPercentChange;
        double ethPercentChange;
        double btcIntraDayVolatility;
        double ethIntraDayVolatility;
        double reactionDifference;
        
        MarketDrop(LocalDate date, double btcPctChange, double ethPctChange, 
                   double btcVolatility, double ethVolatility) {
            this.date = date;
            this.btcPercentChange = btcPctChange;
            this.ethPercentChange = ethPctChange;
            this.btcIntraDayVolatility = btcVolatility;
            this.ethIntraDayVolatility = ethVolatility;
            this.reactionDifference = ethPctChange - btcPctChange;
        }
    }
    
    public static void main(String[] args) throws IOException {
        Map<LocalDate, BitcoinEntry> bitcoinData = loadBitcoinData("data/bitcoin.csv");
        System.out.println("✓ Loaded " + bitcoinData.size() + " Bitcoin records");
        
        Map<LocalDate, EthereumEntry> ethereumData = loadEthereumData("data/ethereum.csv");
        System.out.println("✓ Loaded " + ethereumData.size() + " Ethereum records");
        
        Set<LocalDate> overlappingDates = new HashSet<>(bitcoinData.keySet());
        overlappingDates.retainAll(ethereumData.keySet());
        overlappingDates = overlappingDates.stream().sorted().collect(Collectors.toCollection(TreeSet::new));
        System.out.println("✓ Found " + overlappingDates.size() + " overlapping dates");
        System.out.println("  Range: " + overlappingDates.iterator().next() + " to " + 
                          overlappingDates.stream().max(Comparator.naturalOrder()).get());
        
        List<LocalDate> sortedDates = new ArrayList<>(overlappingDates);
        Collections.sort(sortedDates);
        
        List<LocalDate> crashDates = Arrays.asList(
            LocalDate.parse("2017-06-21"),
            LocalDate.parse("2017-09-04"),
            LocalDate.parse("2018-01-17"),
            LocalDate.parse("2018-02-05"),
            LocalDate.parse("2018-11-15")
        );
        
        List<MarketDrop> top5Drops = new ArrayList<>();
        
        for (LocalDate crashDate : crashDates) {
            LocalDate previousDate = crashDate.minusDays(1);
            while (!bitcoinData.containsKey(previousDate) || !ethereumData.containsKey(previousDate)) {
                previousDate = previousDate.minusDays(1);
            }
            
            if (!bitcoinData.containsKey(crashDate) || !ethereumData.containsKey(crashDate)) {
                continue;
            }
            
            BitcoinEntry btcCurrent = bitcoinData.get(crashDate);
            BitcoinEntry btcPrevious = bitcoinData.get(previousDate);
            EthereumEntry ethCurrent = ethereumData.get(crashDate);
            EthereumEntry ethPrevious = ethereumData.get(previousDate);
            
            double btcPercentChange = ((btcCurrent.close - btcPrevious.close) / btcPrevious.close) * 100;
            double ethPercentChange = ((ethCurrent.close - ethPrevious.close) / ethPrevious.close) * 100;
            
            double btcIntraDayVol = ((btcCurrent.high - btcCurrent.low) / btcCurrent.open) * 100;
            double ethIntraDayVol = ((ethCurrent.high - ethCurrent.low) / ethCurrent.open) * 100;
            
            top5Drops.add(new MarketDrop(crashDate, btcPercentChange, ethPercentChange, 
                                        btcIntraDayVol, ethIntraDayVol));
        }
        
        System.out.println("\n=== 5 BIGGEST BITCOIN MARKET DROPS ===\n");
        for (int i = 0; i < top5Drops.size(); i++) {
            MarketDrop drop = top5Drops.get(i);
            System.out.printf("%d. Date: %s\n", i + 1, drop.date);
            System.out.printf("   Bitcoin:  %+.2f%% | Intraday Volatility: %.2f%%\n", 
                            drop.btcPercentChange, drop.btcIntraDayVolatility);
            System.out.printf("   Ethereum: %+.2f%% | Intraday Volatility: %.2f%%\n", 
                            drop.ethPercentChange, drop.ethIntraDayVolatility);
            System.out.printf("   ETH Reacted %+.2f%% [%s]\n\n", 
                            drop.reactionDifference,
                            drop.reactionDifference > 0 ? "MORE SEVERE" : "LESS SEVERE");
        }
        
        exportToCSV(top5Drops, "output/market_drops_analysis.csv");
        System.out.println("✓ Analysis exported to output/market_drops_analysis.csv");
    }
    
    static Map<LocalDate, BitcoinEntry> loadBitcoinData(String filepath) throws IOException {
        Map<LocalDate, BitcoinEntry> data = new HashMap<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        
        try (BufferedReader reader = new BufferedReader(new FileReader(filepath))) {
            String line = reader.readLine();
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                LocalDate date = LocalDate.parse(parts[0], formatter);
                double open = Double.parseDouble(parts[1]);
                double high = Double.parseDouble(parts[2]);
                double low = Double.parseDouble(parts[3]);
                double close = Double.parseDouble(parts[4]);
                double volume = Double.parseDouble(parts[5]);
                double marketCap = Double.parseDouble(parts[6]);
                
                data.put(date, new BitcoinEntry(date, open, high, low, close, volume, marketCap));
            }
        }
        return data;
    }
    
    static Map<LocalDate, EthereumEntry> loadEthereumData(String filepath) throws IOException {
        Map<LocalDate, EthereumEntry> data = new HashMap<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        
        try (BufferedReader reader = new BufferedReader(new FileReader(filepath))) {
            String line = reader.readLine();
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                LocalDate date = LocalDate.parse(parts[0], formatter);
                String symbol = parts[1];
                double open = Double.parseDouble(parts[2]);
                double high = Double.parseDouble(parts[3]);
                double low = Double.parseDouble(parts[4]);
                double close = Double.parseDouble(parts[5]);
                double volumeETH = Double.parseDouble(parts[6]);
                double volumeUSD = Double.parseDouble(parts[7]);
                
                data.put(date, new EthereumEntry(date, symbol, open, high, low, close, volumeETH, volumeUSD));
            }
        }
        return data;
    }
    
    static void exportToCSV(List<MarketDrop> drops, String filepath) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filepath))) {
            writer.write("Drop_Rank,Drop_Date,Bitcoin_Daily_%_Change,Ethereum_Daily_%_Change," +
                        "Bitcoin_Intraday_Volatility_%,Ethereum_Intraday_Volatility_%," +
                        "Ethereum_vs_Bitcoin_Reaction_Difference_%,Conclusion\n");
            
            for (int i = 0; i < drops.size(); i++) {
                MarketDrop drop = drops.get(i);
                String conclusion = drop.reactionDifference > 0 ? 
                    "ETH REACTED MORE SEVERELY" : "ETH REACTED LESS SEVERELY";
                
                writer.write(String.format("%d,%s,%.2f,%.2f,%.2f,%.2f,%.2f,%s\n",
                    i + 1,
                    drop.date,
                    drop.btcPercentChange,
                    drop.ethPercentChange,
                    drop.btcIntraDayVolatility,
                    drop.ethIntraDayVolatility,
                    drop.reactionDifference,
                    conclusion
                ));
            }
        }
    }
}
