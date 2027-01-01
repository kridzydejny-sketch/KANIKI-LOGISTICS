
package business;

/**
 * KANIKI LOGISTICS
 * CENTRAL BUSINESS MANAGEMENT SYSTEM
 * Java 8 compatible.
 */
public final class BusinessManagementSystem {

    private final VehicleServiceEconomy economy;

    private String companyName;
    private boolean businessActive;

    public BusinessManagementSystem(double startingCapital) {
        economy = new VehicleServiceEconomy(startingCapital);

        companyName = "KANIKI LOGISTICS";
        businessActive = true;
    }

    // COMPANY PROFILE

    public synchronized void setCompanyName(String name) {
        if (name == null || name.trim().length() == 0) {
            return;
        }

        companyName = name.trim();
    }

    public synchronized String getCompanyName() {
        return companyName;
    }

    public synchronized void setBusinessActive(boolean active) {
        businessActive = active;
    }

    public synchronized boolean isBusinessActive() {
        return businessActive;
    }

    // COMPANY CAPITAL

    public synchronized void addCapital(double amount) {
        if (!businessActive) return;

        economy.addCompanyCapital(amount);
    }

    public synchronized double getStartingCapital() {
        return economy.getOpeningCapital();
    }

    public synchronized double getAdditionalCapital() {
        return economy.getAdditionalCapital();
    }

    public synchronized double getTotalCapital() {
        return economy.getTotalCapital();
    }

    public synchronized double getAvailableCash() {
        return economy.getCompanyCash();
    }

    // BUSINESS FINANCIAL PERFORMANCE

    public synchronized double getTotalIncome() {
        return economy.getTotalIncome();
    }

    public synchronized double getTotalExpenses() {
        return economy.getTotalExpenses();
    }

    public synchronized double getNetProfit() {
        return economy.getNetProfit();
    }

    public synchronized double getInventoryValue() {
        return economy.getTotalInventoryValue();
    }

    // BUSINESS OPERATIONS

    public synchronized boolean receiveIncome(
            String description, double amount) {

        if (!businessActive) return false;

        return economy.receiveOtherIncome(description, amount);
    }

    public synchronized boolean payBusinessExpense(
            String description, double amount) {

        if (!businessActive) return false;

        return economy.recordBusinessExpense(description, amount);
    }

    // ECONOMY ACCESS

    public VehicleServiceEconomy getEconomy() {
        return economy;
    }

    public synchronized int getTransactionCount() {
        return economy.getTransactionCount();
    }

    public synchronized boolean hasEnoughCash(double amount) {
        if (Double.isNaN(amount)
                || Double.isInfinite(amount)
                || amount < 0) {
            return false;
        }

        return economy.getCompanyCash() >= amount;
    }
}
