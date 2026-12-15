package com.ayk102.bolar;

import android.app.Activity;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.android.billingclient.api.AcknowledgePurchaseParams;
import com.android.billingclient.api.BillingClient;
import com.android.billingclient.api.BillingClientStateListener;
import com.android.billingclient.api.BillingFlowParams;
import com.android.billingclient.api.BillingResult;
import com.android.billingclient.api.PendingPurchasesParams;
import com.android.billingclient.api.ProductDetails;
import com.android.billingclient.api.Purchase;
import com.android.billingclient.api.PurchasesUpdatedListener;
import com.android.billingclient.api.QueryProductDetailsParams;
import com.android.billingclient.api.QueryPurchasesParams;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Native Google Play Billing Library 9.x bridge for BOLAR ("bolar_remove_ads" one-time VIP unlock).
 * Handles product price lookup, purchase launch, mandatory purchase acknowledgment, and restore.
 */
@CapacitorPlugin(name = "BolarBilling")
public class BolarBillingPlugin extends Plugin implements PurchasesUpdatedListener {

    private static final String TAG = "BolarBilling";
    private static final String DEFAULT_SKU = "bolar_remove_ads";

    private BillingClient billingClient;
    private final Object connectLock = new Object();
    private boolean isConnecting = false;
    private final List<Runnable> pendingReady = new ArrayList<>();
    private final List<Runnable> pendingFail = new ArrayList<>();
    private final Map<String, ProductDetails> cachedProducts = new ConcurrentHashMap<>();

    @Nullable
    private PluginCall pendingPurchaseCall = null;
    @Nullable
    private String pendingPurchaseSku = null;

    @Override
    public void load() {
        super.load();
        PendingPurchasesParams pendingParams = PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .build();

        billingClient = BillingClient.newBuilder(getContext())
                .setListener(this)
                .enablePendingPurchases(pendingParams)
                .enableAutoServiceReconnection()
                .build();
    }

    @Override
    protected void handleOnDestroy() {
        PluginCall stale = takePendingPurchaseCall();
        if (stale != null) {
            JSObject out = new JSObject();
            out.put("owned", false);
            out.put("canceled", true);
            stale.resolve(out);
        }
        if (billingClient != null) {
            try {
                billingClient.endConnection();
            } catch (Exception ignored) {
            }
            billingClient = null;
        }
        super.handleOnDestroy();
    }

    private void ensureConnected(@NonNull Runnable onReady, @NonNull Runnable onFail) {
        if (billingClient == null) {
            onFail.run();
            return;
        }
        if (billingClient.isReady()) {
            onReady.run();
            return;
        }
        boolean shouldStart = false;
        synchronized (connectLock) {
            if (billingClient != null && billingClient.isReady()) {
                onReady.run();
                return;
            }
            pendingReady.add(onReady);
            pendingFail.add(onFail);
            if (!isConnecting) {
                isConnecting = true;
                shouldStart = true;
            }
        }
        if (!shouldStart) {
            return;
        }
        billingClient.startConnection(new BillingClientStateListener() {
            @Override
            public void onBillingSetupFinished(@NonNull BillingResult billingResult) {
                boolean ok = billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK;
                List<Runnable> toRun;
                synchronized (connectLock) {
                    isConnecting = false;
                    toRun = new ArrayList<>(ok ? pendingReady : pendingFail);
                    pendingReady.clear();
                    pendingFail.clear();
                }
                if (!ok) {
                    Log.w(TAG, "Billing setup failed: " + billingResult.getResponseCode() + " " + billingResult.getDebugMessage());
                }
                for (Runnable r : toRun) {
                    r.run();
                }
            }

            @Override
            public void onBillingServiceDisconnected() {
                List<Runnable> toFail;
                synchronized (connectLock) {
                    isConnecting = false;
                    toFail = new ArrayList<>(pendingFail);
                    pendingReady.clear();
                    pendingFail.clear();
                }
                for (Runnable r : toFail) {
                    r.run();
                }
            }
        });
    }

    @Nullable
    private ProductDetails.OneTimePurchaseOfferDetails resolveOffer(@NonNull ProductDetails details) {
        List<ProductDetails.OneTimePurchaseOfferDetails> list = details.getOneTimePurchaseOfferDetailsList();
        if (list != null && !list.isEmpty()) {
            return list.get(0);
        }
        return details.getOneTimePurchaseOfferDetails();
    }

