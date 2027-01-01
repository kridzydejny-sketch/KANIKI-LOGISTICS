package business;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * KANIKI LOGISTICS
 * Business Economy and Vehicle Services
 * Java 8 compatible.
 *
 * Financial logic only. Not yet connected to 3D engine.
 */
public class VehicleServiceEconomy {

    public enum TransactionType {
        CAPITAL_INJECTION,
        FUEL_PURCHASE,
        FUEL_STOCK_PURCHASE,
        FUEL_SALE,
        GARAGE_REPAIR,
        GARAGE_SERVICE_INCOME,
        CAR_WASH_EXPENSE,
        CAR_WASH_INCOME,
        OTHER_OPERATING_INCOME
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
        private final boolean income;
        private final long timestamp;

        private Transaction(long id, TransactionType type,
                            String description, double amount,
                            boolean income, long timestamp) {
            this.id = id;
            this.type = type;
            this.description = description;
            this.amount = amount;
            this.income = income;
            this.timestamp = timestamp;
        }

        public long getId() { return id; }
        public TransactionType getType() { return type; }
        public String getDescription() { return description; }
        public double getAmount() { return amount; }
        public boolean isIncome() { return income; }
        public long getTimestamp() { return timestamp; }
    }

    private final List<Transaction> transactions =
            new ArrayList<Transaction>();

    private double companyCash;
    private double openingCapital;
    private double additionalCapital;
    private double operatingIncome;
    private double operatingExpenses;

    private double dieselSellingPrice = 3200;
    private double petrolSellingPrice = 3100;

    private double dieselStockCost = 0;
    private double petrolStockCost = 0;

