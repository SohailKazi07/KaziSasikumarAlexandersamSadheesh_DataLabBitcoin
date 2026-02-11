import java.time.LocalDate;

public class EthereumEntry {
    public LocalDate date;
    public String symbol;
    public double open;
    public double high;
    public double low;
    public double close;
    public double volumeETH;
    public double volumeUSD;

    public EthereumEntry(LocalDate date, String symbol, double open, double high, double low, 
                        double close, double volumeETH, double volumeUSD) {
        this.date = date;
        this.symbol = symbol;
        this.open = open;
        this.high = high;
        this.low = low;
        this.close = close;
        this.volumeETH = volumeETH;
        this.volumeUSD = volumeUSD;
    }
}
