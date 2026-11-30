package mobildev.iosm.com.ecom.data;

import org.junit.Before;
import org.junit.Test;

import mobildev.iosm.com.ecom.Model.Cart;
import mobildev.iosm.com.ecom.Model.Order;
import mobildev.iosm.com.ecom.Model.Products;
import mobildev.iosm.com.ecom.Model.Users;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class ShopRepositoryTest {
    private ShopRepository shop;

    @Before
    public void setUp() {
        shop = new ShopRepository(new MemoryPersistence());
    }

    @Test
    public void seedsCatalogAndDemoAccounts() {
        assertEquals(12, shop.getProducts().size());
        assertTrue(shop.login(ShopRepository.DEMO_USER_PHONE, ShopRepository.DEMO_USER_PASSWORD, false).success);
        assertTrue(shop.login(ShopRepository.DEMO_ADMIN_PHONE, ShopRepository.DEMO_ADMIN_PASSWORD, true).success);
    }

    @Test
    public void registerThenLoginCustomer() {
        ShopRepository.Result<Users> created = shop.register("Sara", "0699999999", "secret");
        assertTrue(created.success);
        ShopRepository.Result<Users> login = shop.login("0699999999", "secret", false);
        assertTrue(login.success);
        assertEquals("Sara", login.data.getUsername());
    }

    @Test
    public void rejectDuplicatePhone() {
        ShopRepository.Result<Users> duplicate = shop.register("Other", ShopRepository.DEMO_USER_PHONE, "x");
        assertFalse(duplicate.success);
    }

    @Test
    public void addToCartComputesTotalAndMergesQuantity() {
        Products tee = shop.getProduct("p1");
        assertNotNull(tee);
        assertTrue(shop.addToCart(ShopRepository.DEMO_USER_PHONE, new Cart(tee.getPid(), tee.getPname(), tee.getPrice(), "2", "")).success);
        assertTrue(shop.addToCart(ShopRepository.DEMO_USER_PHONE, new Cart(tee.getPid(), tee.getPname(), tee.getPrice(), "1", "")).success);
        assertEquals(1, shop.getCart(ShopRepository.DEMO_USER_PHONE).size());
        assertEquals(447, shop.cartTotal(ShopRepository.DEMO_USER_PHONE));
    }

    @Test
    public void refusesWhenStockIsInsufficient() {
        Products tee = shop.getProduct("p1");
        tee.setStock(1);
        shop.updateProduct(tee);
        assertFalse(shop.addToCart(ShopRepository.DEMO_USER_PHONE,
                new Cart(tee.getPid(), tee.getPname(), tee.getPrice(), "2", "")).success);
    }

    @Test
    public void quoteAppliesPromoVatAndShipping() {
        ShopPricing.Quote noPromo = ShopPricing.quote(149, "");
        assertEquals(30, noPromo.shipping);
        assertEquals(29, noPromo.vat);
        assertEquals(208, noPromo.total);

        ShopPricing.Quote welcome = ShopPricing.quote(149, "WELCOME10");
        assertEquals(14, welcome.discount);

        ShopPricing.Quote freeShip = ShopPricing.quote(149, "LIVRAISON");
        assertEquals(0, freeShip.shipping);

        ShopPricing.Quote overThreshold = ShopPricing.quote(500, "");
        assertEquals(0, overThreshold.shipping);
    }

    @Test
    public void placeOrderClearsCartKeepsHistoryAndDecrementsStock() {
        Products tee = shop.getProduct("p1");
        int stockBefore = tee.getStock();
        shop.addToCart(ShopRepository.DEMO_USER_PHONE, new Cart(tee.getPid(), tee.getPname(), tee.getPrice(), "1", ""));
        ShopRepository.Result<Order> placed = shop.placeOrder(
                ShopRepository.DEMO_USER_PHONE, "Hamza", "12 Rue Atlas", "Casablanca",
                "30/11/2026", "10:00:00", "WELCOME10", ShopPricing.PAYMENT_COD);
        assertTrue(placed.success);
        assertEquals(0, shop.getCart(ShopRepository.DEMO_USER_PHONE).size());
        assertEquals(1, shop.getOrdersForUser(ShopRepository.DEMO_USER_PHONE).size());
        assertEquals(Order.STATE_PENDING, placed.data.getState());
        assertEquals(ShopPricing.PAYMENT_COD, placed.data.getPaymentMethod());
        assertEquals(stockBefore - 1, shop.getProduct("p1").getStock());
        assertTrue(shop.shipOrder(placed.data.getOid()));
        assertEquals(Order.STATE_SHIPPED, shop.getOrder(placed.data.getOid()).getState());
        assertTrue(shop.deliverOrder(placed.data.getOid()));
        assertEquals(Order.STATE_DELIVERED, shop.getOrder(placed.data.getOid()).getState());
    }

    @Test
    public void searchAndCategoryFilter() {
        assertEquals(1, shop.getProducts("tshirts", null).size());
        assertEquals(1, shop.getProducts(null, "ordinateur").size());
        assertEquals(0, shop.getProducts("tshirts", "ordinateur").size());
    }

    @Test
    public void adminCanAddUpdateAndDeleteProduct() {
        Products extra = new Products("Chapeau bleu", "Chapeau en laine", "75", "drawable:hats",
                "hats", "p-new", "30/11/2026", "11:00:00", 4);
        assertTrue(shop.addProduct(extra).success);
        extra.setPrice("80");
        extra.setStock(9);
        assertTrue(shop.updateProduct(extra).success);
        assertEquals("80", shop.getProduct("p-new").getPrice());
        assertEquals(9, shop.getProduct("p-new").getStock());
        assertTrue(shop.deleteProduct("p-new"));
        assertEquals(12, shop.getProducts().size());
    }

    @Test
    public void filterOrdersAndDailyRevenue() {
        Products tee = shop.getProduct("p1");
        shop.addToCart(ShopRepository.DEMO_USER_PHONE, new Cart(tee.getPid(), tee.getPname(), tee.getPrice(), "1", ""));
        ShopRepository.Result<Order> placed = shop.placeOrder(
                ShopRepository.DEMO_USER_PHONE, "Hamza", "12 Rue Atlas", "Casablanca",
                "30/11/2026", "10:00:00", "", ShopPricing.PAYMENT_COD);
        assertEquals(1, shop.getOrders(Order.STATE_PENDING).size());
        assertEquals(0, shop.getOrders(Order.STATE_SHIPPED).size());
        int revenue = shop.revenueForDate("30/11/2026");
        assertEquals(ShopRepository.parsePrice(placed.data.getTotalAmount()), revenue);
        assertEquals(0, shop.revenueForDate("01/01/2020"));
    }

    @Test
    public void resetPasswordThenLogin() {
        assertTrue(shop.resetPassword(ShopRepository.DEMO_USER_PHONE, "newpass").success);
        assertFalse(shop.login(ShopRepository.DEMO_USER_PHONE, ShopRepository.DEMO_USER_PASSWORD, false).success);
        assertTrue(shop.login(ShopRepository.DEMO_USER_PHONE, "newpass", false).success);
    }

    @Test
    public void parsePriceIgnoresCurrencySuffix() {
        assertEquals(199, ShopRepository.parsePrice("199 DH"));
        assertEquals(3, ShopRepository.parseQuantity("Quantity = 3"));
        assertEquals(597, ShopRepository.lineTotal(new Cart("p", "n", "199", "3", "")));
    }

    @Test
    public void persistAcrossReload() {
        MemoryPersistence persistence = new MemoryPersistence();
        ShopRepository first = new ShopRepository(persistence);
        first.register("Nour", "0688888888", "pw");
        first.addToCart("0688888888", new Cart("p1", "Tee-shirt coton classique", "149", "1", ""));
        ShopRepository reloaded = new ShopRepository(persistence);
        assertTrue(reloaded.login("0688888888", "pw", false).success);
        assertEquals(149, reloaded.cartTotal("0688888888"));
    }
}
