
package business;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * KANIKI LOGISTICS
 * VEHICLE DEALERSHIP SYSTEM
 * Java 8 compatible.
 */
public final class VehicleDealershipSystem {

    public enum VehicleCondition {
        BRAND_NEW,
        EXCELLENT,
        GOOD,
        FAIR
    }

    public enum OfferStatus {
        AVAILABLE,
        SOLD,
        WITHDRAWN
    }

    public static final class VehicleOffer {
        private final int id;
        private final String model;
        private final FleetManagementSystem.VehicleType type;
        private final boolean brandNew;
        private final VehicleCondition condition;
        private final double askingPrice;
        private final double minimumPrice;

        private double negotiatedPrice;
        private OfferStatus status;

        private VehicleOffer(
                int id,
                String model,
                FleetManagementSystem.VehicleType type,
                boolean brandNew,
                VehicleCondition condition,
                double askingPrice,
                double minimumPrice) {

            this.id = id;
            this.model = model;
            this.type = type;
            this.brandNew = brandNew;
            this.condition = condition;
            this.askingPrice = askingPrice;
            this.minimumPrice = minimumPrice;
            this.negotiatedPrice = askingPrice;
            this.status = OfferStatus.AVAILABLE;
        }

        public int getId() { return id; }
        public String getModel() { return model; }
        public FleetManagementSystem.VehicleType getType() {
            return type;
        }
        public boolean isBrandNew() { return brandNew; }
        public VehicleCondition getCondition() {
            return condition;
        }
        public double getAskingPrice() { return askingPrice; }
        public double getMinimumPrice() { return minimumPrice; }
        public double getNegotiatedPrice() {
            return negotiatedPrice;
        }
        public OfferStatus getStatus() { return status; }
    }

    private final FleetManagementSystem fleet;

    private final List<VehicleOffer> offers =
            new ArrayList<VehicleOffer>();

    private int nextOfferId = 1;

    public VehicleDealershipSystem(
            FleetManagementSystem fleet) {

        if (fleet == null) {
            throw new IllegalArgumentException(
                    "Fleet management system is required");
        }

        this.fleet = fleet;
    }

    // DEALER INVENTORY

    public synchronized VehicleOffer addOffer(
            String model,
            FleetManagementSystem.VehicleType type,
            boolean brandNew,
            VehicleCondition condition,
            double askingPrice,
            double minimumPrice) {

        if (model == null
                || model.trim().length() == 0
                || type == null
                || condition == null
                || !validPositive(askingPrice)
                || !validPositive(minimumPrice)
                || minimumPrice > askingPrice) {
            return null;
        }

        if (brandNew && condition
                != VehicleCondition.BRAND_NEW) {
            return null;
        }

        if (!brandNew && condition
                == VehicleCondition.BRAND_NEW) {
            return null;
        }

        VehicleOffer offer = new VehicleOffer(
                nextOfferId++,
                model.trim(),
                type,
                brandNew,
                condition,
                askingPrice,
                minimumPrice
        );

        offers.add(offer);
        return offer;
    }

    public synchronized boolean withdrawOffer(int offerId) {
        VehicleOffer offer = findOffer(offerId);

        if (offer == null
                || offer.status != OfferStatus.AVAILABLE) {
            return false;
        }

        offer.status = OfferStatus.WITHDRAWN;
        return true;
    }

    // PRICE NEGOTIATION

    public synchronized boolean negotiatePrice(
            int offerId, double proposedPrice) {

        VehicleOffer offer = findOffer(offerId);

        if (offer == null
                || offer.status != OfferStatus.AVAILABLE
                || !validPositive(proposedPrice)
                || proposedPrice > offer.askingPrice
                || proposedPrice < offer.minimumPrice) {
            return false;
        }

        offer.negotiatedPrice = proposedPrice;
        return true;
    }

    public synchronized void resetNegotiation(int offerId) {
        VehicleOffer offer = findOffer(offerId);

        if (offer == null
                || offer.status != OfferStatus.AVAILABLE) {
            return;
        }

        offer.negotiatedPrice = offer.askingPrice;
    }

    // CASH PURCHASE

    public synchronized FleetManagementSystem.FleetVehicle
            purchaseVehicle(
                    int offerId,
                    String registration) {

        VehicleOffer offer = findOffer(offerId);

        if (offer == null
                || offer.status != OfferStatus.AVAILABLE
                || registration == null
                || registration.trim().length() == 0) {
            return null;
        }

        FleetManagementSystem.FleetVehicle vehicle =
                fleet.purchaseVehicle(
                        offer.model,
                        registration,
                        offer.type,
                        offer.negotiatedPrice
                );

        if (vehicle == null) {
            return null;
        }

        if (!fleet.updateCondition(
                vehicle.getId(),
                getConditionPercentage(offer.condition))) {
            return null;
        }

        offer.status = OfferStatus.SOLD;

        return vehicle;
    }

    // SEARCH AND REPORTS

    public synchronized VehicleOffer findOffer(int offerId) {
        for (VehicleOffer offer : offers) {
            if (offer.id == offerId) {
                return offer;
            }
        }

        return null;
    }

    public synchronized List<VehicleOffer> getAllOffers() {
        return Collections.unmodifiableList(
                new ArrayList<VehicleOffer>(offers));
    }

    public synchronized List<VehicleOffer>
            getAvailableOffers() {

        List<VehicleOffer> available =
                new ArrayList<VehicleOffer>();

        for (VehicleOffer offer : offers) {
            if (offer.status == OfferStatus.AVAILABLE) {
                available.add(offer);
            }
        }

        return Collections.unmodifiableList(available);
    }

    public synchronized int getAvailableOfferCount() {
        int count = 0;

        for (VehicleOffer offer : offers) {
            if (offer.status == OfferStatus.AVAILABLE) {
                count++;
            }
        }

        return count;
    }

    public synchronized int getSoldOfferCount() {
        int count = 0;

        for (VehicleOffer offer : offers) {
            if (offer.status == OfferStatus.SOLD) {
                count++;
            }
        }

        return count;
    }

    private double getConditionPercentage(
            VehicleCondition condition) {

        switch (condition) {
            case BRAND_NEW: return 100.0;
            case EXCELLENT: return 95.0;
            case GOOD: return 80.0;
            case FAIR: return 60.0;
            default: return 100.0;
        }
    }

    private boolean validPositive(double value) {
        return !Double.isNaN(value)
                && !Double.isInfinite(value)
                && value > 0;
    }
}
