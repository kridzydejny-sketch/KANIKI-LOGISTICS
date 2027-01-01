
package business;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * KANIKI LOGISTICS
 * FUEL STATION MANAGEMENT SYSTEM
 * Java 8 compatible.
 */
public final class FuelStationManagementSystem {

    public static final class FuelReceipt {
        private final long receiptId;
        private final VehicleServiceEconomy.FuelType fuelType;
        private final double litres;
        private final double pricePerLitre;
        private final double totalAmount;
        private final long timestamp;

        private FuelReceipt(long receiptId,
                VehicleServiceEconomy.FuelType fuelType,
                double litres, double pricePerLitre,
                double totalAmount) {

            this.receiptId = receiptId;
            this.fuelType = fuelType;
            this.litres = litres;
            this.pricePerLitre = pricePerLitre;
            this.totalAmount = totalAmount;
            this.timestamp = System.currentTimeMillis();
        }

        public long getReceiptId() { return receiptId; }
        public VehicleServiceEconomy.FuelType getFuelType() {
            return fuelType;
        }
        public double getLitres() { return litres; }
        public double getPricePerLitre() {
            return pricePerLitre;
        }
        public double getTotalAmount() { return totalAmount; }
        public long getTimestamp() { return timestamp; }
    }

    private final VehicleServiceEconomy economy;

    private final List<FuelReceipt> receipts =
            new ArrayList<FuelReceipt>();

    private String stationName;
    private boolean operational;
    private int pumpCount;
    private long nextReceiptId = 1;

    public FuelStationManagementSystem(
            VehicleServiceEconomy economy) {

        if (economy == null) {
            throw new IllegalArgumentException(
                    "Economy system is required");
        }

        this.economy = economy;
        this.stationName = "KANIKI LOGISTICS FUEL STATION";
        this.operational = true;
        this.pumpCount = 2;
    }

    // STATION SETTINGS

    public synchronized void setStationName(String name) {
        if (name == null || name.trim().length() == 0) return;
        stationName = name.trim();
    }

    public synchronized String getStationName() {
        return stationName;
    }

    public synchronized void setOperational(boolean active) {
        operational = active;
    }

    public synchronized boolean isOperational() {
        return operational;
    }

    public synchronized void setPumpCount(int count) {
        if (count >= 0 && count <= 100) {
            pumpCount = count;
        }
    }

    public synchronized int getPumpCount() {
        return pumpCount;
    }

    // FUEL PRICES

    public synchronized void setSellingPrice(
            VehicleServiceEconomy.FuelType type,
            double pricePerLitre) {

        if (type == null || !validPrice(pricePerLitre)) return;

        if (type == VehicleServiceEconomy.FuelType.DIESEL) {
            economy.setDieselPrice(pricePerLitre);
        } else {
            economy.setPetrolPrice(pricePerLitre);
        }
    }

    public synchronized double getSellingPrice(
            VehicleServiceEconomy.FuelType type) {

        if (type == null) return 0;

        if (type == VehicleServiceEconomy.FuelType.DIESEL) {
            return economy.getDieselPrice();
        }

        return economy.getPetrolPrice();
    }

    public synchronized void setPurchaseCost(
            VehicleServiceEconomy.FuelType type,
            double costPerLitre) {

        if (type == null || !validPrice(costPerLitre)) return;

        economy.setFuelStockCost(type, costPerLitre);
    }

    // FUEL STOCK

    public synchronized boolean restockFuel(
            VehicleServiceEconomy.FuelType type,
            double litres) {

        if (!operational || type == null
                || !validPositive(litres)) {
            return false;
        }

        return economy.restockFuel(type, litres);
    }

    public synchronized double getStockLitres(
            VehicleServiceEconomy.FuelType type) {

        return economy.getFuelStock(type);
    }

    public synchronized double getStockValue(
            VehicleServiceEconomy.FuelType type) {

        return economy.getFuelInventoryValue(type);
    }

    public synchronized double getTotalStockLitres() {
        return getStockLitres(
                VehicleServiceEconomy.FuelType.DIESEL)
                + getStockLitres(
                VehicleServiceEconomy.FuelType.PETROL);
    }

    // FUEL SALES

    public synchronized FuelReceipt sellFuel(
            VehicleServiceEconomy.FuelType type,
            double litres) {

        if (!operational || pumpCount <= 0
                || type == null || !validPositive(litres)) {
            return null;
        }

        double available = economy.getFuelStock(type);

        if (available < litres) return null;

        double price = getSellingPrice(type);
        double total = price * litres;

        if (!validPrice(total) || total <= 0) return null;

        boolean sold = economy.sellFuel(type, litres);

        if (!sold) return null;

        FuelReceipt receipt = new FuelReceipt(
                nextReceiptId++,
                type,
                litres,
                price,
                total
        );

        receipts.add(receipt);
        return receipt;
    }

    // RECEIPTS AND REPORTS

    public synchronized List<FuelReceipt> getReceipts() {
        return Collections.unmodifiableList(
                new ArrayList<FuelReceipt>(receipts));
    }

    public synchronized int getTotalSalesCount() {
        return receipts.size();
    }

    public synchronized double getTotalLitresSold() {
        double total = 0;

        for (FuelReceipt receipt : receipts) {
            total += receipt.getLitres();
        }

        return total;
    }

    public synchronized double getTotalSalesRevenue() {
        double total = 0;

        for (FuelReceipt receipt : receipts) {
            total += receipt.getTotalAmount();
        }

        return total;
    }

    public synchronized FuelReceipt findReceipt(long receiptId) {
        for (FuelReceipt receipt : receipts) {
            if (receipt.getReceiptId() == receiptId) {
                return receipt;
            }
        }

        return null;
    }

    private boolean validPositive(double value) {
        return !Double.isNaN(value)
                && !Double.isInfinite(value)
                && value > 0;
    }

    private boolean validPrice(double value) {
        return !Double.isNaN(value)
                && !Double.isInfinite(value)
                && value >= 0;
    }
}
