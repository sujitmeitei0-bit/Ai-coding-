import React, { useState } from 'react';
import {
  BadgeIndianRupee,
  Calendar,
  Check,
  CheckCircle2,
  Layers,
  Megaphone,
  Moon,
  Palette,
  Percent,
  Sparkles,
  Store,
  Truck,
  X,
} from 'lucide-react';
import { useMarketplace } from '../context/MarketplaceContext';
import { BRAND_THEMES } from '../data/initialData';
import { Product } from '../types/marketplace';
import { getCategoryLabel, ShopfrontMiniIllustration } from './ShopArtwork';

type OperatorTab = 'margins' | 'vendors' | 'banners' | 'brand';

export function OperatorHub() {
  const {
    shops,
    products,
    vendorRequests,
    bannerAds,
    brandConfig,
    updateBrandConfig,
    approveProductMargin,
    approveVendorRequest,
    rejectVendorRequest,
    toggleBannerAdLive,
    revenueSummary,
  } = useMarketplace();

  const [activeTab, setActiveTab] = useState<OperatorTab>('margins');

  const pendingProducts = products.filter((p) => p.status === 'pending_approval');
  const pendingVendors = vendorRequests.filter((v) => v.status === 'pending');

  return (
    <div className="max-w-5xl mx-auto space-y-5 pb-12">
      {/* Top Operator Hero Summary — Zero Stock, 5 Revenue Streams */}
      <div className="rounded-3xl bg-gradient-to-br from-slate-950 via-indigo-950 to-slate-900 text-white p-5 sm:p-6 shadow-xl border border-indigo-900/60">
        <div className="flex flex-col lg:flex-row lg:items-center justify-between gap-5">
          <div>
            <div className="flex flex-wrap items-center gap-2 mb-2">
              <span className="text-[10px] font-bold uppercase tracking-wider px-2.5 py-1 rounded-full bg-orange-500/20 text-orange-300 border border-orange-500/30">
                Our Network · ₹0 Stock Held
              </span>
              <span className="text-[10px] font-bold uppercase tracking-wider px-2.5 py-1 rounded-full bg-emerald-500/20 text-emerald-300 border border-emerald-500/30">
                {shops.length} Active Shops
              </span>
            </div>
            <h2 className="font-display font-extrabold text-2xl sm:text-3xl tracking-tight">
              5 Revenue Streams, Zero Inventory
            </h2>
            <p className="text-xs sm:text-sm text-slate-300 mt-1 max-w-xl">
              Zero warehouses, zero inventory risk. Every order, product margin, banner ad, shop
              subscription, and late-night surge flows directly into your city operator ledger.
            </p>
          </div>

          <div className="grid grid-cols-2 gap-3 shrink-0">
            <div className="rounded-2xl bg-white/10 backdrop-blur-xs border border-white/15 px-4 py-3">
              <p className="text-[11px] font-semibold text-indigo-200">
                Today&apos;s Earnings ({revenueSummary.totalDailyOrdersCount} orders)
              </p>
              <p className="font-mono-num font-extrabold text-2xl text-amber-300 mt-0.5">
                ₹{revenueSummary.todayOperatorRevenue.toLocaleString('en-IN')}
              </p>
            </div>
            <div className="rounded-2xl bg-emerald-500/15 backdrop-blur-xs border border-emerald-400/30 px-4 py-3">
              <p className="text-[11px] font-semibold text-emerald-200">
                Projected Monthly
              </p>
              <p className="font-mono-num font-extrabold text-2xl text-emerald-300 mt-0.5">
                ₹{revenueSummary.monthlyProjectedRevenue.toLocaleString('en-IN')}
              </p>
            </div>
          </div>
        </div>

        {/* 5 Revenue Stream Breakdown Pills */}
        <div className="grid grid-cols-2 sm:grid-cols-5 gap-2.5 mt-5 pt-5 border-t border-white/10">
          <RevenueStreamCard
            icon={<Truck className="w-4 h-4 text-orange-300" />}
            label="1. Delivery Fee"
            value={`₹${revenueSummary.deliveryTotal.toLocaleString('en-IN')}`}
            hint="₹20 × daily orders"
          />
          <RevenueStreamCard
            icon={<Percent className="w-4 h-4 text-emerald-300" />}
            label="2. Product Margin"
            value={`₹${revenueSummary.marginTotal.toLocaleString('en-IN')}`}
            hint="Non-grocery markup"
          />
          <RevenueStreamCard
            icon={<Megaphone className="w-4 h-4 text-pink-300" />}
            label="3. Banner Ads"
            value={`₹${revenueSummary.bannerMonthlyTotal.toLocaleString('en-IN')}/mo`}
            hint={`${bannerAds.filter((b) => b.isLive).length} active sponsor`}
          />
          <RevenueStreamCard
            icon={<Store className="w-4 h-4 text-sky-300" />}
            label="4. Listing Fees"
            value={`₹${revenueSummary.listingMonthlyTotal.toLocaleString('en-IN')}/mo`}
            hint={`${shops.length} partner shops`}
          />
          <RevenueStreamCard
            icon={<Moon className="w-4 h-4 text-amber-300" />}
            label="5. Late Night Fee"
            value={`₹${revenueSummary.lateNightTotal.toLocaleString('en-IN')}`}
            hint="+₹30 after 11 PM"
          />
        </div>
      </div>

      {/* Sub-Navigation Tabs */}
      <div className="flex flex-wrap gap-2">
        {(
          [
            {
              id: 'margins',
              label: 'Margin Approvals',
              count: pendingProducts.length,
              icon: BadgeIndianRupee,
            },
            {
              id: 'vendors',
              label: 'Vendor Requests',
              count: pendingVendors.length,
              icon: Store,
            },
            {
              id: 'banners',
              label: 'Banner Ads',
              count: bannerAds.filter((b) => b.isLive).length,
              icon: Megaphone,
            },
            {
              id: 'brand',
              label: 'Brand Studio',
              count: 0,
              icon: Palette,
            },
          ] as const
        ).map((tab) => {
          const Icon = tab.icon;
          const active = activeTab === tab.id;
          return (
            <button
              key={tab.id}
              onClick={() => setActiveTab(tab.id)}
              className={`flex items-center gap-2 px-4 py-2.5 rounded-2xl text-xs font-display font-bold border transition cursor-pointer ${
                active
                  ? 'bg-slate-900 text-white border-slate-900 shadow-sm'
                  : 'bg-white text-slate-700 border-slate-200 hover:border-slate-300'
              }`}
            >
              <Icon className="w-4 h-4" />
              <span>{tab.label}</span>
              {tab.count > 0 && (
                <span
                  className={`px-1.5 py-0.5 rounded-full text-[10px] font-mono-num ${
                    active ? 'bg-orange-500 text-white' : 'bg-orange-100 text-orange-700'
                  }`}
                >
                  {tab.count}
                </span>
              )}
            </button>
          );
        })}
      </div>

      {/* Active Operator Panel */}
      {activeTab === 'margins' && (
        <div className="space-y-4">
          <div className="flex items-center justify-between">
            <div>
              <h3 className="font-display font-extrabold text-lg text-slate-900">
                Listing · Approve & Set Your Margin
              </h3>
              <p className="text-xs text-slate-500">
                Vendors get 100% of their vendor price. Set your customer selling price and publish
                live to the app.
              </p>
            </div>
          </div>

          {pendingProducts.length === 0 ? (
            <div className="bg-white rounded-2xl border border-slate-200 p-8 text-center">
              <CheckCircle2 className="w-10 h-10 text-emerald-500 mx-auto mb-2" />
              <p className="font-display font-bold text-slate-900">
                All vendor product listings are approved!
              </p>
              <p className="text-xs text-slate-500 mt-1">
                Go to Shop Partner tab to submit a new non-grocery product and test margin
                approval.
              </p>
            </div>
          ) : (
            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              {pendingProducts.map((product) => (
                <MarginApprovalCard
                  key={product.id}
                  product={product}
                  shopName={shops.find((s) => s.id === product.shopId)?.name ?? 'Partner Shop'}
                  onPublish={(price) => approveProductMargin(product.id, price)}
                />
              ))}
            </div>
          )}
        </div>
      )}

      {activeTab === 'vendors' && (
        <div className="bg-white rounded-2xl border border-slate-200 p-5 shadow-xs space-y-4">
          <div>
            <h3 className="font-display font-extrabold text-lg text-slate-900">
              Vendor Requests · Shops Waiting to Join
            </h3>
            <p className="text-xs text-slate-500">
              Approve local city shops to add them to the Customer App and earn monthly listing
              fees.
            </p>
          </div>

          <div className="space-y-3">
            {vendorRequests.map((req) => (
              <div
                key={req.id}
                className="p-4 rounded-2xl border border-slate-200 bg-slate-50/70 flex flex-col sm:flex-row sm:items-center justify-between gap-4"
              >
                <div className="flex items-center gap-3.5">
                  <ShopfrontMiniIllustration category={req.category} size="md" />
                  <div>
                    <div className="flex items-center gap-2">
                      <h4 className="font-display font-bold text-base text-slate-900">
                        {req.shopName}
                      </h4>
                      <span className="text-[10px] font-bold px-2 py-0.5 rounded-full bg-slate-200 text-slate-700">
                        {req.area}
                      </span>
                    </div>
                    <p className="text-xs text-slate-600 mt-0.5">{req.tags}</p>
                    <p className="text-xs font-semibold text-indigo-700 mt-1 font-mono-num">
                      Listing fee: ₹{req.monthlyFee.toLocaleString('en-IN')}/month
                    </p>
                  </div>
                </div>

                {req.status === 'pending' ? (
                  <div className="flex items-center gap-2 shrink-0">
                    <button
                      onClick={() => rejectVendorRequest(req.id)}
                      className="p-2.5 rounded-xl border border-slate-200 bg-white text-slate-500 hover:text-rose-600 cursor-pointer"
                      aria-label="Reject"
                    >
                      <X className="w-4 h-4" />
                    </button>
                    <button
                      onClick={() => approveVendorRequest(req.id)}
                      className="px-4 py-2.5 rounded-xl bg-orange-500 hover:bg-orange-600 text-white font-display font-bold text-xs shadow-sm cursor-pointer transition flex items-center gap-1.5"
                    >
                      <Check className="w-4 h-4" />
                      <span>Approve & Go Live</span>
                    </button>
                  </div>
                ) : (
                  <span
                    className={`shrink-0 px-3 py-1.5 rounded-xl text-xs font-bold ${
                      req.status === 'approved'
                        ? 'bg-emerald-100 text-emerald-700'
                        : 'bg-rose-100 text-rose-700'
                    }`}
                  >
                    {req.status === 'approved' ? '✓ Joined City Network' : 'Declined'}
                  </span>
                )}
              </div>
            ))}
          </div>
        </div>
      )}

      {activeTab === 'banners' && (
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          {bannerAds.map((ad) => (
            <div
              key={ad.id}
              className="bg-white rounded-2xl border border-slate-200 p-4 sm:p-5 shadow-xs flex flex-col justify-between space-y-4"
            >
              <div>
                <div
                  style={{
                    background: `linear-gradient(135deg, ${ad.gradientFrom}, ${ad.gradientTo})`,
                  }}
                  className="rounded-2xl p-4 text-white mb-3"
                >
                  <div className="flex items-center justify-between mb-1">
                    <span className="text-[10px] font-bold uppercase tracking-wider px-2 py-0.5 rounded bg-white/20">
                      {ad.advertiser}
                    </span>
                    <span
                      className={`text-[10px] font-bold px-2 py-0.5 rounded-full ${
                        ad.isLive ? 'bg-emerald-400 text-slate-950' : 'bg-white/20 text-white'
                      }`}
                    >
                      {ad.isLive ? '● LIVE' : 'PAUSED'}
                    </span>
                  </div>
                  <p className="font-display font-extrabold text-base">{ad.headline}</p>
                  <p className="text-xs text-white/80 mt-0.5">{ad.subheadline}</p>
                </div>

                <div className="space-y-1.5 text-xs">
                  <div className="flex justify-between">
                    <span className="text-slate-500">Placement</span>
                    <span className="font-semibold text-slate-900">{ad.placement}</span>
                  </div>
                  <div className="flex justify-between">
                    <span className="text-slate-500">Monthly Billing</span>
                    <span className="font-mono-num font-bold text-emerald-700">
                      ₹{ad.monthlyFee.toLocaleString('en-IN')} / month
                    </span>
                  </div>
                </div>

                {/* 30-day active slot calendar */}
                <div className="mt-3 pt-3 border-t border-slate-100">
                  <div className="flex items-center gap-1.5 text-[11px] font-semibold text-slate-500 mb-2">
                    <Calendar className="w-3.5 h-3.5" />
                    <span>30-Day Banner Slot Calendar</span>
                  </div>
                  <div className="grid grid-cols-10 gap-1">
                    {Array.from({ length: 30 }, (_, idx) => idx + 1).map((day) => {
                      const active = ad.activeDays.includes(day) && ad.isLive;
                      return (
                        <div
                          key={day}
                          className={`h-6 rounded-md text-[10px] font-mono-num font-bold flex items-center justify-center ${
                            active
                              ? 'bg-rose-500 text-white'
                              : 'bg-slate-100 text-slate-400'
                          }`}
                        >
                          {day}
                        </div>
                      );
                    })}
                  </div>
                </div>
              </div>

              <button
                onClick={() => toggleBannerAdLive(ad.id)}
                className={`w-full py-2.5 rounded-xl font-display font-bold text-xs cursor-pointer transition ${
                  ad.isLive
                    ? 'bg-slate-900 text-white hover:bg-slate-800'
                    : 'bg-emerald-600 text-white hover:bg-emerald-700'
                }`}
              >
                {ad.isLive ? 'Pause Banner Campaign' : 'Activate on Customer Home Screen'}
              </button>
            </div>
          ))}
        </div>
      )}

      {activeTab === 'brand' && (
        <div className="bg-white rounded-2xl border border-slate-200 p-5 shadow-xs space-y-5">
          <div className="flex items-start justify-between gap-4">
            <div>
              <h3 className="font-display font-extrabold text-lg text-slate-900">
                Your App · Your Brand · White-Label Studio
              </h3>
              <p className="text-xs text-slate-500 mt-0.5">
                Customize your city marketplace name, city badge, and color theme. Changes reflect
                immediately in the Customer App.
              </p>
            </div>
            <Sparkles className="w-6 h-6 text-orange-500 shrink-0" />
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <div>
              <label className="text-xs font-bold text-slate-700 block mb-1.5">
                Brand / App Name
              </label>
              <input
                type="text"
                value={brandConfig.appName}
                onChange={(e) => updateBrandConfig({ appName: e.target.value })}
                className="w-full px-3.5 py-2.5 rounded-xl border border-slate-200 text-sm font-display font-bold focus:outline-none focus:ring-2 focus:ring-indigo-500"
              />
              <div className="flex flex-wrap gap-1.5 mt-2">
                {['SheharMart', 'CityMart', 'LocalBazaar', 'MetroFresh'].map((preset) => (
                  <button
                    key={preset}
                    onClick={() => updateBrandConfig({ appName: preset })}
                    className="px-2.5 py-1 rounded-lg bg-slate-100 hover:bg-slate-200 text-xs font-semibold text-slate-700 cursor-pointer"
                  >
                    {preset}
                  </button>
                ))}
              </div>
            </div>

            <div>
              <label className="text-xs font-bold text-slate-700 block mb-1.5">
                City & Delivery Zone
              </label>
              <input
                type="text"
                value={brandConfig.cityName}
                onChange={(e) => updateBrandConfig({ cityName: e.target.value })}
                className="w-full px-3.5 py-2.5 rounded-xl border border-slate-200 text-sm font-medium focus:outline-none focus:ring-2 focus:ring-indigo-500"
              />
            </div>
          </div>

          <div>
            <label className="text-xs font-bold text-slate-700 block mb-2">
              Choose Brand Color Theme
            </label>
            <div className="grid grid-cols-2 sm:grid-cols-4 gap-3">
              {BRAND_THEMES.map((theme) => {
                const selected = brandConfig.themeId === theme.id;
                return (
                  <button
                    key={theme.id}
                    onClick={() => updateBrandConfig({ themeId: theme.id })}
                    className={`p-3 rounded-2xl border text-left transition cursor-pointer ${
                      selected
                        ? 'border-slate-900 ring-2 ring-slate-900/20 bg-slate-50'
                        : 'border-slate-200 hover:border-slate-300'
                    }`}
                  >
                    <div className={`h-8 rounded-xl bg-gradient-to-r ${theme.badgeBg} mb-2`} />
                    <p className="font-display font-bold text-xs text-slate-900">{theme.label}</p>
                  </button>
                );
              })}
            </div>
          </div>
        </div>
      )}
    </div>
  );
}

