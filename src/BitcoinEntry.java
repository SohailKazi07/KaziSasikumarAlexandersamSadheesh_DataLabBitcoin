import java.time.LocalDate;

public class BitcoinEntry {
    public LocalDate date;
    public double open;
    public double high;
    public double low;
    public double close;
    public double volume;
    public double marketCap;

    public BitcoinEntry(LocalDate date, double open, double high, double low, double close, double volume, double marketCap) {
        this.date = date;
        this.open = open;
        this.high = high;
        this.low = low;
        this.close = close;
        this.volume = volume;
        this.marketCap = marketCap;
    }
}
