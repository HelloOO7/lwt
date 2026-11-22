package cz.spojenka.lwt.demoapp;

import android.content.Context;
import android.graphics.Typeface;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.AbsoluteSizeSpan;
import android.text.style.RelativeSizeSpan;
import android.text.style.TextAppearanceSpan;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import java.time.Duration;
import java.util.List;
import java.util.Locale;
import java.util.function.BiConsumer;

import androidx.annotation.DrawableRes;
import androidx.annotation.PluralsRes;
import androidx.annotation.StringRes;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.core.content.res.ResourcesCompat;
import androidx.core.util.Consumer;
import androidx.core.util.Function;
import cz.dpp.praguepublictransport.LitackaUtils;
import cz.spojenka.android.ui.helpers.FlexBoxGapDrawable;
import cz.spojenka.android.ui.resources.CurrencyFormat;
import cz.spojenka.android.util.TextUtils;
import cz.spojenka.android.util.ViewUtils;
import cz.spojenka.lwt.demoapp.databinding.ProductBundleViewBinding;
import cz.spojenka.lwt.demoapp.databinding.ProductViewFullBinding;
import cz.spojenka.lwt.ticketing.api.ProductCategory;
import cz.spojenka.lwt.ticketing.api.ProductValidityType;

public class ProductViewController {

    private final Context context;

    private final ValueAndCaption zones;
    private final ValueAndCaption time;
    private final ValueAndCaption price;
    private final ImageView productCatIcon;
    private final TextView productCatText;

    private final ViewGroup customerProfiles;
    private final TextView productTitle;

    public ProductViewController(ProductBundleViewBinding binding) {
        context = binding.getRoot().getContext();
        zones = new ValueAndCaption(binding.tvZonesTitle);
        time = new ValueAndCaption(binding.tvTimeTitle);
        productTitle = binding.tvProductTitle;
        price = null;
        customerProfiles = binding.fblCustomerProfiles;
        productCatIcon = null;
        productCatText = null;

        int spacing = ViewUtils.dpToPx(binding.getRoot(), 4);
        binding.fblCustomerProfiles.setDividerDrawableHorizontal(FlexBoxGapDrawable.vertical(spacing));
        binding.fblCustomerProfiles.setDividerDrawableVertical(FlexBoxGapDrawable.horizontal(spacing));
    }

    public ProductViewController(ProductViewFullBinding binding) {
        context = binding.getRoot().getContext();
        zones = new ValueAndCaption(binding.tvZonesValue, binding.tvZonesCaption);
        time = new ValueAndCaption(binding.tvTimeValue, binding.tvTimeCaption);
        price = new ValueAndCaption(binding.tvPrice, binding.tvPriceCaption);
        productCatIcon = binding.ivCustomerProfile;
        productCatText = binding.tvCustomerProfileDesc;
        customerProfiles = null;
        productTitle = null;
    }

    public void showCustomerProfiles(List<ProductCategory> productCategories) {
        customerProfiles.removeAllViews();
        if (productCategories.isEmpty()) {
            customerProfiles.setVisibility(View.GONE);
        } else {
            customerProfiles.setVisibility(View.VISIBLE);
            for (ProductCategory cat : productCategories) {
                addProductCatIcon(cat);
            }
        }
    }

    private CharSequence formatConciseZoneDescription(List<String> zones) {
        zones = LitackaUtils.sortZonesForPrint(zones);
        if (zones.size() <= 3) {
            if (List.of("P", "0", "B").equals(zones)) {
                return formatP0BSubscript();
            } else {
                return String.join("/", zones);
            }
        } else {
            return context.getString(R.string.ticket_offer_zone_range, zones.get(0), zones.get(zones.size() - 1));
        }
    }

    private CharSequence formatP0BSubscript() {
        SpannableStringBuilder out = new SpannableStringBuilder();
        out.append("P");
        out.append("0B");
        out.replace(0, out.length(), applyTitleStyle(out));
        out.setSpan(new RelativeSizeSpan(0.5f), 1, 3, 0);
        return out;
    }

    public void setTextForNumZones(int numZones) {
        setZonesText(
                String.format(Locale.getDefault(), "%d", numZones),
                context.getResources().getQuantityString(R.plurals.zones_pid_genitive, numZones)
        );
    }

    public void setTextForZoneRange(List<String> zonesList) {
        setZonesText(formatConciseZoneDescription(zonesList), context.getResources().getQuantityString(R.plurals.zones_pid, zonesList.size()));
    }

    public void setZonesWholeNetwork() {
        setZonesText(context.getString(R.string.ticket_offer_network_symbol), context.getString(R.string.ticket_offer_network_all));
    }

    public void setTextForValidity(Duration validity, ProductValidityType validityType) {
        float count;
        int formatCount;
        @PluralsRes int unit;
        if (validityType == ProductValidityType.TO_MIDNIGHT) {
            count = 1;
            unit = R.plurals.product_validity_days;
            formatCount = (int) count;
        } else {
            if (validity.toHours() < 2) {
                count = validity.toMinutes();
                unit = R.plurals.product_validity_minutes;
                formatCount = (int) count;
            } else {
                count = validity.toMinutes() / 60f;
                formatCount = (int) count;
                if (count == formatCount) {
                    unit = R.plurals.product_validity_hours;
                } else {
                    unit = R.plurals.product_validity_hours_fractional;
                }
            }
        }
        setTimeText(
                String.format(Locale.getDefault(), "%.0f", count),
                context.getResources().getQuantityString(unit, formatCount)
        );
    }

