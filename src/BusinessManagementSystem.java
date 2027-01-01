
package business;

/**
 * KANIKI LOGISTICS
 * BUSINESS MANAGEMENT SYSTEM
 * Java 8 compatible.
 *
 * Connects the company's business operations
 * to the financial economy system.
 */
public final class BusinessManagementSystem {

    private final VehicleServiceEconomy economy;

    private boolean businessActive;

    public BusinessManagementSystem(double startingCapital) {
        economy = new VehicleServiceEconomy(startingCapital);
        businessActive = true;
    }

    // -------- BUSINESS STATUS --------

    public boolean isBusinessActive() {
        return businessActive;
    }

    public void closeBusiness() {
        businessActive = false;
    }

    public void reopenBusiness() {
        businessActive = true;
    }

    // -------- COMPANY CAPITAL --------

    public void addCapital(double amount) {
        if (!businessActive) return;
        economy.addCompanyCapital(amount);
    }

    // -------- FUEL STATION --------

    public boolean setFuelStockCost(
            VehicleServiceEconomy.FuelType type,
            double costPerLitre) {
        if (!businessActive) return false;
        if (type == null || costPerLitre <= 0) return false;

        economy.setFuelStockCost(type, costPerLitre);
        return true;
    }

    public boolean restockFuel(
            VehicleServiceEconomy.FuelType type,
            double litres) {
        if (!businessActive) return false;
        return economy.restockFuel(type, litres);
    }

    public boolean sellFuel(
            VehicleServiceEconomy.FuelType type,
            double litres) {
        if (!businessActive) return false;
        return economy.sellFuel(type, litres);
    }

    public void setFuelSellingPrice(
            VehicleServiceEconomy.FuelType type,
            double price) {
        if (!businessActive || type == null || price <= 0) return;

        if (type == VehicleServiceEconomy.FuelType.DIESEL) {
            economy.setDieselPrice(price);
        } else {
            economy.setPetrolPrice(price);
        }
    }

    public double getFuelStock(
            VehicleServiceEconomy.FuelType type) {
        return economy.getFuelStock(type);
    }

    // -------- COMPANY VEHICLES --------

    public boolean purchaseVehicleFuel(
            VehicleServiceEconomy.FuelType type,
            double litres) {
        if (!businessActive) return false;
        return economy.buyFuel(type, litres);
    }

    // -------- GARAGE --------

    public boolean repairCompanyVehicle(
            VehicleServiceEconomy.RepairType repair) {
        if (!businessActive) return false;
        return economy.repairVehicle(repair);
    }

    public boolean receiveGarageIncome(
            String serviceDescription,
            double amount) {
        if (!businessActive) return false;

        return economy.receiveGaragePayment(
                serviceDescription, amount);
    }

    public void setGarageRepairPrice(
            VehicleServiceEconomy.RepairType repair,
            double price) {
        if (!businessActive) return;
        economy.setRepairPrice(repair, price);
    }

    // -------- CAR WASH --------

    public boolean washCompanyVehicle(
            VehicleServiceEconomy.WashType washType) {
        if (!businessActive) return false;
        return economy.washVehicle(washType);
    }

    public boolean receiveCarWashIncome(
            String washDescription,
            double amount) {
        if (!businessActive) return false;

        return economy.receiveWashPayment(
                washDescription, amount);
    }

    public void setCarWashPrice(
            VehicleServiceEconomy.WashType washType,
            double price) {
        if (!businessActive) return;
        economy.setWashPrice(washType, price);
    }

    // -------- OTHER BUSINESS INCOME --------

    public boolean receiveBusinessIncome(
            String description,
            double amount) {
        if (!businessActive) return false;

        return economy.receiveOtherIncome(
                description, amount);
    }

    // -------- FINANCIAL DASHBOARD --------

    public DashboardReport getDashboardReport() {
        return new DashboardReport(
                economy.getCompanyCash(),
                economy.getTotalCapital(),
                economy.getTotalIncome(),
                economy.getTotalExpenses(),
                economy.getNetProfit(),
                economy.getTransactionCount(),
                economy.getFuelStock(
                        VehicleServiceEconomy.FuelType.DIESEL),
                economy.getFuelStock(
                        VehicleServiceEconomy.FuelType.PETROL),
                businessActive
        );
    }

    public VehicleServiceEconomy getEconomy() {
        return economy;
    }

    // -------- REPORT DATA --------

    public static final class DashboardReport {

        private final double cash;
        private final double totalCapital;
        private final double income;
        private final double expenses;
        private final double profit;
        private final int transactionCount;
        private final double dieselStock;
        private final double petrolStock;
        private final boolean active;

        private DashboardReport(
                double cash,
                double totalCapital,
                double income,
                double expenses,
                double profit,
                int transactionCount,
                double dieselStock,
                double petrolStock,
                boolean active) {

            this.cash = cash;
            this.totalCapital = totalCapital;
            this.income = income;
            this.expenses = expenses;
            this.profit = profit;
            this.transactionCount = transactionCount;
            this.dieselStock = dieselStock;
            this.petrolStock = petrolStock;
            this.active = active;
        }

        public double getCash() { return cash; }

        public double getTotalCapital() {
            return totalCapital;
        }

        public double getIncome() { return income; }

        public double getExpenses() { return expenses; }

        public double getProfit() { return profit; }

        public int getTransactionCount() {
            return transactionCount;
        }

        public double getDieselStock() {
            return dieselStock;
        }

        public double getPetrolStock() {
            return petrolStock;
        }

        public boolean isActive() { return active; }
    }
}
