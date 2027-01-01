
package business;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * KANIKI LOGISTICS
 * Vehicle Service and Business Economy
 * Java 8 compatible.
 *
 * Logical business simulation.
 * Actual 3D buildings, pumps, mechanics and wash equipment
 * require a separate ITsMagic engine integration.
 */
public class VehicleServiceEconomy {

    public enum TransactionType {
        FUEL_PURCHASE,
        GARAGE_REPAIR,
        CAR_WASH
    }

    public enum FuelType {
        DIESEL,
        PETROL
    }

    public enum WashType {
        EXTERIOR,
        INTERIOR,
        FULL_WASH,
        PREMIUM_WASH
    }

    public enum RepairType {
        ENGINE_SERVICE,
        OIL_CHANGE,
        BRAKE_REPAIR,
        TYRE_REPAIR,
        SUSPENSION_REPAIR,
        ELECTRICAL_REPAIR,
        GENERAL_REPAIR
    }

    public static final class Transaction {
        private final long id;
        private final TransactionType type;
        private final String description;
        private final double amount;
        private final long timestamp;

        private Transaction(long id, TransactionType type,
                            String description, double amount,
                            long timestamp) {
            this.id = id;
            this.type = type;
            this.description = description;
            this.amount = amount;
            this.timestamp = timestamp;
        }

        public long getId() { return id; }
        public TransactionType getType() { return type; }
        public String getDescription() { return description; }
        public double getAmount() { return amount; }
        public long getTimestamp() { return timestamp; }
    }

    private final List<Transaction> transactions =
            new ArrayList<Transaction>();

    private double companyCash = 0;
    private double totalIncome = 0;
    private double totalExpenses = 0;

    private double dieselPricePerLitre = 3200;
    private double petrolPricePerLitre = 3100;

    private double exteriorWashPrice = 15000;
    private double interiorWashPrice = 20000;
    private double fullWashPrice = 30000;
    private double premiumWashPrice = 50000;

    private double engineServicePrice = 250000;
    private double oilChangePrice = 180000;
    private double brakeRepairPrice = 200000;
    private double tyreRepairPrice = 100000;
    private double suspensionRepairPrice = 350000;
    private double electricalRepairPrice = 150000;
    private double generalRepairPrice = 100000;

    private long nextTransactionId = 1;

    public VehicleServiceEconomy(double startingCash) {
        if (startingCash < 0) {
            throw new IllegalArgumentException(
                    "Starting cash cannot be negative");
        }
        companyCash = startingCash;
    }

    // ---------------- FUEL STATION ----------------

    public boolean buyFuel(FuelType type, double litres) {
        if (type == null || litres <= 0) return false;

        double price = type == FuelType.DIESEL
                ? dieselPricePerLitre
                : petrolPricePerLitre;

        double cost = price * litres;

        if (!canAfford(cost)) return false;

        companyCash -= cost;
        totalExpenses += cost;

        record(TransactionType.FUEL_PURCHASE,
                type.name() + " " + litres + " litres",
                cost);

        return true;
    }

    public void setDieselPrice(double price) {
        if (price > 0) dieselPricePerLitre = price;
    }

    public void setPetrolPrice(double price) {
        if (price > 0) petrolPricePerLitre = price;
    }

    public double getDieselPrice() {
        return dieselPricePerLitre;
    }

    public double getPetrolPrice() {
        return petrolPricePerLitre;
    }

    // ---------------- GARAGE ----------------

    public boolean repairVehicle(RepairType type) {
        if (type == null) return false;

        double cost;

        switch (type) {
            case ENGINE_SERVICE:
                cost = engineServicePrice;
                break;
            case OIL_CHANGE:
                cost = oilChangePrice;
                break;
            case BRAKE_REPAIR:
                cost = brakeRepairPrice;
                break;
            case TYRE_REPAIR:
                cost = tyreRepairPrice;
                break;
            case SUSPENSION_REPAIR:
                cost = suspensionRepairPrice;
                break;
            case ELECTRICAL_REPAIR:
                cost = electricalRepairPrice;
                break;
            case GENERAL_REPAIR:
                cost = generalRepairPrice;
                break;
            default:
                return false;
        }

        if (!canAfford(cost)) return false;

        companyCash -= cost;
        totalExpenses += cost;

        record(TransactionType.GARAGE_REPAIR,
                type.name(), cost);

        return true;
    }

    public void setRepairPrice(RepairType type, double price) {
        if (type == null || price < 0) return;

        switch (type) {
            case ENGINE_SERVICE:
                engineServicePrice = price;
                break;
            case OIL_CHANGE:
                oilChangePrice = price;
                break;
            case BRAKE_REPAIR:
                brakeRepairPrice = price;
                break;
            case TYRE_REPAIR:
                tyreRepairPrice = price;
                break;
            case SUSPENSION_REPAIR:
                suspensionRepairPrice = price;
                break;
            case ELECTRICAL_REPAIR:
                electricalRepairPrice = price;
                break;
            case GENERAL_REPAIR:
                generalRepairPrice = price;
                break;
        }
    }

    // ---------------- CAR WASH ----------------

    public boolean washVehicle(WashType type) {
        if (type == null) return false;

        double cost;

        switch (type) {
            case EXTERIOR:
                cost = exteriorWashPrice;
                break;
            case INTERIOR:
                cost = interiorWashPrice;
                break;
            case FULL_WASH:
                cost = fullWashPrice;
                break;
            case PREMIUM_WASH:
                cost = premiumWashPrice;
                break;
            default:
                return false;
        }

        if (!canAfford(cost)) return false;

        companyCash -= cost;
        totalExpenses += cost;

        record(TransactionType.CAR_WASH,
                type.name(), cost);

        return true;
    }

    public void setWashPrice(WashType type, double price) {
        if (type == null || price < 0) return;

        switch (type) {
            case EXTERIOR:
                exteriorWashPrice = price;
                break;
            case INTERIOR:
                interiorWashPrice = price;
                break;
            case FULL_WASH:
                fullWashPrice = price;
                break;
            case PREMIUM_WASH:
                premiumWashPrice = price;
                break;
        }
    }

    // ---------------- COMPANY FINANCES ----------------

    public void addCompanyCapital(double amount) {
        if (amount <= 0) return;

        companyCash += amount;
        totalIncome += amount;

        record(TransactionType.GARAGE_REPAIR,
                "Company capital added", -amount);
    }

    public void receiveIncome(String description, double amount) {
        if (amount <= 0) return;

        companyCash += amount;
        totalIncome += amount;

        record(TransactionType.CAR_WASH,
                description, -amount);
    }

    private boolean canAfford(double amount) {
        return amount >= 0 && companyCash >= amount;
    }

    private void record(TransactionType type,
                        String description, double amount) {
        transactions.add(new Transaction(
                nextTransactionId++,
                type,
                description,
                amount,
                System.currentTimeMillis()
        ));
    }

    // ---------------- REPORTS ----------------

    public double getCompanyCash() {
        return companyCash;
    }

    public double getTotalIncome() {
        return totalIncome;
    }

    public double getTotalExpenses() {
        return totalExpenses;
    }

    public double getNetProfit() {
        return totalIncome - totalExpenses;
    }

    public int getTransactionCount() {
        return transactions.size();
    }

    public List<Transaction> getTransactions() {
        return Collections.unmodifiableList(transactions);
    }
}
