import React, { useMemo, useState } from 'react';
import {
  ArrowRight,
  CheckCircle2,
  Clock,
  MapPin,
  Moon,
  Plus,
  Minus,
  Search,
  ShoppingBag,
  Sparkles,
  Star,
  Store,
  Sun,
  Sunrise,
  Truck,
  X,
  Zap,
  ShieldCheck,
} from 'lucide-react';
import { AnimatePresence, motion } from 'motion/react';
import {
  DELIVERY_CHARGE_RUPEES,
  LATE_NIGHT_FEE_RUPEES,
  useMarketplace,
} from '../context/MarketplaceContext';
import { Order, Product, Shop, ShopCategory, TimeSlot } from '../types/marketplace';
import { CategoryIcon, getCategoryLabel, ProductBadgeArt, ShopfrontMiniIllustration } from './ShopArtwork';

const ALL_CATEGORIES: ShopCategory[] = [
  'Kirana',
  'Dawai',
  'Electronics',
  'Bakery',
  'Mithai',
  'Fashion',
  'Hardware',
  'Stationery',
];

export function CustomerApp() {
  const {
    brandConfig,
    activeTheme,
    timeSlot,
    setTimeSlot,
    shops,
    products,
    cart,
    orders,
    bannerAds,
    addToCart,
    decrementCart,
    placeOrder,
    advanceOrderStage,
    rateOrder,
  } = useMarketplace();

  const [searchQuery, setSearchQuery] = useState('');
  const [selectedCategory, setSelectedCategory] = useState<ShopCategory | 'All'>('All');
  const [activeShopId, setActiveShopId] = useState<string | null>(null);
  const [isCartOpen, setIsCartOpen] = useState(false);
  const [trackedOrderId, setTrackedOrderId] = useState<string | null>(null);
  const [paymentMethod, setPaymentMethod] = useState<'UPI' | 'Cash on Delivery'>('UPI');
  const [selectedRating, setSelectedRating] = useState(5);
  const [selectedFeedbackTags, setSelectedFeedbackTags] = useState<string[]>(['Super Fresh', 'Fast Delivery']);
  const [address, setAddress] = useState('Home · Sector 14, H.No 218');

  const isLateNight = timeSlot === 'latenight';
  const liveBannerAds = bannerAds.filter((ad) => ad.isLive);

  // Filter shops open for current time slot (at 11 PM, only 24x7 shops stay open unless manually toggled)
  const effectiveShops = useMemo(() => {
    return shops.map((shop) => ({
      ...shop,
      effectivelyOpen: isLateNight ? shop.isOpen && shop.is24x7 : shop.isOpen,
    }));
  }, [shops, isLateNight]);

  const liveProducts = useMemo(
    () => products.filter((p) => p.status === 'live'),
    [products],
  );

  const filteredProducts = useMemo(() => {
    const q = searchQuery.trim().toLowerCase();
    return liveProducts.filter((p) => {
      const shop = effectiveShops.find((s) => s.id === p.shopId);
      if (activeShopId && p.shopId !== activeShopId) return false;
      if (selectedCategory !== 'All' && p.category !== selectedCategory) return false;
      if (q) {
        const matchName = p.name.toLowerCase().includes(q);
        const matchSub = p.subtitle.toLowerCase().includes(q);
        const matchShop = shop?.name.toLowerCase().includes(q) ?? false;
        const matchCat =
          p.category.toLowerCase().includes(q) ||
          getCategoryLabel(p.category).toLowerCase().includes(q);
        if (!matchName && !matchSub && !matchShop && !matchCat) return false;
      }
      return true;
    });
  }, [liveProducts, effectiveShops, activeShopId, selectedCategory, searchQuery]);

  const morningEssentials = useMemo(
    () => liveProducts.filter((p) => p.isGroceryZeroCommission).slice(0, 4),
    [liveProducts],
  );

  const lateNightEssentials = useMemo(
    () => liveProducts.filter((p) => p.isLateNightEssential),
    [liveProducts],
  );

  const cartItemCount = cart.reduce((sum, item) => sum + item.quantity, 0);
  const cartItemTotal = cart.reduce(
    (sum, item) => sum + item.product.sellingPrice * item.quantity,
    0,
  );
  const cartDelivery = cart.length > 0 ? DELIVERY_CHARGE_RUPEES : 0;
  const cartLateNight = cart.length > 0 && isLateNight ? LATE_NIGHT_FEE_RUPEES : 0;
  const cartGrandTotal = cartItemTotal + cartDelivery + cartLateNight;

  const trackedOrder: Order | undefined = orders.find((o) => o.id === trackedOrderId);

  const getQty = (productId: string) =>
    cart.find((c) => c.product.id === productId)?.quantity ?? 0;

  const handleCheckout = () => {
    const created = placeOrder(address, paymentMethod);
    if (created) {
      setIsCartOpen(false);
      setTrackedOrderId(created.id);
    }
  };

  const timeGreeting =
    timeSlot === 'morning'
      ? { title: 'Morning essentials in 10 mins', sub: 'Fresh · Local market rate · 0% commission' }
      : timeSlot === 'afternoon'
        ? { title: 'Your whole city in one app', sub: 'From groceries to electronics · Straight to your door' }
        : { title: 'Late-night medicine & urgent needs', sub: '24x7 open stores · At your door in 10 mins' };

  const activeShop = activeShopId
    ? effectiveShops.find((s) => s.id === activeShopId) ?? null
    : null;

  return (
    <div className="max-w-md mx-auto pb-28">
      {/* Top Time-of-Day Simulator Bar (lets user test Morning 7AM, Afternoon 2PM, Late Night 11PM) */}
      <div className="mb-3 flex items-center justify-between gap-2 bg-white border border-slate-200 rounded-2xl px-3 py-2 shadow-xs">
        <span className="text-[11px] font-semibold uppercase tracking-wider text-slate-500">
          City Clock
        </span>
        <div className="flex items-center gap-1">
          {(
            [
              { id: 'morning', label: '7:00 AM', icon: Sunrise },
              { id: 'afternoon', label: '2:00 PM', icon: Sun },
              { id: 'latenight', label: '11:00 PM', icon: Moon },
            ] as { id: TimeSlot; label: string; icon: React.ComponentType<{ className?: string }> }[]
          ).map((slot) => {
            const Icon = slot.icon;
            const active = timeSlot === slot.id;
            return (
              <button
                key={slot.id}
                onClick={() => setTimeSlot(slot.id)}
                className={`flex items-center gap-1 px-2.5 py-1 rounded-xl text-xs font-semibold transition-all cursor-pointer ${
                  active
                    ? slot.id === 'latenight'
                      ? 'bg-slate-900 text-amber-300 shadow-xs'
                      : 'bg-orange-500 text-white shadow-xs'
                    : 'text-slate-600 hover:bg-slate-100'
                }`}
              >
                <Icon className="w-3.5 h-3.5" />
                {slot.label}
              </button>
            );
          })}
        </div>
      </div>

      {/* Main Mobile Phone Frame Container */}
      <div
        className={`rounded-[28px] overflow-hidden border shadow-xl transition-colors duration-300 ${
          isLateNight
            ? 'bg-slate-950 border-slate-800 text-slate-100'
            : 'bg-white border-slate-200/90 text-slate-900'
        }`}
      >
        {/* App Header */}
        <div
          className={`px-4 pt-4 pb-4 transition-colors ${
            isLateNight
              ? 'bg-gradient-to-br from-slate-900 via-indigo-950 to-slate-900 text-white'
              : `bg-gradient-to-br ${activeTheme.badgeBg} text-white`
          }`}
        >
          <div className="flex items-center justify-between gap-2 mb-3">
            <div className="min-w-0">
              <div className="flex items-center gap-1.5">
                <span className="inline-flex items-center justify-center w-6 h-6 rounded-lg bg-white/20 backdrop-blur-xs font-display font-extrabold text-xs">
                  {brandConfig.appName.slice(0, 1).toUpperCase()}
                </span>
                <span className="font-display font-extrabold text-base tracking-tight truncate">
                  {brandConfig.appName}
                </span>
                <span className="text-[10px] font-bold uppercase px-1.5 py-0.5 rounded-full bg-white/20 text-white">
                  10 min
                </span>
              </div>
              <div className="flex items-center gap-1 text-xs text-white/85 mt-1 truncate">
                <MapPin className="w-3.5 h-3.5 shrink-0 text-amber-300" />
                <span className="font-medium truncate">Deliver to: {address}</span>
              </div>
            </div>

            {orders.length > 0 && (
              <button
                onClick={() => setTrackedOrderId(orders[0].id)}
                className="shrink-0 flex items-center gap-1.5 px-2.5 py-1.5 rounded-xl bg-white/15 hover:bg-white/25 text-xs font-semibold backdrop-blur-xs transition cursor-pointer"
              >
                <Truck className="w-3.5 h-3.5 text-amber-300" />
                <span>Track</span>
              </button>
            )}
          </div>

          {/* Search Input */}
          <div className="relative">
            <Search className="w-4 h-4 text-slate-400 absolute left-3.5 top-1/2 -translate-y-1/2" />
            <input
              type="text"
              value={searchQuery}
              onChange={(e) => setSearchQuery(e.target.value)}
              placeholder="Search milk, medicine, charger, fridge, cake..."
              className="w-full pl-9 pr-9 py-2.5 rounded-xl bg-white text-slate-900 placeholder:text-slate-400 text-sm font-medium shadow-sm focus:outline-none focus:ring-2 focus:ring-amber-400"
            />
            {searchQuery && (
              <button
                onClick={() => setSearchQuery('')}
                aria-label="Clear search"
                className="absolute right-3 top-1/2 -translate-y-1/2 text-slate-400 hover:text-slate-600 cursor-pointer"
              >
                <X className="w-4 h-4" />
              </button>
            )}
          </div>
        </div>

        {/* Scrollable Storefront Body */}
        <div className="p-4 space-y-5">
          {/* Active Shop Filter Banner if viewing a specific store */}
          {activeShop && (
            <div
              className={`p-3 rounded-2xl border flex items-center justify-between gap-3 ${
                isLateNight
                  ? 'bg-slate-900 border-slate-700'
                  : 'bg-orange-50/70 border-orange-200'
              }`}
            >
              <div className="flex items-center gap-3 min-w-0">
                <ShopfrontMiniIllustration category={activeShop.category} size="sm" />
                <div className="min-w-0">
                  <div className="flex items-center gap-2">
                    <h3 className="font-display font-bold text-sm truncate">{activeShop.name}</h3>
                    <span
                      className={`text-[10px] font-bold px-1.5 py-0.5 rounded-full ${
                        activeShop.effectivelyOpen
                          ? 'bg-emerald-500/15 text-emerald-500'
                          : 'bg-rose-500/15 text-rose-400'
                      }`}
                    >
                      {activeShop.effectivelyOpen ? 'OPEN' : 'CLOSED'}
                    </span>
                  </div>
                  <p className="text-xs opacity-75 truncate">
                    {activeShop.distanceMeters}m · {activeShop.etaMinutes} min · ★ {activeShop.rating}
                  </p>
                </div>
              </div>
              <button
                onClick={() => setActiveShopId(null)}
                className="text-xs font-bold px-2.5 py-1.5 rounded-xl bg-slate-900 text-white hover:bg-slate-800 shrink-0 cursor-pointer"
              >
                All Shops
              </button>
            </div>
          )}

          {/* Hero Time-Aware Card */}
          {!activeShop && (
            <div
              className={`rounded-2xl p-4 relative overflow-hidden border ${
                isLateNight
                  ? 'bg-gradient-to-r from-indigo-950 via-slate-900 to-slate-900 border-indigo-800/60'
                  : 'bg-gradient-to-r from-amber-50 via-orange-50 to-rose-50 border-orange-200/80'
              }`}
            >
              <div className="flex items-start justify-between gap-3">
                <div>
                  <span
                    className={`inline-flex items-center gap-1 text-[10px] font-bold uppercase tracking-wider px-2 py-0.5 rounded-full mb-2 ${
                      isLateNight
                        ? 'bg-amber-400/20 text-amber-300'
                        : 'bg-emerald-500/15 text-emerald-700'
                    }`}
                  >
                    <Zap className="w-3 h-3" />
                    {isLateNight ? '24x7 Night Mode (+₹30 fee)' : '0% Commission on Groceries'}
                  </span>
                  <h2
                    className={`font-display font-extrabold text-base leading-snug ${
                      isLateNight ? 'text-white' : 'text-slate-900'
                    }`}
                  >
                    {timeGreeting.title}
                  </h2>
                  <p
                    className={`text-xs mt-1 ${
                      isLateNight ? 'text-slate-300' : 'text-slate-600'
                    }`}
                  >
                    {timeGreeting.sub}
                  </p>
                </div>
                <div className="w-12 h-12 rounded-2xl bg-orange-500/15 flex items-center justify-center shrink-0">
                  {isLateNight ? (
                    <Moon className="w-6 h-6 text-amber-300" />
                  ) : (
                    <ShoppingBag className="w-6 h-6 text-orange-600" />
                  )}
                </div>
              </div>
            </div>
          )}

          {/* Live City Banner Ads (Controlled from Operator Hub) */}
          {!activeShop && liveBannerAds.length > 0 && (
            <div className="space-y-2.5">
              {liveBannerAds.map((ad) => (
                <div
                  key={ad.id}
                  style={{
                    background: `linear-gradient(135deg, ${ad.gradientFrom}, ${ad.gradientTo})`,
                  }}
                  className="rounded-2xl p-3.5 text-white shadow-md flex items-center justify-between gap-3 relative overflow-hidden"
                >
                  <div className="min-w-0">
                    <div className="flex items-center gap-1.5 mb-1">
                      <span className="text-[9px] font-bold uppercase tracking-wider px-1.5 py-0.5 rounded bg-white/20">
                        City Sponsor
                      </span>
                      <span className="text-xs font-bold text-amber-200 truncate">
                        {ad.advertiser}
                      </span>
                    </div>
                    <p className="font-display font-extrabold text-sm leading-tight">
                      {ad.headline}
                    </p>
                    <p className="text-[11px] text-white/80 mt-0.5 truncate">{ad.subheadline}</p>
                  </div>
                  <span className="shrink-0 px-3 py-1.5 rounded-xl bg-white text-slate-900 font-bold text-xs shadow-xs">
                    {ad.ctaText}
                  </span>
                </div>
              ))}
            </div>
          )}

          {/* Category Strip */}
          {!activeShop && (
            <div>
              <div className="flex items-center justify-between mb-2.5">
                <h3 className="font-display font-bold text-sm">Every shop, one place</h3>
                {selectedCategory !== 'All' && (
                  <button
                    onClick={() => setSelectedCategory('All')}
                    className="text-xs font-semibold text-orange-500 hover:underline cursor-pointer"
                  >
                    Show all
                  </button>
                )}
              </div>
              <div className="grid grid-cols-4 gap-2">
                {ALL_CATEGORIES.map((cat) => {
                  const hasShop = effectiveShops.some((s) => s.category === cat);
                  if (!hasShop) return null;
                  const active = selectedCategory === cat;
                  return (
                    <button
                      key={cat}
                      onClick={() => setSelectedCategory(active ? 'All' : cat)}
                      className={`flex flex-col items-center gap-1.5 p-2 rounded-2xl border transition-all cursor-pointer ${
                        active
                          ? 'border-orange-500 bg-orange-500/10 ring-1 ring-orange-500'
                          : isLateNight
                            ? 'border-slate-800 bg-slate-900 hover:border-slate-700'
                            : 'border-slate-200/80 bg-slate-50/70 hover:bg-white'
                      }`}
                    >
                      <ShopfrontMiniIllustration category={cat} size="sm" />
                      <span className="text-[11px] font-semibold truncate w-full text-center">
                        {getCategoryLabel(cat)}
                      </span>
                    </button>
                  );
                })}
              </div>
            </div>
          )}

          {/* Time-specific Featured Carousel (Morning Market Rate OR Late Night 24x7 Care) */}
          {!activeShop && selectedCategory === 'All' && !searchQuery && (
            <div>
              <div className="flex items-center justify-between mb-2.5">
                <h3 className="font-display font-bold text-sm">
                  {isLateNight ? '24x7 Emergency Essentials' : 'Fresh · Local Market Rate'}
                </h3>
                <span className="text-[10px] font-bold px-2 py-0.5 rounded-full bg-emerald-500/15 text-emerald-500">
                  {isLateNight ? 'Open Now' : '0% commission'}
                </span>
              </div>
              <div className="grid grid-cols-2 gap-2.5">
                {(isLateNight ? lateNightEssentials : morningEssentials).map((product) => (
                  <ProductCard
                    key={product.id}
                    product={product}
                    shop={effectiveShops.find((s) => s.id === product.shopId)}
                    qty={getQty(product.id)}
                    isDark={isLateNight}
                    onAdd={() => addToCart(product)}
                    onDec={() => decrementCart(product.id)}
                  />
                ))}
              </div>
            </div>
          )}

          {/* Nearby Open Shops */}
          {!activeShop && !searchQuery && (
            <div>
              <div className="flex items-center justify-between mb-2.5">
                <h3 className="font-display font-bold text-sm">Nearby Shops</h3>
                <span className="text-[11px] opacity-70">
                  {effectiveShops.filter((s) => s.effectivelyOpen).length} open now
                </span>
              </div>
              <div className="space-y-2">
                {effectiveShops.map((shop) => (
                  <button
                    key={shop.id}
                    onClick={() => setActiveShopId(shop.id)}
                    className={`w-full text-left p-3 rounded-2xl border flex items-center justify-between gap-3 transition-all cursor-pointer ${
                      isLateNight
                        ? 'bg-slate-900 border-slate-800 hover:border-slate-700'
                        : 'bg-white border-slate-200 hover:border-orange-300 hover:shadow-xs'
                    } ${!shop.effectivelyOpen ? 'opacity-60' : ''}`}
                  >
                    <div className="flex items-center gap-3 min-w-0">
                      <ShopfrontMiniIllustration category={shop.category} size="sm" />
                      <div className="min-w-0">
                        <div className="flex items-center gap-1.5">
                          <span className="font-display font-bold text-sm truncate">
                            {shop.name}
                          </span>
                          {shop.is24x7 && (
                            <span className="text-[9px] font-bold px-1.5 py-0.5 rounded bg-emerald-500/20 text-emerald-500">
                              24x7
                            </span>
                          )}
                        </div>
                        <p className="text-xs opacity-70 truncate">
                          {shop.distanceMeters} m · {shop.tagline}
                        </p>
                      </div>
                    </div>
                    <div className="shrink-0 flex flex-col items-end gap-1">
                      <span
                        className={`text-[10px] font-bold px-2 py-0.5 rounded-full ${
                          shop.effectivelyOpen
                            ? 'bg-emerald-500/15 text-emerald-500'
                            : 'bg-slate-500/20 text-slate-400'
                        }`}
                      >
                        {shop.effectivelyOpen ? 'OPEN' : 'CLOSED'}
                      </span>
                      <span className="text-[11px] font-mono-num opacity-75">
                        {shop.etaMinutes} min
                      </span>
                    </div>
                  </button>
                ))}
              </div>
            </div>
          )}

          {/* Filtered / All Live Products Catalog */}
          <div>
            <div className="flex items-center justify-between mb-2.5">
              <h3 className="font-display font-bold text-sm">
                {activeShop
                  ? `Menu · ${activeShop.name}`
                  : selectedCategory !== 'All'
                    ? `${getCategoryLabel(selectedCategory)} Products`
                    : 'All City Products'}
              </h3>
              <span className="text-xs opacity-70">{filteredProducts.length} items</span>
            </div>
            {filteredProducts.length === 0 ? (
              <div className="text-center py-8 px-4 rounded-2xl border border-dashed border-slate-300/60">
                <Store className="w-8 h-8 mx-auto opacity-40 mb-2" />
                <p className="text-sm font-semibold">No matching items found</p>
                <p className="text-xs opacity-70 mt-1">
                  Try clearing filters or search another item.
                </p>
              </div>
            ) : (
              <div className="grid grid-cols-2 gap-2.5">
                {filteredProducts.map((product) => (
                  <ProductCard
                    key={product.id}
                    product={product}
                    shop={effectiveShops.find((s) => s.id === product.shopId)}
                    qty={getQty(product.id)}
                    isDark={isLateNight}
                    onAdd={() => addToCart(product)}
                    onDec={() => decrementCart(product.id)}
                  />
                ))}
              </div>
            )}
          </div>
        </div>
      </div>

      {/* Floating Cart Bar */}
      <AnimatePresence>
        {cartItemCount > 0 && (
          <motion.div
            initial={{ y: 24, opacity: 0 }}
            animate={{ y: 0, opacity: 1 }}
            exit={{ y: 24, opacity: 0 }}
            className="fixed bottom-4 left-1/2 -translate-x-1/2 w-[calc(100%-2rem)] max-w-md z-40"
          >
            <button
              onClick={() => setIsCartOpen(true)}
              className="w-full rounded-2xl bg-slate-900 text-white px-4 py-3.5 shadow-2xl border border-slate-700/80 flex items-center justify-between cursor-pointer hover:bg-slate-800 transition"
            >
              <div className="flex items-center gap-3">
                <div className="w-9 h-9 rounded-xl bg-orange-500 flex items-center justify-center font-display font-extrabold text-sm">
                  {cartItemCount}
                </div>
                <div className="text-left">
                  <p className="text-xs text-slate-300 font-medium">
                    {cartItemCount} {cartItemCount === 1 ? 'item' : 'items'} · ₹{cartItemTotal} + ₹
                    {cartDelivery + cartLateNight} fee
                  </p>
                  <p className="font-display font-bold text-sm font-mono-num">
                    Total ₹{cartGrandTotal.toLocaleString('en-IN')}
                  </p>
                </div>
              </div>
              <div className="flex items-center gap-1.5 font-display font-bold text-sm text-amber-300">
                <span>Checkout</span>
                <ArrowRight className="w-4 h-4" />
              </div>
            </button>
          </motion.div>
        )}
      </AnimatePresence>

      {/* Checkout / Bill Details Drawer */}
      <AnimatePresence>
        {isCartOpen && (
          <motion.div
            initial={{ opacity: 0 }}
            animate={{ opacity: 1 }}
            exit={{ opacity: 0 }}
            className="fixed inset-0 z-50 bg-slate-950/60 backdrop-blur-xs flex items-end sm:items-center justify-center p-0 sm:p-4"
          >
            <motion.div
              initial={{ y: 60 }}
              animate={{ y: 0 }}
              exit={{ y: 60 }}
              className="w-full max-w-md bg-white text-slate-900 rounded-t-3xl sm:rounded-3xl p-5 shadow-2xl max-h-[90vh] overflow-y-auto"
            >
              <div className="flex items-center justify-between mb-4">
                <div>
                  <h3 className="font-display font-extrabold text-lg">Bill Details</h3>
                  <p className="text-xs text-slate-500">10-minute delivery from local shops</p>
                </div>
                <button
                  onClick={() => setIsCartOpen(false)}
                  className="p-2 rounded-full bg-slate-100 hover:bg-slate-200 cursor-pointer"
                >
                  <X className="w-4 h-4" />
                </button>
              </div>

              {/* Cart Items */}
              <div className="space-y-2.5 mb-4">
                {cart.map(({ product, quantity }) => (
                  <div
                    key={product.id}
                    className="flex items-center justify-between gap-2 p-2.5 rounded-xl bg-slate-50 border border-slate-200/80"
                  >
                    <div className="min-w-0">
                      <p className="font-semibold text-sm truncate">{product.name}</p>
                      <p className="text-xs text-slate-500">
                        ₹{product.sellingPrice.toLocaleString('en-IN')} ·{' '}
                        {product.isGroceryZeroCommission ? 'Market rate' : product.unit}
                      </p>
                    </div>
                    <div className="flex items-center gap-2 shrink-0">
                      <div className="flex items-center rounded-lg bg-white border border-slate-200">
                        <button
                          onClick={() => decrementCart(product.id)}
                          className="p-1.5 text-slate-700 hover:text-orange-600 cursor-pointer"
                        >
                          <Minus className="w-3.5 h-3.5" />
                        </button>
                        <span className="px-2 text-xs font-bold font-mono-num">{quantity}</span>
                        <button
                          onClick={() => addToCart(product)}
                          className="p-1.5 text-slate-700 hover:text-orange-600 cursor-pointer"
                        >
                          <Plus className="w-3.5 h-3.5" />
                        </button>
                      </div>
                      <span className="font-mono-num font-bold text-sm w-16 text-right">
                        ₹{(product.sellingPrice * quantity).toLocaleString('en-IN')}
                      </span>
                    </div>
                  </div>
                ))}
              </div>

              {/* Delivery Address */}
              <div className="mb-4">
                <label className="text-xs font-bold text-slate-600 block mb-1">
                  Deliver to
                </label>
                <input
                  type="text"
                  value={address}
                  onChange={(e) => setAddress(e.target.value)}
                  className="w-full px-3 py-2 rounded-xl border border-slate-200 text-sm font-medium focus:outline-none focus:ring-2 focus:ring-orange-500"
                />
              </div>

              {/* Transparent Bill Breakdown */}
              <div className="rounded-2xl bg-slate-50 border border-slate-200 p-3.5 space-y-2 text-sm mb-4">
                <div className="flex justify-between">
                  <span className="text-slate-600">Item total</span>
                  <span className="font-mono-num font-semibold">
                    ₹{cartItemTotal.toLocaleString('en-IN')}
                  </span>
                </div>
                <div className="flex justify-between items-center">
                  <span className="text-slate-600 flex items-center gap-1.5">
                    Commission
                    <span className="text-[10px] font-bold px-1.5 py-0.5 rounded bg-emerald-100 text-emerald-700">
                      0% on groceries
                    </span>
                  </span>
                  <span className="font-mono-num font-bold text-emerald-600">₹0</span>
                </div>
                <div className="flex justify-between">
                  <span className="text-slate-600">Delivery charge</span>
                  <span className="font-mono-num font-semibold">₹{cartDelivery}</span>
                </div>
                {cartLateNight > 0 && (
                  <div className="flex justify-between text-indigo-700 font-medium">
                    <span className="flex items-center gap-1">
                      <Moon className="w-3.5 h-3.5" />
                      Late night fee (11 PM+)
                    </span>
                    <span className="font-mono-num font-bold">+₹{cartLateNight}</span>
                  </div>
                )}
                <div className="pt-2 border-t border-slate-200 flex justify-between font-display font-extrabold text-base">
                  <span>To pay</span>
                  <span className="font-mono-num">
                    ₹{cartGrandTotal.toLocaleString('en-IN')}
                  </span>
                </div>
              </div>

              {/* Payment selector */}
              <div className="flex gap-2 mb-4">
                {(['UPI', 'Cash on Delivery'] as const).map((method) => (
                  <button
                    key={method}
                    onClick={() => setPaymentMethod(method)}
                    className={`flex-1 py-2 px-3 rounded-xl border text-xs font-bold transition cursor-pointer ${
                      paymentMethod === method
                        ? 'border-indigo-600 bg-indigo-50 text-indigo-700'
                        : 'border-slate-200 text-slate-600'
                    }`}
                  >
                    {method}
                  </button>
                ))}
              </div>

              <button
                onClick={handleCheckout}
                className="w-full py-3.5 rounded-2xl bg-indigo-600 hover:bg-indigo-700 text-white font-display font-bold text-sm shadow-lg shadow-indigo-600/25 flex items-center justify-center gap-2 cursor-pointer transition"
              >
                <ShieldCheck className="w-4 h-4" />
                <span>
                  Pay ₹{cartGrandTotal.toLocaleString('en-IN')} · Place Order
                </span>
              </button>
            </motion.div>
          </motion.div>
        )}
      </AnimatePresence>

      {/* Live Order Tracking & Delivery Rating Modal */}
      <AnimatePresence>
        {trackedOrder && (
          <motion.div
            initial={{ opacity: 0 }}
            animate={{ opacity: 1 }}
            exit={{ opacity: 0 }}
            className="fixed inset-0 z-50 bg-slate-950/65 backdrop-blur-xs flex items-end sm:items-center justify-center p-0 sm:p-4"
          >
            <motion.div
              initial={{ y: 60 }}
              animate={{ y: 0 }}
              exit={{ y: 60 }}
              className="w-full max-w-md bg-white text-slate-900 rounded-t-3xl sm:rounded-3xl p-5 shadow-2xl"
            >
              <div className="flex items-center justify-between mb-4">
                <div>
                  <span className="text-[10px] font-bold uppercase tracking-wider px-2 py-0.5 rounded-full bg-emerald-100 text-emerald-700">
                    {trackedOrder.id} · {trackedOrder.createdAtLabel}
                  </span>
                  <h3 className="font-display font-extrabold text-lg mt-1">
                    {trackedOrder.stage === 'delivered'
                      ? 'Delivered in 11 min!'
                      : 'Order in progress'}
                  </h3>
                </div>
                <button
                  onClick={() => setTrackedOrderId(null)}
                  className="p-2 rounded-full bg-slate-100 hover:bg-slate-200 cursor-pointer"
                >
                  <X className="w-4 h-4" />
                </button>
              </div>

              {/* Rider Card */}
              <div className="p-3.5 rounded-2xl bg-emerald-50 border border-emerald-200 flex items-center justify-between mb-4">
                <div className="flex items-center gap-3">
                  <div className="w-10 h-10 rounded-full bg-emerald-600 text-white font-display font-extrabold flex items-center justify-center">
                    {trackedOrder.riderName.slice(0, 1)}
                  </div>
                  <div>
                    <p className="font-bold text-sm text-emerald-950">
                      {trackedOrder.riderName} · Your Rider
                    </p>
                    <p className="text-xs text-emerald-700">
                      Picked up from {trackedOrder.shopName}
                    </p>
                  </div>
                </div>
                <Clock className="w-5 h-5 text-emerald-700" />
              </div>

              {/* 5-Stage Progress */}
              <div className="space-y-2 mb-4">
                {(
                  [
                    { key: 'placed', label: 'Order sent to shop' },
                    { key: 'accepted', label: 'Shop accepted & packing' },
                    { key: 'packed', label: 'Packed & ready for rider' },
                    { key: 'out_for_delivery', label: 'Rider on the way (10 min)' },
                    { key: 'delivered', label: 'Delivered at doorstep' },
                  ] as const
                ).map((step, idx) => {
                  const stages = [
                    'placed',
                    'accepted',
                    'packed',
                    'out_for_delivery',
                    'delivered',
                  ];
                  const activeIdx = stages.indexOf(trackedOrder.stage);
                  const done = idx <= activeIdx;
                  return (
                    <div key={step.key} className="flex items-center gap-2.5 text-sm">
                      <CheckCircle2
                        className={`w-4 h-4 shrink-0 ${
                          done ? 'text-emerald-600' : 'text-slate-300'
                        }`}
                      />
                      <span className={done ? 'font-semibold text-slate-900' : 'text-slate-400'}>
                        {step.label}
                      </span>
                    </div>
                  );
                })}
              </div>

              {trackedOrder.stage !== 'delivered' ? (
                <button
                  onClick={() => advanceOrderStage(trackedOrder.id)}
                  className="w-full py-3 rounded-2xl bg-slate-900 hover:bg-slate-800 text-white font-display font-bold text-sm cursor-pointer transition"
                >
                  Simulate Next Delivery Step →
                </button>
              ) : (
                <div className="p-4 rounded-2xl bg-slate-50 border border-slate-200">
                  <p className="font-display font-bold text-sm text-center mb-2">
                    How was your order?
                  </p>
                  <div className="flex justify-center gap-1.5 mb-3">
                    {[1, 2, 3, 4, 5].map((star) => (
                      <button
                        key={star}
                        onClick={() => setSelectedRating(star)}
                        className="cursor-pointer"
                      >
                        <Star
                          className={`w-6 h-6 ${
                            star <= (trackedOrder.rating ?? selectedRating)
                              ? 'fill-amber-400 text-amber-400'
                              : 'text-slate-300'
                          }`}
                        />
                      </button>
                    ))}
                  </div>
                  <div className="flex flex-wrap justify-center gap-1.5 mb-3">
                    {['Super Fresh', 'Fast Delivery', 'Doorstep Service'].map((tag) => {
                      const active = (trackedOrder.feedbackTags ?? selectedFeedbackTags).includes(
                        tag,
                      );
                      return (
                        <button
                          key={tag}
                          onClick={() =>
                            setSelectedFeedbackTags((prev) =>
                              prev.includes(tag) ? prev.filter((t) => t !== tag) : [...prev, tag],
                            )
                          }
                          className={`px-2.5 py-1 rounded-full text-xs font-semibold border cursor-pointer ${
                            active
                              ? 'bg-emerald-50 border-emerald-400 text-emerald-700'
                              : 'bg-white border-slate-200 text-slate-600'
                          }`}
                        >
                          {tag}
                        </button>
                      );
                    })}
                  </div>
                  {!trackedOrder.rating ? (
                    <button
                      onClick={() =>
                        rateOrder(trackedOrder.id, selectedRating, selectedFeedbackTags)
                      }
                      className="w-full py-2.5 rounded-xl bg-emerald-600 hover:bg-emerald-700 text-white font-bold text-xs cursor-pointer"
                    >
                      Submit Rating · Happily paid ₹{trackedOrder.deliveryCharge} delivery
                    </button>
                  ) : (
                    <p className="text-center text-xs font-semibold text-emerald-700">
                      Thanks! Rated {trackedOrder.rating}★ · ₹{trackedOrder.deliveryCharge}{' '}
                      delivery earned
                    </p>
                  )}
                </div>
              )}
            </motion.div>
          </motion.div>
        )}
      </AnimatePresence>
    </div>
  );
}

