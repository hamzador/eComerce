package mobildev.iosm.com.ecom;

import android.app.Activity;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.Spinner;

import mobildev.iosm.com.ecom.data.ProductQuery;

public final class CatalogFilters {
    private CatalogFilters() {
    }

    public static void bind(Activity activity, final Runnable refresh) {
        Spinner sort = activity.findViewById(R.id.sort_spinner);
        if (sort == null) {
            return;
        }
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                activity, R.array.sort_options, android.R.layout.simple_spinner_dropdown_item);
        sort.setAdapter(adapter);
        AdapterView.OnItemSelectedListener selected = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                refresh.run();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        };
        sort.setOnItemSelectedListener(selected);
        TextWatcher watcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                refresh.run();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        };
        EditText min = activity.findViewById(R.id.min_price);
        EditText max = activity.findViewById(R.id.max_price);
        if (min != null) {
            min.addTextChangedListener(watcher);
        }
        if (max != null) {
            max.addTextChangedListener(watcher);
        }
        CheckBox stock = activity.findViewById(R.id.in_stock_only);
        if (stock != null) {
            stock.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                    refresh.run();
                }
            });
        }
    }

    public static ProductQuery read(Activity activity, String category, String query) {
        ProductQuery filter = ProductQuery.of(category, query);
        Spinner sort = activity.findViewById(R.id.sort_spinner);
        if (sort != null) {
            int position = sort.getSelectedItemPosition();
            if (position == 1) {
                filter.sort = ProductQuery.SORT_PRICE_ASC;
            } else if (position == 2) {
                filter.sort = ProductQuery.SORT_PRICE_DESC;
            } else if (position == 3) {
                filter.sort = ProductQuery.SORT_NEWEST;
            } else if (position == 4) {
                filter.sort = ProductQuery.SORT_STOCK;
            } else {
                filter.sort = ProductQuery.SORT_NAME;
            }
        }
        filter.minPrice = parseOptional(activity.findViewById(R.id.min_price));
        filter.maxPrice = parseOptional(activity.findViewById(R.id.max_price));
        CheckBox stock = activity.findViewById(R.id.in_stock_only);
        filter.inStockOnly = stock != null && stock.isChecked();
        return filter;
    }

    private static Integer parseOptional(EditText field) {
        if (field == null || field.getText() == null) {
            return null;
        }
        String raw = field.getText().toString().trim();
        if (raw.isEmpty()) {
            return null;
        }
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