    private double dieselStockLitres = 0;
    private double petrolStockLitres = 0;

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
        openingCapital = startingCash;
    }

    // ----------- CAPITAL -----------

    public void addCompanyCapital(double amount) {
        if (!isValidAmount(amount)) return;

        companyCash += amount;
        additionalCapital += amount;

        record(TransactionType.CAPITAL_INJECTION,
                "Additional company capital", amount, false);
    }

    // ----------- FUEL PRICES -----------

    public void setDieselPrice(double price) {
        if (price > 0) dieselSellingPrice = price;
    }

    public void setPetrolPrice(double price) {
        if (price > 0) petrolSellingPrice = price;
    }

    public void setFuelStockCost(FuelType type, double costPerLitre) {
        if (type == null || costPerLitre <= 0) return;

        if (type == FuelType.DIESEL) {
            dieselStockCost = costPerLitre;
        } else {
            petrolStockCost = costPerLitre;
        }
    }

    public double getDieselPrice() {
        return dieselSellingPrice;
    }

    public double getPetrolPrice() {
        return petrolSellingPrice;
    }

    // ----------- COMPANY VEHICLE FUEL -----------

    public boolean buyFuel(FuelType type, double litres) {
        if (type == null || !isValidAmount(litres)) return false;

        double price = type == FuelType.DIESEL
                ? dieselSellingPrice : petrolSellingPrice;

        double cost = price * litres;

        if (!canAfford(cost)) return false;

        companyCash -= cost;
        operatingExpenses += cost;

        record(TransactionType.FUEL_PURCHASE,
                "Company vehicle fuel: " + type.name()
                + ", " + litres + " litres", cost, false);

        return true;
    }

    // ----------- FUEL STATION STOCK -----------

    public boolean restockFuel(FuelType type, double litres) {
        if (type == null || !isValidAmount(litres)) return false;

        double costPerLitre = type == FuelType.DIESEL
                ? dieselStockCost : petrolStockCost;

        if (costPerLitre <= 0) return false;

        double cost = costPerLitre * litres;

        if (!canAfford(cost)) return false;

        companyCash -= cost;
        operatingExpenses += cost;

        if (type == FuelType.DIESEL) {
            dieselStockLitres += litres;
        } else {
            petrolStockLitres += litres;
        }

        record(TransactionType.FUEL_STOCK_PURCHASE,
                "Fuel station stock: " + type.name()
                + ", " + litres + " litres", cost, false);

        return true;
    }

    public boolean sellFuel(FuelType type, double litres) {
        if (type == null || !isValidAmount(litres)) return false;

        double stock = type == FuelType.DIESEL
                ? dieselStockLitres : petrolStockLitres;

        if (stock < litres) return false;

        double price = type == FuelType.DIESEL
                ? dieselSellingPrice : petrolSellingPrice;

        double revenue = price * litres;

        if (type == FuelType.DIESEL) {
            dieselStockLitres -= litres;
        } else {
            petrolStockLitres -= litres;
        }

        companyCash += revenue;
        operatingIncome += revenue;

        record(TransactionType.FUEL_SALE,
                "Fuel sold: " + type.name()
                + ", " + litres + " litres", revenue, true);

        return true;
    }

    public double getFuelStock(FuelType type) {
        if (type == null) return 0;

        return type == FuelType.DIESEL
                ? dieselStockLitres : petrolStockLitres;
    }

    // ----------- GARAGE EXPENSES -----------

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

        return payExpense(TransactionType.GARAGE_REPAIR,
                type.name(), cost);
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

    // ----------- GARAGE CUSTOMER INCOME -----------

    public boolean receiveGaragePayment(String description,
                                        double amount) {
        return receiveIncome(
                TransactionType.GARAGE_SERVICE_INCOME,
                description, amount);
    }

    // ----------- CAR WASH -----------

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

        return payExpense(TransactionType.CAR_WASH_EXPENSE,
                "Company vehicle wash: " + type.name(), cost);
    }

    public boolean receiveWashPayment(String description,
                                      double amount) {
        return receiveIncome(
                TransactionType.CAR_WASH_INCOME,
                description, amount);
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

    // ----------- OTHER BUSINESS INCOME -----------

    public boolean receiveOtherIncome(String description,
                                      double amount) {
        return receiveIncome(
                TransactionType.OTHER_OPERATING_INCOME,
                description, amount);
    }

    private boolean receiveIncome(TransactionType type,
                                  String description,
                                  double amount) {
        if (!isValidAmount(amount)) return false;

        companyCash += amount;
        operatingIncome += amount;

        record(type, description, amount, true);
        return true;
    }

    private boolean payExpense(TransactionType type,
                               String description,
                               double amount) {
        if (!isValidAmount(amount) || !canAfford(amount)) {
            return false;
        }

        companyCash -= amount;
        operatingExpenses += amount;

        record(type, description, amount, false);
        return true;
    }

    private boolean isValidAmount(double amount) {
        return !Double.isNaN(amount)
                && !Double.isInfinite(amount)
                && amount > 0;
    }

    private boolean canAfford(double amount) {
        return amount >= 0
                && !Double.isNaN(amount)
                && !Double.isInfinite(amount)
                && companyCash >= amount;
    }

    private void record(TransactionType type,
                        String description,
                        double amount,
                        boolean income) {
        transactions.add(new Transaction(
                nextTransactionId++,
                type,
                description == null ? "" : description,
                amount,
                income,
                System.currentTimeMillis()
        ));
    }

    // ----------- FINANCIAL REPORTS -----------

    public double getCompanyCash() {
        return companyCash;
    }

    public double getOpeningCapital() {
        return openingCapital;
    }

    public double getAdditionalCapital() {
        return additionalCapital;
    }

    public double getTotalCapital() {
        return openingCapital + additionalCapital;
    }

    public double getTotalIncome() {
        return operatingIncome;
    }

    public double getTotalExpenses() {
        return operatingExpenses;
    }

    public double getNetProfit() {
        return operatingIncome - operatingExpenses;
    }

    public int getTransactionCount() {
        return transactions.size();
    }

    public List<Transaction> getTransactions() {
        return Collections.unmodifiableList(transactions);
    }
}
