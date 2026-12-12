import React, { useMemo, useState } from 'react';
import {
  CheckCircle2,
  PackagePlus,
  Power,
  Send,
  ShieldCheck,
  Store,
  TrendingUp,
} from 'lucide-react';
import { useMarketplace } from '../context/MarketplaceContext';
import { ShopCategory } from '../types/marketplace';
import { getCategoryLabel, ShopfrontMiniIllustration } from './ShopArtwork';

export function VendorApp() {
  const {
    shops,
    products,
    orders,
    selectedVendorShopId,
    setSelectedVendorShopId,
    toggleShopOpen,
    submitVendorProduct,
    advanceOrderStage,
  } = useMarketplace();

  const currentShop = shops.find((s) => s.id === selectedVendorShopId) ?? shops[0];
  const shopOrders = useMemo(
    () => orders.filter((o) => o.shopId === currentShop.id),
    [orders, currentShop.id],
  );
  const shopProducts = useMemo(
    () => products.filter((p) => p.shopId === currentShop.id),
    [products, currentShop.id],
  );

  const [name, setName] = useState('');
  const [subtitle, setSubtitle] = useState('');
  const [vendorPrice, setVendorPrice] = useState('');
  const [unit, setUnit] = useState('1 unit');
  const [stock, setStock] = useState('5');
  const [isZeroCommission, setIsZeroCommission] = useState(
    currentShop.category === 'Kirana' || currentShop.category === 'Dawai',
  );
  const [submittedNotice, setSubmittedNotice] = useState<string | null>(null);

  const handleSubmitProduct = (e: React.FormEvent) => {
    e.preventDefault();
    const parsedPrice = Number(vendorPrice);
    const parsedStock = Number(stock) || 1;
    if (!name.trim() || !parsedPrice || parsedPrice <= 0) return;

    submitVendorProduct({
      shopId: currentShop.id,
      name: name.trim(),
      subtitle: subtitle.trim() || `Supplied fresh by ${currentShop.name}`,
      category: currentShop.category as ShopCategory,
      vendorPrice: parsedPrice,
      unit: unit.trim() || '1 unit',
      stock: parsedStock,
      isGroceryZeroCommission: isZeroCommission,
    });

    setSubmittedNotice(
      isZeroCommission
        ? `"${name.trim()}" is now LIVE at market rate (₹${parsedPrice})!`
        : `"${name.trim()}" sent to Operator Hub for Margin Approval!`,
    );
    setName('');
    setSubtitle('');
    setVendorPrice('');
    setTimeout(() => setSubmittedNotice(null), 4000);
  };

  return (
    <div className="max-w-4xl mx-auto space-y-5 pb-12">
      {/* Top Banner explaining Vendor Role */}
      <div className="rounded-2xl bg-slate-900 text-white p-4 sm:p-5 flex flex-col sm:flex-row sm:items-center justify-between gap-4 shadow-lg">
        <div>
          <span className="inline-flex items-center gap-1.5 text-[10px] font-bold uppercase tracking-wider px-2.5 py-1 rounded-full bg-emerald-500/20 text-emerald-300 mb-2">
            <Store className="w-3 h-3" />
            Shop Partner App · Their Stock, Their Store
          </span>
          <h2 className="font-display font-extrabold text-xl">
            Manage Your Local Shop Online
          </h2>
          <p className="text-xs text-slate-300 mt-1">
            Toggle online orders, pack 10-min deliveries, and list new items with 100% of your
            vendor price guaranteed.
          </p>
        </div>

        {/* Select which shop to preview */}
        <div className="shrink-0">
          <label className="text-[11px] font-semibold text-slate-400 block mb-1">
            Switch Partner Shop
          </label>
          <select
            value={currentShop.id}
            onChange={(e) => {
              const nextId = e.target.value;
              setSelectedVendorShopId(nextId);
              const nextShop = shops.find((s) => s.id === nextId);
              setIsZeroCommission(
                nextShop?.category === 'Kirana' || nextShop?.category === 'Dawai',
              );
            }}
            className="bg-slate-800 border border-slate-700 text-white rounded-xl px-3 py-2 text-sm font-semibold focus:outline-none focus:ring-2 focus:ring-emerald-400"
          >
            {shops.map((shop) => (
              <option key={shop.id} value={shop.id}>
                {shop.name} ({getCategoryLabel(shop.category)})
              </option>
            ))}
          </select>
        </div>
      </div>

      {/* Main Partner Dashboard Grid */}
      <div className="grid grid-cols-1 lg:grid-cols-12 gap-5">
        {/* Left Column: Shop Card, Toggle & Orders */}
        <div className="lg:col-span-7 space-y-5">
          {/* Shop Status & Payout Card */}
          <div className="bg-white rounded-2xl border border-slate-200 p-4 sm:p-5 shadow-xs">
            <div className="flex items-center justify-between gap-3 pb-4 border-b border-slate-100">
              <div className="flex items-center gap-3">
                <ShopfrontMiniIllustration category={currentShop.category} size="md" />
                <div>
                  <h3 className="font-display font-extrabold text-lg text-slate-900">
                    {currentShop.name}
                  </h3>
                  <p className="text-xs text-slate-500">
                    {getCategoryLabel(currentShop.category)} · {currentShop.distanceMeters}m from Sector 14
                  </p>
                </div>
              </div>

              <button
                onClick={() => toggleShopOpen(currentShop.id)}
                className={`flex items-center gap-2 px-4 py-2.5 rounded-xl font-display font-bold text-xs transition cursor-pointer ${
                  currentShop.isOpen
                    ? 'bg-emerald-600 text-white shadow-sm shadow-emerald-600/20 hover:bg-emerald-700'
                    : 'bg-slate-200 text-slate-700 hover:bg-slate-300'
                }`}
              >
                <Power className="w-4 h-4" />
                <span>{currentShop.isOpen ? 'Online Orders: ON' : 'Offline'}</span>
              </button>
            </div>

            <div className="grid grid-cols-3 gap-3 pt-4">
              <div className="p-3 rounded-xl bg-slate-50 border border-slate-200/70">
                <p className="text-[11px] font-semibold text-slate-500">Orders Today</p>
                <p className="font-mono-num font-extrabold text-xl text-slate-900 mt-0.5">
                  {currentShop.totalOrdersToday}
                </p>
              </div>
              <div className="p-3 rounded-xl bg-emerald-50 border border-emerald-200/70">
                <p className="text-[11px] font-semibold text-emerald-700">100% Shop Payout</p>
                <p className="font-mono-num font-extrabold text-xl text-emerald-700 mt-0.5">
                  ₹{currentShop.todayPayout.toLocaleString('en-IN')}
                </p>
              </div>
              <div className="p-3 rounded-xl bg-indigo-50 border border-indigo-200/70">
                <p className="text-[11px] font-semibold text-indigo-700">Live Listings</p>
                <p className="font-mono-num font-extrabold text-xl text-indigo-700 mt-0.5">
                  {shopProducts.filter((p) => p.status === 'live').length}
                </p>
              </div>
            </div>
          </div>

          {/* Incoming Shop Orders */}
          <div className="bg-white rounded-2xl border border-slate-200 p-4 sm:p-5 shadow-xs">
            <div className="flex items-center justify-between mb-3">
              <h3 className="font-display font-bold text-base text-slate-900">
                Live Shop Orders
              </h3>
              <span className="text-xs font-semibold text-slate-500">
                {shopOrders.length} orders
              </span>
            </div>

            {shopOrders.length === 0 ? (
              <div className="text-center py-8 rounded-xl bg-slate-50 border border-dashed border-slate-200">
                <TrendingUp className="w-7 h-7 mx-auto text-slate-400 mb-2" />
                <p className="text-sm font-semibold text-slate-700">
                  Waiting for next customer order
                </p>
                <p className="text-xs text-slate-500 mt-1">
                  Place an order from {currentShop.name} in Customer App to see it pop up here!
                </p>
              </div>
            ) : (
              <div className="space-y-3">
                {shopOrders.map((order) => (
                  <div
                    key={order.id}
                    className="p-3.5 rounded-xl border border-slate-200 bg-slate-50/70 flex flex-col sm:flex-row sm:items-center justify-between gap-3"
                  >
                    <div>
                      <div className="flex items-center gap-2">
                        <span className="font-mono-num font-bold text-xs text-slate-900">
                          {order.id}
                        </span>
                        <span className="text-[10px] font-bold uppercase px-2 py-0.5 rounded-full bg-indigo-100 text-indigo-700">
                          {order.stage.replaceAll('_', ' ')}
                        </span>
                        <span className="text-xs text-slate-500">{order.createdAtLabel}</span>
                      </div>
                      <p className="text-xs text-slate-700 font-medium mt-1">
                        {order.items.map((i) => `${i.quantity}× ${i.product.name}`).join(', ')}
                      </p>
                      <p className="text-xs text-emerald-700 font-semibold mt-0.5">
                        Your Payout: ₹{order.vendorPayout.toLocaleString('en-IN')} (Rider:{' '}
                        {order.riderName})
                      </p>
                    </div>

                    {order.stage !== 'delivered' ? (
                      <button
                        onClick={() => advanceOrderStage(order.id)}
                        className="shrink-0 px-3.5 py-2 rounded-xl bg-slate-900 hover:bg-slate-800 text-white text-xs font-bold cursor-pointer transition"
                      >
                        {order.stage === 'placed'
                          ? 'Accept Order'
                          : order.stage === 'accepted'
                            ? 'Mark Packed'
                            : order.stage === 'packed'
                              ? 'Hand to Rider'
                              : 'Mark Delivered'}
                      </button>
                    ) : (
                      <span className="inline-flex items-center gap-1 text-xs font-bold text-emerald-600 shrink-0">
                        <CheckCircle2 className="w-4 h-4" />
                        Settled
                      </span>
                    )}
                  </div>
                ))}
              </div>
            )}
          </div>
        </div>

        {/* Right Column: Submit New Product for Listing */}
        <div className="lg:col-span-5 space-y-5">
          <div className="bg-white rounded-2xl border border-slate-200 p-4 sm:p-5 shadow-xs">
            <div className="flex items-center gap-2 mb-3">
              <div className="w-8 h-8 rounded-xl bg-orange-100 text-orange-600 flex items-center justify-center">
                <PackagePlus className="w-4 h-4" />
              </div>
              <div>
                <h3 className="font-display font-bold text-base text-slate-900">
                  List a New Product
                </h3>
                <p className="text-xs text-slate-500">
                  Set your vendor price — zero warehouse needed
                </p>
              </div>
            </div>

            {submittedNotice && (
              <div className="mb-3 p-3 rounded-xl bg-emerald-50 border border-emerald-200 text-xs font-semibold text-emerald-800 flex items-center gap-2">
                <ShieldCheck className="w-4 h-4 shrink-0 text-emerald-600" />
                <span>{submittedNotice}</span>
              </div>
            )}

            <form onSubmit={handleSubmitProduct} className="space-y-3">
              <div>
                <label className="text-xs font-bold text-slate-700 block mb-1">
                  Product Name
                </label>
                <input
                  type="text"
                  required
                  value={name}
                  onChange={(e) => setName(e.target.value)}
                  placeholder="e.g., Smart Air Fryer 4.5L or Fresh Paneer"
                  className="w-full px-3 py-2 rounded-xl border border-slate-200 text-sm focus:outline-none focus:ring-2 focus:ring-orange-500"
                />
              </div>

              <div className="grid grid-cols-2 gap-2.5">
                <div>
                  <label className="text-xs font-bold text-slate-700 block mb-1">
                    Your Price (₹)
                  </label>
                  <input
                    type="number"
                    required
                    min={1}
                    value={vendorPrice}
                    onChange={(e) => setVendorPrice(e.target.value)}
                    placeholder="e.g. 4200"
                    className="w-full px-3 py-2 rounded-xl border border-slate-200 text-sm font-mono-num font-bold focus:outline-none focus:ring-2 focus:ring-orange-500"
                  />
                </div>
                <div>
                  <label className="text-xs font-bold text-slate-700 block mb-1">
                    Unit / Pack
                  </label>
                  <input
                    type="text"
                    value={unit}
                    onChange={(e) => setUnit(e.target.value)}
                    placeholder="1 unit / 500 g"
                    className="w-full px-3 py-2 rounded-xl border border-slate-200 text-sm focus:outline-none focus:ring-2 focus:ring-orange-500"
                  />
                </div>
              </div>

              <div className="grid grid-cols-2 gap-2.5">
                <div>
                  <label className="text-xs font-bold text-slate-700 block mb-1">
                    In Stock Qty
                  </label>
                  <input
                    type="number"
                    min={1}
                    value={stock}
                    onChange={(e) => setStock(e.target.value)}
                    className="w-full px-3 py-2 rounded-xl border border-slate-200 text-sm font-mono-num focus:outline-none focus:ring-2 focus:ring-orange-500"
                  />
                </div>
                <div>
                  <label className="text-xs font-bold text-slate-700 block mb-1">
                    Short Note
                  </label>
                  <input
                    type="text"
                    value={subtitle}
                    onChange={(e) => setSubtitle(e.target.value)}
                    placeholder="Warranty / Fresh"
                    className="w-full px-3 py-2 rounded-xl border border-slate-200 text-sm focus:outline-none focus:ring-2 focus:ring-orange-500"
                  />
                </div>
              </div>

              <label className="flex items-center gap-2.5 p-2.5 rounded-xl bg-slate-50 border border-slate-200 cursor-pointer">
                <input
                  type="checkbox"
                  checked={isZeroCommission}
                  onChange={(e) => setIsZeroCommission(e.target.checked)}
                  className="rounded text-emerald-600 focus:ring-emerald-500"
                />
                <span className="text-xs text-slate-700 font-medium">
                  Daily Grocery / 0% Commission (Instant live at market rate)
                </span>
              </label>

              <button
                type="submit"
                className="w-full py-3 rounded-xl bg-orange-500 hover:bg-orange-600 text-white font-display font-bold text-sm shadow-md shadow-orange-500/20 flex items-center justify-center gap-2 cursor-pointer transition"
              >
                <Send className="w-4 h-4" />
                <span>
                  {isZeroCommission ? 'Publish Directly' : 'Submit for Listing Approval'}
                </span>
              </button>
            </form>
          </div>

          {/* Current Shop Inventory List */}
          <div className="bg-white rounded-2xl border border-slate-200 p-4 sm:p-5 shadow-xs">
            <h3 className="font-display font-bold text-sm text-slate-900 mb-3">
              Shop Catalog ({shopProducts.length})
            </h3>
            <div className="space-y-2 max-h-60 overflow-y-auto pr-1">
              {shopProducts.map((p) => (
                <div
                  key={p.id}
                  className="flex items-center justify-between gap-2 p-2.5 rounded-xl bg-slate-50 border border-slate-200/70"
                >
                  <div className="min-w-0">
                    <p className="font-semibold text-xs text-slate-900 truncate">{p.name}</p>
                    <p className="text-[11px] text-slate-500 font-mono-num">
                      Vendor: ₹{p.vendorPrice.toLocaleString('en-IN')} · App: ₹
                      {p.sellingPrice.toLocaleString('en-IN')}
                    </p>
                  </div>
                  <span
                    className={`shrink-0 text-[10px] font-bold px-2 py-0.5 rounded-full ${
                      p.status === 'live'
                        ? 'bg-emerald-100 text-emerald-700'
                        : 'bg-amber-100 text-amber-700'
                    }`}
                  >
                    {p.status === 'live' ? 'LIVE' : 'PENDING MARGIN'}
                  </span>
                </div>
              ))}
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
