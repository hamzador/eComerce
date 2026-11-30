package mobildev.iosm.com.ecom.data;

public class ProductQuery {
    public static final String SORT_NAME = "name";
    public static final String SORT_PRICE_ASC = "price_asc";
    public static final String SORT_PRICE_DESC = "price_desc";
    public static final String SORT_NEWEST = "newest";
    public static final String SORT_STOCK = "stock";

    public String category;
    public String query;
    public Integer minPrice;
    public Integer maxPrice;
    public String sort = SORT_NAME;
    public boolean inStockOnly;

    public static ProductQuery of(String category, String query) {
        ProductQuery filter = new ProductQuery();
        filter.category = category;
        filter.query = query;
        return filter;
    }
}
