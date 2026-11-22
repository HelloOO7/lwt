package cz.spojenka.lwt.demoapp;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.IntentCompat;
import cz.dpp.praguepublictransport.LitackaUtils;
import cz.spojenka.android.ui.activity.BaseActivity;
import cz.spojenka.android.ui.helpers.EdgeToEdgeSupport;
import cz.spojenka.android.ui.resources.CurrencyFormat;
import cz.spojenka.android.util.ViewUtils;
import cz.spojenka.lwt.demoapp.databinding.ActivityTicketPurchaseBinding;
import cz.spojenka.lwt.demoapp.databinding.ProductChoiceViewBinding;
import cz.spojenka.lwt.ticketing.api.ProductCategory;
import cz.spojenka.lwt.ticketing.api.ProductResponse;

public class TicketPurchaseActivity extends BaseActivity {

    public static final String EXTRA_PRODUCTS = TicketPurchaseActivity.class.getName() + ".EXTRA_PRODUCTS";

    private ActivityTicketPurchaseBinding binding;

    public static Intent newIntent(Context context, List<ProductResponse> productOptions) {
        return new Intent(context, TicketPurchaseActivity.class)
                .putExtra(EXTRA_PRODUCTS, productOptions.toArray(new ProductResponse[0]));
    }

    private final List<ProductChoiceViewController> choiceViews = new ArrayList<>();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityTicketPurchaseBinding.inflate(getLayoutInflater());
        setContentView(ViewUtils.wrapInScrollView(binding.getRoot()));

        ProductResponse[] products = IntentCompat.getSerializableExtra(getIntent(), EXTRA_PRODUCTS, ProductResponse[].class);
        Objects.requireNonNull(products);

        Arrays.sort(products, Comparator.comparing(this::getProductCatPriority));

        for (ProductResponse prod : products) {
            var vc = new ProductChoiceViewController(prod, savedInstanceState);
            choiceViews.add(vc);
            View outView = vc.getRoot();
            ViewGroup.MarginLayoutParams lp = new ViewGroup.MarginLayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            int horiMargin = getResources().getDimensionPixelSize(R.dimen.activity_horizontal_margin);
            lp.setMarginStart(horiMargin);
            lp.setMarginEnd(horiMargin);
            if (prod != products[0]) {
                lp.topMargin = getResources().getDimensionPixelSize(R.dimen.item_margin_normal);
            }
            EdgeToEdgeSupport.installInsets(outView, EdgeToEdgeSupport.SIDE_HORIZONTAL);
            binding.getRoot().addView(outView, binding.getRoot().getChildCount() - 2, lp);
        }

        updatePriceButton();
    }

    private void updatePriceButton() {
        float price = calcPurchasePrice();
        if (price == 0) {
            binding.btnPurchase.setEnabled(false);
            binding.btnPurchase.setText(R.string.ticket_purchase_button_text_blank);
        } else {
            binding.btnPurchase.setEnabled(true);
            binding.btnPurchase.setText(getString(R.string.ticket_purchase_button_text_format, CurrencyFormat.formatCzk(this, price)));
        }
    }

    private float calcPurchasePrice() {
        float price = 0;
        for (ProductChoiceViewController vc : choiceViews) {
            price += vc.getSumPurchasePrice();
        }
        return price;
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        for (ProductChoiceViewController vc : choiceViews) {
            vc.onSaveInstanceState(outState);
        }
    }

    private final List<ProductCategory> CATEGORY_PRIORITIES = List.of(
            ProductCategory.ADULT,
            ProductCategory.REDUCED,
            ProductCategory.SENIOR,
            ProductCategory.DISABLED,
            ProductCategory.GROUP_3,
            ProductCategory.GROUP_6,
            ProductCategory.BIKE,
            ProductCategory.DOG,
            ProductCategory.LUGGAGE,
            ProductCategory.CABLE_CAR
    );

    private int getProductCatPriority(ProductResponse p) {
        int index = CATEGORY_PRIORITIES.indexOf(p.category());
        return index == -1 ? Integer.MAX_VALUE : index;
    }

    private class ProductChoiceViewController {

        private final ProductResponse product;
        private final ProductChoiceViewBinding binding;
        private final ProductViewController productVc;

        private int currentCount = 0;

        public ProductChoiceViewController(ProductResponse p, Bundle savedInstanceState) {
            this.product = p;
            binding = ProductChoiceViewBinding.inflate(getLayoutInflater());
            productVc = new ProductViewController(binding.productView);
            currentCount = savedInstanceState != null ? savedInstanceState.getInt(savedCountKey()) : 0;

            productVc.setTextForValidity(p.validityDuration(), p.validityType());
            if (p.zoneCount() != null) {
                productVc.setTextForNumZones(p.zoneCount());
            } else {
                if (p.eligibleZones() != null) {
                    productVc.setTextForZoneRange(LitackaUtils.parseCommaSeparatedList(p.eligibleZones()));
                } else {
                    productVc.setZonesWholeNetwork();
                }
            }
            productVc.setPrice(p.price());
            productVc.showProductCategory(p.category());
            updateCount();

            binding.btnAdd.setOnClickListener(v -> {
                if (currentCount < 10) {
                    currentCount++;
                    updateCountGlobal();
                }
            });
            binding.btnSubtract.setOnClickListener(v -> {
                if (currentCount > 0) {
                    currentCount--;
                    updateCountGlobal();
                }
            });
        }

        public float getSumPurchasePrice() {
            return product.price() * currentCount;
        }

        private void updateCountGlobal() {
            updateCount();
            updatePriceButton();
        }

        private void updateCount() {
            binding.tvAmount.setText(getString(R.string.ticket_purchase_count_format, currentCount));
        }

        public void onSaveInstanceState(Bundle dest) {
            dest.putInt(savedCountKey(), currentCount);
        }

        private String savedCountKey() {
            return "product_count_" + product.id();
        }

        public View getRoot() {
            return binding.getRoot();
        }
    }
}
