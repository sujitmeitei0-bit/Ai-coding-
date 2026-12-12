/**
 * @license
 * SPDX-License-Identifier: Apache-2.0
 */

import React from 'react';
import { BarChart3, ShoppingBag, Store, Zap } from 'lucide-react';
import { MarketplaceProvider, useMarketplace } from './context/MarketplaceContext';
import { CustomerApp } from './components/CustomerApp';
import { VendorApp } from './components/VendorApp';
import { OperatorHub } from './components/OperatorHub';
import { AppRole } from './types/marketplace';

function MarketplaceShell() {
  const {
    role,
    setRole,
    brandConfig,
    activeTheme,
    products,
    vendorRequests,
    shops,
    revenueSummary,
  } = useMarketplace();

  const pendingOperatorCount =
    products.filter((p) => p.status === 'pending_approval').length +
    vendorRequests.filter((v) => v.status === 'pending').length;

  const navItems: {
    id: AppRole;
    label: string;
    sub: string;
    icon: React.ComponentType<{ className?: string }>;
    badge?: number;
  }[] = [
    {
      id: 'customer',
      label: 'Customer App',
      sub: '10-min storefront',
      icon: ShoppingBag,
    },
    {
      id: 'vendor',
      label: 'Shop Partner',
      sub: `${shops.filter((s) => s.isOpen).length} shops online`,
      icon: Store,
    },
    {
      id: 'operator',
      label: 'Operator Hub',
      sub: '5 revenue streams',
      icon: BarChart3,
      badge: pendingOperatorCount,
    },
  ];

  return (
    <div className="min-h-screen bg-[#F5F7FB] text-slate-900 flex flex-col">
      {/* Sticky Global Role Bar */}
      <header className="sticky top-0 z-30 bg-white/90 backdrop-blur-md border-b border-slate-200/80">
        <div className="max-w-6xl mx-auto px-3 sm:px-6 py-2.5 flex flex-col md:flex-row md:items-center justify-between gap-2.5">
          {/* Brand Identity */}
          <div className="flex items-center justify-between gap-3">
            <div className="flex items-center gap-2.5">
              <div
                className={`w-9 h-9 rounded-xl bg-gradient-to-br ${activeTheme.badgeBg} text-white flex items-center justify-center font-display font-extrabold text-sm shadow-sm`}
              >
                {brandConfig.appName.slice(0, 1).toUpperCase()}
              </div>
              <div>
                <div className="flex items-center gap-1.5">
                  <h1 className="font-display font-extrabold text-base tracking-tight text-slate-900">
                    {brandConfig.appName}
                  </h1>
                  <span className="inline-flex items-center gap-0.5 text-[10px] font-bold px-1.5 py-0.5 rounded-full bg-orange-100 text-orange-700">
                    <Zap className="w-2.5 h-2.5" />
                    ₹0 Stock
                  </span>
                </div>
                <p className="text-[11px] text-slate-500 font-medium">
                  {brandConfig.cityName} · One App, Whole City
                </p>
              </div>
            </div>

            {/* Mobile live revenue pill */}
            <button
              onClick={() => setRole('operator')}
              className="md:hidden px-2.5 py-1 rounded-xl bg-slate-900 text-amber-300 font-mono-num font-bold text-xs cursor-pointer"
            >
              ₹{revenueSummary.todayOperatorRevenue.toLocaleString('en-IN')} today
            </button>
          </div>

          {/* 3-Role Switcher */}
          <nav
            aria-label="Workspace Switcher"
            className="grid grid-cols-3 md:flex items-center gap-1.5 bg-slate-100 p-1 rounded-2xl border border-slate-200/70"
          >
            {navItems.map((item) => {
              const Icon = item.icon;
              const active = role === item.id;
              return (
                <button
                  key={item.id}
                  onClick={() => setRole(item.id)}
                  className={`relative flex items-center justify-center md:justify-start gap-2 px-3 py-2 rounded-xl text-xs font-display font-bold transition cursor-pointer ${
                    active
                      ? 'bg-white text-slate-900 shadow-xs'
                      : 'text-slate-600 hover:text-slate-900'
                  }`}
                >
                  <Icon
                    className={`w-4 h-4 shrink-0 ${
                      active ? 'text-orange-500' : 'text-slate-500'
                    }`}
                  />
                  <span className="truncate">{item.label}</span>
                  {item.badge !== undefined && item.badge > 0 && (
                    <span className="px-1.5 py-0.5 rounded-full text-[10px] font-mono-num bg-orange-500 text-white">
                      {item.badge}
                    </span>
                  )}
                </button>
              );
            })}
          </nav>

          {/* Desktop Live Ledger Ticker */}
          <div className="hidden lg:flex items-center gap-3 pl-3 border-l border-slate-200">
            <div className="text-right">
              <p className="text-[10px] font-semibold uppercase tracking-wider text-slate-400">
                Operator Today
              </p>
              <p className="font-mono-num font-extrabold text-sm text-emerald-700">
                ₹{revenueSummary.todayOperatorRevenue.toLocaleString('en-IN')}
              </p>
            </div>
          </div>
        </div>
      </header>

      {/* Main Content */}
      <main className="flex-1 max-w-6xl w-full mx-auto px-3 sm:px-6 pt-5">
        {role === 'customer' && <CustomerApp />}
        {role === 'vendor' && <VendorApp />}
        {role === 'operator' && <OperatorHub />}
      </main>
    </div>
  );
}

export default function App() {
  return (
    <MarketplaceProvider>
      <MarketplaceShell />
    </MarketplaceProvider>
  );
}
