export type AppRole = 'customer' | 'vendor' | 'operator';

export type TimeSlot = 'morning' | 'afternoon' | 'latenight';

export type ShopCategory =
  | 'Kirana'
  | 'Dawai'
  | 'Electronics'
  | 'Bakery'
  | 'Mithai'
  | 'Fashion'
  | 'Hardware'
  | 'Stationery';

export interface Shop {
  id: string;
  name: string;
  category: ShopCategory;
  distanceMeters: number;
  isOpen: boolean;
  is24x7: boolean;
  rating: number;
  etaMinutes: number;
  tagline: string;
  accentHex: string;
  monthlyListingFee: number;
  totalOrdersToday: number;
  todayPayout: number;
}

export interface Product {
  id: string;
  shopId: string;
  name: string;
  subtitle: string;
  category: ShopCategory;
  vendorPrice: number;
  sellingPrice: number;
  unit: string;
  stock: number;
  isGroceryZeroCommission: boolean;
  isFeaturedMorning?: boolean;
  isLateNightEssential?: boolean;
  status: 'live' | 'pending_approval';
}

export interface CartItem {
  product: Product;
  quantity: number;
}

export type OrderStage =
  | 'placed'
  | 'accepted'
  | 'packed'
  | 'out_for_delivery'
  | 'delivered';

export interface Order {
  id: string;
  customerAddress: string;
  items: CartItem[];
  shopId: string;
  shopName: string;
  itemTotal: number;
  vendorPayout: number;
  operatorMargin: number;
  deliveryCharge: number;
  lateNightFee: number;
  totalPaid: number;
  paymentMethod: 'UPI' | 'Cash on Delivery';
  stage: OrderStage;
  createdAtLabel: string;
  riderName: string;
  rating?: number;
  feedbackTags?: string[];
}

export interface VendorRequest {
  id: string;
  shopName: string;
  category: ShopCategory;
  tags: string;
  area: string;
  monthlyFee: number;
  status: 'pending' | 'approved' | 'rejected';
}

export interface BannerAd {
  id: string;
  advertiser: string;
  headline: string;
  subheadline: string;
  ctaText: string;
  placement: string;
  monthlyFee: number;
  activeDays: number[];
  isLive: boolean;
  gradientFrom: string;
  gradientTo: string;
}

export interface BrandThemePreset {
  id: string;
  label: string;
  primaryHex: string;
  secondaryHex: string;
  badgeBg: string;
}

export interface BrandConfig {
  appName: string;
  cityName: string;
  tagline: string;
  themeId: string;
}
