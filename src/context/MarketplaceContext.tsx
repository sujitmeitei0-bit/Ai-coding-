import React, { createContext, useContext, useMemo, useState } from 'react';
import {
  BRAND_THEMES,
  INITIAL_BANNER_ADS,
  INITIAL_BRAND_CONFIG,
  INITIAL_ORDERS,
  INITIAL_PRODUCTS,
  INITIAL_SHOPS,
  INITIAL_VENDOR_REQUESTS,
} from '../data/initialData';
import {
  AppRole,
  BannerAd,
  BrandConfig,
  BrandThemePreset,
  CartItem,
  Order,
  OrderStage,
  Product,
  Shop,
  ShopCategory,
  TimeSlot,
  VendorRequest,
} from '../types/marketplace';

interface RevenueSummary {
  deliveryTotal: number;
  marginTotal: number;
  bannerMonthlyTotal: number;
  listingMonthlyTotal: number;
  lateNightTotal: number;
  totalDailyOrdersCount: number;
  todayOperatorRevenue: number;
  monthlyProjectedRevenue: number;
}

interface MarketplaceContextValue {
  role: AppRole;
  setRole: (role: AppRole) => void;
  timeSlot: TimeSlot;
  setTimeSlot: (slot: TimeSlot) => void;
  brandConfig: BrandConfig;
  updateBrandConfig: (patch: Partial<BrandConfig>) => void;
  activeTheme: BrandThemePreset;

  shops: Shop[];
  products: Product[];
  orders: Order[];
  cart: CartItem[];
  vendorRequests: VendorRequest[];
  bannerAds: BannerAd[];

  selectedVendorShopId: string;
  setSelectedVendorShopId: (id: string) => void;

  // Customer actions
  addToCart: (product: Product) => void;
  decrementCart: (productId: string) => void;
  clearCart: () => void;
  placeOrder: (address: string, paymentMethod: 'UPI' | 'Cash on Delivery') => Order | null;
  advanceOrderStage: (orderId: string) => void;
  rateOrder: (orderId: string, rating: number, tags: string[]) => void;

  // Vendor actions
  toggleShopOpen: (shopId: string) => void;
  submitVendorProduct: (input: {
    shopId: string;
    name: string;
    subtitle: string;
    category: ShopCategory;
    vendorPrice: number;
    unit: string;
    stock: number;
    isGroceryZeroCommission: boolean;
  }) => void;

  // Operator actions
  approveProductMargin: (productId: string, sellingPrice: number) => void;
  approveVendorRequest: (requestId: string) => void;
  rejectVendorRequest: (requestId: string) => void;
  toggleBannerAdLive: (adId: string) => void;

  revenueSummary: RevenueSummary;
}

const MarketplaceContext = createContext<MarketplaceContextValue | null>(null);

export const DELIVERY_CHARGE_RUPEES = 20;
export const LATE_NIGHT_FEE_RUPEES = 30;
// Base daily simulated orders matching the video's "50 orders x ₹20 = ₹1,000/day" baseline + live new orders
const BASELINE_COMPLETED_ORDERS = 48;