    private void queryProductInternal(@NonNull String sku, @NonNull ProductCallback cb) {
        ProductDetails cached = cachedProducts.get(sku);
        if (cached != null) {
            cb.onResult(cached);
            return;
        }
        QueryProductDetailsParams.Product product = QueryProductDetailsParams.Product.newBuilder()
                .setProductId(sku)
                .setProductType(BillingClient.ProductType.INAPP)
                .build();
        QueryProductDetailsParams params = QueryProductDetailsParams.newBuilder()
                .setProductList(Collections.singletonList(product))
                .build();

        billingClient.queryProductDetailsAsync(params, (billingResult, queryResult) -> {
            if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK && queryResult != null) {
                List<ProductDetails> detailsList = queryResult.getProductDetailsList();
                if (detailsList != null) {
                    for (ProductDetails pd : detailsList) {
                        if (sku.equals(pd.getProductId())) {
                            cachedProducts.put(sku, pd);
                            cb.onResult(pd);
                            return;
                        }
                    }
                }
            } else {
                Log.w(TAG, "queryProductDetailsAsync failed: " + billingResult.getResponseCode() + " " + billingResult.getDebugMessage());
            }
            cb.onResult(null);
        });
    }

    @PluginMethod
    public void getProduct(PluginCall call) {
        String sku = call.getString("sku", DEFAULT_SKU);
        if (sku == null || sku.isEmpty()) {
            sku = DEFAULT_SKU;
        }
        final String targetSku = sku;
        ensureConnected(() -> queryProductInternal(targetSku, details -> {
            JSObject out = new JSObject();
            out.put("sku", targetSku);
            if (details != null) {
                out.put("title", details.getTitle());
                ProductDetails.OneTimePurchaseOfferDetails offer = resolveOffer(details);
                out.put("price", offer != null ? offer.getFormattedPrice() : "");
            } else {
                out.put("price", "");
            }
            call.resolve(out);
        }), () -> {
            JSObject out = new JSObject();
            out.put("sku", targetSku);
            out.put("price", "");
            call.resolve(out);
        });
    }

    @PluginMethod
    public void purchase(PluginCall call) {
        String sku = call.getString("sku", DEFAULT_SKU);
        if (sku == null || sku.isEmpty()) {
            sku = DEFAULT_SKU;
        }
        final String targetSku = sku;
        synchronized (connectLock) {
            if (pendingPurchaseCall != null) {
                JSObject out = new JSObject();
                out.put("owned", false);
                out.put("canceled", true);
                call.resolve(out);
                return;
            }
            pendingPurchaseCall = call;
            pendingPurchaseSku = targetSku;
        }

        ensureConnected(() -> queryProductInternal(targetSku, details -> {
            if (details == null) {
                resolvePendingPurchase(false, false, "PRODUCT_NOT_FOUND");
                return;
            }
            Activity activity = getActivity();
            if (activity == null) {
                resolvePendingPurchase(false, false, "NO_ACTIVITY");
                return;
            }
            BillingFlowParams.ProductDetailsParams.Builder itemBuilder =
                    BillingFlowParams.ProductDetailsParams.newBuilder()
                            .setProductDetails(details);
            ProductDetails.OneTimePurchaseOfferDetails offer = resolveOffer(details);
            if (offer != null && offer.getOfferToken() != null && !offer.getOfferToken().isEmpty()) {
                itemBuilder.setOfferToken(offer.getOfferToken());
            }

            BillingFlowParams flowParams = BillingFlowParams.newBuilder()
                    .setProductDetailsParamsList(Collections.singletonList(itemBuilder.build()))
                    .build();

            activity.runOnUiThread(() -> {
                if (billingClient == null) {
                    resolvePendingPurchase(false, false, "CLIENT_RELEASED");
                    return;
                }
                BillingResult result = billingClient.launchBillingFlow(activity, flowParams);
                int code = result.getResponseCode();
                if (code == BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED) {
                    PluginCall c = takePendingPurchaseCall();
                    if (c != null) {
                        verifyAndAcknowledgeOwned(targetSku, c);
                    }
                } else if (code == BillingClient.BillingResponseCode.USER_CANCELED) {
                    resolvePendingPurchase(false, true, null);
                } else if (code != BillingClient.BillingResponseCode.OK) {
                    Log.w(TAG, "launchBillingFlow failed: " + code + " " + result.getDebugMessage());
                    resolvePendingPurchase(false, false, String.valueOf(code));
                }
            });
        }), () -> resolvePendingPurchase(false, false, "BILLING_UNAVAILABLE"));
    }

    @PluginMethod
    public void restore(PluginCall call) {
        String sku = call.getString("sku", DEFAULT_SKU);
        if (sku == null || sku.isEmpty()) {
            sku = DEFAULT_SKU;
        }
        final String targetSku = sku;
        ensureConnected(() -> verifyAndAcknowledgeOwned(targetSku, call), () -> {
            JSObject out = new JSObject();
            out.put("owned", false);
            call.resolve(out);
        });
    }

    @Override
    public void onPurchasesUpdated(@NonNull BillingResult billingResult, @Nullable List<Purchase> purchases) {
        int code = billingResult.getResponseCode();
        String targetSku;
        synchronized (connectLock) {
            targetSku = pendingPurchaseSku != null ? pendingPurchaseSku : DEFAULT_SKU;
        }

        if (code == BillingClient.BillingResponseCode.OK && purchases != null) {
            for (Purchase p : purchases) {
                if (p.getProducts().contains(targetSku)) {
                    if (p.getPurchaseState() == Purchase.PurchaseState.PURCHASED) {
                        PluginCall call = takePendingPurchaseCall();
                        acknowledgeAndResolve(p, call);
                        return;
                    } else if (p.getPurchaseState() == Purchase.PurchaseState.PENDING) {
                        resolvePendingPurchase(false, true, "PENDING");
                        return;
                    }
                }
            }
            resolvePendingPurchase(false, false, "NO_MATCHING_PURCHASE");
        } else if (code == BillingClient.BillingResponseCode.USER_CANCELED) {
            resolvePendingPurchase(false, true, null);
        } else if (code == BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED) {
            PluginCall call = takePendingPurchaseCall();
            if (call != null) {
                verifyAndAcknowledgeOwned(targetSku, call);
            }
        } else {
            Log.w(TAG, "onPurchasesUpdated error: " + code + " " + billingResult.getDebugMessage());
            resolvePendingPurchase(false, false, String.valueOf(code));
        }
    }

    private void verifyAndAcknowledgeOwned(@NonNull String sku, @NonNull PluginCall call) {
        if (billingClient == null) {
            JSObject out = new JSObject();
            out.put("owned", false);
            call.resolve(out);
            return;
        }
        QueryPurchasesParams params = QueryPurchasesParams.newBuilder()
                .setProductType(BillingClient.ProductType.INAPP)
                .build();
        billingClient.queryPurchasesAsync(params, (billingResult, purchasesList) -> {
            if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK && purchasesList != null) {
                for (Purchase p : purchasesList) {
                    if (p.getPurchaseState() == Purchase.PurchaseState.PURCHASED && p.getProducts().contains(sku)) {
                        acknowledgeAndResolve(p, call);
                        return;
                    }
                }
            }
            JSObject out = new JSObject();
            out.put("owned", false);
            call.resolve(out);
        });
    }

    private void acknowledgeAndResolve(@NonNull Purchase purchase, @Nullable PluginCall call) {
        if (purchase.isAcknowledged()) {
            if (call != null) {
                JSObject out = new JSObject();
                out.put("owned", true);
                call.resolve(out);
            }
            return;
        }
        if (billingClient == null) {
            if (call != null) {
                JSObject out = new JSObject();
                out.put("owned", true);
                call.resolve(out);
            }
            return;
        }
        AcknowledgePurchaseParams ackParams = AcknowledgePurchaseParams.newBuilder()
                .setPurchaseToken(purchase.getPurchaseToken())
                .build();
        billingClient.acknowledgePurchase(ackParams, ackResult -> {
            boolean ackOk = ackResult.getResponseCode() == BillingClient.BillingResponseCode.OK;
            if (!ackOk) {
                Log.w(TAG, "acknowledgePurchase failed: " + ackResult.getResponseCode() + " " + ackResult.getDebugMessage());
            }
            if (call != null) {
                JSObject out = new JSObject();
                out.put("owned", ackOk);
                call.resolve(out);
            }
        });
    }

    @Nullable
    private PluginCall takePendingPurchaseCall() {
        synchronized (connectLock) {
            PluginCall c = pendingPurchaseCall;
            pendingPurchaseCall = null;
            pendingPurchaseSku = null;
            return c;
        }
    }

    private void resolvePendingPurchase(boolean owned, boolean canceled, @Nullable String error) {
        PluginCall call = takePendingPurchaseCall();
        if (call == null) {
            return;
        }
        JSObject out = new JSObject();
        out.put("owned", owned);
        if (canceled) {
            out.put("canceled", true);
        }
        if (error != null) {
            out.put("error", error);
        }
        call.resolve(out);
    }

    private interface ProductCallback {
        void onResult(@Nullable ProductDetails details);
    }
}