function ProductCard({
  product,
  shop,
  qty,
  isDark,
  onAdd,
  onDec,
}: {
  product: Product;
  shop?: Shop & { effectivelyOpen: boolean };
  qty: number;
  isDark: boolean;
  onAdd: () => void;
  onDec: () => void;
}) {
  const closed = shop ? !shop.effectivelyOpen : false;

  return (
    <div
      className={`rounded-2xl p-2.5 border flex flex-col justify-between transition ${
        isDark
          ? 'bg-slate-900 border-slate-800'
          : 'bg-white border-slate-200/90 hover:border-orange-300 shadow-xs'
      } ${closed ? 'opacity-65' : ''}`}
    >
      <div>
        <div className="relative">
          <ProductBadgeArt name={product.name} category={product.category} />
          {product.isGroceryZeroCommission && (
            <span className="absolute top-1.5 left-1.5 text-[9px] font-bold px-1.5 py-0.5 rounded bg-emerald-600 text-white shadow-xs">
              Market Rate
            </span>
          )}
        </div>
        <h4 className="font-display font-bold text-xs mt-2 leading-snug line-clamp-2">
          {product.name}
        </h4>
        <p className="text-[11px] opacity-65 mt-0.5 truncate">
          {product.unit} · {shop?.name ?? getCategoryLabel(product.category)}
        </p>
      </div>

      <div className="flex items-center justify-between gap-1 mt-2.5 pt-2 border-t border-slate-200/40">
        <span className="font-mono-num font-extrabold text-sm">
          ₹{product.sellingPrice.toLocaleString('en-IN')}
        </span>

        {closed ? (
          <span className="text-[10px] font-bold px-2 py-1 rounded-lg bg-slate-500/20 text-slate-400">
            Closed
          </span>
        ) : qty === 0 ? (
          <button
            onClick={onAdd}
            className="px-3 py-1 rounded-lg border border-orange-500 text-orange-600 hover:bg-orange-500 hover:text-white font-display font-bold text-xs transition cursor-pointer"
          >
            ADD
          </button>
        ) : (
          <div className="flex items-center rounded-lg bg-orange-500 text-white">
            <button onClick={onDec} className="px-1.5 py-1 cursor-pointer" aria-label="Decrease">
              <Minus className="w-3 h-3" />
            </button>
            <span className="px-1.5 text-xs font-bold font-mono-num">{qty}</span>
            <button onClick={onAdd} className="px-1.5 py-1 cursor-pointer" aria-label="Increase">
              <Plus className="w-3 h-3" />
            </button>
          </div>
        )}
      </div>
    </div>
  );
}