export function MarketplaceProvider({ children }: { children: React.ReactNode }) {
  const [role, setRole] = useState<AppRole>('customer');
  const [timeSlot, setTimeSlot] = useState<TimeSlot>('morning');
  const [brandConfig, setBrandConfig] = useState<BrandConfig>(INITIAL_BRAND_CONFIG);

  const [shops, setShops] = useState<Shop[]>(INITIAL_SHOPS);
  const [products, setProducts] = useState<Product[]>(INITIAL_PRODUCTS);
  const [orders, setOrders] = useState<Order[]>(INITIAL_ORDERS);
  const [cart, setCart] = useState<CartItem[]>([
    { product: INITIAL_PRODUCTS[0], quantity: 1 },
    { product: INITIAL_PRODUCTS[1], quantity: 1 },
    { product: INITIAL_PRODUCTS[2], quantity: 1 },
  ]);
  const [vendorRequests, setVendorRequests] = useState<VendorRequest[]>(INITIAL_VENDOR_REQUESTS);
  const [bannerAds, setBannerAds] = useState<BannerAd[]>(INITIAL_BANNER_ADS);
  const [selectedVendorShopId, setSelectedVendorShopId] = useState<string>(INITIAL_SHOPS[0].id);

  const activeTheme = useMemo(
    () => BRAND_THEMES.find((t) => t.id === brandConfig.themeId) ?? BRAND_THEMES[0],
    [brandConfig.themeId],
  );

  const updateBrandConfig = (patch: Partial<BrandConfig>) => {
    setBrandConfig((prev) => ({ ...prev, ...patch }));
  };

  const addToCart = (product: Product) => {
    setCart((prev) => {
      const existing = prev.find((c) => c.product.id === product.id);
      if (existing) {
        return prev.map((c) =>
          c.product.id === product.id ? { ...c, quantity: c.quantity + 1 } : c,
        );
      }
      return [...prev, { product, quantity: 1 }];
    });
  };

  const decrementCart = (productId: string) => {
    setCart((prev) =>
      prev
        .map((c) => (c.product.id === productId ? { ...c, quantity: c.quantity - 1 } : c))
        .filter((c) => c.quantity > 0),
    );
  };

  const clearCart = () => setCart([]);

  const placeOrder = (
    address: string,
    paymentMethod: 'UPI' | 'Cash on Delivery',
  ): Order | null => {
    if (cart.length === 0) return null;

    const itemTotal = cart.reduce((acc, c) => acc + c.product.sellingPrice * c.quantity, 0);
    const vendorPayout = cart.reduce((acc, c) => acc + c.product.vendorPrice * c.quantity, 0);
    const operatorMargin = Math.max(0, itemTotal - vendorPayout);
    const deliveryCharge = DELIVERY_CHARGE_RUPEES;
    const lateNightFee = timeSlot === 'latenight' ? LATE_NIGHT_FEE_RUPEES : 0;
    const totalPaid = itemTotal + deliveryCharge + lateNightFee;

    const primaryShopId = cart[0].product.shopId;
    const primaryShop = shops.find((s) => s.id === primaryShopId);
    const riders = ['Raju', 'Amit', 'Vikram', 'Deepak'];
    const riderName = riders[orders.length % riders.length];

    const timeLabels: Record<TimeSlot, string> = {
      morning: '7:14 AM',
      afternoon: '2:08 PM',
      latenight: '11:05 PM',
    };

    const newOrder: Order = {
      id: `ORD-${4824 + orders.length}`,
      customerAddress: address,
      items: cart,
      shopId: primaryShopId,
      shopName: primaryShop?.name ?? 'Local Partner Shop',
      itemTotal,
      vendorPayout,
      operatorMargin,
      deliveryCharge,
      lateNightFee,
      totalPaid,
      paymentMethod,
      stage: 'placed',
      createdAtLabel: timeLabels[timeSlot],
      riderName,
    };

    setOrders((prev) => [newOrder, ...prev]);

    // Update shop payouts per item shop
    setShops((prev) =>
      prev.map((shop) => {
        const shopItems = cart.filter((c) => c.product.shopId === shop.id);
        if (shopItems.length === 0) return shop;
        const payout = shopItems.reduce((s, c) => s + c.product.vendorPrice * c.quantity, 0);
        return {
          ...shop,
          totalOrdersToday: shop.totalOrdersToday + 1,
          todayPayout: shop.todayPayout + payout,
        };
      }),
    );

    setCart([]);
    return newOrder;
  };

  const advanceOrderStage = (orderId: string) => {
    const sequence: OrderStage[] = [
      'placed',
      'accepted',
      'packed',
      'out_for_delivery',
      'delivered',
    ];
    setOrders((prev) =>
      prev.map((ord) => {
        if (ord.id !== orderId) return ord;
        const idx = sequence.indexOf(ord.stage);
        if (idx === -1 || idx === sequence.length - 1) return ord;
        return { ...ord, stage: sequence[idx + 1] };
      }),
    );
  };

  const rateOrder = (orderId: string, rating: number, tags: string[]) => {
    setOrders((prev) =>
      prev.map((ord) => (ord.id === orderId ? { ...ord, rating, feedbackTags: tags } : ord)),
    );
  };

  const toggleShopOpen = (shopId: string) => {
    setShops((prev) => prev.map((s) => (s.id === shopId ? { ...s, isOpen: !s.isOpen } : s)));
  };

  const submitVendorProduct = (input: {
    shopId: string;
    name: string;
    subtitle: string;
    category: ShopCategory;
    vendorPrice: number;
    unit: string;
    stock: number;
    isGroceryZeroCommission: boolean;
  }) => {
    const newProduct: Product = {
      id: `prod-${Date.now()}`,
      shopId: input.shopId,
      name: input.name,
      subtitle: input.subtitle,
      category: input.category,
      vendorPrice: input.vendorPrice,
      sellingPrice: input.isGroceryZeroCommission ? input.vendorPrice : Math.round(input.vendorPrice * 1.04),
      unit: input.unit,
      stock: input.stock,
      isGroceryZeroCommission: input.isGroceryZeroCommission,
      status: input.isGroceryZeroCommission ? 'live' : 'pending_approval',
    };
    setProducts((prev) => [newProduct, ...prev]);
  };

  const approveProductMargin = (productId: string, sellingPrice: number) => {
    setProducts((prev) =>
      prev.map((p) =>
        p.id === productId
          ? {
              ...p,
              sellingPrice: Math.max(p.vendorPrice, sellingPrice),
              status: 'live',
            }
          : p,
      ),
    );
  };

  const approveVendorRequest = (requestId: string) => {
    const target = vendorRequests.find((r) => r.id === requestId);
    if (!target || target.status === 'approved') return;

    setVendorRequests((prev) =>
      prev.map((r) => (r.id === requestId ? { ...r, status: 'approved' } : r)),
    );

    const newShopId = `shop-${target.id}`;
    const newShop: Shop = {
      id: newShopId,
      name: target.shopName,
      category: target.category,
      distanceMeters: 420,
      isOpen: true,
      is24x7: false,
      rating: 4.8,
      etaMinutes: 12,
      tagline: target.tags,
      accentHex: '#F97316',
      monthlyListingFee: target.monthlyFee,
      totalOrdersToday: 0,
      todayPayout: 0,
    };

    const starterProduct: Product = {
      id: `prod-starter-${target.id}`,
      shopId: newShopId,
      name:
        target.category === 'Hardware'
          ? 'Brass Padlock + Screwdriver Kit'
          : target.category === 'Fashion'
            ? 'Festive Banarasi Silk Saree'
            : 'Classmate Notebook Pack (6 pcs)',
      subtitle: `Freshly onboarded from ${target.shopName}`,
      category: target.category,
      vendorPrice: target.category === 'Fashion' ? 1400 : 280,
      sellingPrice: target.category === 'Fashion' ? 1550 : 310,
      unit: '1 pack',
      stock: 15,
      isGroceryZeroCommission: false,
      status: 'live',
    };

    setShops((prev) => [...prev, newShop]);
    setProducts((prev) => [starterProduct, ...prev]);
  };

  const rejectVendorRequest = (requestId: string) => {
    setVendorRequests((prev) =>
      prev.map((r) => (r.id === requestId ? { ...r, status: 'rejected' } : r)),
    );
  };

  const toggleBannerAdLive = (adId: string) => {
    setBannerAds((prev) =>
      prev.map((ad) => (ad.id === adId ? { ...ad, isLive: !ad.isLive } : ad)),
    );
  };

  const revenueSummary = useMemo<RevenueSummary>(() => {
    const totalDailyOrdersCount = BASELINE_COMPLETED_ORDERS + orders.length;
    const deliveryTotal = totalDailyOrdersCount * DELIVERY_CHARGE_RUPEES;
    const marginTotal = orders.reduce((acc, o) => acc + o.operatorMargin, 0);
    const lateNightTotal = orders.reduce((acc, o) => acc + o.lateNightFee, 0);
    const bannerMonthlyTotal = bannerAds
      .filter((b) => b.isLive)
      .reduce((acc, b) => acc + b.monthlyFee, 0);
    const listingMonthlyTotal = shops.reduce((acc, s) => acc + s.monthlyListingFee, 0);

    const todayOperatorRevenue =
      deliveryTotal +
      marginTotal +
      lateNightTotal +
      Math.round((bannerMonthlyTotal + listingMonthlyTotal) / 30);

    const monthlyProjectedRevenue =
      deliveryTotal * 30 +
      marginTotal * 30 +
      lateNightTotal * 30 +
      bannerMonthlyTotal +
      listingMonthlyTotal;

    return {
      deliveryTotal,
      marginTotal,
      bannerMonthlyTotal,
      listingMonthlyTotal,
      lateNightTotal,
      totalDailyOrdersCount,
      todayOperatorRevenue,
      monthlyProjectedRevenue,
    };
  }, [orders, bannerAds, shops]);

  return (
    <MarketplaceContext.Provider
      value={{
        role,
        setRole,
        timeSlot,
        setTimeSlot,
        brandConfig,
        updateBrandConfig,
        activeTheme,
        shops,
        products,
        orders,
        cart,
        vendorRequests,
        bannerAds,
        selectedVendorShopId,
        setSelectedVendorShopId,
        addToCart,
        decrementCart,
        clearCart,
        placeOrder,
        advanceOrderStage,
        rateOrder,
        toggleShopOpen,
        submitVendorProduct,
        approveProductMargin,
        approveVendorRequest,
        rejectVendorRequest,
        toggleBannerAdLive,
        revenueSummary,
      }}
    >
      {children}
    </MarketplaceContext.Provider>
  );
}

export function useMarketplace() {
  const ctx = useContext(MarketplaceContext);
  if (!ctx) throw new Error('useMarketplace must be used inside MarketplaceProvider');
  return ctx;
}
