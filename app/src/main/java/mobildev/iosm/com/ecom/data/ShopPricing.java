package mobildev.iosm.com.ecom.data;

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
        Quote quote = new Quote();
        quote.subtotal = Math.max(0, subtotal);
        String code = promoCode == null ? "" : promoCode.trim().toUpperCase();
        quote.promoCode = code;
        boolean freeShipping = false;
        if (code.isEmpty()) {
            quote.promoMessage = "";
        } else if (PROMO_WELCOME10.equals(code)) {
            quote.discount = quote.subtotal / 10;
            quote.promoMessage = "Code WELCOME10 : −10 %";
        } else if (PROMO_ATLAS50.equals(code)) {
            quote.discount = Math.min(50, quote.subtotal);
            quote.promoMessage = "Code ATLAS50 : −50 DH";
        } else if (PROMO_LIVRAISON.equals(code)) {
            freeShipping = true;
            quote.promoMessage = "Code LIVRAISON : frais de port offerts";
        } else {
            quote.promoMessage = "Code promo inconnu";
            quote.promoValid = false;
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