function RevenueStreamCard({
  icon,
  label,
  value,
  hint,
}: {
  icon: React.ReactNode;
  label: string;
  value: string;
  hint: string;
}) {
  return (
    <div className="rounded-2xl bg-white/5 border border-white/10 p-3">
      <div className="flex items-center gap-1.5 mb-1">
        {icon}
        <span className="text-[11px] font-semibold text-slate-200 truncate">{label}</span>
      </div>
      <p className="font-mono-num font-extrabold text-base text-white">{value}</p>
      <p className="text-[10px] text-slate-400 mt-0.5 truncate">{hint}</p>
    </div>
  );
}

function MarginApprovalCard({
  product,
  shopName,
  onPublish,
}: {
  product: Product;
  shopName: string;
  onPublish: (sellingPrice: number) => void;
}) {
  const [sellingPriceInput, setSellingPriceInput] = useState(
    String(product.sellingPrice > product.vendorPrice ? product.sellingPrice : product.vendorPrice + 800),
  );

  const numericSelling = Number(sellingPriceInput) || product.vendorPrice;
  const margin = Math.max(0, numericSelling - product.vendorPrice);

  return (
    <div className="bg-white rounded-2xl border border-slate-200 p-4 sm:p-5 shadow-xs space-y-4">
      <div className="flex items-start justify-between gap-3">
        <div>
          <span className="text-[10px] font-bold uppercase tracking-wider px-2 py-0.5 rounded-full bg-indigo-100 text-indigo-700">
            {shopName} · {getCategoryLabel(product.category)}
          </span>
          <h4 className="font-display font-extrabold text-base text-slate-900 mt-1.5">
            {product.name}
          </h4>
          <p className="text-xs text-slate-500">{product.subtitle}</p>
        </div>
        <Layers className="w-5 h-5 text-indigo-500 shrink-0" />
      </div>

      <div className="p-3 rounded-xl bg-slate-50 border border-slate-200 flex items-center justify-between">
        <span className="text-xs font-semibold text-slate-600">Vendor Price (100% to shop)</span>
        <span className="font-mono-num font-extrabold text-base text-slate-900">
          ₹{product.vendorPrice.toLocaleString('en-IN')}
        </span>
      </div>

      <div>
        <label className="text-xs font-bold text-slate-700 block mb-1.5">
          Your Selling Price (₹)
        </label>
        <input
          type="number"
          min={product.vendorPrice}
          value={sellingPriceInput}
          onChange={(e) => setSellingPriceInput(e.target.value)}
          className="w-full px-3.5 py-2.5 rounded-xl border-2 border-indigo-200 text-base font-mono-num font-extrabold text-slate-900 focus:outline-none focus:border-indigo-600"
        />
        <div className="flex flex-wrap gap-1.5 mt-2">
          {[200, 500, 800, 1200].map((bump) => (
            <button
              key={bump}
              type="button"
              onClick={() => setSellingPriceInput(String(product.vendorPrice + bump))}
              className="px-2.5 py-1 rounded-lg bg-slate-100 hover:bg-indigo-50 hover:text-indigo-700 text-xs font-mono-num font-bold text-slate-700 cursor-pointer"
            >
              +₹{bump}
            </button>
          ))}
        </div>
      </div>

      <div className="p-3.5 rounded-xl bg-emerald-50 border border-emerald-200 flex items-center justify-between">
        <div>
          <p className="text-xs font-bold text-emerald-800">Your Margin (Per Order)</p>
          <p className="text-[11px] text-emerald-700">
            Customer sees ₹{numericSelling.toLocaleString('en-IN')}
          </p>
        </div>
        <span className="font-mono-num font-extrabold text-lg text-emerald-700">
          +₹{margin.toLocaleString('en-IN')}
        </span>
      </div>

      <button
        onClick={() => onPublish(numericSelling)}
        className="w-full py-3 rounded-xl bg-slate-900 hover:bg-slate-800 text-white font-display font-bold text-sm cursor-pointer transition"
      >
        Publish to Customer App →
      </button>
    </div>
  );
}
