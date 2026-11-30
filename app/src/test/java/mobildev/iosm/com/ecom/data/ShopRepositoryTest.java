package mobildev.iosm.com.ecom.data;

import org.junit.Before;
import org.junit.Test;

import java.util.List;

import mobildev.iosm.com.ecom.Model.Cart;
import mobildev.iosm.com.ecom.Model.Order;
import mobildev.iosm.com.ecom.Model.Products;
import mobildev.iosm.com.ecom.Model.Promo;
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

    @Test
    public void relatedProductsShareCategory() {
        List<Products> related = shop.getRelated("p1", 4);
        assertFalse(related.isEmpty());
        Products extra = new Products("Tee sport", "Autre tee", "99", "drawable:tshirts",
                "tshirts", "p-rel", "11/03/2026", "10:00:00", 3);
        assertTrue(shop.addProduct(extra).success);
        related = shop.getRelated("p1", 4);
        assertEquals("p-rel", related.get(0).getPid());
    }

    @Test
    public void reviewsAndAverageRating() {
        assertEquals(1, shop.getReviews("p1").size());
        assertEquals(5f, shop.averageRating("p1"), 0.01f);
        assertTrue(shop.addReview(ShopRepository.DEMO_USER_PHONE, "p1", 3, "Correct", "01/04/2026").success);
        assertEquals(1, shop.getReviews("p1").size());
        assertEquals(3f, shop.averageRating("p1"), 0.01f);
    }

    @Test
    public void favoritesAndAddressesAndCancelRestoreStock() {
        assertTrue(shop.toggleFavorite(ShopRepository.DEMO_USER_PHONE, "p1"));
        assertTrue(shop.isFavorite(ShopRepository.DEMO_USER_PHONE, "p1"));
        assertEquals(1, shop.getFavoriteProducts(ShopRepository.DEMO_USER_PHONE).size());
        assertFalse(shop.toggleFavorite(ShopRepository.DEMO_USER_PHONE, "p1"));
        assertEquals(0, shop.getFavoriteProducts(ShopRepository.DEMO_USER_PHONE).size());

        assertEquals(1, shop.getAddresses(ShopRepository.DEMO_USER_PHONE).size());
        assertTrue(shop.addAddress(ShopRepository.DEMO_USER_PHONE, "Bureau", "1 Bd Zerktouni", "Casablanca").success);
        assertEquals(2, shop.getAddresses(ShopRepository.DEMO_USER_PHONE).size());

        Products tee = shop.getProduct("p1");
        int stockBefore = tee.getStock();
        shop.addToCart(ShopRepository.DEMO_USER_PHONE, new Cart(tee.getPid(), tee.getPname(), tee.getPrice(), "2", "", "M", "Noir"));
        ShopRepository.Result<Order> placed = shop.placeOrder(
                ShopRepository.DEMO_USER_PHONE, "Hamza", "12 Rue Atlas", "Casablanca",
                "30/11/2026", "10:00:00");
        assertTrue(placed.success);
        assertEquals(stockBefore - 2, shop.getProduct("p1").getStock());
        assertTrue(shop.cancelOrder(placed.data.getOid(), ShopRepository.DEMO_USER_PHONE).success);
        assertEquals(Order.STATE_CANCELLED, shop.getOrder(placed.data.getOid()).getState());
        assertEquals(stockBefore, shop.getProduct("p1").getStock());
        assertEquals(0, shop.revenueForDate("30/11/2026"));
    }

    @Test
    public void catalogFiltersAndSort() {
        ProductQuery query = new ProductQuery();
        query.minPrice = 400;
        query.sort = ProductQuery.SORT_PRICE_ASC;
        List<Products> expensive = shop.getProducts(query);
        assertEquals(3, expensive.size());
        assertEquals("p9", expensive.get(0).getPid());

        query = new ProductQuery();
        query.sort = ProductQuery.SORT_PRICE_DESC;
        assertEquals("p10", shop.getProducts(query).get(0).getPid());

        Products laptop = shop.getProduct("p10");
        laptop.setStock(0);
        shop.updateProduct(laptop);
        query = new ProductQuery();
        query.inStockOnly = true;
        assertEquals(11, shop.getProducts(query).size());
    }

    @Test
    public void adminPromosLowStockRevenueAndCsv() {
        List<Products> low = shop.getLowStock();
        assertEquals(2, low.size());
        assertEquals("p10", low.get(0).getPid());

        Promo extra = new Promo("ETE20", Promo.TYPE_PERCENT, 20, "Été −20 %");
        assertTrue(shop.savePromo(extra).success);
        ShopPricing.Quote quote = ShopPricing.quote(200, "ETE20", shop.getPromos());
        assertEquals(40, quote.discount);

        Products tee = shop.getProduct("p1");
        shop.addToCart(ShopRepository.DEMO_USER_PHONE, new Cart(tee.getPid(), tee.getPname(), tee.getPrice(), "1", ""));
        ShopRepository.Result<Order> placed = shop.placeOrder(
                ShopRepository.DEMO_USER_PHONE, "Hamza", "12 Rue Atlas", "Casablanca",
                "30/11/2026", "10:00:00");
        assertTrue(placed.success);
        assertEquals(ShopRepository.parsePrice(placed.data.getTotalAmount()),
                shop.revenueBetween("01/11/2026", "30/11/2026"));
        String csv = shop.exportOrdersCsv();
        assertTrue(csv.contains(placed.data.getOid()));
        assertTrue(csv.contains("Casablanca"));
    }
}