    private void setZonesText(CharSequence title, CharSequence subtitle) {
        zones.set(title, subtitle);
    }

    private void setTimeText(CharSequence title, CharSequence subtitle) {
        time.set(title, subtitle);
    }

    private CharSequence applyTitleStyle(CharSequence src) {
        SpannableStringBuilder sb = new SpannableStringBuilder(src);
        sb.setSpan(new TextAppearanceSpan(context, androidx.appcompat.R.style.TextAppearance_AppCompat_Title), 0, sb.length(), 0);
        sb.setSpan(new AbsoluteSizeSpan(context.getResources().getDimensionPixelSize(R.dimen.ticket_offers_desc_title_size)), 0, sb.length(), 0);
        return sb;
    }

    private CharSequence applyCaptionStyle(CharSequence src) {
        SpannableStringBuilder sb = new SpannableStringBuilder(src);
        sb.setSpan(new TextAppearanceSpan(context, androidx.appcompat.R.style.TextAppearance_AppCompat_Caption), 0, sb.length(), 0);
        return sb;
    }

    private void addProductCatIcon(ProductCategory cat) {
        int id = getProductCatIcon(cat);
        if (id == ResourcesCompat.ID_NULL) {
            return;
        }
        ImageView iv = new AppCompatImageView(context);
        iv.setImageResource(id);
        customerProfiles.addView(iv);
    }

    private @DrawableRes int getProductCatIcon(ProductCategory cat) {
        return switch (cat) {
            case ADULT -> R.drawable.customer_profile_adult;
            case REDUCED -> R.drawable.customer_profile_reduced;
            case SENIOR -> R.drawable.customer_profile_senior;
            case DISABLED -> R.drawable.customer_profile_disabled;
            default -> ResourcesCompat.ID_NULL;
        };
    }

    private @StringRes int getProductCatName(ProductCategory cat) {
        return switch (cat) {
            case ADULT -> R.string.customer_profile_adult;
            case REDUCED -> R.string.customer_profile_reduced;
            case SENIOR -> R.string.customer_profile_senior;
            case DISABLED -> R.string.customer_profile_disabled;
            case BIKE -> R.string.product_cat_bike;
            case DOG -> R.string.product_cat_dog;
            case LUGGAGE -> R.string.product_cat_luggage;
            case CABLE_CAR -> R.string.product_cat_cable_car;
            case GROUP_3 -> R.string.product_cat_group_3;
            case GROUP_6 -> R.string.product_cat_group_6;
            default -> ResourcesCompat.ID_NULL;
        };
    }

    public void setProductTitle(String title) {
        if (title == null) {
            productTitle.setVisibility(View.GONE);
        } else {
            productTitle.setVisibility(View.VISIBLE);
            productTitle.setText(title);
        }
    }

    public void setPrice(float price) {
        String[] parts = CurrencyFormat.formatCzk(context, price).split(" ");
        this.price.set(parts[0], parts[1]);
        this.price.apply(t -> TextUtils.createStyledText(t, Typeface.BOLD));
    }

    public void showProductCategory(ProductCategory cat) {
        @DrawableRes int icon = getProductCatIcon(cat);
        if (icon == ResourcesCompat.ID_NULL) {
            productCatIcon.setVisibility(View.GONE);
            productCatText.setVisibility(View.GONE);
        } else {
            productCatIcon.setVisibility(View.VISIBLE);
            productCatIcon.setImageResource(icon);
            productCatText.setVisibility(View.VISIBLE);
            productCatText.setText(applyCaptionStyle(context.getString(getProductCatName(cat))));
        }
    }

    private class ValueAndCaption {

        private final BiConsumer<CharSequence, CharSequence> setter;
        private final Consumer<Function<CharSequence, CharSequence>> applier;

        public ValueAndCaption(TextView combinedView) {
            setter = (v, c) -> combinedView.setText(TextUtils.join("\n", v, c));
            applier = (f) -> combinedView.setText(f.apply(combinedView.getText()));
        }

        public ValueAndCaption(TextView value, TextView caption) {
            setter = (v, c) -> {
                value.setText(v);
                caption.setText(c);
            };
            applier = (f) -> {
                value.setText(f.apply(value.getText()));
                caption.setText(f.apply(caption.getText()));
            };
        }

        public void set(CharSequence value, CharSequence caption) {
            if (!(value instanceof Spanned)) {
                value = applyTitleStyle(value);
            }
            if (!(caption instanceof Spanned)) {
                caption = applyCaptionStyle(caption);
            }

            setter.accept(value, caption);
        }

        public void apply(Function<CharSequence, CharSequence> f) {
            applier.accept(f);
        }
    }
}
