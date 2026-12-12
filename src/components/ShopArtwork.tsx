import React from 'react';
import {
  BookOpen,
  CakeSlice,
  Cpu,
  Cross,
  Milk,
  Package,
  Shirt,
  ShoppingBasket,
  Sparkles,
  Wrench,
} from 'lucide-react';
import { ShopCategory } from '../types/marketplace';

interface CategoryArtProps {
  category: ShopCategory;
  size?: 'sm' | 'md' | 'lg';
}

const CATEGORY_STYLES: Record<
  ShopCategory,
  { bg: string; awning: string; iconBg: string; label: string }
> = {
  Kirana: {
    bg: 'from-amber-50 to-orange-100 border-orange-200',
    awning: 'bg-orange-500',
    iconBg: 'text-orange-600',
    label: 'Grocery',
  },
  Dawai: {
    bg: 'from-emerald-50 to-teal-100 border-emerald-200',
    awning: 'bg-emerald-600',
    iconBg: 'text-emerald-700',
    label: 'Pharmacy',
  },
  Electronics: {
    bg: 'from-sky-50 to-indigo-100 border-indigo-200',
    awning: 'bg-indigo-600',
    iconBg: 'text-indigo-700',
    label: 'Electronics',
  },
  Bakery: {
    bg: 'from-pink-50 to-rose-100 border-pink-200',
    awning: 'bg-rose-500',
    iconBg: 'text-rose-600',
    label: 'Bakery',
  },
  Mithai: {
    bg: 'from-yellow-50 to-amber-100 border-amber-200',
    awning: 'bg-amber-500',
    iconBg: 'text-amber-700',
    label: 'Sweets',
  },
  Fashion: {
    bg: 'from-purple-50 to-violet-100 border-violet-200',
    awning: 'bg-violet-600',
    iconBg: 'text-violet-700',
    label: 'Fashion',
  },
  Hardware: {
    bg: 'from-slate-100 to-zinc-200 border-slate-300',
    awning: 'bg-slate-700',
    iconBg: 'text-slate-700',
    label: 'Hardware',
  },
  Stationery: {
    bg: 'from-cyan-50 to-blue-100 border-cyan-200',
    awning: 'bg-cyan-600',
    iconBg: 'text-cyan-700',
    label: 'Stationery',
  },
};

export function getCategoryLabel(category: ShopCategory): string {
  return CATEGORY_STYLES[category]?.label ?? category;
}

export function CategoryIcon({
  category,
  className = 'w-5 h-5',
}: {
  category: ShopCategory;
  className?: string;
}) {
  switch (category) {
    case 'Kirana':
      return <ShoppingBasket className={className} />;
    case 'Dawai':
      return <Cross className={className} />;
    case 'Electronics':
      return <Cpu className={className} />;
    case 'Bakery':
      return <CakeSlice className={className} />;
    case 'Mithai':
      return <Sparkles className={className} />;
    case 'Fashion':
      return <Shirt className={className} />;
    case 'Hardware':
      return <Wrench className={className} />;
    case 'Stationery':
      return <BookOpen className={className} />;
    default:
      return <Package className={className} />;
  }
}

export function ShopfrontMiniIllustration({ category, size = 'md' }: CategoryArtProps) {
  const style = CATEGORY_STYLES[category];
  const dim = size === 'sm' ? 'w-12 h-12' : size === 'lg' ? 'w-16 h-16' : 'w-14 h-14';

  return (
    <div
      className={`${dim} relative rounded-2xl bg-gradient-to-br ${style.bg} border shadow-xs flex flex-col items-center justify-center overflow-hidden shrink-0`}
    >
      {/* Striped Shop Awning */}
      <div className="absolute top-0 inset-x-0 h-3 flex">
        <div className={`flex-1 ${style.awning}`} />
        <div className="flex-1 bg-white/90" />
        <div className={`flex-1 ${style.awning}`} />
        <div className="flex-1 bg-white/90" />
        <div className={`flex-1 ${style.awning}`} />
      </div>
      <div className={`mt-2 ${style.iconBg}`}>
        <CategoryIcon category={category} className={size === 'lg' ? 'w-7 h-7' : 'w-6 h-6'} />
      </div>
    </div>
  );
}

export function ProductBadgeArt({
  name,
  category,
}: {
  name: string;
  category: ShopCategory;
}) {
  const lower = name.toLowerCase();
  const style = CATEGORY_STYLES[category];

  let symbol = <CategoryIcon category={category} className="w-7 h-7" />;
  if (lower.includes('doodh') || lower.includes('milk')) {
    symbol = <Milk className="w-7 h-7 text-sky-600" />;
  } else if (lower.includes('bread')) {
    symbol = (
      <span className="text-2xl leading-none" role="img" aria-label="bread">
        🍞
      </span>
    );
  } else if (lower.includes('anda') || lower.includes('egg')) {
    symbol = (
      <span className="text-2xl leading-none" role="img" aria-label="eggs">
        🥚
      </span>
    );
  } else if (lower.includes('fridge')) {
    symbol = (
      <span className="text-2xl leading-none" role="img" aria-label="fridge">
        🧊
      </span>
    );
  } else if (lower.includes('cough') || lower.includes('syrup')) {
    symbol = (
      <span className="text-2xl leading-none" role="img" aria-label="medicine">
        💊
      </span>
    );
  } else if (lower.includes('cake')) {
    symbol = (
      <span className="text-2xl leading-none" role="img" aria-label="cake">
        🎂
      </span>
    );
  }

  return (
    <div
      className={`w-full h-24 rounded-xl bg-gradient-to-br ${style.bg} border flex items-center justify-center relative overflow-hidden`}
    >
      <div className="absolute -right-3 -bottom-3 w-12 h-12 rounded-full bg-white/40" />
      <div className="relative z-10">{symbol}</div>
    </div>
  );
}
