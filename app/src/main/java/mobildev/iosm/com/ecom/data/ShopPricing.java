package mobildev.iosm.com.ecom.data;

import java.util.List;

import mobildev.iosm.com.ecom.Model.Promo;

public final class ShopPricing {
    public static final int VAT_PERCENT = 20;
    public static final int SHIPPING_FEE = 30;
    public static final int FREE_SHIPPING_FROM = 500;
    public static final String PROMO_WELCOME10 = "WELCOME10";
    public static final String PROMO_ATLAS50 = "ATLAS50";
    public static final String PROMO_LIVRAISON = "LIVRAISON";
    public static final String PAYMENT_COD = "cod";

    private ShopPricing() {
    }

    public static Quote quote(int subtotal, String promoCode) {
        return quote(subtotal, promoCode, Promo.defaults());
    }

    public static Quote quote(int subtotal, String promoCode, List<Promo> catalog) {
        Quote quote = new Quote();
        quote.subtotal = Math.max(0, subtotal);
        String code = promoCode == null ? "" : promoCode.trim().toUpperCase();
        quote.promoCode = code;
        boolean freeShipping = false;
        if (code.isEmpty()) {
            quote.promoMessage = "";
        } else {
            Promo promo = find(catalog, code);
            if (promo == null || !promo.isActive()) {
                quote.promoMessage = "Code promo inconnu";
                quote.promoValid = false;
            } else if (Promo.TYPE_PERCENT.equals(promo.getType())) {
                quote.discount = (quote.subtotal * promo.getValue()) / 100;
                quote.promoMessage = promo.describe();
            } else if (Promo.TYPE_AMOUNT.equals(promo.getType())) {
                quote.discount = Math.min(promo.getValue(), quote.subtotal);
                quote.promoMessage = promo.describe();
            } else if (Promo.TYPE_SHIPPING.equals(promo.getType())) {
                freeShipping = true;
                quote.promoMessage = promo.describe();
            } else {
                quote.promoMessage = "Code promo inconnu";
                quote.promoValid = false;
            }
        }
        int afterDiscount = Math.max(0, quote.subtotal - quote.discount);
        if (freeShipping || afterDiscount >= FREE_SHIPPING_FROM) {
            quote.shipping = 0;
            quote.freeShipping = true;
        } else {
            quote.shipping = SHIPPING_FEE;
        }
        quote.vat = (afterDiscount * VAT_PERCENT) / 100;
        quote.total = afterDiscount + quote.shipping + quote.vat;
        return quote;
    }

    private static Promo find(List<Promo> catalog, String code) {
        if (catalog == null) {
            return null;
        }
        for (Promo promo : catalog) {
            if (promo != null && code.equalsIgnoreCase(promo.getCode())) {
                return promo;
            }
        }
        return null;
    }

    public static final class Quote {
        public int subtotal;
        public int discount;
        public int shipping;
        public int vat;
        public int total;
        public String promoCode = "";
        public String promoMessage = "";
        public boolean promoValid = true;
        public boolean freeShipping;
    }
}
